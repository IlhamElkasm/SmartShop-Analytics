package com.smartshop.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartDTO {

    private Long id;
    private BigDecimal totalPrice;
    private List<CartItemDTO> items;
    private Integer itemCount;
}