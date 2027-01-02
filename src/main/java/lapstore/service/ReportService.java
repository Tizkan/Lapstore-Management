package lapstore.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lapstore.dto.BestSellerRow;
import lapstore.dto.BrandSalesRow;
import lapstore.dto.RevenueSummary;
import lapstore.entity.InventoryItem;
import lapstore.entity.Invoice;
import lapstore.entity.InvoiceItem;
import lapstore.exception.BusinessException;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.InvoiceRepository;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final InvoiceRepository invoiceRepo;
    private final InventoryItemRepository inventoryRepo;

    public ReportService(InvoiceRepository invoiceRepo, InventoryItemRepository inventoryRepo) {
        this.invoiceRepo = invoiceRepo;
        this.inventoryRepo = inventoryRepo;
    }

    public RevenueSummary getSalesReport(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null || toDate == null) {
            throw new BusinessException("Vui lòng chọn đầy đủ Từ ngày và Đến ngày.");
        }
        if (fromDate.isAfter(toDate)) {
            throw new BusinessException("Ngày bắt đầu không được sau ngày kết thúc.");
        }
        if (toDate.isAfter(LocalDate.now())) {
            throw new BusinessException("Ngày kết thúc không được vượt quá ngày hiện tại.");
        }
        LocalDateTime start = fromDate.atStartOfDay();
        LocalDateTime endExclusive = toDate.plusDays(1).atStartOfDay();
        List<Invoice> invoices = invoiceRepo.findBySoldAtRange(start, endExclusive);

        BigDecimal totalRevenue = BigDecimal.ZERO;
        int totalUnits = 0;

        Map<String, BestSellerRow> productTotals = new LinkedHashMap<>();
        Map<String, BrandSalesRow> brandTotals = new LinkedHashMap<>();

        for (Invoice inv : invoices) {
            totalRevenue = totalRevenue.add(inv.getTotalAmount());
            for (InvoiceItem item : inv.getItems()) {
                totalUnits += item.getQuantity();
                accumulateProduct(productTotals, item);
                accumulateBrand(brandTotals, item);
            }
        }

        List<BestSellerRow> topProducts = productTotals.values().stream()
            .sorted(Comparator.comparingInt(BestSellerRow::totalQty).reversed()
                .thenComparing(BestSellerRow::revenue, Comparator.reverseOrder()))
            .toList();

        List<BrandSalesRow> topBrands = brandTotals.values().stream()
            .sorted(Comparator.comparingInt(BrandSalesRow::totalQty).reversed()
                .thenComparing(BrandSalesRow::revenue, Comparator.reverseOrder()))
            .toList();

        return new RevenueSummary(invoices.size(), totalUnits, totalRevenue, topProducts, topBrands);
    }

    public List<InventoryItem> getInventoryReport() {
        return inventoryRepo.findAllWithProductOrderByCode();
    }

    private void accumulateProduct(Map<String, BestSellerRow> map, InvoiceItem item) {
        String code = item.getProduct().getCode();
        String name = item.getProduct().getName();
        String brand = item.getProduct().getManufacturer().getName();
        BestSellerRow prev = map.get(code);
        if (prev == null) {
            map.put(code, new BestSellerRow(code, name, brand, item.getQuantity(), item.getLineTotal()));
        } else {
            map.put(code, new BestSellerRow(
                code, name, brand,
                prev.totalQty() + item.getQuantity(),
                prev.revenue().add(item.getLineTotal())
            ));
        }
    }

    private void accumulateBrand(Map<String, BrandSalesRow> map, InvoiceItem item) {
        String brand = item.getProduct().getManufacturer().getName();
        BrandSalesRow prev = map.get(brand);
        if (prev == null) {
            map.put(brand, new BrandSalesRow(brand, item.getQuantity(), item.getLineTotal()));
        } else {
            map.put(brand, new BrandSalesRow(
                brand,
                prev.totalQty() + item.getQuantity(),
                prev.revenue().add(item.getLineTotal())
            ));
        }
    }
}
