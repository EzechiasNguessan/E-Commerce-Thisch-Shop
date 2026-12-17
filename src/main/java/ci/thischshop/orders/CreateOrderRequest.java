package ci.thischshop.orders;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateOrderRequest(
        @NotBlank @Size(max = 100) String customerName,
        @NotBlank @Pattern(regexp = "^\\+?[0-9][0-9 ()-]{6,19}$") String phone,
        @NotBlank @Size(max = 100) String deliveryCity,
        @Size(max = 250) String deliveryAddress,
        @NotNull PaymentMethod paymentMethod,
        @NotEmpty @Size(max = 50) List<@NotNull @Valid Item> items
) {
    public record Item(
            @NotBlank @Size(max = 80) String productId,
            @NotBlank @Size(max = 12) String size,
            @Min(1) @Max(10) int quantity
    ) {
    }
}
