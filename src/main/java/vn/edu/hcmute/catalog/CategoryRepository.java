package vn.edu.hcmute.catalog;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByOrderByCategoryNameAscIdAsc();

    Page<Category> findByCategoryNameContainingIgnoreCase(String categoryName, Pageable pageable);
}
