package lapstore.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private ProductCategory category;

    @Column(name = "selling_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal sellingPrice;

    @Column(name = "warranty_months", nullable = false)
    private int warrantyMonths;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "manufacturer_id", nullable = false)
    private Manufacturer manufacturer;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ProductSpecification> specifications = new ArrayList<>();

    protected Product() {}

    public Product(String code, String name, ProductCategory category, BigDecimal sellingPrice,
                   int warrantyMonths, Manufacturer manufacturer) {
        this.code = code;
        this.name = name;
        this.category = category;
        this.sellingPrice = sellingPrice;
        this.warrantyMonths = warrantyMonths;
        this.manufacturer = manufacturer;
        this.active = true;
    }

    public void addSpecification(String key, String value) {
        if (key != null && !key.isBlank() && value != null && !value.isBlank()) {
            this.specifications.add(new ProductSpecification(this, key.trim(), value.trim()));
        }
    }

    public void replaceSpecifications(List<ProductSpecification> newSpecs) {
        this.specifications.clear();
        for (ProductSpecification s : newSpecs) {
            this.specifications.add(new ProductSpecification(this, s.getSpecKey(), s.getSpecValue()));
        }
    }

    public void deactivate() { this.active = false; }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ProductCategory getCategory() { return category; }
    public void setCategory(ProductCategory category) { this.category = category; }
    public BigDecimal getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(BigDecimal sellingPrice) { this.sellingPrice = sellingPrice; }
    public int getWarrantyMonths() { return warrantyMonths; }
    public void setWarrantyMonths(int warrantyMonths) { this.warrantyMonths = warrantyMonths; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Manufacturer getManufacturer() { return manufacturer; }
    public void setManufacturer(Manufacturer manufacturer) { this.manufacturer = manufacturer; }
    public List<ProductSpecification> getSpecifications() { return specifications; }
}
