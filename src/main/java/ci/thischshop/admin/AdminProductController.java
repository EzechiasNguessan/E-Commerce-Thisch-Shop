package ci.thischshop.admin;

import ci.thischshop.catalog.ProductRepository;
import ci.thischshop.catalog.ProductResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {
    private final ProductRepository products;
    private final ProductService service;

    public AdminProductController(ProductRepository products, ProductService service) {
        this.products = products;
        this.service = service;
    }

    @GetMapping
    public List<ProductResponse> listProducts() {
        return products.findAll().stream().map(ProductResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody AdminProductRequest request) {
        return ProductResponse.from(service.create(request));
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(@PathVariable String id, @Valid @RequestBody AdminProductRequest request) {
        return ProductResponse.from(service.update(id, request));
    }
}
