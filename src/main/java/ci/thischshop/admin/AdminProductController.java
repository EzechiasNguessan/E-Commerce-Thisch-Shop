package ci.thischshop.admin;

import ci.thischshop.catalog.Product;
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
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {
    private final ProductRepository products;

    public AdminProductController(ProductRepository products) {
        this.products = products;
    }

    @GetMapping
    public List<ProductResponse> listProducts() {
        return products.findAll().stream().map(ProductResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody AdminProductRequest request) {
        if (request.availableForSale() && (request.price() <= 0 || request.sizes() == null || request.sizes().isEmpty())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Un produit publié doit avoir un prix supérieur à zéro et au moins une taille."
            );
        }

        String id = "produit-" + java.util.UUID.randomUUID();
        Product product = new Product(
                id,
                request.name().trim(),
                request.category().trim(),
                request.price(),
                request.tag().trim(),
                "suit",
                "#8b7a64",
                "#eee9df",
                request.sizes() == null ? List.of() : request.sizes().stream().map(String::trim).filter(value -> !value.isEmpty()).distinct().toList(),
                request.description() == null ? "" : request.description().trim(),
                request.imageUrl(),
                request.availableForSale()
        );
        return ProductResponse.from(products.save(product));
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(
            @PathVariable String id,
            @Valid @RequestBody AdminProductRequest request
    ) {
        Product product = products.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article introuvable."));

        if (request.availableForSale() && (request.price() <= 0 || request.sizes() == null || request.sizes().isEmpty())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Un produit publié doit avoir un prix supérieur à zéro et au moins une taille."
            );
        }

        product.update(
                request.name().trim(),
                request.category().trim(),
                request.price(),
                request.tag().trim(),
                request.sizes() == null ? List.of() : request.sizes().stream().map(String::trim).filter(value -> !value.isEmpty()).distinct().toList(),
                request.description() == null ? "" : request.description().trim(),
                request.imageUrl(),
                request.availableForSale()
        );
        return ProductResponse.from(products.save(product));
    }
}
