package ci.thischshop.orders;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customer_orders")
public class CustomerOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String customerName;

    @Column(nullable = false, length = 24)
    private String phone;

    @Column(nullable = false, length = 100)
    private String deliveryCity;

    @Column(length = 250)
    private String deliveryAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    @Column(nullable = false)
    private long totalXof;

    @Column(nullable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "customerOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    protected CustomerOrder() {
    }

    public CustomerOrder(CreateOrderRequest request) {
        this.customerName = request.customerName().trim();
        this.phone = request.phone().trim();
        this.deliveryCity = request.deliveryCity().trim();
        this.deliveryAddress = request.deliveryAddress() == null ? "" : request.deliveryAddress().trim();
        this.paymentMethod = request.paymentMethod();
        this.status = OrderStatus.PENDING_CONFIRMATION;
        this.createdAt = Instant.now();
    }

    public void addItem(OrderItem item) {
        items.add(item);
        item.setCustomerOrder(this);
    }

    void setStatus(OrderStatus status) { this.status = status; }
    public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }
    public String getDeliveryCity() { return deliveryCity; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public List<OrderItem> getItems() { return items; }

    public Long getId() {
        return id;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public long getTotalXof() {
        return totalXof;
    }

    public void setTotalXof(long totalXof) {
        this.totalXof = totalXof;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
