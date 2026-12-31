package lapstore.dto;

import java.math.BigDecimal;

public record BrandSalesRow(
    String manufacturerName,
    int totalQty,
    BigDecimal revenue
) {}
