package projectmanagement;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ProjectManagementSystem {

    private final Map<Integer, Project> projects = new HashMap<>();
    private final Set<String> registeredUsers = new HashSet<>();
    private final Set<String> registeredStudents = new HashSet<>();
    private final Map<String, String> passwords = new HashMap<>();

    private String loggedInUser;
    private LocalDate currentDate;

    private int nextProjectCode = 1;
    private int nextAccessCode = 1;

    public boolean registerUser(String id) {
        if (!hasText(id)) {
            return false;
        }

        return registeredUsers.add(id.trim());
    }

    public boolean registerUser(String id, String password) {
        if (!hasText(password) || !registerUser(id)) {
            return false;
        }

        passwords.put(id.trim(), password);
        return true;
    }

    public boolean registerStudent(String id) {
        if (!hasText(id)) {
            return false;
        }

        registeredUsers.add(id.trim());
        return registeredStudents.add(id.trim());
    }

    public boolean registerStudent(String id, String password) {
        if (!registerUser(id, password)) {
            return false;
        }

        return registeredStudents.add(id.trim());
    }

    public boolean login(String id) {
        loggedInUser = null;

        if (hasText(id)
                && registeredUsers.contains(id.trim())
                && !passwords.containsKey(id.trim())) {

            loggedInUser = id.trim();
            return true;
        }

        return false;
    }

    public boolean login(String id, String password) {
        loggedInUser = null;

        if (hasText(id) && password != null
                && password.equals(passwords.get(id.trim()))) {

            loggedInUser = id.trim();
            return true;
        }

        return false;
    }

    public void logout() {
        loggedInUser = null;
    }

    public void setCurrentDate(LocalDate date) {
        currentDate = date;
    }

    public OperationResult addProject(String name,
            String description, String estimatedHours,
            String firstName, String lastName,
            String email, String phone, String organization) {

        int hours;

        try {
            hours = Integer.parseInt(estimatedHours.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return OperationResult.failure("Invalid estimated hours");
        }

        return addProject(name, description, hours, firstName,
                lastName, email, phone, organization);
    }

    public OperationResult addProject(String name,
            String description, int estimatedHours,
            String firstName, String lastName,
            String email, String phone, String organization) {

        if (loggedInUser == null) {
            return OperationResult.failure("User must be logged in");
        }

        if (!hasText(name) || !hasText(description)
                || !hasText(firstName) || !hasText(lastName)
                || !hasText(email) || !hasText(phone)) {

            return OperationResult.failure("Missing required fields");
        }

        if (estimatedHours < 200 || estimatedHours > 300) {
            return OperationResult.failure("Invalid estimated hours");
        }

        LocalDate date = currentDate == null
                ? LocalDate.now() : currentDate;

        String projectName = name.trim();

        for (Project project : projects.values()) {
            if (project.getName().equals(projectName)
                    && project.getCreationDate().getYear()
                    == date.getYear()) {

                return OperationResult.failure(
                        "Project name already exists this year");
            }
        }

        int code = nextProjectCode++;

        Project project = new Project(
                code, projectName, description, estimatedHours,
                firstName, lastName, email, phone, organization, date);

        projects.put(code, project);

        return OperationResult.success(code);
    }

    public Project getProject(int code) {
        return projects.get(code);
    }

    public List<Project> getProjects() {
        return List.copyOf(projects.values());
    }

    public boolean approveProject(int code) {
        return approveProject(code, null);
    }

    public boolean approveProject(int code, String supervisor) {
        Project project = projects.get(code);

        if (project == null
                || project.getStatus() != ProjectStatus.UNDER_REVIEW) {
            return false;
        }

        project.approve(hasText(supervisor)
                ? supervisor.trim() : null);

        return true;
    }

    public boolean rejectProject(int code) {
        Project project = projects.get(code);

        if (project == null
                || project.getStatus() != ProjectStatus.UNDER_REVIEW) {
            return false;
        }

        project.reject();
        return true;
    }

    public OperationResult registerProject(int projectCode,
            List<String> studentIds, String supervisor) {

        if (loggedInUser == null
                || !registeredStudents.contains(loggedInUser)) {

            return OperationResult.failure(
                    "Student must be logged in");
        }

        Project project = projects.get(projectCode);

        if (project == null) {
            return OperationResult.failure("Project does not exist");
        }

        if (project.getStatus() != ProjectStatus.APPROVED
                || !project.getStudentIds().isEmpty()) {

            return OperationResult.failure(
                    "Project is not available for registration");
        }

        if (studentIds == null || studentIds.size() != 2) {
            return OperationResult.failure(
                    "Exactly two students are required");
        }

        if (!hasText(studentIds.get(0))
                || !hasText(studentIds.get(1))) {

            return OperationResult.failure("Invalid student ID");
        }

        String firstStudent = studentIds.get(0).trim();
        String secondStudent = studentIds.get(1).trim();

        if (firstStudent.equals(secondStudent)) {
            return OperationResult.failure(
                    "Student IDs must be different");
        }

        if (!registeredStudents.contains(firstStudent)
                || !registeredStudents.contains(secondStudent)) {

            return OperationResult.failure(
                    "Both students must be registered");
        }

        if (!loggedInUser.equals(firstStudent)
                && !loggedInUser.equals(secondStudent)) {

            return OperationResult.failure(
                    "Logged-in student must be part of the team");
        }

        if (!hasText(supervisor)) {
            return OperationResult.failure("Supervisor is required");
        }

        String supervisorName = supervisor.trim();

        if (project.getSupervisor() != null
                && !project.getSupervisor().equals(supervisorName)) {

            return OperationResult.failure(
                    "Existing supervisor cannot be changed");
        }

        int accessCode = nextAccessCode++;

        project.register(
                List.of(firstStudent, secondStudent),
                supervisorName, accessCode);

        return OperationResult.success(accessCode);
    }

    private boolean hasText(String text) {
        return text != null && !text.isBlank();
    }
}