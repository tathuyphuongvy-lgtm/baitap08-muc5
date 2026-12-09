package vn.edu.hcmute.catalog;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface ProductRepository extends JpaRepository<Product, Long> {
    @EntityGraph(attributePaths = "category")
    List<Product> findAllByOrderByPriceAscIdAsc();

    @EntityGraph(attributePaths = "category")
    List<Product> findByCategoryIdOrderByPriceAscIdAsc(Long categoryId);

    @EntityGraph(attributePaths = "category")
    Page<Product> findByProductNameContainingIgnoreCase(String name, Pageable pageable);

    boolean existsByCategoryId(Long categoryId);
}
