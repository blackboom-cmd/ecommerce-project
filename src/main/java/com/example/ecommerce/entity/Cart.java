package com.example.ecommerce.entity;

import java.time.LocalDateTime;
import java.sql.Timestamp;

public class Cart {

    private Long id;            // 主键
    private Long productId;     // 对应 products.id
    private Integer quantity;   // 商品数量
    private Long userId;        // 可选，对应 users.id，匿名可为空
    private Timestamp createTime;  // 加入购物车时间

    public Cart() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }
}
