package lapstore.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lapstore.entity.Customer;
import lapstore.entity.Invoice;
import lapstore.entity.Product;
import lapstore.entity.UserAccount;
import lapstore.exception.BusinessException;
import lapstore.repository.CustomerRepository;
import lapstore.repository.InvoiceRepository;
import lapstore.repository.ProductRepository;
import lapstore.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SalesService {

    private final InvoiceRepository invoiceRepo;
    private final CustomerRepository customerRepo;
    private final ProductRepository productRepo;
    private final UserAccountRepository userRepo;
    private final InventoryService inventoryService;
    private final WarrantyService warrantyService;
    private final InvoiceCodeGenerator codeGenerator;

    public SalesService(InvoiceRepository invoiceRepo, CustomerRepository customerRepo,
                        ProductRepository productRepo, UserAccountRepository userRepo,
                        InventoryService inventoryService, WarrantyService warrantyService) {
        this(invoiceRepo, customerRepo, productRepo, userRepo, inventoryService, warrantyService, new InvoiceCodeGenerator());
    }

    @Autowired
    public SalesService(InvoiceRepository invoiceRepo, CustomerRepository customerRepo,
                        ProductRepository productRepo, UserAccountRepository userRepo,
                        InventoryService inventoryService, WarrantyService warrantyService,
                        InvoiceCodeGenerator codeGenerator) {
        this.invoiceRepo = invoiceRepo;
        this.customerRepo = customerRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
        this.inventoryService = inventoryService;
        this.warrantyService = warrantyService;
        this.codeGenerator = codeGenerator;
    }

    @Transactional
    public Invoice createInvoice(String staffUsername, String customerName, String customerPhone,
                                 List<Long> productIds, List<Integer> quantities) {
        if (customerName == null || customerName.isBlank()) {
            throw new BusinessException("Họ tên khách hàng không được để trống.");
        }
        String cleanName = customerName.trim();
        if (cleanName.length() > 100) {
            throw new BusinessException("Họ tên khách hàng không được vượt quá 100 ký tự.");
        }
        String cleanPhone = (customerPhone == null) ? "" : customerPhone.trim();
        if (!cleanPhone.matches("\\d{10,11}")) {
            throw new BusinessException("Số điện thoại khách hàng phải gồm 10 đến 11 chữ số.");
        }
        if (productIds == null || productIds.isEmpty() || quantities == null || quantities.isEmpty()) {
            throw new BusinessException("Hóa đơn phải có ít nhất một sản phẩm.");
        }

        Map<Long, Integer> mergedItems = mergeLineItems(productIds, quantities);

        UserAccount staff = userRepo.findByUsernameIgnoreCase(staffUsername)
            .orElseThrow(() -> new BusinessException("Không xác định được nhân viên lập hóa đơn."));

        Customer customer = customerRepo.findFirstByPhoneAndFullNameIgnoreCase(cleanPhone, cleanName)
            .orElseGet(() -> customerRepo.save(new Customer(cleanName, cleanPhone)));

        String invoiceCode = codeGenerator.nextCode(invoiceRepo);
        Invoice invoice = new Invoice(invoiceCode, LocalDateTime.now(), customer, staff);

        for (Map.Entry<Long, Integer> entry : mergedItems.entrySet()) {
            Product product = productRepo.findById(entry.getKey())
                .orElseThrow(() -> new BusinessException("Sản phẩm không tồn tại."));
            if (!product.isActive()) {
                throw new BusinessException("Sản phẩm '" + product.getName() + "' đã ngừng kinh doanh.");
            }
            inventoryService.deductStock(product.getId(), entry.getValue());
            invoice.addItem(product, entry.getValue());
        }

        Invoice saved = invoiceRepo.save(invoice);
        warrantyService.recordWarranties(saved);
        return saved;
    }

    private Map<Long, Integer> mergeLineItems(List<Long> productIds, List<Integer> quantities) {
        Map<Long, Integer> merged = new LinkedHashMap<>();
        int count = Math.min(productIds.size(), quantities.size());
        for (int i = 0; i < count; i++) {
            Long pid = productIds.get(i);
            Integer qty = quantities.get(i);
            if (pid == null || qty == null || qty <= 0) {
                throw new BusinessException("Số lượng sản phẩm bán phải là số nguyên dương.");
            }
            merged.merge(pid, qty, Integer::sum);
        }
        if (merged.isEmpty()) {
            throw new BusinessException("Hóa đơn phải có ít nhất một sản phẩm.");
        }
        return merged;
    }
}
