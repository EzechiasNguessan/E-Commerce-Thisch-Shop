package ci.thischshop.admin;

import ci.thischshop.catalog.Product;
import ci.thischshop.catalog.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductService {
    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public Product create(AdminProductRequest request) {
        Product product = new Product("produit-" + UUID.randomUUID(), "", "", 0, "", "suit", "#8b7a64",
                "#eee9df", List.of(), "", "", false);
        apply(product, request);
        return products.save(product);
    }

    public Product update(String id, AdminProductRequest request) {
        Product product = products.lockById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article introuvable."));
        apply(product, request);
        return product;
    }

    private void apply(Product product, AdminProductRequest r) {
        List<String> sizes = r.sizes() == null ? List.of()
                : r.sizes().stream().map(String::trim).filter(s -> !s.isEmpty()).distinct().toList();
        if (r.availableForSale() && (r.price() <= 0 || sizes.isEmpty())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Un produit publié doit avoir un prix supérieur à zéro et au moins une taille.");
        }
        String image = r.imageUrl() == null ? "" : r.imageUrl().trim();
        if (!image.isEmpty() && !image.matches("/(products|uploads)/[A-Za-z0-9._-]+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chemin d'image invalide.");
        }
        product.update(r.name().trim(), r.category().trim(), r.price(), r.tag().trim(), sizes,
                r.description() == null ? "" : r.description().trim(), image, r.availableForSale());
        if (r.stock() != null) {
            product.replaceStock(r.stock().entrySet().stream().filter(e -> sizes.contains(e.getKey()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
        }
    }
}
