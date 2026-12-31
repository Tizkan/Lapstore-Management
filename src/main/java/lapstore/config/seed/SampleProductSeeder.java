package lapstore.config.seed;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.repository.ProductRepository;
import org.springframework.stereotype.Component;

@Component
public class SampleProductSeeder {

    private final ProductRepository productRepo;

    public SampleProductSeeder(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    public Map<String, Product> seed(Map<String, Manufacturer> brands) {
        Map<String, Product> products = new LinkedHashMap<>();
        products.put("SP-001", saveProduct("SP-001", "RAM Kingston Fury Beast 16GB DDR4 3200", ProductCategory.RAM,
            "950000", 36, brands.get("Kingston"),
            Map.of("Chuẩn DDR", "DDR4", "Dung lượng", "16GB", "Bus", "3200", "Độ trễ", "CL16")));

        products.put("SP-002", saveProduct("SP-002", "RAM Kingston Fury Impact 16GB DDR4 SO-DIMM", ProductCategory.RAM,
            "1050000", 36, brands.get("Kingston"),
            Map.of("Chuẩn DDR", "DDR4", "Dung lượng", "16GB", "Bus", "3200", "Form", "SO-DIMM")));

        products.put("SP-003", saveProduct("SP-003", "RAM Corsair Vengeance LPX 16GB DDR4 3200", ProductCategory.RAM,
            "1120000", 36, brands.get("Corsair"),
            Map.of("Chuẩn DDR", "DDR4", "Dung lượng", "16GB", "Bus", "3200", "Độ trễ", "CL16")));

        products.put("SP-004", saveProduct("SP-004", "RAM Kingston Fury Beast RGB 16GB DDR4 3200", ProductCategory.RAM,
            "1190000", 36, brands.get("Kingston"),
            Map.of("Chuẩn DDR", "DDR4", "Dung lượng", "16GB", "Bus", "3200", "LED", "RGB")));

        products.put("SP-005", saveProduct("SP-005", "Ổ cứng SSD Samsung 980 512GB NVMe", ProductCategory.STORAGE,
            "1350000", 60, brands.get("Samsung"),
            Map.of("Dung lượng", "512GB", "Chuẩn kết nối", "NVMe PCIe 3.0", "Loại ổ", "SSD M.2")));

        products.put("SP-006", saveProduct("SP-006", "Ổ cứng SSD Kingston NV2 1TB NVMe", ProductCategory.STORAGE,
            "1590000", 36, brands.get("Kingston"),
            Map.of("Dung lượng", "1TB", "Chuẩn kết nối", "NVMe PCIe 4.0", "Loại ổ", "SSD M.2")));

        products.put("SP-007", saveProduct("SP-007", "Chuột Logitech G304 Lightspeed Wireless", ProductCategory.MOUSE,
            "790000", 24, brands.get("Logitech"),
            Map.of("DPI", "12000", "Kết nối", "Wireless 2.4GHz", "Trọng lượng", "99g")));

        products.put("SP-008", saveProduct("SP-008", "Bàn phím cơ Keychron K2 Pro Wireless", ProductCategory.KEYBOARD,
            "2150000", 12, brands.get("Keychron"),
            Map.of("Layout", "75%", "Switch", "Gateron Brown", "Kết nối", "Bluetooth / USB-C")));

        return products;
    }

    private Product saveProduct(String code, String name, ProductCategory category, String price,
                                int warrantyMonths, Manufacturer brand, Map<String, String> specs) {
        Product product = new Product(code, name, category, new BigDecimal(price), warrantyMonths, brand);
        specs.forEach(product::addSpecification);
        return productRepo.save(product);
    }
}
