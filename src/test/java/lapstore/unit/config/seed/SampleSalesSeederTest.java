package lapstore.unit.config.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import lapstore.config.seed.SampleSalesSeeder;
import lapstore.entity.Customer;
import lapstore.entity.Invoice;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.entity.WarrantyRecord;
import lapstore.entity.WarrantyStatus;
import lapstore.repository.CustomerRepository;
import lapstore.repository.InvoiceRepository;
import lapstore.repository.WarrantyRecordRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class SampleSalesSeederTest {

    @Mock private CustomerRepository customerRepo;
    @Mock private InvoiceRepository invoiceRepo;
    @Mock private WarrantyRecordRepository warrantyRepo;
    @InjectMocks private SampleSalesSeeder seeder;

    @Test
    void seed_shouldCreateCustomersActiveInvoicesAndExpiredWarrantyInvoices() {
        when(customerRepo.save(any(Customer.class))).thenAnswer(i -> i.getArgument(0));
        when(invoiceRepo.save(any(Invoice.class))).thenAnswer(i -> i.getArgument(0));
        when(warrantyRepo.save(any(WarrantyRecord.class))).thenAnswer(i -> i.getArgument(0));

        Manufacturer mfg = new Manufacturer("Kingston", "");
        Map<String, UserAccount> users = Map.of(
            "admin.nam", new UserAccount("Nam", "admin.nam", "h", Role.ADMIN),
            "nv.minhanh", new UserAccount("Minh Anh", "nv.minhanh", "h", Role.SALES_STAFF)
        );
        Map<String, Product> products = Map.of(
            "SP-001", new Product("SP-001", "RAM", ProductCategory.RAM, new BigDecimal("950000"), 36, mfg),
            "SP-005", new Product("SP-005", "SSD", ProductCategory.STORAGE, new BigDecimal("1350000"), 60, mfg),
            "SP-007", new Product("SP-007", "Mouse", ProductCategory.MOUSE, new BigDecimal("790000"), 24, mfg),
            "SP-008", new Product("SP-008", "Keyboard", ProductCategory.KEYBOARD, new BigDecimal("2150000"), 12, mfg)
        );

        seeder.seed(users, products);

        verify(customerRepo, times(3)).save(any(Customer.class));
        verify(invoiceRepo, times(5)).save(any(Invoice.class));

        ArgumentCaptor<WarrantyRecord> cap = ArgumentCaptor.forClass(WarrantyRecord.class);
        verify(warrantyRepo, times(5)).save(cap.capture());
        LocalDate today = LocalDate.now();
        long validCount = cap.getAllValues().stream().filter(w -> w.getStatus(today) == WarrantyStatus.VALID).count();
        long expiredCount = cap.getAllValues().stream().filter(w -> w.getStatus(today) == WarrantyStatus.EXPIRED).count();
        assertThat(validCount).isEqualTo(3);
        assertThat(expiredCount).isEqualTo(2);
    }
}
