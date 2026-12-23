package ci.thischshop.orders;

import ci.thischshop.catalog.ProductRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {
    private final CustomerOrderRepository orders;
    private final ProductRepository products;

    public AdminOrderController(CustomerOrderRepository orders, ProductRepository products) {
        this.orders = orders;
        this.products = products;
    }

    public record StatusChange(@NotNull OrderStatus status) {
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<AdminOrderResponse> list() {
        return orders.findAll(PageRequest.of(0, 200, Sort.by(Sort.Direction.DESC, "id")))
                .stream().map(AdminOrderResponse::from).toList();
    }

    @PutMapping("/{id}/status")
    @Transactional
    public AdminOrderResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusChange change) {
        CustomerOrder order = orders.lockById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable."));
        OrderStatus previous = order.getStatus();
        OrderStatus next = change.status();
        if (!previous.canBecome(next)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Changement de statut impossible.");
        }
        // Le stock sort à la confirmation et revient si une commande confirmée est annulée.
        int direction = next == OrderStatus.CONFIRMED ? -1
                : previous == OrderStatus.CONFIRMED && next == OrderStatus.CANCELLED ? 1 : 0;
        if (direction != 0) {
            for (OrderItem item : order.getItems()) {
                products.lockById(item.getProductId()).ifPresent(product -> {
                    if (!product.moveStock(item.getSize(), direction * item.getQuantity())) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                "Stock insuffisant : " + item.getProductName() + " (" + item.getSize() + ").");
                    }
                });
            }
        }
        order.setStatus(next);
        return AdminOrderResponse.from(order);
    }
}
