package ci.thischshop.orders;

import ci.thischshop.catalog.Product;
import ci.thischshop.catalog.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

        // Les lignes identiques sont regroupées avant de contrôler les quantités.
        Map<List<String>, Integer> lines = new LinkedHashMap<>();
        for (CreateOrderRequest.Item item : request.items()) {
            lines.merge(List.of(item.productId(), item.size()), item.quantity(), Integer::sum);
        }

        for (var line : lines.entrySet()) {
            var requestedItem = new CreateOrderRequest.Item(line.getKey().get(0), line.getKey().get(1), line.getValue());
            if (requestedItem.quantity() > 10) {
                throw new InvalidOrderException("10 exemplaires maximum par article et par taille.");
            }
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

            if (!product.hasStock(requestedItem.size(), requestedItem.quantity())) {
                throw new InvalidOrderException(
                        "Stock insuffisant pour " + product.getName() + " en taille " + requestedItem.size() + ".");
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
