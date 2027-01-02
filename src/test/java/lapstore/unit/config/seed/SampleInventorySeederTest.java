package lapstore.unit.config.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import lapstore.config.seed.SampleInventorySeeder;
import lapstore.entity.ImportReceipt;
import lapstore.entity.InventoryItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.repository.ImportReceiptRepository;
import lapstore.repository.InventoryItemRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class SampleInventorySeederTest {

    @Mock private InventoryItemRepository inventoryRepo;
    @Mock private ImportReceiptRepository importRepo;
    @InjectMocks private SampleInventorySeeder seeder;

    @Test
    void seed_shouldSaveEightInventoryItemsIncludingLowStockOnesAndInitialImportReceipt() {
        when(inventoryRepo.save(any(InventoryItem.class))).thenAnswer(i -> i.getArgument(0));
        when(importRepo.save(any(ImportReceipt.class))).thenAnswer(i -> i.getArgument(0));

        Manufacturer mfg = new Manufacturer("Kingston", "");
        Map<String, Product> products = new LinkedHashMap<>();
        for (int i = 1; i <= 8; i++) {
            String code = "SP-00" + i;
            products.put(code, new Product(code, "Product " + i, ProductCategory.RAM, new BigDecimal("1000000"), 12, mfg));
        }
        UserAccount admin = new UserAccount("Nam", "admin.nam", "h", Role.ADMIN);

        seeder.seed(products, admin);

        ArgumentCaptor<InventoryItem> invCap = ArgumentCaptor.forClass(InventoryItem.class);
        verify(inventoryRepo, times(8)).save(invCap.capture());
        assertThat(invCap.getAllValues().stream().filter(InventoryItem::isLowStock).count()).isEqualTo(3);

        ArgumentCaptor<ImportReceipt> recCap = ArgumentCaptor.forClass(ImportReceipt.class);
        verify(importRepo).save(recCap.capture());
        assertThat(recCap.getValue().getReceiptCode()).isEqualTo("PN0001");
        assertThat(recCap.getValue().getItems()).hasSize(2);
        assertThat(recCap.getValue().getItems().get(0).getQuantity()).isEqualTo(14);
        assertThat(recCap.getValue().getItems().get(1).getQuantity()).isEqualTo(5);
    }
}
