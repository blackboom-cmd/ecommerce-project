package com.example.ecommerce.entity;

import java.time.LocalDateTime;
import java.sql.Timestamp;

public class Orders {

    private Long id;             // 主键
    private Long userId;         // 对应 users.id
    private Double totalPrice;   // 订单总金额
    private Integer status;      // 订单状态：0-待支付，1-已支付，2-已发货，3-已完成，4-已取消
    private Timestamp createTime; // 下单时间

    public Orders() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }
}
