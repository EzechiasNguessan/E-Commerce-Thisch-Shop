package ci.thischshop.orders;

import java.time.Instant;
import java.util.List;

public record AdminOrderResponse(Long id, String customerName, String phone, String deliveryCity,
        String deliveryAddress, PaymentMethod paymentMethod, OrderStatus status, long subtotalXof,
        Instant createdAt, List<Line> items) {
    public record Line(String productName, String size, int quantity, long unitPriceXof) {
    }

    static AdminOrderResponse from(CustomerOrder o) {
        return new AdminOrderResponse(o.getId(), o.getCustomerName(), o.getPhone(), o.getDeliveryCity(),
                o.getDeliveryAddress(), o.getPaymentMethod(), o.getStatus(), o.getTotalXof(), o.getCreatedAt(),
                o.getItems().stream().map(i -> new Line(i.getProductName(), i.getSize(), i.getQuantity(),
                        i.getUnitPriceXof())).toList());
    }
}
