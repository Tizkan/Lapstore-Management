package lapstore.config.seed;

import java.time.LocalDateTime;
import java.util.Map;
import lapstore.entity.Customer;
import lapstore.entity.Invoice;
import lapstore.entity.InvoiceItem;
import lapstore.entity.Product;
import lapstore.entity.UserAccount;
import lapstore.entity.WarrantyRecord;
import lapstore.repository.CustomerRepository;
import lapstore.repository.InvoiceRepository;
import lapstore.repository.WarrantyRecordRepository;
import org.springframework.stereotype.Component;

@Component
public class SampleSalesSeeder {

    private final CustomerRepository customerRepo;
    private final InvoiceRepository invoiceRepo;
    private final WarrantyRecordRepository warrantyRepo;

    public SampleSalesSeeder(CustomerRepository customerRepo, InvoiceRepository invoiceRepo,
                             WarrantyRecordRepository warrantyRepo) {
        this.customerRepo = customerRepo;
        this.invoiceRepo = invoiceRepo;
        this.warrantyRepo = warrantyRepo;
    }

    public void seed(Map<String, UserAccount> users, Map<String, Product> products) {
        Customer c1 = customerRepo.save(new Customer("Nguyễn Văn Minh", "0912345678"));
        Customer c2 = customerRepo.save(new Customer("Trần Quốc Bảo", "0987654321"));
        Customer c3 = customerRepo.save(new Customer("Phạm Thị Lan", "0905112233"));

        UserAccount adminNam = users.get("admin.nam");
        UserAccount minhAnh = users.get("nv.minhanh");

        createInvoice("HD0001", LocalDateTime.now().minusDays(5), c1, minhAnh, products.get("SP-001"), 2);
        createInvoice("HD0002", LocalDateTime.now().minusDays(3), c2, minhAnh, products.get("SP-005"), 1);
        createInvoice("HD0003", LocalDateTime.now().minusDays(1), c3, adminNam, products.get("SP-008"), 1);
        createInvoice("HD0004", LocalDateTime.now().minusMonths(30), c1, minhAnh, products.get("SP-008"), 1);
        createInvoice("HD0005", LocalDateTime.now().minusMonths(26), c2, minhAnh, products.get("SP-007"), 1);
    }

    private void createInvoice(String code, LocalDateTime soldAt, Customer customer,
                               UserAccount staff, Product product, int qty) {
        Invoice inv = new Invoice(code, soldAt, customer, staff);
        inv.addItem(product, qty);
        inv = invoiceRepo.save(inv);
        InvoiceItem savedItem = inv.getItems().get(0);
        warrantyRepo.save(new WarrantyRecord(savedItem, soldAt.toLocalDate(), product.getWarrantyMonths()));
    }
}
