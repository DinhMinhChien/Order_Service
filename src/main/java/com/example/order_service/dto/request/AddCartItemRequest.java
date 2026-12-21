package com.example.order_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddCartItemRequest {
    @NotBlank
    @Size(max = 36)
    private String productId;

    @Size(max = 36)
    private String variantId;

    @Min(1)
    private int quantity = 1;
}
