package lapstore.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "invoice")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_code", nullable = false, unique = true, length = 50)
    private String invoiceCode;

    @Column(name = "sold_at", nullable = false)
    private LocalDateTime soldAt;

    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "sold_by", nullable = false)
    private UserAccount soldBy;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<InvoiceItem> items = new ArrayList<>();

    protected Invoice() {}

    public Invoice(String invoiceCode, LocalDateTime soldAt, Customer customer, UserAccount soldBy) {
        this.invoiceCode = invoiceCode;
        this.soldAt = soldAt;
        this.customer = customer;
        this.soldBy = soldBy;
        this.totalAmount = BigDecimal.ZERO;
    }

    public InvoiceItem addItem(Product product, int quantity) {
        InvoiceItem item = new InvoiceItem(this, product, quantity, product.getSellingPrice());
        this.items.add(item);
        recalculateTotal();
        return item;
    }

    public void recalculateTotal() {
        this.totalAmount = items.stream()
            .map(InvoiceItem::getLineTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isEmpty() { return items.isEmpty(); }

    public Long getId() { return id; }
    public String getInvoiceCode() { return invoiceCode; }
    public LocalDateTime getSoldAt() { return soldAt; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public Customer getCustomer() { return customer; }
    public UserAccount getSoldBy() { return soldBy; }
    public List<InvoiceItem> getItems() { return items; }
}
