package ci.thischshop.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AdminProductRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 40) String category,
        @PositiveOrZero long price,
        @NotBlank @Size(max = 40) String tag,
        @Size(max = 12) List<@Size(max = 12) String> sizes,
        @Size(max = 500) String description,
        @Size(max = 300) String imageUrl,
        boolean availableForSale
) {
}
