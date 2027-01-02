package lapstore.controller;

import lapstore.service.WarrantyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/warranties")
public class WarrantyController {

    private final WarrantyService warrantyService;

    public WarrantyController(WarrantyService warrantyService) {
        this.warrantyService = warrantyService;
    }

    @GetMapping
    public String lookupPage(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("activeMenu", "warranties");
        model.addAttribute("query", q == null ? "" : q);
        model.addAttribute("warranties", warrantyService.lookup(q));
        return "warranties";
    }
}
