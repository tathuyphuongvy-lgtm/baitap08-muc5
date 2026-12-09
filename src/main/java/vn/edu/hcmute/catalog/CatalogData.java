package vn.edu.hcmute.catalog;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

public final class CatalogData {
    private CatalogData() {
    }

    public record CategoryInput(String categoryName, String icon) {}

    public record ProductInput(String productName, BigDecimal price, BigDecimal discount,
                               Integer quantity, Boolean active, String description,
                               Long categoryId, String images) {}

    public record CategoryView(Long id, String categoryName, String icon) {
        static CategoryView from(Category category) {
            return new CategoryView(category.getId(), category.getCategoryName(), category.getIcon());
        }
    }

    public record ProductView(Long id, String productName, BigDecimal price, BigDecimal discount,
                              int quantity, boolean active, String description, String images,
                              String createDate, CategoryView category) {
        static ProductView from(Product product) {
            return new ProductView(product.getId(), product.getProductName(), product.getPrice(),
                    product.getDiscount(), product.getQuantity(), product.isActive(),
                    product.getDescription(), product.getImages(), product.getCreateDate().toString(),
                    CategoryView.from(product.getCategory()));
        }
    }

    public record PageView<T>(List<T> items, int page, int size, int totalPages, long totalElements) {
        static <S, T> PageView<T> from(Page<S> page, Function<S, T> mapper) {
            return new PageView<>(page.getContent().stream().map(mapper).toList(), page.getNumber(),
                    page.getSize(), page.getTotalPages(), page.getTotalElements());
        }
    }
}
