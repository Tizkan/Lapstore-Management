package lapstore.autotest.dulieumau;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;

import java.time.LocalDate;
import java.util.List;
import lapstore.config.DataInitializer;
import lapstore.entity.AccountStatus;
import lapstore.entity.ImportReceipt;
import lapstore.entity.InventoryItem;
import lapstore.entity.Invoice;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.entity.WarrantyRecord;
import lapstore.entity.WarrantyStatus;
import lapstore.repository.ImportReceiptRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.InvoiceRepository;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import lapstore.repository.UserAccountRepository;
import lapstore.repository.WarrantyRecordRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@Tag("autotest")
@SpringBootTest(properties =
    "spring.datasource.url=jdbc:h2:mem:lapstore_seed_auto;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Transactional
class DuLieuMauAutoTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private DataInitializer dataInitializer;
    @Autowired private UserAccountRepository userRepo;
    @Autowired private ManufacturerRepository manufacturerRepo;
    @Autowired private ProductRepository productRepo;
    @Autowired private InventoryItemRepository inventoryRepo;
    @Autowired private ImportReceiptRepository importRepo;
    @Autowired private InvoiceRepository invoiceRepo;
    @Autowired private WarrantyRecordRepository warrantyRepo;

    @Test
    @DisplayName("AT-SEED-01: Du 6 tai khoan dung vai tro va trang thai")
    void seedsSixAccounts() {
        assertThat(userRepo.findAll())
            .extracting(UserAccount::getUsername, UserAccount::getRole, UserAccount::getStatus)
            .containsExactlyInAnyOrder(
                tuple("admin.nam", Role.ADMIN, AccountStatus.ACTIVE),
                tuple("ha.vt", Role.ADMIN, AccountStatus.ACTIVE),
                tuple("nv.minhanh", Role.SALES_STAFF, AccountStatus.ACTIVE),
                tuple("hai.lv", Role.SALES_STAFF, AccountStatus.ACTIVE),
                tuple("huy.hg", Role.SALES_STAFF, AccountStatus.ACTIVE),
                tuple("tuan.dm", Role.SALES_STAFF, AccountStatus.LOCKED));
    }

    @Test
    @DisplayName("AT-SEED-02: Mat khau duoc bam BCrypt, khong luu dang tho")
    void storesHashedPasswords() {
        assertThat(userRepo.findAll()).allSatisfy(user -> {
            assertThat(user.getPasswordHash()).startsWith("$2").isNotEqualTo("123456");
            assertThat(passwordEncoder.matches("123456", user.getPasswordHash())).isTrue();
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"admin.nam", "ha.vt", "nv.minhanh", "hai.lv", "huy.hg"})
    @DisplayName("AT-SEED-03: Tai khoan hoat dong dang nhap duoc")
    void activeAccountsCanLogin(String username) throws Exception {
        mockMvc.perform(formLogin().user(username).password("123456")).andExpect(authenticated());
    }

    @Test
    @DisplayName("AT-SEED-04: Tai khoan bi khoa khong dang nhap duoc")
    void lockedAccountCannotLogin() throws Exception {
        mockMvc.perform(formLogin().user("tuan.dm").password("123456")).andExpect(unauthenticated());
    }

    @Test
    @DisplayName("AT-SEED-05: Du 5 hang san xuat")
    void seedsFiveManufacturers() {
        assertThat(manufacturerRepo.findAll())
            .extracting(Manufacturer::getName)
            .containsExactlyInAnyOrder("Kingston", "Samsung", "Logitech", "Keychron", "Corsair");
    }

    @Test
    @DisplayName("AT-SEED-06: Co dung 8 san pham, tat ca dang kinh doanh")
    void seedsEightActiveProducts() {
        assertThat(productRepo.findAll())
            .hasSize(8)
            .allMatch(Product::isActive);
    }

    @ParameterizedTest
    @CsvSource({
        "SP-001,  950000, 36, 12, 5",
        "SP-002, 1050000, 36,  3, 5",
        "SP-003, 1120000, 36,  8, 5",
        "SP-004, 1190000, 36, 10, 5",
        "SP-005, 1350000, 60,  4, 5",
        "SP-006, 1590000, 36, 15, 5",
        "SP-007,  790000, 24,  2, 5",
        "SP-008, 2150000, 12,  9, 4"
    })
    @DisplayName("AT-SEED-07: Gia, bao hanh, ton kho va nguong cua tung san pham")
    void seedsProductPriceAndStock(String code, String price, int warranty, int stock, int threshold) {
        Product product = productRepo.findByCodeIgnoreCase(code).orElseThrow();
        InventoryItem item = inventoryRepo.findByProductId(product.getId()).orElseThrow();

        assertThat(product.getSellingPrice()).isEqualByComparingTo(price);
        assertThat(product.getWarrantyMonths()).isEqualTo(warranty);
        assertThat(item.getQuantityOnHand()).isEqualTo(stock);
        assertThat(item.getLowStockThreshold()).isEqualTo(threshold);
    }

    @ParameterizedTest
    @ValueSource(strings = {"SP-001", "SP-002", "SP-003", "SP-004"})
    @DisplayName("AT-SEED-08: Thong so ky thuat duoc gan dung cho RAM")
    void seedsRamSpecifications(String code) {
        Product product = productRepo.findByCodeIgnoreCase(code).orElseThrow();

        assertThat(product.getSpecifications())
            .anyMatch(s -> s.getSpecKey().equals("Dung lượng") && s.getSpecValue().equals("16GB"));
    }

    @Test
    @DisplayName("AT-SEED-09: San pham sap het hang")
    void marksLowStockProducts() {
        assertThat(inventoryRepo.findAllWithProductOrderByCode())
            .filteredOn(InventoryItem::isLowStock)
            .extracting(i -> i.getProduct().getCode())
            .containsExactly("SP-002", "SP-005", "SP-007");
    }

    @Test
    @DisplayName("AT-SEED-10: Phieu nhap mau PN0001")
    void seedsImportReceipt() {
        assertThat(importRepo.findAll()).singleElement().satisfies((ImportReceipt receipt) -> {
            assertThat(receipt.getReceiptCode()).isEqualTo("PN0001");
            assertThat(receipt.getCreatedBy().getUsername()).isEqualTo("admin.nam");
            assertThat(receipt.getImportedAt().toLocalDate()).isEqualTo(LocalDate.now().minusDays(10));
            assertThat(receipt.getItems())
                .extracting(i -> i.getProduct().getCode(), i -> i.getQuantity(), i -> i.getUnitCost().intValue())
                .containsExactlyInAnyOrder(tuple("SP-001", 20, 700000), tuple("SP-005", 10, 1020000));
        });
    }

    @Test
    @DisplayName("AT-SEED-11: 5 hoa don mau dung tong tien, khach hang va nhan vien")
    void seedsFiveInvoices() {
        assertThat(invoiceRepo.findAll())
            .extracting(Invoice::getInvoiceCode, i -> i.getTotalAmount().intValue(),
                i -> i.getCustomer().getPhone(), i -> i.getSoldBy().getUsername())
            .containsExactlyInAnyOrder(
                tuple("HD0001", 1900000, "0912345678", "nv.minhanh"),
                tuple("HD0002", 1350000, "0987654321", "nv.minhanh"),
                tuple("HD0003", 2150000, "0905112233", "admin.nam"),
                tuple("HD0004", 2150000, "0912345678", "nv.minhanh"),
                tuple("HD0005", 790000, "0987654321", "nv.minhanh"));
    }

    @Test
    @DisplayName("AT-SEED-12: Bao hanh co ca con han va het han")
    void seedsValidAndExpiredWarranties() {
        LocalDate today = LocalDate.now();

        assertThat(warrantyRepo.findAllDetailed())
            .extracting(w -> w.getInvoiceItem().getInvoice().getInvoiceCode(),
                (WarrantyRecord w) -> w.getStatus(today))
            .containsExactlyInAnyOrder(
                tuple("HD0001", WarrantyStatus.VALID),
                tuple("HD0002", WarrantyStatus.VALID),
                tuple("HD0003", WarrantyStatus.VALID),
                tuple("HD0004", WarrantyStatus.EXPIRED),
                tuple("HD0005", WarrantyStatus.EXPIRED));
    }

    @Test
    @DisplayName("AT-SEED-13: Chay lai DataInitializer khong nap trung")
    void doesNotSeedTwice() throws Exception {
        dataInitializer.run();

        assertThat(userRepo.count()).isEqualTo(6);
        assertThat(manufacturerRepo.count()).isEqualTo(5);
        assertThat(productRepo.count()).isEqualTo(8);
        assertThat(invoiceRepo.count()).isEqualTo(5);
        assertThat(importRepo.count()).isEqualTo(1);
    }
}