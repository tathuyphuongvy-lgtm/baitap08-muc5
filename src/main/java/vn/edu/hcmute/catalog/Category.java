package vn.edu.hcmute.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @Column(nullable = false, length = 120)
    private String categoryName;

    @Column(nullable = false, unique = true, length = 160)
    private String nameKey;

    @Column(length = 500)
    private String icon;

    protected Category() {
    }

    Category(String categoryName, String icon) {
        update(categoryName, icon);
    }

    void update(String categoryName, String icon) {
        this.categoryName = categoryName;
        this.nameKey = categoryName.toLowerCase(java.util.Locale.ROOT);
        this.icon = icon;
    }

    public Long getId() {
        return id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getIcon() {
        return icon;
    }
}
