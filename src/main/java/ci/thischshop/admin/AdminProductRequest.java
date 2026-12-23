package ci.thischshop.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

public record AdminProductRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 40) String category,
        @PositiveOrZero @Max(100_000_000) long price,
        @NotBlank @Size(max = 40) String tag,
        @Size(max = 12) List<@Size(max = 12) String> sizes,
        @Size(max = 500) String description,
        @Size(max = 300) String imageUrl,
        boolean availableForSale,
        @Size(max = 12) Map<@Size(max = 12) String, @NotNull @Min(0) @Max(100_000) Integer> stock
) {
}
