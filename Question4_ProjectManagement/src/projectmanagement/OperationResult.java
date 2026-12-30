package projectmanagement;

public class OperationResult {

    private final boolean success;
    private final int code;
    private final String reason;

    private OperationResult(boolean success, int code, String reason) {
        this.success = success;
        this.code = code;
        this.reason = reason;
    }

    public static OperationResult success(int code) {
        return new OperationResult(true, code, "");
    }

    public static OperationResult failure(String reason) {
        return new OperationResult(false, 0, reason);
    }

    public boolean isSuccess() {
        return success;
    }

    public int getCode() {
        return code;
    }

    public String getReason() {
        return reason;
    }
}