package lapstore.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lapstore.dto.RevenueSummary;
import lapstore.entity.Customer;
import lapstore.entity.InventoryItem;
import lapstore.entity.Invoice;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.exception.BusinessException;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.InvoiceRepository;
import lapstore.service.ReportService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock private InvoiceRepository invoiceRepo;
    @Mock private InventoryItemRepository inventoryRepo;
    @InjectMocks private ReportService reportService;

    @Test
    void getSalesReport_shouldReturnZeroTotalsWhenNoInvoicesInPeriod() {
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(30);
        when(invoiceRepo.findBySoldAtRange(from.atStartOfDay(), to.plusDays(1).atStartOfDay())).thenReturn(List.of());

        RevenueSummary summary = reportService.getSalesReport(from, to);

        assertThat(summary.invoiceCount()).isZero();
        assertThat(summary.totalUnitsSold()).isZero();
        assertThat(summary.totalRevenue()).isEqualByComparingTo("0");
        assertThat(summary.topProducts()).isEmpty();
        assertThat(summary.topBrands()).isEmpty();
        verify(invoiceRepo).findBySoldAtRange(from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    @Test
    void getSalesReport_shouldAccumulateSameProductAndBrandAcrossMultipleInvoicesAndBreakTiesByRevenue() {
        Manufacturer kingston = new Manufacturer("Kingston", "RAM");
        Manufacturer samsung = new Manufacturer("Samsung", "SSD");
        Product ram1 = new Product("SP-001", "RAM 16GB", ProductCategory.RAM, new BigDecimal("1000000"), 36, kingston);
        Product ssd = new Product("SP-005", "SSD 512GB", ProductCategory.STORAGE, new BigDecimal("1500000"), 60, samsung);

        Customer c = new Customer("Minh", "0912345678");
        UserAccount staff = new UserAccount("Anh", "nv.minhanh", "h", Role.SALES_STAFF);

        Invoice inv1 = new Invoice("HD0001", LocalDateTime.of(2026, 12, 10, 10, 0), c, staff);
        inv1.addItem(ram1, 1);
        Invoice inv2 = new Invoice("HD0002", LocalDateTime.of(2026, 12, 12, 14, 0), c, staff);
        inv2.addItem(ram1, 1);
        inv2.addItem(ssd, 2);

        when(invoiceRepo.findBySoldAtRange(any(), any())).thenReturn(List.of(inv1, inv2));

        LocalDate today = LocalDate.now();
        RevenueSummary summary = reportService.getSalesReport(today.minusDays(30), today);

        assertThat(summary.invoiceCount()).isEqualTo(2);
        assertThat(summary.totalUnitsSold()).isEqualTo(4);
        assertThat(summary.totalRevenue()).isEqualByComparingTo("5000000");

        // Both products sold 2 units -> SSD wins tie-breaker because 3,000,000 > 2,000,000
        assertThat(summary.topProducts()).hasSize(2);
        assertThat(summary.topProducts().get(0).productCode()).isEqualTo("SP-005");
        assertThat(summary.topProducts().get(0).revenue()).isEqualByComparingTo("3000000");
        assertThat(summary.topProducts().get(1).productCode()).isEqualTo("SP-001");
        assertThat(summary.topProducts().get(1).totalQty()).isEqualTo(2);

        assertThat(summary.topBrands().get(0).manufacturerName()).isEqualTo("Samsung");
        assertThat(summary.topBrands().get(1).manufacturerName()).isEqualTo("Kingston");
    }

    @Test
    void getSalesReport_shouldRejectNullReversedOrFutureDateRange() {
        LocalDate today = LocalDate.now();
        assertThatThrownBy(() -> reportService.getSalesReport(null, today))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Từ ngày");
        assertThatThrownBy(() -> reportService.getSalesReport(today.minusDays(5), null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Đến ngày");
        assertThatThrownBy(() -> reportService.getSalesReport(today, today.minusDays(5)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Ngày bắt đầu");
        assertThatThrownBy(() -> reportService.getSalesReport(today.minusDays(5), today.plusDays(1)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("ngày hiện tại");
    }

    @Test
    void getInventoryReport_shouldReturnAllStockItemsWithoutDateFilter() {
        Product ram = new Product("SP-001", "RAM 16GB", ProductCategory.RAM, new BigDecimal("950000"), 36, new Manufacturer("Kingston", ""));
        InventoryItem item = new InventoryItem(ram, 3, 5);
        when(inventoryRepo.findAllWithProductOrderByCode()).thenReturn(List.of(item));

        assertThat(reportService.getInventoryReport()).containsExactly(item);
    }
}
