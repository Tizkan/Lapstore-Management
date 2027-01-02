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
@Table(name = "import_receipt")
public class ImportReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "receipt_code", nullable = false, unique = true, length = 50)
    private String receiptCode;

    @Column(name = "imported_at", nullable = false)
    private LocalDateTime importedAt;

    @Column(name = "note", length = 255)
    private String note;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private UserAccount createdBy;

    @OneToMany(mappedBy = "receipt", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ImportItem> items = new ArrayList<>();

    protected ImportReceipt() {}

    public ImportReceipt(String receiptCode, LocalDateTime importedAt, String note, UserAccount createdBy) {
        this.receiptCode = receiptCode;
        this.importedAt = importedAt;
        this.note = note;
        this.createdBy = createdBy;
    }

    public void addItem(Product product, int quantity, BigDecimal unitCost) {
        this.items.add(new ImportItem(this, product, quantity, unitCost));
    }

    public Long getId() { return id; }
    public String getReceiptCode() { return receiptCode; }
    public LocalDateTime getImportedAt() { return importedAt; }
    public String getNote() { return note; }
    public UserAccount getCreatedBy() { return createdBy; }
    public List<ImportItem> getItems() { return items; }
}
