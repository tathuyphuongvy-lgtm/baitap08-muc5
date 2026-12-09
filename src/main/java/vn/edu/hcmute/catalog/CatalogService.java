package vn.edu.hcmute.catalog;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hcmute.catalog.CatalogData.CategoryInput;
import vn.edu.hcmute.catalog.CatalogData.CategoryView;
import vn.edu.hcmute.catalog.CatalogData.PageView;
import vn.edu.hcmute.catalog.CatalogData.ProductInput;
import vn.edu.hcmute.catalog.CatalogData.ProductView;

@Service
@Transactional(readOnly = true)
public class CatalogService {
    private static final BigDecimal MAX_PRICE = new BigDecimal("999999999999.99");
    private static final BigDecimal MAX_DISCOUNT = new BigDecimal("100.00");

    private final CategoryRepository categories;
    private final ProductRepository products;

    CatalogService(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    public List<CategoryView> allCategories() {
        return categories.findAllByOrderByCategoryNameAscIdAsc().stream().map(CategoryView::from).toList();
    }

    public CategoryView category(Long id) {
        return CategoryView.from(requireCategory(id));
    }

    public PageView<CategoryView> searchCategories(String keyword, int page, int size) {
        return PageView.from(categories.findByCategoryNameContainingIgnoreCase(keyword(keyword),
                pageRequest(page, size, "categoryName")), CategoryView::from);
    }

    public List<ProductView> allProducts() {
        return products.findAllByOrderByPriceAscIdAsc().stream().map(ProductView::from).toList();
    }

    public List<ProductView> productsByCategory(Long categoryId) {
        requireCategory(categoryId);
        return products.findByCategoryIdOrderByPriceAscIdAsc(categoryId).stream()
                .map(ProductView::from).toList();
    }

    public ProductView product(Long id) {
        return ProductView.from(requireProduct(id));
    }

    public PageView<ProductView> searchProducts(String keyword, int page, int size) {
        return PageView.from(products.findByProductNameContainingIgnoreCase(keyword(keyword),
                pageRequest(page, size, "productName")), ProductView::from);
    }

    @Transactional
    public CategoryView createCategory(CategoryInput input) {
        String name = name(input.categoryName(), "danh mục");
        String icon = imageUrl(input.icon());
        return CategoryView.from(categories.saveAndFlush(new Category(name, icon)));
    }

    @Transactional
    public CategoryView updateCategory(Long id, CategoryInput input) {
        Category category = requireCategory(id);
        String name = name(input.categoryName(), "danh mục");
        String icon = imageUrl(input.icon());
        category.update(name, icon);
        categories.flush();
        return CategoryView.from(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = requireCategory(id);
        if (products.existsByCategoryId(id)) {
            throw CatalogException.conflict("Danh mục đang có sản phẩm. Hãy chuyển hoặc xóa các sản phẩm trước.");
        }
        categories.delete(category);
        categories.flush();
    }

    @Transactional
    public ProductView createProduct(ProductInput input) {
        ProductInput validated = validateProduct(input);
        Category category = requireCategory(validated.categoryId());
        String image = imageUrl(validated.images());
        return ProductView.from(products.saveAndFlush(new Product(validated, category, image)));
    }

    @Transactional
    public ProductView updateProduct(Long id, ProductInput input) {
        Product product = requireProduct(id);
        ProductInput validated = validateProduct(input);
        Category category = requireCategory(validated.categoryId());
        String image = imageUrl(validated.images());
        product.update(validated, category, image);
        products.flush();
        return ProductView.from(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = requireProduct(id);
        products.delete(product);
        products.flush();
    }

    private Category requireCategory(Long id) {
        if (id == null || id < 1) {
            throw CatalogException.invalid("ID danh mục phải là số nguyên dương.");
        }
        return categories.findById(id)
                .orElseThrow(() -> CatalogException.missing("Không tìm thấy danh mục #" + id + "."));
    }

    private Product requireProduct(Long id) {
        if (id == null || id < 1) {
            throw CatalogException.invalid("ID sản phẩm phải là số nguyên dương.");
        }
        return products.findById(id)
                .orElseThrow(() -> CatalogException.missing("Không tìm thấy sản phẩm #" + id + "."));
    }

    private ProductInput validateProduct(ProductInput input) {
        String productName = name(input.productName(), "sản phẩm");
        checkDecimal(input.price(), MAX_PRICE, "Giá");
        BigDecimal discount = input.discount() == null ? BigDecimal.ZERO : input.discount();
        checkDecimal(discount, MAX_DISCOUNT, "Phần trăm giảm giá");
        if (input.quantity() == null || input.quantity() < 0) {
            throw CatalogException.invalid("Số lượng phải là số nguyên không âm.");
        }
        String description = input.description() == null ? "" : input.description().strip();
        if (description.length() > 1000) {
            throw CatalogException.invalid("Mô tả tối đa 1.000 ký tự.");
        }
        return new ProductInput(productName, input.price(), discount, input.quantity(),
                input.active() == null || input.active(), description, input.categoryId(), input.images());
    }

    private static void checkDecimal(BigDecimal value, BigDecimal max, String label) {
        if (value == null || value.signum() < 0 || value.compareTo(max) > 0
                || value.stripTrailingZeros().scale() > 2) {
            throw CatalogException.invalid(label + " phải từ 0 đến " + max.toPlainString()
                    + " và có tối đa hai chữ số thập phân.");
        }
    }

    private static String name(String value, String label) {
        if (value == null || value.isBlank() || value.strip().length() > 120) {
            throw CatalogException.invalid("Tên " + label + " phải có từ 1 đến 120 ký tự.");
        }
        return value.strip();
    }

    private static String keyword(String value) {
        if (value != null && value.strip().length() > 120) {
            throw CatalogException.invalid("Từ khóa tối đa 120 ký tự.");
        }
        return value == null ? "" : value.strip();
    }

    private static PageRequest pageRequest(int page, int size, String property) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw CatalogException.invalid("Trang bắt đầu từ 0. Kích thước trang phải từ 1 đến 100.");
        }
        return PageRequest.of(page, size, Sort.by(property, "id"));
    }

    static String imageUrl(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String url = value.strip();
        try {
            URI uri = URI.create(url);
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            if (url.length() <= 500 && uri.getHost() != null && uri.getUserInfo() == null
                    && (scheme.equals("http") || scheme.equals("https"))) {
                return url;
            }
        } catch (IllegalArgumentException ignored) {
            // Dữ liệu sẽ được báo lỗi cùng các URL không hợp lệ khác.
        }
        throw CatalogException.invalid("URL ảnh phải là địa chỉ HTTP hoặc HTTPS, tối đa 500 ký tự.");
    }
}

