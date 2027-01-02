package lapstore.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import lapstore.entity.ProductCategory;
import lapstore.service.ManufacturerService;
import lapstore.service.ProductSearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/products/search")
public class ProductSearchController {

    private final ProductSearchService productSearchService;
    private final ManufacturerService manufacturerService;

    public ProductSearchController(ProductSearchService productSearchService,
                                   ManufacturerService manufacturerService) {
        this.productSearchService = productSearchService;
        this.manufacturerService = manufacturerService;
    }

    @GetMapping
    public String searchPage(@RequestParam(required = false) ProductCategory category,
                             @RequestParam(required = false) Long manufacturerId,
                             @RequestParam(required = false) String keyword,
                             HttpServletRequest request,
                             Model model) {
        ProductCategory selectedCat = (category != null) ? category : ProductCategory.RAM;
        var specOptions = productSearchService.getAvailableSpecOptions(selectedCat);
        Map<String, String> specFilters = new LinkedHashMap<>();
        request.getParameterMap().forEach((param, vals) -> {
            if (param.startsWith("spec_") && vals != null && vals.length > 0 && !vals[0].isBlank()) {
                String specKey = param.substring("spec_".length());
                if (specOptions.containsKey(specKey)) {
                    specFilters.put(specKey, vals[0].trim());
                }
            }
        });

        model.addAttribute("activeMenu", "search");
        model.addAttribute("categories", ProductCategory.values());
        model.addAttribute("selectedCategory", selectedCat);
        model.addAttribute("manufacturers", manufacturerService.findAll());
        model.addAttribute("selectedManufacturerId", manufacturerId);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("specOptions", specOptions);
        model.addAttribute("specFilters", specFilters);
        model.addAttribute("results", productSearchService.searchBySpecs(selectedCat, manufacturerId, keyword, specFilters));
        return "search";
    }
}
