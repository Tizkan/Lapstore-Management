package lapstore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "product_specification")
public class ProductSpecification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "spec_key", nullable = false, length = 50)
    private String specKey;

    @Column(name = "spec_value", nullable = false, length = 100)
    private String specValue;

    protected ProductSpecification() {}

    public ProductSpecification(Product product, String specKey, String specValue) {
        this.product = product;
        this.specKey = specKey;
        this.specValue = specValue;
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public String getSpecKey() { return specKey; }
    public String getSpecValue() { return specValue; }
}
