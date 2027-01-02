package lapstore.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lapstore.entity.InventoryItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.ProductSpecification;
import lapstore.exception.BusinessException;
import lapstore.repository.ImportItemRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.InvoiceItemRepository;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepo;
    private final ManufacturerRepository mfgRepo;
    private final InventoryItemRepository inventoryRepo;
    private final InvoiceItemRepository invoiceItemRepo;
    private final ImportItemRepository importItemRepo;

    public ProductService(ProductRepository productRepo, ManufacturerRepository mfgRepo,
                          InventoryItemRepository inventoryRepo, InvoiceItemRepository invoiceItemRepo,
                          ImportItemRepository importItemRepo) {
        this.productRepo = productRepo;
        this.mfgRepo = mfgRepo;
        this.inventoryRepo = inventoryRepo;
        this.invoiceItemRepo = invoiceItemRepo;
        this.importItemRepo = importItemRepo;
    }

    public List<Product> findAllForAdmin() {
        return productRepo.findAllByOrderByActiveDescCodeAsc();
    }

    public List<Product> findAllActive() {
        return productRepo.findByActiveTrueOrderByCodeAsc();
    }

    public Product findById(Long id) {
        return productRepo.findById(id)
            .orElseThrow(() -> new BusinessException("Không tìm thấy sản phẩm."));
    }

    @Transactional
    public Product create(String code, String name, ProductCategory category, Long manufacturerId,
                          BigDecimal sellingPrice, int warrantyMonths, int lowStockThreshold,
                          List<String> specKeys, List<String> specValues) {
        validateProductInputs(code, name, category, sellingPrice, warrantyMonths);
        String cleanCode = code.trim().toUpperCase();
        if (productRepo.existsByCodeIgnoreCase(cleanCode)) {
            throw new BusinessException("Mã sản phẩm '" + cleanCode + "' đã tồn tại.");
        }
        Manufacturer mfg = mfgRepo.findById(manufacturerId)
            .orElseThrow(() -> new BusinessException("Hãng sản xuất không tồn tại."));

        Product product = new Product(cleanCode, name.trim(), category, sellingPrice, warrantyMonths, mfg);
        attachSpecs(product, specKeys, specValues);
        product = productRepo.save(product);

        inventoryRepo.save(new InventoryItem(product, 0, Math.max(0, lowStockThreshold)));
        return product;
    }

    @Transactional
    public Product update(Long id, String name, ProductCategory category, Long manufacturerId,
                          BigDecimal sellingPrice, int warrantyMonths, boolean active,
                          List<String> specKeys, List<String> specValues) {
        Product product = findById(id);
        validateProductInputs(product.getCode(), name, category, sellingPrice, warrantyMonths);
        Manufacturer mfg = mfgRepo.findById(manufacturerId)
            .orElseThrow(() -> new BusinessException("Hãng sản xuất không tồn tại."));

        product.setName(name.trim());
        product.setCategory(category);
        product.setManufacturer(mfg);
        product.setSellingPrice(sellingPrice);
        product.setWarrantyMonths(warrantyMonths);
        product.setActive(active);
        product.replaceSpecifications(buildSpecs(product, specKeys, specValues));
        return productRepo.save(product);
    }

    @Transactional
    public String deleteOrHide(Long id) {
        Product product = findById(id);
        long soldCount = invoiceItemRepo.countByProductId(id);
        long importedCount = importItemRepo.countByProductId(id);
        if (soldCount > 0 || importedCount > 0) {
            product.deactivate();
            productRepo.save(product);
            return "Sản phẩm '" + product.getCode() + "' đã phát sinh giao dịch nên được chuyển sang trạng thái Ẩn.";
        }
        inventoryRepo.findByProductId(id).ifPresent(inv -> {
            inventoryRepo.delete(inv);
            inventoryRepo.flush();
        });
        productRepo.delete(product);
        return "Đã xóa sản phẩm '" + product.getCode() + "' thành công.";
    }

    private void validateProductInputs(String code, String name, ProductCategory category,
                                       BigDecimal sellingPrice, int warrantyMonths) {
        if (code == null || code.isBlank()) {
            throw new BusinessException("Mã sản phẩm không được để trống.");
        }
        if (code.trim().length() > 50) {
            throw new BusinessException("Mã sản phẩm không được vượt quá 50 ký tự.");
        }
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên sản phẩm không được để trống.");
        }
        if (name.trim().length() > 150) {
            throw new BusinessException("Tên sản phẩm không được vượt quá 150 ký tự.");
        }
        if (category == null) {
            throw new BusinessException("Phải chọn loại sản phẩm.");
        }
        if (sellingPrice == null || sellingPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Giá bán phải lớn hơn 0.");
        }
        if (warrantyMonths <= 0) {
            throw new BusinessException("Thời hạn bảo hành phải là số tháng nguyên dương.");
        }
    }

    private void attachSpecs(Product product, List<String> keys, List<String> values) {
        if (keys == null || values == null) {
            return;
        }
        int len = Math.min(keys.size(), values.size());
        for (int i = 0; i < len; i++) {
            String k = keys.get(i);
            String v = values.get(i);
            if (k != null && !k.isBlank() && v != null && !v.isBlank()) {
                validateSpecLength(k.trim(), v.trim());
                product.addSpecification(k.trim(), v.trim());
            }
        }
    }

    private List<ProductSpecification> buildSpecs(Product product, List<String> keys, List<String> values) {
        List<ProductSpecification> list = new ArrayList<>();
        if (keys == null || values == null) {
            return list;
        }
        int len = Math.min(keys.size(), values.size());
        for (int i = 0; i < len; i++) {
            String k = keys.get(i);
            String v = values.get(i);
            if (k != null && !k.isBlank() && v != null && !v.isBlank()) {
                validateSpecLength(k.trim(), v.trim());
                list.add(new ProductSpecification(product, k.trim(), v.trim()));
            }
        }
        return list;
    }

    private void validateSpecLength(String key, String value) {
        if (key.length() > 50) {
            throw new BusinessException("Tên thông số kỹ thuật không được vượt quá 50 ký tự.");
        }
        if (value.length() > 100) {
            throw new BusinessException("Giá trị thông số kỹ thuật không được vượt quá 100 ký tự.");
        }
    }
}
