package lapstore.controller;

import lapstore.service.InventoryService;
import lapstore.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class InventoryController {

    private final InventoryService inventoryService;
    private final ProductService productService;

    public InventoryController(InventoryService inventoryService, ProductService productService) {
        this.inventoryService = inventoryService;
        this.productService = productService;
    }

    @GetMapping("/inventory")
    public String inventoryPage(@RequestParam(defaultValue = "stock") String tab, Model model) {
        model.addAttribute("activeMenu", "import".equals(tab) ? "imports" : "inventory");
        model.addAttribute("activeTab", tab);
        model.addAttribute("stockList", inventoryService.getStockList());
        model.addAttribute("importHistory", inventoryService.getImportHistory());
        model.addAttribute("products", productService.findAllActive());
        return "inventory";
    }
}
