package projectmanagement;

import java.time.LocalDate;
import java.util.List;

public class Project {

    private final int code;
    private final String name;
    private final String description;
    private final int estimatedHours;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String phone;
    private final String organization;
    private final LocalDate creationDate;

    private ProjectStatus status;
    private String supervisor;
    private List<String> studentIds;
    private int accessCode;

    public Project(int code, String name, String description,
            int estimatedHours, String firstName,
            String lastName, String email, String phone,
            String organization, LocalDate creationDate) {

        this.code = code;
        this.name = name;
        this.description = description;
        this.estimatedHours = estimatedHours;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.organization = organization;
        this.creationDate = creationDate;

        this.status = ProjectStatus.UNDER_REVIEW;
        this.studentIds = List.of();
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getOrganization() {
        return organization;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public String getSupervisor() {
        return supervisor;
    }

    public List<String> getStudentIds() {
        return studentIds;
    }

    public int getAccessCode() {
        return accessCode;
    }

    void approve(String supervisor) {
        this.supervisor = supervisor;
        this.status = ProjectStatus.APPROVED;
    }

    void reject() {
        this.status = ProjectStatus.REJECTED;
    }

    void register(List<String> studentIds,
            String supervisor, int accessCode) {

        this.studentIds = List.copyOf(studentIds);
        this.supervisor = supervisor;
        this.accessCode = accessCode;
        this.status = ProjectStatus.IN_PROGRESS;
    }
}