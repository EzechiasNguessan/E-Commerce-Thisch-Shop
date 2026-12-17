package ci.thischshop.orders;

import ci.thischshop.catalog.Product;
import ci.thischshop.catalog.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final ProductRepository products;
    private final CustomerOrderRepository orders;

    public OrderService(ProductRepository products, CustomerOrderRepository orders) {
        this.products = products;
        this.orders = orders;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        CustomerOrder customerOrder = new CustomerOrder(request);
        long total = 0;

        for (CreateOrderRequest.Item requestedItem : request.items()) {
            Product product = products.findById(requestedItem.productId())
                    .orElseThrow(() -> new ProductNotFoundException(requestedItem.productId()));

            if (!product.isAvailableForSale() || product.getPrice() <= 0) {
                throw new InvalidOrderException(
                        product.getName() + " est encore en préparation et ne peut pas être commandé."
                );
            }

            if (!product.getSizes().contains(requestedItem.size())) {
                throw new InvalidOrderException(
                        "La taille " + requestedItem.size() + " n'est pas disponible pour " + product.getName() + "."
                );
            }

            long lineTotal = Math.multiplyExact(product.getPrice(), requestedItem.quantity());
            total = Math.addExact(total, lineTotal);
            customerOrder.addItem(new OrderItem(
                    product.getId(),
                    product.getName(),
                    requestedItem.size(),
                    requestedItem.quantity(),
                    product.getPrice()
            ));
        }

        customerOrder.setTotalXof(total);
        return OrderResponse.from(orders.save(customerOrder));
    }
}
