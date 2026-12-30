package bridgeProject;

import java.util.HashMap;
import java.util.Map;

import acptTests.auxiliary.DBRegisteredProjectInfo;
import acptTests.auxiliary.DBSuggestedProjectInfo;
import projectmanagement.OperationResult;
import projectmanagement.ProjectManagementSystem;

public class RealBridgeProject implements BridgeProject {

    private final ProjectManagementSystem system =
            new ProjectManagementSystem();

    private final Map<String, String> studentIds;
    private final Map<String, String> accounts = new HashMap<>();

    private final boolean approveTestProjects;

    public RealBridgeProject(Map<String, String> studentIds,
            boolean approveTestProjects) {

        this.studentIds = studentIds;
        this.approveTestProjects = approveTestProjects;
    }

    @Override
    public void registerNewTechnicalAdviser(String user, String password) {

        if (system.registerUser(user, password)) {
            accounts.put(user, user);
        }
    }

    @Override
    public void addNewStudent(String user, String password) {

        String id = studentIds.containsKey(user)
                ? studentIds.get(user) : user;

        if (system.registerStudent(id, password)) {
            accounts.put(user, id);
        }
    }

    @Override
    public int addNewProject(String user, String pass,
            DBSuggestedProjectInfo project) {

        if (!login(user, pass) || project == null) {
            return 0;
        }

        OperationResult result = system.addProject(
                project.projectName,
                project.description,
                project.numberOfHours,
                project.firstName,
                project.lastName,
                project.email,
                project.phone,
                project.organization);

        if (result.isSuccess() && approveTestProjects) {
            system.approveProject(result.getCode());
        }

        return result.getCode();
    }

    @Override
    public int registerToProject(String user, String pass,
            DBRegisteredProjectInfo project) {

        if (!login(user, pass) || project == null) {
            return 0;
        }

        OperationResult result = system.registerProject(
                project.projectId,
                project.studentList,
                project.academicAdviser);

        return result.getCode();
    }

    private boolean login(String user, String password) {

        return accounts.containsKey(user)
                && system.login(accounts.get(user), password);
    }
}