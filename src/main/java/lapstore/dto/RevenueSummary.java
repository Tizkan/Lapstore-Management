package lapstore.dto;

import java.math.BigDecimal;
import java.util.List;

public record RevenueSummary(
    int invoiceCount,
    int totalUnitsSold,
    BigDecimal totalRevenue,
    List<BestSellerRow> topProducts,
    List<BrandSalesRow> topBrands
) {}
