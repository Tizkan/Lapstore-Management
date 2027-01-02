package lapstore.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import lapstore.dto.ProductSearchResult;
import lapstore.entity.InventoryItem;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.ProductSpecification;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.ProductRepository;
import org.springframework.stereotype.Service;

@Service
public class ProductSearchService {

    private final ProductRepository productRepo;
    private final InventoryItemRepository inventoryRepo;

    public ProductSearchService(ProductRepository productRepo, InventoryItemRepository inventoryRepo) {
        this.productRepo = productRepo;
        this.inventoryRepo = inventoryRepo;
    }

    public List<ProductSearchResult> searchBySpecs(ProductCategory category, Long manufacturerId,
                                                   String keyword, Map<String, String> specFilters) {
        List<Product> candidates = (category != null)
            ? productRepo.findByActiveTrueAndCategoryOrderByCodeAsc(category)
            : productRepo.findByActiveTrueOrderByCodeAsc();

        Map<Long, InventoryItem> invMap = new LinkedHashMap<>();
        for (InventoryItem item : inventoryRepo.findAllWithProductOrderByCode()) {
            invMap.put(item.getProduct().getId(), item);
        }

        List<ProductSearchResult> results = new ArrayList<>();
        String cleanKw = (keyword == null) ? "" : keyword.trim().toLowerCase();

        for (Product product : candidates) {
            if (manufacturerId != null && !product.getManufacturer().getId().equals(manufacturerId)) {
                continue;
            }
            if (!cleanKw.isEmpty() && !matchesKeyword(product, cleanKw)) {
                continue;
            }
            if (specFilters != null && !specFilters.isEmpty() && !matchesAllSpecs(product, specFilters)) {
                continue;
            }
            InventoryItem inv = invMap.get(product.getId());
            int qty = inv == null ? 0 : inv.getQuantityOnHand();
            boolean low = inv != null && inv.isLowStock();
            results.add(ProductSearchResult.of(product, qty, low));
        }
        return results;
    }

    public Map<String, Set<String>> getAvailableSpecOptions(ProductCategory category) {
        Map<String, Set<String>> options = new LinkedHashMap<>();
        if (category == null) {
            return options;
        }
        for (String defaultKey : category.getDefaultSpecKeys()) {
            options.put(defaultKey, new TreeSet<>());
        }
        for (Product product : productRepo.findByActiveTrueAndCategoryOrderByCodeAsc(category)) {
            for (ProductSpecification spec : product.getSpecifications()) {
                options.computeIfAbsent(spec.getSpecKey(), k -> new TreeSet<>()).add(spec.getSpecValue());
            }
        }
        return options;
    }

    private boolean matchesKeyword(Product product, String cleanKw) {
        return product.getName().toLowerCase().contains(cleanKw)
            || product.getCode().toLowerCase().contains(cleanKw);
    }

    private boolean matchesAllSpecs(Product product, Map<String, String> filters) {
        for (Map.Entry<String, String> entry : filters.entrySet()) {
            String key = entry.getKey();
            String val = entry.getValue();
            if (val == null || val.isBlank()) {
                continue;
            }
            boolean matched = product.getSpecifications().stream().anyMatch(s ->
                s.getSpecKey().equalsIgnoreCase(key) && s.getSpecValue().equalsIgnoreCase(val.trim())
            );
            if (!matched) {
                return false;
            }
        }
        return true;
    }
}
