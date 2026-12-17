package ci.thischshop.orders;

import java.time.Instant;

public record OrderResponse(
        Long id,
        long subtotalXof,
        PaymentMethod paymentMethod,
        OrderStatus status,
        Instant createdAt
) {
    public static OrderResponse from(CustomerOrder customerOrder) {
        return new OrderResponse(
                customerOrder.getId(),
                customerOrder.getTotalXof(),
                customerOrder.getPaymentMethod(),
                customerOrder.getStatus(),
                customerOrder.getCreatedAt()
        );
    }
}
