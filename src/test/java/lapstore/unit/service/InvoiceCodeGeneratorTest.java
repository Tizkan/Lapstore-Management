package lapstore.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import lapstore.entity.Customer;
import lapstore.entity.Invoice;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.repository.InvoiceRepository;
import lapstore.service.InvoiceCodeGenerator;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class InvoiceCodeGeneratorTest {

    @Mock private InvoiceRepository invoiceRepo;

    @Test
    void nextCode_shouldSkipExistingCodesInDatabase() {
        Invoice existing = new Invoice("HD0006", LocalDateTime.now(),
            new Customer("Minh", "0912345678"), new UserAccount("Anh", "nv.minhanh", "h", Role.SALES_STAFF));
        when(invoiceRepo.count()).thenReturn(5L);
        when(invoiceRepo.findByInvoiceCodeIgnoreCase("HD0006")).thenReturn(Optional.of(existing));
        when(invoiceRepo.findByInvoiceCodeIgnoreCase("HD0007")).thenReturn(Optional.empty());

        InvoiceCodeGenerator generator = new InvoiceCodeGenerator();
        assertThat(generator.nextCode(invoiceRepo)).isEqualTo("HD0007");
    }
}
