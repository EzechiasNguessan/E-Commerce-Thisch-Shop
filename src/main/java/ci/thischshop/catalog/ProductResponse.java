package ci.thischshop.catalog;

import java.util.List;

public record ProductResponse(
        String id,
        String name,
        String category,
        long price,
        String tag,
        String kind,
        String color,
        String artBg,
        List<String> sizes,
        String description,
        String imageUrl,
        boolean availableForSale,
        java.util.Map<String, Integer> stock
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getTag(),
                product.getKind(),
                product.getColor(),
                product.getArtBg(),
                product.getSizes(),
                product.getDescription(),
                product.getImageUrl(),
                product.isAvailableForSale(),
                product.getStock()
        );
    }
}
