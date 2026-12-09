package vn.edu.hcmute.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @Column(nullable = false, length = 120)
    private String productName;

    @Column(nullable = false, unique = true, length = 160)
    private String nameKey;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal discount;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(length = 500)
    private String images;

    @Column(nullable = false, updatable = false)
    private Instant createDate = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    protected Product() {
    }

    Product(CatalogData.ProductInput input, Category category, String images) {
        update(input, category, images);
    }

    void update(CatalogData.ProductInput input, Category category, String images) {
        this.productName = input.productName();
        this.nameKey = productName.toLowerCase(java.util.Locale.ROOT);
        this.price = input.price();
        this.discount = input.discount();
        this.quantity = input.quantity();
        this.active = input.active();
        this.description = input.description();
        this.category = category;
        this.images = images;
    }

    public Long getId() {
        return id;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isActive() {
        return active;
    }

    public String getDescription() {
        return description;
    }

    public String getImages() {
        return images;
    }

    public Instant getCreateDate() {
        return createDate;
    }

    public Category getCategory() {
        return category;
    }
}
