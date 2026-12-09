package vn.edu.hcmute.catalog;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hcmute.catalog.CatalogData.ProductInput;

@Component
class DemoData implements ApplicationRunner {
    private final EntityManager entityManager;
    private final CategoryRepository categories;
    private final ProductRepository products;

    DemoData(EntityManager entityManager, CategoryRepository categories, ProductRepository products) {
        this.entityManager = entityManager;
        this.categories = categories;
        this.products = products;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (entityManager.find(DemoSeed.class, "catalog-v1") != null) {
            return;
        }
        if (categories.count() == 0 && products.count() == 0) {
            insertProducts();
        }
        entityManager.persist(new DemoSeed("catalog-v1"));
    }

    private void insertProducts() {
        Category laptop = categories.save(new Category("Laptop", null));
        Category phone = categories.save(new Category("Điện thoại", null));
        Category laundry = categories.save(new Category("Máy giặt", null));
        Category monitor = categories.save(new Category("Màn hình", null));
        Category accessory = categories.save(new Category("Phụ kiện", null));
        categories.save(new Category("Máy in", null));
        categories.save(new Category("Máy tính bảng", null));

        add(laptop, "Laptop IBM W540", 6200000, 10, "Laptop workstation 15,6 inch.");
        add(laptop, "Laptop Asus 334", 8150000, 20, "Laptop dùng cho học tập và công việc văn phòng.");
        add(phone, "iPhone 6s", 1790000, 10, "Điện thoại màn hình 4,7 inch.");
        add(phone, "Samsung S8", 2390000, 20, "Điện thoại màn hình Super AMOLED.");
        add(laundry, "Máy giặt LG 610", 5290000, 1, "Máy giặt gia đình cửa trước.");
        add(laptop, "Laptop Dell Latitude 5420", 7490000, 8, "Laptop văn phòng 14 inch.");
        add(laptop, "Laptop Acer Aspire 7", 11990000, 6, "Laptop 15,6 inch cho học tập và giải trí.");
        add(laptop, "Laptop Lenovo ThinkPad T480", 5790000, 7, "Laptop doanh nghiệp 14 inch.");
        add(laptop, "Laptop HP EliteBook 840 G7", 6890000, 5, "Laptop văn phòng vỏ nhôm.");
        add(laptop, "Laptop Asus VivoBook 15", 9990000, 6, "Laptop 15,6 inch với bàn phím số.");
        add(phone, "Samsung Galaxy A15", 3890000, 12, "Điện thoại màn hình 6,5 inch.");
        add(phone, "iPhone 11", 5950000, 8, "Điện thoại với hệ thống camera kép.");
        add(laundry, "Máy giặt Toshiba 8,25 kg", 4590000, 4, "Máy giặt cửa trên dành cho gia đình.");
        add(monitor, "Màn hình Dell 24 inch", 2690000, 8, "Màn hình Full HD tấm nền IPS.");
        add(accessory, "Chuột không dây Logitech M185", 229000, 18, "Chuột không dây dùng đầu thu USB.");
    }

    private void add(Category category, String name, long price, int quantity, String description) {
        ProductInput input = new ProductInput(name, BigDecimal.valueOf(price), BigDecimal.ZERO,
                quantity, true, description, category.getId(), null);
        products.save(new Product(input, category, null));
    }
}
