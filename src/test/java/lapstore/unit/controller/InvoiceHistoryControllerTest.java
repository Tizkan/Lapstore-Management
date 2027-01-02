package lapstore.unit.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lapstore.controller.InvoiceHistoryController;
import lapstore.entity.Customer;
import lapstore.entity.Invoice;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.repository.InvoiceRepository;
import lapstore.service.InvoiceHistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ExtendedModelMap;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class InvoiceHistoryControllerTest {

    @Mock private InvoiceRepository invoiceRepo;
    private InvoiceHistoryController controller;

    @BeforeEach
    void setUp() {
        controller = new InvoiceHistoryController(new InvoiceHistoryService(invoiceRepo));
    }

    @Test
    @SuppressWarnings("unchecked")
    void historyPage_shouldRenderInvoicesAndHandleInvalidDateRangeGracefully() {
        Invoice inv = new Invoice("HD0001", LocalDateTime.of(2026, 12, 10, 9, 0),
            new Customer("Minh", "0912345678"), new UserAccount("Anh", "nv.minhanh", "h", Role.SALES_STAFF));
        when(invoiceRepo.findAllByOrderBySoldAtDesc()).thenReturn(List.of(inv));

        ExtendedModelMap okModel = new ExtendedModelMap();
        assertThat(controller.historyPage(null, null, null, okModel)).isEqualTo("sales-history");
        assertThat(okModel.get("activeMenu")).isEqualTo("history");
        assertThat(okModel.get("keyword")).isEqualTo("");
        assertThat((List<Invoice>) okModel.get("invoices")).containsExactly(inv);

        ExtendedModelMap errModel = new ExtendedModelMap();
        assertThat(controller.historyPage("HD", LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 1), errModel))
            .isEqualTo("sales-history");
        assertThat(errModel.get("errorMessage").toString()).contains("Ngày bắt đầu");
        assertThat((List<Invoice>) errModel.get("invoices")).isEmpty();
    }

    @Test
    void invoiceDetail_shouldPopulateSelectedInvoiceAndReturn404ErrorViewWhenMissing() {
        Invoice inv = new Invoice("HD0001", LocalDateTime.now(),
            new Customer("Minh", "0912345678"), new UserAccount("Anh", "nv.minhanh", "h", Role.SALES_STAFF));
        when(invoiceRepo.findById(1L)).thenReturn(Optional.of(inv));
        when(invoiceRepo.findById(99999L)).thenReturn(Optional.empty());

        ExtendedModelMap model = new ExtendedModelMap();
        MockHttpServletResponse okResp = new MockHttpServletResponse();
        assertThat(controller.invoiceDetail(1L, model, okResp)).isEqualTo("sales-detail");
        assertThat(model.get("activeMenu")).isEqualTo("history");
        assertThat(model.get("invoice")).isSameAs(inv);

        ExtendedModelMap notFoundModel = new ExtendedModelMap();
        MockHttpServletResponse notFoundResp = new MockHttpServletResponse();
        assertThat(controller.invoiceDetail(99999L, notFoundModel, notFoundResp)).isEqualTo("error/error");
        assertThat(notFoundResp.getStatus()).isEqualTo(404);
        assertThat(notFoundModel.get("errorMessage").toString()).contains("Không tìm thấy hóa đơn");
    }
}
