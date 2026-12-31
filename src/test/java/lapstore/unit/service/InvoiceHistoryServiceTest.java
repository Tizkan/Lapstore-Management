package lapstore.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lapstore.entity.Customer;
import lapstore.entity.Invoice;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.exception.BusinessException;
import lapstore.repository.InvoiceRepository;
import lapstore.service.InvoiceHistoryService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class InvoiceHistoryServiceTest {

    @Mock private InvoiceRepository invoiceRepo;
    @InjectMocks private InvoiceHistoryService historyService;

    private List<Invoice> sampleInvoices() {
        UserAccount staff = new UserAccount("Minh Anh", "nv.minhanh", "h", Role.SALES_STAFF);
        Invoice inv1 = new Invoice("HD0001", LocalDateTime.of(2026, 12, 10, 9, 0), new Customer("Nguyễn Văn Minh", "0912345678"), staff);
        Invoice inv2 = new Invoice("HD0002", LocalDateTime.of(2026, 11, 15, 15, 0), new Customer("Trần Quốc Bảo", "0987654321"), staff);
        Invoice inv3 = new Invoice("HD0003", LocalDateTime.of(2026, 12, 20, 18, 0), new Customer("Phạm Thị Lan", "0905112233"), staff);
        return List.of(inv3, inv1, inv2);
    }

    @Test
    void searchInvoices_shouldReturnAllWhenAllFiltersEmptyOrNull() {
        List<Invoice> all = sampleInvoices();
        when(invoiceRepo.findAllByOrderBySoldAtDesc()).thenReturn(all);

        assertThat(historyService.searchInvoices(null, null, null)).hasSize(3);
        assertThat(historyService.searchInvoices("   ", null, null)).hasSize(3);
    }

    @Test
    void searchInvoices_shouldMatchByCodeCustomerNameAndPhoneCaseInsensitively() {
        List<Invoice> all = sampleInvoices();
        when(invoiceRepo.findAllByOrderBySoldAtDesc()).thenReturn(all);

        assertThat(historyService.searchInvoices(" hd0001 ", null, null))
            .extracting(Invoice::getInvoiceCode).containsExactly("HD0001");
        assertThat(historyService.searchInvoices("quốc bảo", null, null))
            .extracting(Invoice::getInvoiceCode).containsExactly("HD0002");
        assertThat(historyService.searchInvoices("09051122", null, null))
            .extracting(Invoice::getInvoiceCode).containsExactly("HD0003");
        assertThat(historyService.searchInvoices("khongtontai", null, null)).isEmpty();
    }

    @Test
    void searchInvoices_shouldFilterByFromDateToDateInclusiveAndCombinedRange() {
        List<Invoice> all = sampleInvoices();
        when(invoiceRepo.findAllByOrderBySoldAtDesc()).thenReturn(all);

        assertThat(historyService.searchInvoices(null, LocalDate.of(2026, 12, 10), null))
            .extracting(Invoice::getInvoiceCode).containsExactly("HD0003", "HD0001");
        assertThat(historyService.searchInvoices(null, null, LocalDate.of(2026, 12, 10)))
            .extracting(Invoice::getInvoiceCode).containsExactly("HD0001", "HD0002");
        assertThat(historyService.searchInvoices(null, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10)))
            .extracting(Invoice::getInvoiceCode).containsExactly("HD0001");
    }

    @Test
    void searchInvoices_shouldRejectReversedDateRange() {
        assertThatThrownBy(() -> historyService.searchInvoices(
            null, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 1)))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("Ngày bắt đầu");
    }

    @Test
    void getInvoiceDetail_shouldReturnInvoiceOrThrowWhenMissing() {
        Invoice inv = sampleInvoices().get(0);
        when(invoiceRepo.findById(1L)).thenReturn(Optional.of(inv));
        when(invoiceRepo.findById(999L)).thenReturn(Optional.empty());

        assertThat(historyService.getInvoiceDetail(1L)).isSameAs(inv);
        assertThatThrownBy(() -> historyService.getInvoiceDetail(999L))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Không tìm thấy hóa đơn");
    }
}
