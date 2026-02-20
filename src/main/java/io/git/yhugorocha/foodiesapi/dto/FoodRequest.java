package io.git.yhugorocha.foodiesapi.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FoodRequest {

    @NotEmpty(message = "Name is required")
    private String name;

    private String description;
    private BigDecimal price;
    private String category;
}
