package lapstore.autotest.khoitaoduan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.sql.DataSource;
import lapstore.entity.Customer;
import lapstore.entity.InventoryItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.repository.CustomerRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import lapstore.repository.UserAccountRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@Tag("autotest")
@SpringBootTest
@AutoConfigureMockMvc
class KhoiTaoDuAnAutoTest {

    private static final List<String> REQUIRED_TABLES = List.of(
        "user_account",
        "manufacturer",
        "product",
        "product_specification",
        "inventory_item",
        "customer",
        "invoice",
        "invoice_item",
        "import_receipt",
        "import_item",
        "warranty_record"
    );

    private static final List<String> REQUIRED_CSS_FILES = List.of(
        "lapstore.css",
        "tokens.css",
        "layout.css",
        "login.css",
        "buttons.css",
        "forms.css",
        "tables.css",
        "cards-modals.css",
        "reports-sales.css"
    );

    private final ApplicationContext applicationContext;
    private final DataSource dataSource;
    private final MockMvc mockMvc;
    private final UserAccountRepository userAccountRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final ProductRepository productRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final CustomerRepository customerRepository;

    @Autowired
    KhoiTaoDuAnAutoTest(
        ApplicationContext applicationContext,
        DataSource dataSource,
        MockMvc mockMvc,
        UserAccountRepository userAccountRepository,
        ManufacturerRepository manufacturerRepository,
        ProductRepository productRepository,
        InventoryItemRepository inventoryItemRepository,
        CustomerRepository customerRepository
    ) {
        this.applicationContext = applicationContext;
        this.dataSource = dataSource;
        this.mockMvc = mockMvc;
        this.userAccountRepository = userAccountRepository;
        this.manufacturerRepository = manufacturerRepository;
        this.productRepository = productRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.customerRepository = customerRepository;
    }

    @Test
    @DisplayName("AT-INIT-01: Khoi dong Spring Boot va tao day du 11 bang CSDL trong H2")
    void contextLoadsAndCreatesAllRequiredTables() throws Exception {
        assertThat(applicationContext).isNotNull();

        Set<String> actualTables = new HashSet<>();
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            try (ResultSet rs = metaData.getTables(null, null, "%", new String[] {"TABLE"})) {
                while (rs.next()) {
                    actualTables.add(rs.getString("TABLE_NAME").toLowerCase());
                }
            }
        }

        assertThat(actualTables).containsAll(REQUIRED_TABLES);
    }

    @Test
    @Transactional
    @DisplayName("AT-INIT-02: Luu va truy van chuoi Entity + Repository cot loi")
    void persistsAndQueriesCoreEntities() {
        UserAccount user = userAccountRepository.saveAndFlush(
            new UserAccount("Auto Tester", "autotest.init.user", "$2a$10$dummyhashvalue1234567890", Role.ADMIN)
        );
        assertThat(user.getId()).isNotNull();
        assertThat(userAccountRepository.findByUsernameIgnoreCase("autotest.init.user")).isPresent();

        Manufacturer brand = manufacturerRepository.saveAndFlush(
            new Manufacturer("AutoTest Brand", "Hang kiem thu khoi tao")
        );
        assertThat(brand.getId()).isNotNull();

        Product product = new Product(
            "AT-INIT-001",
            "Chuot AutoTest",
            ProductCategory.MOUSE,
            new BigDecimal("490000.00"),
            24,
            brand
        );
        product.addSpecification("DPI", "16000");
        Product savedProduct = productRepository.saveAndFlush(product);

        assertThat(savedProduct.getId()).isNotNull();
        assertThat(savedProduct.getSpecifications()).hasSize(1);
        assertThat(productRepository.findByCodeIgnoreCase("AT-INIT-001")).isPresent();

        InventoryItem stock = inventoryItemRepository.saveAndFlush(new InventoryItem(savedProduct, 15, 5));
        assertThat(stock.getId()).isNotNull();
        assertThat(inventoryItemRepository.findByProductId(savedProduct.getId())).isPresent();

        Customer customer = customerRepository.saveAndFlush(new Customer("Khach AutoTest", "0909123456"));
        assertThat(customer.getId()).isNotNull();
    }

    @Test
    @Transactional
    @DisplayName("AT-INIT-03: Rang buoc duy nhat (unique) tren ten hang san xuat")
    void enforcesUniqueConstraintOnManufacturerName() {
        manufacturerRepository.saveAndFlush(new Manufacturer("Unique AutoTest Brand", "Lan 1"));

        assertThatThrownBy(() ->
            manufacturerRepository.saveAndFlush(new Manufacturer("Unique AutoTest Brand", "Lan 2"))
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @WithMockUser(username = "autotest", roles = {"ADMIN"})
    @DisplayName("AT-INIT-04: Tai nguyen giao dien chung (layout.html va 9 file CSS) san sang")
    void servesSharedLayoutAndStaticCssResources() throws Exception {
        assertThat(new ClassPathResource("templates/fragments/layout.html").exists()).isTrue();

        for (String cssFile : REQUIRED_CSS_FILES) {
            assertThat(new ClassPathResource("static/css/" + cssFile).exists())
                .as("Kiem tra ton tai static/css/%s", cssFile)
                .isTrue();

            mockMvc.perform(get("/css/" + cssFile))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/css"));
        }
    }
}
