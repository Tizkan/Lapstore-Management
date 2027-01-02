package lapstore.autotest.khoitaoduan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.sql.DataSource;
import lapstore.LapstoreApplication;
import lapstore.entity.Customer;
import lapstore.entity.ImportReceipt;
import lapstore.entity.InventoryItem;
import lapstore.entity.Invoice;
import lapstore.entity.InvoiceItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.ProductSpecification;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.entity.WarrantyRecord;
import lapstore.entity.WarrantyStatus;
import lapstore.repository.CustomerRepository;
import lapstore.repository.ImportItemRepository;
import lapstore.repository.ImportReceiptRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.InvoiceItemRepository;
import lapstore.repository.InvoiceRepository;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import lapstore.repository.UserAccountRepository;
import lapstore.repository.WarrantyRecordRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@Tag("autotest")
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Automation Test — feature/khoi-tao-du-an")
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

    private static final List<Class<?>> REQUIRED_REPOSITORIES = List.of(
        UserAccountRepository.class,
        ManufacturerRepository.class,
        ProductRepository.class,
        InventoryItemRepository.class,
        CustomerRepository.class,
        InvoiceRepository.class,
        InvoiceItemRepository.class,
        ImportReceiptRepository.class,
        ImportItemRepository.class,
        WarrantyRecordRepository.class
    );

    private final ApplicationContext applicationContext;
    private final Environment environment;
    private final DataSource dataSource;
    private final MockMvc mockMvc;
    private final UserAccountRepository userAccountRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final ProductRepository productRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final CustomerRepository customerRepository;
    private final InvoiceRepository invoiceRepository;
    private final ImportReceiptRepository importReceiptRepository;
    private final WarrantyRecordRepository warrantyRecordRepository;

    @Autowired
    KhoiTaoDuAnAutoTest(
        ApplicationContext applicationContext,
        Environment environment,
        DataSource dataSource,
        MockMvc mockMvc,
        UserAccountRepository userAccountRepository,
        ManufacturerRepository manufacturerRepository,
        ProductRepository productRepository,
        InventoryItemRepository inventoryItemRepository,
        CustomerRepository customerRepository,
        InvoiceRepository invoiceRepository,
        ImportReceiptRepository importReceiptRepository,
        WarrantyRecordRepository warrantyRecordRepository
    ) {
        this.applicationContext = applicationContext;
        this.environment = environment;
        this.dataSource = dataSource;
        this.mockMvc = mockMvc;
        this.userAccountRepository = userAccountRepository;
        this.manufacturerRepository = manufacturerRepository;
        this.productRepository = productRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.customerRepository = customerRepository;
        this.invoiceRepository = invoiceRepository;
        this.importReceiptRepository = importReceiptRepository;
        this.warrantyRecordRepository = warrantyRecordRepository;
    }

    @Test
    @DisplayName("AT-INIT-01: Khoi dong Spring Boot context va cau hinh H2 MySQL mode mac dinh")
    void contextLoadsWithDefaultH2Configuration() throws Exception {
        assertThat(applicationContext).isNotNull();
        assertThat(applicationContext.getBean(LapstoreApplication.class)).isNotNull();
        assertThat(environment.getProperty("spring.application.name")).isEqualTo("lapstore-management");
        assertThat(environment.getProperty("server.port")).isEqualTo("8080");
        assertThat(environment.getProperty("spring.datasource.url")).contains("jdbc:h2:mem:lapstore", "MODE=MySQL");

        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.isValid(2)).isTrue();
        }
    }

    @Test
    @DisplayName("AT-INIT-02: Hibernate tu dong tao day du 11 bang CSDL trong H2")
    void createsAllElevenRequiredDatabaseTables() throws Exception {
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
    @DisplayName("AT-INIT-03: File cau hinh MySQL profile va 3 script SQL database san sang")
    void providesMysqlProfileConfigAndDatabaseScripts() throws Exception {
        ClassPathResource mysqlConfig = new ClassPathResource("application-mysql.properties");
        assertThat(mysqlConfig.exists()).isTrue();

        String mysqlProps = mysqlConfig.getContentAsString(StandardCharsets.UTF_8);
        assertThat(mysqlProps)
            .contains("com.mysql.cj.jdbc.Driver")
            .contains("spring.jpa.hibernate.ddl-auto=validate");

        assertThat(Files.exists(Path.of("database", "lapstore_schema.sql"))).isTrue();
        assertThat(Files.exists(Path.of("database", "lapstore_demo_data.sql"))).isTrue();
        assertThat(Files.exists(Path.of("database", "lapstore_queries.sql"))).isTrue();
    }

    @Test
    @WithMockUser(username = "autotest", roles = {"ADMIN"})
    @DisplayName("AT-INIT-04: Phuc vu day du 9 file CSS tinh voi ma HTTP 200 OK")
    void servesAllNineStaticCssFiles() throws Exception {
        for (String cssFile : REQUIRED_CSS_FILES) {
            assertThat(new ClassPathResource("static/css/" + cssFile).exists())
                .as("Kiem tra ton tai static/css/%s", cssFile)
                .isTrue();

            mockMvc.perform(get("/css/" + cssFile))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/css"));
        }
    }

    @Test
    @DisplayName("AT-INIT-05: Cau hinh tat cache Thymeleaf va tat Open-In-View dung chuan")
    void configuresThymeleafAndJpaPropertiesProperly() {
        assertThat(environment.getProperty("spring.thymeleaf.cache")).isEqualTo("false");
        assertThat(environment.getProperty("spring.jpa.open-in-view")).isEqualTo("false");
    }

    @Test
    @WithMockUser(username = "autotest", roles = {"ADMIN"})
    @DisplayName("AT-INIT-06: Khong lo stacktrace khi truy cap duong dan khong ton tai (404)")
    void hidesStacktraceAndReturns404ForUnknownPath() throws Exception {
        assertThat(environment.getProperty("server.error.include-stacktrace")).isEqualTo("never");

        MvcResult result = mockMvc.perform(get("/duong-dan-khong-ton-tai"))
            .andExpect(status().isNotFound())
            .andReturn();

        String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(body).doesNotContain("java.lang.", "at lapstore.");
    }

    @Test
    @DisplayName("AT-INIT-07: Spring Data JPA dang ky day du 10 Repository bean")
    void registersAllTenJpaRepositories() {
        for (Class<?> repoClass : REQUIRED_REPOSITORIES) {
            assertThat(applicationContext.getBean(repoClass))
                .as("Kiem tra bean %s", repoClass.getSimpleName())
                .isNotNull();
        }
    }

    @Test
    @DisplayName("AT-INIT-08: Khung giao dien chung fragments/layout.html chuan UTF-8 va du 3 fragment")
    void providesSharedLayoutFragmentsWithUtf8() throws Exception {
        ClassPathResource layoutResource = new ClassPathResource("templates/fragments/layout.html");
        assertThat(layoutResource.exists()).isTrue();

        String html = layoutResource.getContentAsString(StandardCharsets.UTF_8);
        assertThat(html)
            .contains("th:fragment=\"sidebar")
            .contains("th:fragment=\"topbar")
            .contains("th:fragment=\"alerts");
    }

    @Test
    @Transactional
    @DisplayName("AT-INIT-09: Luu va truy van chuoi Entity + Repository cot loi (User, Brand, Product, Stock, Customer)")
    void persistsAndQueriesCoreEntities() {
        UserAccount user = userAccountRepository.saveAndFlush(
            new UserAccount("Auto Tester", "autotest.init.user", "$2a$10$dummyhashvalue1234567890", Role.ADMIN)
        );
        assertThat(user.getId()).isNotNull();
        assertThat(userAccountRepository.findByUsernameIgnoreCase("AUTOTEST.INIT.USER")).isPresent();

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
        assertThat(productRepository.findByCodeIgnoreCase("at-init-001")).isPresent();

        InventoryItem stock = inventoryItemRepository.saveAndFlush(new InventoryItem(savedProduct, 15, 5));
        assertThat(stock.getId()).isNotNull();
        assertThat(inventoryItemRepository.findByProductId(savedProduct.getId())).isPresent();

        Customer customer = customerRepository.saveAndFlush(new Customer("Khach AutoTest", "0909123456"));
        assertThat(customer.getId()).isNotNull();
        assertThat(customerRepository.findFirstByPhone("0909123456")).isPresent();
    }

    @Test
    @org.springframework.test.annotation.DirtiesContext
    @DisplayName("AT-INIT-10: Rang buoc unique tren manufacturer.name, user_account.username va product.code")
    void enforcesUniqueConstraintsAcrossCoreTables() {
        Manufacturer brand = manufacturerRepository.saveAndFlush(new Manufacturer("Unique Brand AT", "Mo ta 1"));
        assertThatThrownBy(() ->
            manufacturerRepository.saveAndFlush(new Manufacturer("Unique Brand AT", "Mo ta 2"))
        ).isInstanceOf(DataIntegrityViolationException.class);

        userAccountRepository.saveAndFlush(
            new UserAccount("User 1", "unique.user.at", "$2a$10$dummyhashvalue1234567890", Role.SALES_STAFF)
        );
        assertThatThrownBy(() ->
            userAccountRepository.saveAndFlush(
                new UserAccount("User 2", "unique.user.at", "$2a$10$dummyhashvalue1234567890", Role.ADMIN)
            )
        ).isInstanceOf(DataIntegrityViolationException.class);

        productRepository.saveAndFlush(
            new Product("AT-UNIQ-01", "Ban phim 1", ProductCategory.KEYBOARD, new BigDecimal("850000.00"), 12, brand)
        );
        assertThatThrownBy(() ->
            productRepository.saveAndFlush(
                new Product("AT-UNIQ-01", "Ban phim 2", ProductCategory.KEYBOARD, new BigDecimal("950000.00"), 12, brand)
            )
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @Transactional
    @DisplayName("AT-INIT-11: Quan he cascade & orphanRemoval cua Product -> ProductSpecification")
    void cascadesAndReplacesProductSpecifications() {
        Manufacturer brand = manufacturerRepository.saveAndFlush(new Manufacturer("Spec Brand AT", "Mo ta"));
        Product product = new Product(
            "AT-SPEC-01",
            "RAM DDR5 16GB",
            ProductCategory.RAM,
            new BigDecimal("1290000.00"),
            36,
            brand
        );
        product.addSpecification("Dung lượng", "16GB");
        product.addSpecification("Bus", "5600MHz");
        Product saved = productRepository.saveAndFlush(product);
        assertThat(saved.getSpecifications()).hasSize(2);

        saved.replaceSpecifications(List.of(new ProductSpecification(saved, "Dung lượng", "32GB")));
        Product updated = productRepository.saveAndFlush(saved);

        assertThat(updated.getSpecifications()).hasSize(1);
        assertThat(updated.getSpecifications().get(0).getSpecValue()).isEqualTo("32GB");
    }

    @Test
    @Transactional
    @DisplayName("AT-INIT-12: Luu tron ven chuoi khoa ngoai ImportReceipt, Invoice, InvoiceItem va WarrantyRecord")
    void persistsFullImportInvoiceAndWarrantyGraph() {
        UserAccount staff = userAccountRepository.saveAndFlush(
            new UserAccount("Staff AT", "staff.graph.at", "$2a$10$dummyhashvalue1234567890", Role.SALES_STAFF)
        );
        Manufacturer brand = manufacturerRepository.saveAndFlush(new Manufacturer("Graph Brand AT", "Mo ta"));
        Product product = productRepository.saveAndFlush(
            new Product("AT-GRAPH-01", "SSD NVMe 1TB", ProductCategory.STORAGE, new BigDecimal("2150000.00"), 36, brand)
        );
        Customer customer = customerRepository.saveAndFlush(new Customer("Khach Graph AT", "0911002233"));

        ImportReceipt receipt = new ImportReceipt("PN-AT-001", LocalDateTime.now(), "Nhap test", staff);
        receipt.addItem(product, 10, new BigDecimal("1700000.00"));
        ImportReceipt savedReceipt = importReceiptRepository.saveAndFlush(receipt);
        assertThat(savedReceipt.getId()).isNotNull();
        assertThat(savedReceipt.getItems()).hasSize(1);

        Invoice invoice = new Invoice("HD-AT-001", LocalDateTime.now(), customer, staff);
        invoice.addItem(product, 2);
        Invoice savedInvoice = invoiceRepository.saveAndFlush(invoice);
        assertThat(savedInvoice.getId()).isNotNull();
        assertThat(savedInvoice.getTotalAmount()).isEqualByComparingTo(new BigDecimal("4300000.00"));

        InvoiceItem savedItem = savedInvoice.getItems().get(0);
        WarrantyRecord warranty = warrantyRecordRepository.saveAndFlush(
            new WarrantyRecord(savedItem, LocalDate.now(), product.getWarrantyMonths())
        );
        assertThat(warranty.getId()).isNotNull();
        assertThat(warranty.getStatus(LocalDate.now())).isEqualTo(WarrantyStatus.VALID);
    }
}
