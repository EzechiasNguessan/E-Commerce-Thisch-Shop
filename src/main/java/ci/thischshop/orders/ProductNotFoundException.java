package ci.thischshop.orders;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String productId) {
        super("Article introuvable : " + productId);
    }
}
