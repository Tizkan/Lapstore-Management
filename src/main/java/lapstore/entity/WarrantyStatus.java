package lapstore.entity;

public enum WarrantyStatus {
    VALID("Còn bảo hành"),
    EXPIRED("Hết bảo hành");

    private final String label;

    WarrantyStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
