package lapstore.dto;

import java.math.BigDecimal;

public record BestSellerRow(
    String productCode,
    String productName,
    String manufacturerName,
    int totalQty,
    BigDecimal revenue
) {}
