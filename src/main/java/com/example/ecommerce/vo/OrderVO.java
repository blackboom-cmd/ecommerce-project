package com.example.ecommerce.vo;

import java.util.List;
import java.sql.Timestamp;

public class OrderVO {

    private Long id;
    private Double totalPrice;
    private Integer status;
    private Timestamp createTime;
    private List<Long> productIds;

    public OrderVO() {
    }

    public OrderVO(Long id, Double totalPrice, Integer status, Timestamp createTime, List<Long> productIds) {
        this.id = id;
        this.totalPrice = totalPrice;
        this.status = status;
        this.createTime = createTime;
        this.productIds = productIds;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public List<Long> getProductIds() {
        return productIds;
    }

    public void setProductIds(List<Long> productIds) {
        this.productIds = productIds;
    }
}