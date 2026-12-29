package lapstore.controller;

import java.util.List;
import lapstore.exception.BusinessException;
import lapstore.service.InventoryService;
import lapstore.service.SalesService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/sales")
public class SalesController {

    private final SalesService salesService;
    private final InventoryService inventoryService;

    public SalesController(SalesService salesService, InventoryService inventoryService) {
        this.salesService = salesService;
        this.inventoryService = inventoryService;
    }

    @GetMapping("/new")
    public String newInvoicePage(Model model) {
        var activeStock = inventoryService.getStockList().stream()
            .filter(i -> i.getProduct().isActive())
            .toList();
        model.addAttribute("activeMenu", "sales");
        model.addAttribute("stockItems", activeStock);
        return "sales-new";
    }

    @PostMapping("/invoices")
    public String createInvoice(@RequestParam String customerName,
                                @RequestParam String customerPhone,
                                @RequestParam(name = "productIds", required = false) List<Long> productIds,
                                @RequestParam(name = "quantities", required = false) List<Integer> quantities,
                                Authentication authentication,
                                RedirectAttributes ra) {
        try {
            var invoice = salesService.createInvoice(
                authentication.getName(), customerName, customerPhone, productIds, quantities
            );
            ra.addFlashAttribute("successMessage",
                "Đã lập hóa đơn " + invoice.getInvoiceCode() + ", trừ tồn kho và ghi nhận bảo hành thành công.");
            return "redirect:/sales/history/" + invoice.getId();
        } catch (BusinessException | IllegalArgumentException | IllegalStateException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/sales/new";
        }
    }
}
