package lapstore.unit.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import lapstore.config.DataInitializer;
import lapstore.config.seed.SampleAccountSeeder;
import lapstore.config.seed.SampleInventorySeeder;
import lapstore.config.seed.SampleManufacturerSeeder;
import lapstore.config.seed.SampleProductSeeder;
import lapstore.config.seed.SampleSalesSeeder;
import lapstore.entity.Customer;
import lapstore.entity.ImportReceipt;
import lapstore.entity.InventoryItem;
import lapstore.entity.Invoice;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.UserAccount;
import lapstore.entity.WarrantyRecord;
import lapstore.repository.CustomerRepository;
import lapstore.repository.ImportReceiptRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.InvoiceRepository;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import lapstore.repository.UserAccountRepository;
import lapstore.repository.WarrantyRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock private UserAccountRepository userRepo;
    @Mock private ManufacturerRepository mfgRepo;
    @Mock private ProductRepository productRepo;
    @Mock private InventoryItemRepository inventoryRepo;
    @Mock private ImportReceiptRepository importRepo;
    @Mock private CustomerRepository customerRepo;
    @Mock private InvoiceRepository invoiceRepo;
    @Mock private WarrantyRecordRepository warrantyRepo;
    @Mock private PasswordEncoder passwordEncoder;

    private DataInitializer initializer;

    @BeforeEach
    void setUp() {
        initializer = new DataInitializer(
            userRepo,
            new SampleAccountSeeder(userRepo, passwordEncoder),
            new SampleManufacturerSeeder(mfgRepo),
            new SampleProductSeeder(productRepo),
            new SampleInventorySeeder(inventoryRepo, importRepo),
            new SampleSalesSeeder(customerRepo, invoiceRepo, warrantyRepo)
        );
    }

    @Test
    void run_shouldSkipSeedingWhenUsersAlreadyExist() {
        when(userRepo.count()).thenReturn(6L);

        initializer.run();

        verifyNoInteractions(mfgRepo, productRepo, inventoryRepo, importRepo, customerRepo, invoiceRepo, warrantyRepo);
    }

    @Test
    void run_shouldSeedAllFiveSampleDomainsWhenDatabaseEmpty() {
        when(userRepo.count()).thenReturn(0L);
        when(passwordEncoder.encode("123456")).thenReturn("$2a$10$demo");
        when(userRepo.save(any(UserAccount.class))).thenAnswer(i -> i.getArgument(0));
        when(mfgRepo.save(any(Manufacturer.class))).thenAnswer(i -> i.getArgument(0));
        when(productRepo.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));
        when(inventoryRepo.save(any(InventoryItem.class))).thenAnswer(i -> i.getArgument(0));
        when(importRepo.save(any(ImportReceipt.class))).thenAnswer(i -> i.getArgument(0));
        when(customerRepo.save(any(Customer.class))).thenAnswer(i -> i.getArgument(0));
        when(invoiceRepo.save(any(Invoice.class))).thenAnswer(i -> i.getArgument(0));
        when(warrantyRepo.save(any(WarrantyRecord.class))).thenAnswer(i -> i.getArgument(0));

        initializer.run();

        verify(userRepo, times(6)).save(any(UserAccount.class));
        verify(mfgRepo, times(5)).save(any(Manufacturer.class));
        verify(productRepo, times(8)).save(any(Product.class));
        verify(inventoryRepo, times(8)).save(any(InventoryItem.class));
        verify(importRepo, times(1)).save(any(ImportReceipt.class));
        verify(customerRepo, times(3)).save(any(Customer.class));
        verify(invoiceRepo, times(5)).save(any(Invoice.class));
        verify(warrantyRepo, times(5)).save(any(WarrantyRecord.class));
    }
}
