package ci.thischshop.config;

import ci.thischshop.catalog.Product;
import ci.thischshop.catalog.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class DemoCatalog {
    @Bean
    CommandLineRunner seedProducts(ProductRepository products) {
        return args -> {
            List<String> oldDemoIds = List.of(
                    "robe-eden",
                    "chemise-noe",
                    "ensemble-sira",
                    "pantalon-kora",
                    "blouse-aya",
                    "robe-alma"
            );
            products.deleteAllById(oldDemoIds);
            products.saveAll(createDraftCatalog());
        };
    }

    private List<Product> createDraftCatalog() {
        List<Product> catalog = new ArrayList<>();
        addDraft(catalog, "robe-elegance-rouge", "Robe Élégance Rouge", "Robes",
                "dress", "#a51422", "/products/robe-rouge.jpg",
                "Robe longue rouge à col fleuri. Prix et tailles à confirmer.");
        addDraft(catalog, "costume-bleu-royal", "Costume Bleu Royal", "Costumes",
                "suit", "#1749a3", "/products/costume-bleu-royal.jpg",
                "Costume bleu royal avec chemise et cravate. Prix et tailles à confirmer.");
        addDraft(catalog, "costume-bleu-cyan", "Costume Bleu Cyan", "Costumes",
                "suit", "#16acd1", "/products/costume-bleu-cyan.jpg",
                "Costume bleu cyan avec chemise et cravate. Prix et tailles à confirmer.");
        addDraft(catalog, "costume-bleu-clair", "Costume Bleu Clair", "Costumes",
                "suit", "#93b7e5", "/products/costume-bleu-clair.jpg",
                "Costume deux pièces bleu clair. Prix et tailles à confirmer.");
        addDraft(catalog, "chemise-traditionnelle-beige", "Chemise Traditionnelle Beige",
                "Tenues traditionnelles", "shirt", "#ddd0b3",
                "/products/chemise-traditionnelle-beige.jpg",
                "Chemise beige à empiècement et motifs traditionnels. Prix et tailles à confirmer.");
        addDraft(catalog, "ensemble-homme-gris", "Ensemble Homme Gris", "Tenues traditionnelles",
                "set", "#777a7b", "/products/ensemble-homme-gris.jpg",
                "Ensemble gris avec détails décoratifs noirs. Prix et tailles à confirmer.");
        addDraft(catalog, "ensemble-bordeaux", "Ensemble Bordeaux Brodé",
                "Tenues traditionnelles", "set", "#652036",
                "/products/ensemble-bordeaux.jpg",
                "Ensemble bordeaux avec détails brodés. Prix et tailles à confirmer.");
        addDraft(catalog, "boubou-bordeaux", "Boubou Bordeaux", "Tenues traditionnelles",
                "set", "#672037", "/products/boubou-bordeaux.jpg",
                "Boubou bordeaux avec motifs décoratifs. Prix et tailles à confirmer.");
        addDraft(catalog, "ensemble-cape-bleu", "Ensemble Cape Bleu", "Tenues traditionnelles",
                "set", "#182c51", "/products/ensemble-cape-bleu.jpg",
                "Ensemble bleu avec cape longue. Prix et tailles à confirmer.");
        addDraft(catalog, "robe-violette", "Robe Violette Brodée", "Robes",
                "dress", "#8050b6", "/products/robe-violette.jpg",
                "Robe violette ornée de broderies et de perles. Prix et tailles à confirmer.");
        addDraft(catalog, "robe-blanche-corset", "Robe Blanche Corset", "Robes",
                "dress", "#eee8dd", "/products/robe-blanche-corset.jpg",
                "Robe blanche à corset et basque, photographiée de face et de dos. Prix et tailles à confirmer.");
        addDraft(catalog, "robe-ceremonie-bleu", "Robe de Cérémonie Bleu Ciel",
                "Robes", "dress", "#9eb8de", "/products/robe-ceremonie-bleu.jpg",
                "Robe de cérémonie bleu ciel avec accessoires présentés. Prix et tailles à confirmer.");
        addDraft(catalog, "robe-noire-blanche", "Robe Noire et Blanche", "Robes",
                "dress", "#262424", "/products/robe-noire-blanche.jpg",
                "Robe longue contrastée noire et blanche. Prix et tailles à confirmer.");
        addDraft(catalog, "robe-dentelle-rouge", "Robe Blanche et Dentelle Rouge",
                "Robes", "dress", "#a82936", "/products/robe-dentelle-rouge.jpg",
                "Robe blanche avec dentelle rouge, présentée de face et de dos. Prix et tailles à confirmer.");
        addDraft(catalog, "robe-noire-rouge", "Robe de Soirée Noire et Rouge",
                "Robes", "dress", "#262021", "/products/robe-noire-rouge.jpg",
                "Robe de soirée noire et rouge avec accessoires présentés. Prix et tailles à confirmer.");
        return catalog;
    }

    private void addDraft(
            List<Product> catalog,
            String id,
            String name,
            String category,
            String kind,
            String color,
            String imageUrl,
            String description
    ) {
        catalog.add(new Product(
                id,
                name,
                category,
                0,
                "À compléter",
                kind,
                color,
                "#eee9df",
                List.of(),
                description,
                imageUrl,
                false
        ));
    }
}
