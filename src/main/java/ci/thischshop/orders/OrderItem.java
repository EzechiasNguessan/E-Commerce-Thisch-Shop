package ci.thischshop.orders;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_order_id", nullable = false)
    private CustomerOrder customerOrder;

    @Column(nullable = false, length = 80)
    private String productId;

    @Column(nullable = false, length = 120)
    private String productName;

    @Column(nullable = false, length = 12)
    private String size;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private long unitPriceXof;

    protected OrderItem() {
    }

    public OrderItem(String productId, String productName, String size, int quantity, long unitPriceXof) {
        this.productId = productId;
        this.productName = productName;
        this.size = size;
        this.quantity = quantity;
        this.unitPriceXof = unitPriceXof;
    }

    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getSize() { return size; }
    public int getQuantity() { return quantity; }
    public long getUnitPriceXof() { return unitPriceXof; }

    void setCustomerOrder(CustomerOrder customerOrder) {
        this.customerOrder = customerOrder;
    }
}
