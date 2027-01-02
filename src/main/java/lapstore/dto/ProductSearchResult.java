package lapstore.dto;

import java.math.BigDecimal;
import java.util.List;
import lapstore.entity.Product;
import lapstore.entity.ProductSpecification;

public record ProductSearchResult(
    Long productId,
    String code,
    String name,
    String categoryLabel,
    String manufacturerName,
    BigDecimal sellingPrice,
    int warrantyMonths,
    int quantityOnHand,
    boolean lowStock,
    List<ProductSpecification> specifications
) {
    public static ProductSearchResult of(Product p, int qty, boolean lowStock) {
        return new ProductSearchResult(
            p.getId(), p.getCode(), p.getName(), p.getCategory().getLabel(),
            p.getManufacturer().getName(), p.getSellingPrice(), p.getWarrantyMonths(),
            qty, lowStock, p.getSpecifications()
        );
    }
}
