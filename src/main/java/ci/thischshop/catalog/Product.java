package ci.thischshop.catalog;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @Column(length = 80)
    private String id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(nullable = false)
    private long price;

    @Column(nullable = false, length = 40)
    private String tag;

    @Column(nullable = false, length = 30)
    private String kind;

    @Column(nullable = false, length = 20)
    private String color;

    @Column(name = "art_background", nullable = false, length = 20)
    private String artBg;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "product_sizes", joinColumns = @JoinColumn(name = "product_id"))
    @OrderColumn(name = "size_order")
    @Column(name = "size_value", nullable = false, length = 12)
    private List<String> sizes;

    // Taille absente de cette table = stock non suivi.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "product_stock", joinColumns = @JoinColumn(name = "product_id"))
    @MapKeyColumn(name = "size_value", length = 12)
    @Column(name = "quantity", nullable = false)
    private Map<String, Integer> stock = new HashMap<>();

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "image_url", length = 300)
    private String imageUrl;

    @Column(name = "available_for_sale", nullable = false)
    private boolean availableForSale;

    protected Product() {
    }

    public Product(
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
            boolean availableForSale
    ) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.tag = tag;
        this.kind = kind;
        this.color = color;
        this.artBg = artBg;
        this.sizes = new ArrayList<>(sizes);
        this.description = description;
        this.imageUrl = imageUrl;
        this.availableForSale = availableForSale;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public long getPrice() {
        return price;
    }

    public String getTag() {
        return tag;
    }

    public String getKind() {
        return kind;
    }

    public String getColor() {
        return color;
    }

    public String getArtBg() {
        return artBg;
    }

    public List<String> getSizes() {
        return List.copyOf(sizes);
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public boolean isAvailableForSale() {
        return availableForSale;
    }

    public Map<String, Integer> getStock() {
        return Map.copyOf(stock);
    }

    public void replaceStock(Map<String, Integer> values) {
        stock.clear();
        stock.putAll(values);
    }

    public boolean hasStock(String size, int quantity) {
        Integer left = stock.get(size);
        return left == null || left >= quantity;
    }

    public boolean moveStock(String size, int delta) {
        Integer left = stock.get(size);
        if (left == null) return true;
        if (left + delta < 0) return false;
        stock.put(size, left + delta);
        return true;
    }

    public void update(
            String name,
            String category,
            long price,
            String tag,
            List<String> sizes,
            String description,
            String imageUrl,
            boolean availableForSale
    ) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.tag = tag;
        this.sizes = new ArrayList<>(sizes);
        this.description = description;
        this.imageUrl = imageUrl;
        this.availableForSale = availableForSale;
    }
}
