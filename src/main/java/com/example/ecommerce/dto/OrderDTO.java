package com.example.ecommerce.dto;

import java.util.List;

public class OrderDTO {

    // @NotNull
    private Long userId;

    // @NotNull
    private List<Long> productIds;

    public OrderDTO() {
    }

    public OrderDTO(Long userId, List<Long> productIds) {
        this.userId = userId;
        this.productIds = productIds;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<Long> getProductIds() {
        return productIds;
    }

    public void setProductIds(List<Long> productIds) {
        this.productIds = productIds;
    }
}