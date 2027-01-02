package lapstore.unit.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import lapstore.controller.SalesController;
import lapstore.entity.Customer;
import lapstore.entity.InventoryItem;
import lapstore.entity.Invoice;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.entity.WarrantyRecord;
import lapstore.repository.CustomerRepository;
import lapstore.repository.ImportReceiptRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.InvoiceRepository;
import lapstore.repository.ProductRepository;
import lapstore.repository.UserAccountRepository;
import lapstore.repository.WarrantyRecordRepository;
import lapstore.service.InventoryService;
import lapstore.service.SalesService;
import lapstore.service.WarrantyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class SalesControllerTest {

    @Mock private InvoiceRepository invoiceRepo;
    @Mock private CustomerRepository customerRepo;
    @Mock private ProductRepository productRepo;
    @Mock private UserAccountRepository userRepo;
    @Mock private InventoryItemRepository inventoryRepo;
    @Mock private ImportReceiptRepository importRepo;
    @Mock private WarrantyRecordRepository warrantyRepo;

    private SalesController controller;

    @BeforeEach
    void setUp() {
        InventoryService invService = new InventoryService(inventoryRepo, importRepo, productRepo, userRepo);
        WarrantyService warrantyService = new WarrantyService(warrantyRepo);
        SalesService salesService = new SalesService(invoiceRepo, customerRepo, productRepo, userRepo, invService, warrantyService);
        controller = new SalesController(salesService, invService);
    }

    @Test
    @SuppressWarnings("unchecked")
    void newInvoicePage_shouldExposeOnlyActiveProductsInStockItems() {
        Manufacturer m = new Manufacturer("Kingston", "");
        Product active = new Product("SP-001", "RAM Active", ProductCategory.RAM, new BigDecimal("950000"), 36, m);
        Product inactive = new Product("SP-002", "RAM Hidden", ProductCategory.RAM, new BigDecimal("950000"), 36, m);
        inactive.deactivate();

        when(inventoryRepo.findAllWithProductOrderByCode()).thenReturn(List.of(
            new InventoryItem(active, 10, 5),
            new InventoryItem(inactive, 5, 5)
        ));

        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.newInvoicePage(model)).isEqualTo("sales-new");
        assertThat(model.get("activeMenu")).isEqualTo("sales");
        assertThat((List<InventoryItem>) model.get("stockItems")).hasSize(1);
    }

    @Test
    void createInvoice_shouldRedirectToDetailOnSuccessAndBackToFormOnError() {
        Manufacturer m = new Manufacturer("Kingston", "");
        Product ram = new Product("SP-001", "RAM", ProductCategory.RAM, new BigDecimal("950000"), 36, m);
        ReflectionTestUtils.setField(ram, "id", 1L);
        InventoryItem stock = new InventoryItem(ram, 10, 5);
        UserAccount staff = new UserAccount("Minh Anh", "nv.minhanh", "h", Role.SALES_STAFF);

        when(userRepo.findByUsernameIgnoreCase("nv.minhanh")).thenReturn(Optional.of(staff));
        when(customerRepo.findFirstByPhoneAndFullNameIgnoreCase("0912345678", "Minh")).thenReturn(Optional.empty());
        when(customerRepo.save(any(Customer.class))).thenAnswer(i -> i.getArgument(0));
        when(invoiceRepo.count()).thenReturn(0L);
        when(invoiceRepo.findByInvoiceCodeIgnoreCase("HD0001")).thenReturn(Optional.empty());
        when(productRepo.findById(1L)).thenReturn(Optional.of(ram));
        when(inventoryRepo.findByProductIdForUpdate(1L)).thenReturn(Optional.of(stock));
        when(invoiceRepo.save(any(Invoice.class))).thenAnswer(i -> {
            Invoice inv = i.getArgument(0);
            ReflectionTestUtils.setField(inv, "id", 42L);
            return inv;
        });
        when(warrantyRepo.save(any(WarrantyRecord.class))).thenAnswer(i -> i.getArgument(0));

        RedirectAttributesModelMap okRa = new RedirectAttributesModelMap();
        String okView = controller.createInvoice("Minh", "0912345678", List.of(1L), List.of(2),
            new TestingAuthenticationToken("nv.minhanh", ""), okRa);
        assertThat(okView).isEqualTo("redirect:/sales/history/42");
        assertThat(okRa.getFlashAttributes()).containsKey("successMessage");

        RedirectAttributesModelMap errRa = new RedirectAttributesModelMap();
        String errView = controller.createInvoice("Minh", "badphone", List.of(1L), List.of(1),
            new TestingAuthenticationToken("nv.minhanh", ""), errRa);
        assertThat(errView).isEqualTo("redirect:/sales/new");
        assertThat(errRa.getFlashAttributes()).containsKey("errorMessage");
    }
}
