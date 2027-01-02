package lapstore.unit.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import lapstore.controller.InventoryController;
import lapstore.repository.ImportItemRepository;
import lapstore.repository.ImportReceiptRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.InvoiceItemRepository;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import lapstore.repository.UserAccountRepository;
import lapstore.service.InventoryService;
import lapstore.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class InventoryControllerTest {

    @Mock private InventoryItemRepository inventoryRepo;
    @Mock private ImportReceiptRepository importRepo;
    @Mock private ProductRepository productRepo;
    @Mock private UserAccountRepository userRepo;
    @Mock private ManufacturerRepository mfgRepo;
    @Mock private InvoiceItemRepository invoiceItemRepo;
    @Mock private ImportItemRepository importItemRepo;

    private InventoryController controller;

    @BeforeEach
    void setUp() {
        InventoryService invService = new InventoryService(inventoryRepo, importRepo, productRepo, userRepo);
        ProductService prodService = new ProductService(productRepo, mfgRepo, inventoryRepo, invoiceItemRepo, importItemRepo);
        controller = new InventoryController(invService, prodService);
    }

    @Test
    void inventoryPage_shouldSetActiveMenuBasedOnTabAndPopulateLists() {
        when(inventoryRepo.findAllWithProductOrderByCode()).thenReturn(List.of());
        when(importRepo.findAllByOrderByImportedAtDesc()).thenReturn(List.of());
        when(productRepo.findByActiveTrueOrderByCodeAsc()).thenReturn(List.of());

        ExtendedModelMap stockModel = new ExtendedModelMap();
        assertThat(controller.inventoryPage("stock", stockModel)).isEqualTo("inventory");
        assertThat(stockModel.get("activeMenu")).isEqualTo("inventory");
        assertThat(stockModel.get("activeTab")).isEqualTo("stock");

        ExtendedModelMap importModel = new ExtendedModelMap();
        assertThat(controller.inventoryPage("import", importModel)).isEqualTo("inventory");
        assertThat(importModel.get("activeMenu")).isEqualTo("imports");
        assertThat(importModel.get("activeTab")).isEqualTo("import");
    }
}
