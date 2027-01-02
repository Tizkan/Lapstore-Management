package lapstore.unit.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import lapstore.controller.ReportController;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.InvoiceRepository;
import lapstore.service.ReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    @Mock private InvoiceRepository invoiceRepo;
    @Mock private InventoryItemRepository inventoryRepo;

    private ReportController controller;

    @BeforeEach
    void setUp() {
        controller = new ReportController(new ReportService(invoiceRepo, inventoryRepo));
    }

    @Test
    void reportPage_shouldLoadSalesReportByDefaultAndInventoryReportWhenRequested() {
        when(invoiceRepo.findBySoldAtRange(any(), any())).thenReturn(List.of());
        when(inventoryRepo.findAllWithProductOrderByCode()).thenReturn(List.of());

        ExtendedModelMap revModel = new ExtendedModelMap();
        assertThat(controller.reportPage("revenue", null, null, revModel)).isEqualTo("reports");
        assertThat(revModel.get("activeMenu")).isEqualTo("reports");
        assertThat(revModel.containsAttribute("salesReport")).isTrue();
        assertThat(revModel.get("fromDate")).isEqualTo(((LocalDate) revModel.get("toDate")).minusDays(30));

        ExtendedModelMap invModel = new ExtendedModelMap();
        assertThat(controller.reportPage("inventory", null, null, invModel)).isEqualTo("reports");
        assertThat(invModel.containsAttribute("inventoryReport")).isTrue();
        assertThat(invModel.containsAttribute("salesReport")).isFalse();
    }

    @Test
    void reportPage_shouldPopulateErrorMessageWhenDateRangeReversed() {
        ExtendedModelMap errModel = new ExtendedModelMap();
        assertThat(controller.reportPage("revenue", LocalDate.of(2026, 12, 25), LocalDate.of(2026, 12, 1), errModel))
            .isEqualTo("reports");
        assertThat(errModel.get("errorMessage").toString()).contains("Ngày bắt đầu");
        assertThat(errModel.containsAttribute("salesReport")).isFalse();
    }
}
