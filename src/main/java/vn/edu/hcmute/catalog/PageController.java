package vn.edu.hcmute.catalog;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    String home() {
        return "home";
    }

    @GetMapping("/admin/products")
    String products(Model model) {
        model.addAttribute("resource", "product");
        model.addAttribute("pageTitle", "Sản phẩm");
        return "admin";
    }

    @GetMapping("/admin/categories")
    String categories(Model model) {
        model.addAttribute("resource", "category");
        model.addAttribute("pageTitle", "Danh mục");
        return "admin";
    }
}
