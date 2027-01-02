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
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_item")
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @Column(name = "quantity_on_hand", nullable = false)
    private int quantityOnHand = 0;

    @Column(name = "low_stock_threshold", nullable = false)
    private int lowStockThreshold = 5;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected InventoryItem() {}

    public InventoryItem(Product product, int quantityOnHand, int lowStockThreshold) {
        this.product = product;
        this.quantityOnHand = Math.max(0, quantityOnHand);
        this.lowStockThreshold = Math.max(0, lowStockThreshold);
        this.updatedAt = LocalDateTime.now();
    }

    public void increase(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Số lượng nhập phải là số nguyên dương.");
        }
        if ((long) this.quantityOnHand + qty > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Số lượng nhập vượt quá giới hạn tồn kho cho phép.");
        }
        this.quantityOnHand += qty;
        this.updatedAt = LocalDateTime.now();
    }

    public void decrease(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Số lượng bán phải là số nguyên dương.");
        }
        if (this.quantityOnHand < qty) {
            throw new IllegalStateException("Tồn kho không đủ. Số lượng còn lại: " + this.quantityOnHand);
        }
        this.quantityOnHand -= qty;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean hasEnough(int qty) { return qty > 0 && this.quantityOnHand >= qty; }
    public boolean isLowStock() { return this.quantityOnHand < this.lowStockThreshold; }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public int getQuantityOnHand() { return quantityOnHand; }
    public int getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
