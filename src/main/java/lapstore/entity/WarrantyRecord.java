package lapstore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "warranty_record")
public class WarrantyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "invoice_item_id", nullable = false, unique = true)
    private InvoiceItem invoiceItem;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "warranty_months", nullable = false)
    private int warrantyMonths;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    protected WarrantyRecord() {}

    public WarrantyRecord(InvoiceItem invoiceItem, LocalDate startDate, int warrantyMonths) {
        this.invoiceItem = invoiceItem;
        this.startDate = startDate;
        this.warrantyMonths = warrantyMonths;
        this.expiryDate = startDate.plusMonths(warrantyMonths);
    }

    public WarrantyStatus getStatus(LocalDate onDate) {
        return !onDate.isAfter(this.expiryDate) ? WarrantyStatus.VALID : WarrantyStatus.EXPIRED;
    }

    public Long getId() { return id; }
    public InvoiceItem getInvoiceItem() { return invoiceItem; }
    public LocalDate getStartDate() { return startDate; }
    public int getWarrantyMonths() { return warrantyMonths; }
    public LocalDate getExpiryDate() { return expiryDate; }
}
