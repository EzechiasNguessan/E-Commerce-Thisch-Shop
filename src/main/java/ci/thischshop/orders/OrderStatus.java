package ci.thischshop.orders;

public enum OrderStatus {
    PENDING_CONFIRMATION, CONFIRMED, DELIVERED, CANCELLED;

    public boolean canBecome(OrderStatus next) {
        return switch (this) {
            case PENDING_CONFIRMATION -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED -> next == DELIVERED || next == CANCELLED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}
