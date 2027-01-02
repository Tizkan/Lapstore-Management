package lapstore.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lapstore.entity.Customer;
import lapstore.entity.InventoryItem;
import lapstore.entity.Invoice;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.entity.WarrantyRecord;
import lapstore.exception.BusinessException;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class SalesServiceTest {

    @Mock private InvoiceRepository invoiceRepo;
    @Mock private CustomerRepository customerRepo;
    @Mock private ProductRepository productRepo;
    @Mock private UserAccountRepository userRepo;
    @Mock private InventoryItemRepository inventoryRepo;
    @Mock private ImportReceiptRepository importRepo;
    @Mock private WarrantyRecordRepository warrantyRepo;

    private SalesService salesService;

    @BeforeEach
    void setUp() {
        InventoryService inventoryService = new InventoryService(inventoryRepo, importRepo, productRepo, userRepo);
        WarrantyService warrantyService = new WarrantyService(warrantyRepo);
        salesService = new SalesService(invoiceRepo, customerRepo, productRepo, userRepo, inventoryService, warrantyService);
    }

    private Product productWithId(Long id, String code, String price, int warrantyMonths) {
        Product p = new Product(code, "Product " + code, ProductCategory.RAM, new BigDecimal(price), warrantyMonths, new Manufacturer("Kingston", ""));
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }

    @Test
    void createInvoice_shouldMergeDuplicateLinesCreateCustomerDeductStockAndRecordWarranties() {
        UserAccount staff = new UserAccount("Minh Anh", "nv.minhanh", "h", Role.SALES_STAFF);
        Product ram = productWithId(1L, "SP-001", "950000", 36);
        InventoryItem stock = new InventoryItem(ram, 10, 5);

        when(userRepo.findByUsernameIgnoreCase("nv.minhanh")).thenReturn(Optional.of(staff));
        when(customerRepo.findFirstByPhoneAndFullNameIgnoreCase("0912345678", "Nguyễn Văn Minh")).thenReturn(Optional.empty());
        when(customerRepo.save(any(Customer.class))).thenAnswer(i -> i.getArgument(0));
        when(invoiceRepo.count()).thenReturn(5L);
        when(invoiceRepo.findByInvoiceCodeIgnoreCase("HD0006")).thenReturn(Optional.empty());
        when(productRepo.findById(1L)).thenReturn(Optional.of(ram));
        when(inventoryRepo.findByProductIdForUpdate(1L)).thenReturn(Optional.of(stock));
        when(invoiceRepo.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        when(warrantyRepo.save(any(WarrantyRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        Invoice saved = salesService.createInvoice(
            "nv.minhanh", " Nguyễn Văn Minh ", " 0912345678 ",
            List.of(1L, 1L), List.of(1, 2)
        );

        assertThat(saved.getInvoiceCode()).isEqualTo("HD0006");
        assertThat(saved.getCustomer().getFullName()).isEqualTo("Nguyễn Văn Minh");
        assertThat(saved.getItems()).hasSize(1);
        assertThat(saved.getItems().get(0).getQuantity()).isEqualTo(3);
        assertThat(saved.getTotalAmount()).isEqualByComparingTo("2850000");
        assertThat(stock.getQuantityOnHand()).isEqualTo(7);

        verify(inventoryRepo).save(stock);
        ArgumentCaptor<WarrantyRecord> cap = ArgumentCaptor.forClass(WarrantyRecord.class);
        verify(warrantyRepo).save(cap.capture());
        assertThat(cap.getValue().getExpiryDate()).isEqualTo(saved.getSoldAt().toLocalDate().plusMonths(36));
    }

    @Test
    void createInvoice_shouldReuseExistingCustomerWhenPhoneAndNameMatchWithoutOverwritingOldRecords() {
        UserAccount staff = new UserAccount("Minh Anh", "nv.minhanh", "h", Role.SALES_STAFF);
        Customer existing = new Customer("Tên Cũ", "01234567890");
        Product ram = productWithId(1L, "SP-001", "1000000", 36);
        Product ssd = productWithId(2L, "SP-005", "1500000", 60);
        InventoryItem stock1 = new InventoryItem(ram, 5, 5);
        InventoryItem stock2 = new InventoryItem(ssd, 4, 5);

        when(userRepo.findByUsernameIgnoreCase("nv.minhanh")).thenReturn(Optional.of(staff));
        when(customerRepo.findFirstByPhoneAndFullNameIgnoreCase("01234567890", "Tên Cũ")).thenReturn(Optional.of(existing));
        when(invoiceRepo.count()).thenReturn(0L);
        when(invoiceRepo.findByInvoiceCodeIgnoreCase("HD0001")).thenReturn(Optional.empty());
        when(productRepo.findById(1L)).thenReturn(Optional.of(ram));
        when(productRepo.findById(2L)).thenReturn(Optional.of(ssd));
        when(inventoryRepo.findByProductIdForUpdate(1L)).thenReturn(Optional.of(stock1));
        when(inventoryRepo.findByProductIdForUpdate(2L)).thenReturn(Optional.of(stock2));
        when(invoiceRepo.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        when(warrantyRepo.save(any(WarrantyRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        Invoice saved = salesService.createInvoice(
            "nv.minhanh", "Tên Cũ", "01234567890",
            List.of(1L, 2L), List.of(2, 1)
        );

        assertThat(saved.getCustomer()).isSameAs(existing);
        assertThat(saved.getInvoiceCode()).isEqualTo("HD0001");
        assertThat(saved.getItems()).hasSize(2);
        assertThat(saved.getTotalAmount()).isEqualByComparingTo("3500000");
        assertThat(stock1.getQuantityOnHand()).isEqualTo(3);
        assertThat(stock2.getQuantityOnHand()).isEqualTo(3);
        verify(warrantyRepo, times(2)).save(any(WarrantyRecord.class));
    }

    @Test
    void createInvoice_shouldCreateNewCustomerRecordWhenSamePhoneUsesDifferentName() {
        UserAccount staff = new UserAccount("Minh Anh", "nv.minhanh", "h", Role.SALES_STAFF);
        Customer original = new Customer("Nguyễn Văn Minh", "0912345678");
        Product ram = productWithId(1L, "SP-001", "950000", 36);
        InventoryItem stock = new InventoryItem(ram, 5, 5);

        when(userRepo.findByUsernameIgnoreCase("nv.minhanh")).thenReturn(Optional.of(staff));
        when(customerRepo.findFirstByPhoneAndFullNameIgnoreCase("0912345678", "Trần Văn Test")).thenReturn(Optional.empty());
        when(customerRepo.save(any(Customer.class))).thenAnswer(i -> i.getArgument(0));
        when(invoiceRepo.count()).thenReturn(5L);
        when(invoiceRepo.findByInvoiceCodeIgnoreCase("HD0006")).thenReturn(Optional.empty());
        when(productRepo.findById(1L)).thenReturn(Optional.of(ram));
        when(inventoryRepo.findByProductIdForUpdate(1L)).thenReturn(Optional.of(stock));
        when(invoiceRepo.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        when(warrantyRepo.save(any(WarrantyRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        Invoice saved = salesService.createInvoice(
            "nv.minhanh", "Trần Văn Test", "0912345678",
            List.of(1L), List.of(1)
        );

        assertThat(original.getFullName()).isEqualTo("Nguyễn Văn Minh");
        assertThat(saved.getCustomer()).isNotSameAs(original);
        assertThat(saved.getCustomer().getFullName()).isEqualTo("Trần Văn Test");
        assertThat(saved.getCustomer().getPhone()).isEqualTo("0912345678");
    }

    @Test
    void createInvoice_shouldRejectCustomerNameLongerThan100Characters() {
        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "A".repeat(101), "0912345678", List.of(1L), List.of(1)))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("100 ký tự");
    }

    @Test
    void createInvoice_shouldRejectNullOrBlankCustomerName() {
        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", null, "0912345678", List.of(1L), List.of(1)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Họ tên");
        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "   ", "0912345678", List.of(1L), List.of(1)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Họ tên");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "0", "12345", "091234567", "091234567890", "0912-345-678", "09123abc78", "+84912345678"})
    void createInvoice_shouldRejectAllInvalidPhoneFormats(String badPhone) {
        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "Minh", badPhone, List.of(1L), List.of(1)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("10 đến 11 chữ số");
    }

    @Test
    void createInvoice_shouldRejectNullPhone() {
        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "Minh", null, List.of(1L), List.of(1)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("10 đến 11 chữ số");
    }

    @Test
    void createInvoice_shouldRejectEmptyOrNullCartOrInvalidLineItems() {
        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "Minh", "0912345678", null, List.of(1)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("ít nhất một sản phẩm");
        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "Minh", "0912345678", List.of(1L), null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("ít nhất một sản phẩm");
        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "Minh", "0912345678", List.of(), List.of()))
            .isInstanceOf(BusinessException.class).hasMessageContaining("ít nhất một sản phẩm");
        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "Minh", "0912345678", Arrays.asList((Long) null), List.of(1)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("nguyên dương");
        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "Minh", "0912345678", List.of(1L), List.of(0)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("nguyên dương");
        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "Minh", "0912345678", List.of(1L), List.of(-2)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("nguyên dương");
    }

    @Test
    void createInvoice_shouldRejectUnknownStaffOrUnknownProduct() {
        when(userRepo.findByUsernameIgnoreCase("ghost")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> salesService.createInvoice("ghost", "Minh", "0912345678", List.of(1L), List.of(1)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("nhân viên lập hóa đơn");

        UserAccount staff = new UserAccount("Minh Anh", "nv.minhanh", "h", Role.SALES_STAFF);
        when(userRepo.findByUsernameIgnoreCase("nv.minhanh")).thenReturn(Optional.of(staff));
        when(customerRepo.findFirstByPhoneAndFullNameIgnoreCase("0912345678", "Minh")).thenReturn(Optional.of(new Customer("Minh", "0912345678")));
        when(invoiceRepo.count()).thenReturn(0L);
        when(invoiceRepo.findByInvoiceCodeIgnoreCase("HD0001")).thenReturn(Optional.empty());
        when(productRepo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "Minh", "0912345678", List.of(99L), List.of(1)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Sản phẩm không tồn tại");
    }

    @Test
    void createInvoice_shouldRejectInactiveProductWithoutSavingInvoice() {
        UserAccount staff = new UserAccount("Minh Anh", "nv.minhanh", "h", Role.SALES_STAFF);
        Product hidden = productWithId(9L, "SP-009", "500000", 12);
        hidden.deactivate();

        when(userRepo.findByUsernameIgnoreCase("nv.minhanh")).thenReturn(Optional.of(staff));
        when(customerRepo.findFirstByPhoneAndFullNameIgnoreCase("0912345678", "Minh")).thenReturn(Optional.of(new Customer("Minh", "0912345678")));
        when(invoiceRepo.count()).thenReturn(0L);
        when(invoiceRepo.findByInvoiceCodeIgnoreCase("HD0001")).thenReturn(Optional.empty());
        when(productRepo.findById(9L)).thenReturn(Optional.of(hidden));

        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "Minh", "0912345678", List.of(9L), List.of(1)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("ngừng kinh doanh");
        verify(invoiceRepo, never()).save(any());
    }

    @Test
    void createInvoice_shouldRejectWhenStockInsufficient() {
        UserAccount staff = new UserAccount("Minh Anh", "nv.minhanh", "h", Role.SALES_STAFF);
        Product ram = productWithId(1L, "SP-001", "950000", 36);
        InventoryItem lowStock = new InventoryItem(ram, 2, 5);

        when(userRepo.findByUsernameIgnoreCase("nv.minhanh")).thenReturn(Optional.of(staff));
        when(customerRepo.findFirstByPhoneAndFullNameIgnoreCase("0912345678", "Minh")).thenReturn(Optional.of(new Customer("Minh", "0912345678")));
        when(invoiceRepo.count()).thenReturn(0L);
        when(invoiceRepo.findByInvoiceCodeIgnoreCase("HD0001")).thenReturn(Optional.empty());
        when(productRepo.findById(1L)).thenReturn(Optional.of(ram));
        when(inventoryRepo.findByProductIdForUpdate(1L)).thenReturn(Optional.of(lowStock));

        assertThatThrownBy(() -> salesService.createInvoice("nv.minhanh", "Minh", "0912345678", List.of(1L), List.of(5)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("không đủ");
        verify(invoiceRepo, never()).save(any());
        verify(warrantyRepo, never()).save(any());
    }
}
