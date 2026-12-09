package vn.edu.hcmute.catalog;

import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import vn.edu.hcmute.catalog.CatalogData.PageView;
import vn.edu.hcmute.catalog.CatalogData.CategoryInput;
import vn.edu.hcmute.catalog.CatalogData.CategoryView;

@Controller
public class CategoryGraphqlController {
    private final CatalogService catalog;

    CategoryGraphqlController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @QueryMapping
    List<CategoryView> categories() {
        return catalog.allCategories();
    }

    @QueryMapping
    CategoryView categoryById(@Argument Long id) {
        return catalog.category(id);
    }

    @QueryMapping
    PageView<CategoryView> searchCategories(@Argument String keyword, @Argument int page, @Argument int size) {
        return catalog.searchCategories(keyword, page, size);
    }

    @MutationMapping
    CategoryView createCategory(@Argument CategoryInput category) {
        return catalog.createCategory(category);
    }

    @MutationMapping
    CategoryView updateCategory(@Argument Long id, @Argument CategoryInput category) {
        return catalog.updateCategory(id, category);
    }

    @MutationMapping
    boolean deleteCategory(@Argument Long id) {
        catalog.deleteCategory(id);
        return true;
    }
}
