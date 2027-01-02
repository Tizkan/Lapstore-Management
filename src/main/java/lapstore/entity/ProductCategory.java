package lapstore.entity;

import java.util.List;

public enum ProductCategory {
    RAM("RAM", List.of("Chuẩn DDR", "Dung lượng", "Bus", "Độ trễ")),
    STORAGE("Ổ cứng", List.of("Dung lượng", "Chuẩn kết nối", "Loại ổ")),
    MOUSE("Chuột", List.of("DPI", "Kết nối", "Trọng lượng")),
    KEYBOARD("Bàn phím", List.of("Layout", "Switch", "Kết nối"));

    private final String label;
    private final List<String> defaultSpecKeys;

    ProductCategory(String label, List<String> defaultSpecKeys) {
        this.label = label;
        this.defaultSpecKeys = defaultSpecKeys;
    }

    public String getLabel() {
        return label;
    }

    public List<String> getDefaultSpecKeys() {
        return defaultSpecKeys;
    }
}
