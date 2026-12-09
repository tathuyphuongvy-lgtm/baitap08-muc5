package vn.edu.hcmute.catalog;

import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import vn.edu.hcmute.catalog.CatalogData.PageView;
import vn.edu.hcmute.catalog.CatalogData.ProductInput;
import vn.edu.hcmute.catalog.CatalogData.ProductView;

@Controller
public class ProductGraphqlController {
    private final CatalogService catalog;

    ProductGraphqlController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @QueryMapping
    List<ProductView> products() {
        return catalog.allProducts();
    }

    @QueryMapping
    List<ProductView> productsByCategory(@Argument Long categoryId) {
        return catalog.productsByCategory(categoryId);
    }

    @QueryMapping
    ProductView productById(@Argument Long id) {
        return catalog.product(id);
    }

    @QueryMapping
    PageView<ProductView> searchProducts(@Argument String keyword, @Argument int page, @Argument int size) {
        return catalog.searchProducts(keyword, page, size);
    }

    @MutationMapping
    ProductView createProduct(@Argument ProductInput product) {
        return catalog.createProduct(product);
    }

    @MutationMapping
    ProductView updateProduct(@Argument Long id, @Argument ProductInput product) {
        return catalog.updateProduct(id, product);
    }

    @MutationMapping
    boolean deleteProduct(@Argument Long id) {
        catalog.deleteProduct(id);
        return true;
    }
}
