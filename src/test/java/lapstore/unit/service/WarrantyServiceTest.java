package lapstore.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lapstore.dto.WarrantyView;
import lapstore.entity.Customer;
import lapstore.entity.Invoice;
import lapstore.entity.InvoiceItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.entity.WarrantyRecord;
import lapstore.entity.WarrantyStatus;
import lapstore.repository.WarrantyRecordRepository;
import lapstore.service.WarrantyService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class WarrantyServiceTest {

    @Mock private WarrantyRecordRepository warrantyRepo;
    @InjectMocks private WarrantyService warrantyService;

    @Test
    void recordWarranties_shouldCreateWarrantyForEveryLineItemWithDistinctExpiryDates() {
        Manufacturer mfg = new Manufacturer("Kingston", "RAM");
        Product ram = new Product("SP-001", "RAM 16GB", ProductCategory.RAM, new BigDecimal("950000"), 36, mfg);
        Product kb = new Product("SP-008", "Keychron K2", ProductCategory.KEYBOARD, new BigDecimal("2150000"), 12, mfg);
        Invoice inv = new Invoice("HD0010", LocalDateTime.of(2026, 12, 16, 10, 0),
            new Customer("Minh", "0912345678"), new UserAccount("Anh", "nv.minhanh", "h", Role.SALES_STAFF));
        inv.addItem(ram, 2);
        inv.addItem(kb, 1);

        when(warrantyRepo.save(any(WarrantyRecord.class))).thenAnswer(i -> i.getArgument(0));

        List<WarrantyRecord> records = warrantyService.recordWarranties(inv);

        assertThat(records).hasSize(2);
        assertThat(records.get(0).getStartDate()).isEqualTo(LocalDate.of(2026, 12, 16));
        assertThat(records.get(0).getExpiryDate()).isEqualTo(LocalDate.of(2029, 12, 16));
        assertThat(records.get(1).getExpiryDate()).isEqualTo(LocalDate.of(2027, 12, 16));
        verify(warrantyRepo, times(2)).save(any(WarrantyRecord.class));
    }

    @Test
    void recordWarranties_shouldReturnEmptyListWhenInvoiceHasNoItems() {
        Invoice emptyInv = new Invoice("HD0011", LocalDateTime.now(),
            new Customer("Minh", "0912345678"), new UserAccount("Anh", "nv.minhanh", "h", Role.SALES_STAFF));

        assertThat(warrantyService.recordWarranties(emptyInv)).isEmpty();
        verify(warrantyRepo, never()).save(any());
    }

    @Test
    void lookup_shouldLoadAllDetailedRecordsWhenQueryIsNullOrBlank() {
        when(warrantyRepo.findAllDetailed()).thenReturn(List.of());

        assertThat(warrantyService.lookup(null)).isEmpty();
        assertThat(warrantyService.lookup("   ")).isEmpty();
        verify(warrantyRepo, times(2)).findAllDetailed();
        verify(warrantyRepo, never()).searchDetailed(any());
    }

    @Test
    void lookup_shouldTrimQuerySearchDetailedAndClassifyValidAndExpiredRecords() {
        Manufacturer mfg = new Manufacturer("Keychron", "KB");
        Product kb = new Product("SP-008", "Keychron K2", ProductCategory.KEYBOARD, new BigDecimal("2150000"), 12, mfg);
        UserAccount staff = new UserAccount("Anh", "nv.minhanh", "h", Role.SALES_STAFF);
        Customer c = new Customer("Minh", "0912345678");

        Invoice recentInv = new Invoice("HD0001", LocalDateTime.now().minusDays(2), c, staff);
        InvoiceItem recentItem = recentInv.addItem(kb, 1);
        WarrantyRecord validRec = new WarrantyRecord(recentItem, LocalDate.now().minusDays(2), 12);

        Invoice oldInv = new Invoice("HD0004", LocalDateTime.now().minusMonths(24), c, staff);
        InvoiceItem oldItem = oldInv.addItem(kb, 1);
        WarrantyRecord expiredRec = new WarrantyRecord(oldItem, LocalDate.now().minusMonths(24), 12);

        when(warrantyRepo.searchDetailed("0912345678")).thenReturn(List.of(validRec, expiredRec));

        List<WarrantyView> views = warrantyService.lookup(" 0912345678 ");

        assertThat(views).hasSize(2);
        assertThat(views.get(0).status()).isEqualTo(WarrantyStatus.VALID);
        assertThat(views.get(1).status()).isEqualTo(WarrantyStatus.EXPIRED);
    }

    @Test
    void lookup_shouldEscapeSqlLikeWildcardsBeforeQueryingRepository() {
        when(warrantyRepo.searchDetailed("!%!_!!")).thenReturn(List.of());

        assertThat(warrantyService.lookup(" %_! ")).isEmpty();
        verify(warrantyRepo).searchDetailed("!%!_!!");
    }
}
