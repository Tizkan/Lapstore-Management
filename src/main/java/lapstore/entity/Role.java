package lapstore.entity;

public enum Role {
    ADMIN("Admin"),
    SALES_STAFF("Nhân viên bán hàng");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
