package lapstore.entity;

public enum AccountStatus {
    ACTIVE("Hoạt động"),
    LOCKED("Đã khóa");

    private final String label;

    AccountStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
