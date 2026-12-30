package projectmanagement;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ProjectManagementSystemTest {

    private ProjectManagementSystem system;
    private final List<String> team = List.of("111", "222");

    @BeforeEach
    public void setUp() {
        system = new ProjectManagementSystem();
        system.registerUser("user");
        system.registerStudent("111");
        system.registerStudent("222");
        system.registerStudent("333");
        system.login("user");
        system.setCurrentDate(LocalDate.of(2026, 12, 19));
    }

    private OperationResult add(String name, int hours, String org) {
        return system.addProject(name, "Description", hours,
                "David", "Cohen", "test@example.com", "0501234567", org);
    }

    private int approvedProject(String supervisor) {
        int code = add("Project", 250, "Sapir").getCode();
        assertTrue(system.approveProject(code, supervisor));
        system.login("111");
        return code;
    }

    private void checkFailure(OperationResult result) {
        assertFalse(result.isSuccess());
        assertFalse(result.getReason().isBlank());
    }

    @Test
    public void testAddProject() {
        OperationResult result = add("Project", 200, null);
        assertTrue(result.isSuccess());
        assertTrue(result.getCode() > 0);

        Project project = system.getProject(result.getCode());

        assertEquals("Project", project.getName());
        assertEquals(200, project.getEstimatedHours());
        assertEquals(ProjectStatus.UNDER_REVIEW, project.getStatus());
        assertEquals(LocalDate.of(2026, 12, 19), project.getCreationDate());

        assertTrue(add("Project B", 300, "").isSuccess());
        assertTrue(add("Project C", 250, "   ").isSuccess());
    }

    @Test
    public void testInvalidProject() {
        for (int i = 0; i < 6; i++) {
            for (String invalid : new String[] {null, "", "   "}) {

                String[] data = {"Project", "Description", "David",
                        "Cohen", "test@example.com", "0501234567"};

                data[i] = invalid;

                checkFailure(system.addProject(data[0], data[1], 250,
                        data[2], data[3], data[4], data[5], "Sapir"));
            }
        }

        checkFailure(add("Project", 199, "Sapir"));
        checkFailure(add("Project", 301, "Sapir"));

        for (String hours : new String[] {"250.5", "abc", null, ""}) {
            checkFailure(system.addProject("Project", "Description",
                    hours, "David", "Cohen", "test@example.com",
                    "0501234567", "Sapir"));
        }

        system.logout();
        checkFailure(add("Project", 250, "Sapir"));
        assertTrue(system.getProjects().isEmpty());
    }

    @Test
    public void testDuplicateProject() {
        OperationResult first = add("Project", 250, "Sapir");
        assertTrue(first.isSuccess());

        system.registerUser("otherUser");
        system.login("otherUser");

        checkFailure(add(" Project ", 250, "Other"));
        assertTrue(add("project", 250, "Sapir").isSuccess());

        system.setCurrentDate(LocalDate.of(2027, 1, 1));

        OperationResult second = add("Project", 250, "Sapir");
        assertTrue(second.isSuccess());
        assertNotEquals(first.getCode(), second.getCode());

        assertEquals(3, system.getProjects().size());
    }

    @Test
    public void testRegistrationSuccess() {
        int code = approvedProject(null);

        OperationResult result =
                system.registerProject(code, team, "Dr. Cohen");

        assertTrue(result.isSuccess());
        assertTrue(result.getCode() > 0);

        Project project = system.getProject(code);

        assertEquals(ProjectStatus.IN_PROGRESS, project.getStatus());
        assertEquals(team, project.getStudentIds());
        assertEquals("Dr. Cohen", project.getSupervisor());
        assertEquals(result.getCode(), project.getAccessCode());
    }

    @Test
    public void testUnavailableRegistration() {
        int code = add("Unavailable", 250, "Sapir").getCode();

        system.login("111");

        checkFailure(system.registerProject(999, team, "Dr. Cohen"));
        checkFailure(system.registerProject(code, team, "Dr. Cohen"));

        system.rejectProject(code);
        checkFailure(system.registerProject(code, team, "Dr. Cohen"));

        system.login("user");
        int approvedCode = approvedProject(null);

        system.logout();
        checkFailure(system.registerProject(approvedCode, team, "Dr. Cohen"));

        system.login("user");
        checkFailure(system.registerProject(approvedCode, team, "Dr. Cohen"));

        assertEquals(ProjectStatus.APPROVED,
                system.getProject(approvedCode).getStatus());

        assertTrue(system.getProject(approvedCode).getStudentIds().isEmpty());
    }

    @Test
    public void testInvalidRegistration() {
        int code = approvedProject("Dr. Cohen");

        checkFailure(system.registerProject(code, null, "Dr. Cohen"));
        checkFailure(system.registerProject(code, List.of("111"), "Dr. Cohen"));
        checkFailure(system.registerProject(code, List.of("111", "111"), "Dr. Cohen"));
        checkFailure(system.registerProject(code, List.of("111", "999"), "Dr. Cohen"));
        checkFailure(system.registerProject(code, List.of("222", "333"), "Dr. Cohen"));
        checkFailure(system.registerProject(code, List.of("111", "222", "333"), "Dr. Cohen"));
        checkFailure(system.registerProject(code, team, ""));
        checkFailure(system.registerProject(code, team, null));
        checkFailure(system.registerProject(code, team, "   "));
        checkFailure(system.registerProject(code, team, "Dr. Levi"));

        Project project = system.getProject(code);

        assertEquals(ProjectStatus.APPROVED, project.getStatus());
        assertTrue(project.getStudentIds().isEmpty());
        assertEquals("Dr. Cohen", project.getSupervisor());
        assertEquals(0, project.getAccessCode());
    }

    @Test
    public void testRegistrationTwice() {
        int code = approvedProject("Dr. Cohen");

        OperationResult first =
                system.registerProject(code, team, "Dr. Cohen");

        assertTrue(first.isSuccess());
        checkFailure(system.registerProject(code, team, "Dr. Cohen"));

        assertEquals(team, system.getProject(code).getStudentIds());
        assertEquals(ProjectStatus.IN_PROGRESS, system.getProject(code).getStatus());
        assertEquals(first.getCode(), system.getProject(code).getAccessCode());
    }
}