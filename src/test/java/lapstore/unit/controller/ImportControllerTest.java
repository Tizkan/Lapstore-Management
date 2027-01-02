package lapstore.unit.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import lapstore.controller.ImportController;
import lapstore.entity.ImportReceipt;
import lapstore.entity.InventoryItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.repository.ImportReceiptRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.ProductRepository;
import lapstore.repository.UserAccountRepository;
import lapstore.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ImportControllerTest {

    @Mock private InventoryItemRepository inventoryRepo;
    @Mock private ImportReceiptRepository importRepo;
    @Mock private ProductRepository productRepo;
    @Mock private UserAccountRepository userRepo;

    private ImportController controller;

    @BeforeEach
    void setUp() {
        controller = new ImportController(new InventoryService(inventoryRepo, importRepo, productRepo, userRepo));
    }

    @Test
    void createImport_shouldFlashSuccessOnValidReceiptAndErrorOnInvalidInput() {
        Product ram = new Product("SP-001", "RAM", ProductCategory.RAM, new BigDecimal("950000"), 36, new Manufacturer("Kingston", ""));
        UserAccount admin = new UserAccount("Nam", "admin.nam", "h", Role.ADMIN);
        InventoryItem inv = new InventoryItem(ram, 5, 5);

        when(productRepo.findById(1L)).thenReturn(Optional.of(ram));
        when(userRepo.findByUsernameIgnoreCase("admin.nam")).thenReturn(Optional.of(admin));
        when(inventoryRepo.findByProductIdForUpdate(1L)).thenReturn(Optional.of(inv));
        when(importRepo.count()).thenReturn(0L);
        when(importRepo.save(any(ImportReceipt.class))).thenAnswer(i -> i.getArgument(0));

        RedirectAttributesModelMap okRa = new RedirectAttributesModelMap();
        String redirect = controller.createImport(1L, 10, new BigDecimal("700000"), "Nhập mới",
            new TestingAuthenticationToken("admin.nam", ""), okRa);

        assertThat(redirect).isEqualTo("redirect:/inventory");
        assertThat(okRa.getFlashAttributes().get("successMessage").toString()).contains("PN0001");

        RedirectAttributesModelMap errRa = new RedirectAttributesModelMap();
        String errRedirect = controller.createImport(1L, 0, new BigDecimal("700000"), "",
            new TestingAuthenticationToken("admin.nam", ""), errRa);

        assertThat(errRedirect).isEqualTo("redirect:/inventory");
        assertThat(errRa.getFlashAttributes()).containsKey("errorMessage");
    }
}
