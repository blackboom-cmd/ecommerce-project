package com.example.ecommerce.service.impl;

import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.OrderItems;
import com.example.ecommerce.entity.Orders;
import com.example.ecommerce.entity.Products;
import com.example.ecommerce.mapper.CartMapper;
import com.example.ecommerce.mapper.OrderItemsMapper;
import com.example.ecommerce.mapper.OrdersMapper;
import com.example.ecommerce.mapper.ProductsMapper;
import com.example.ecommerce.service.OrdersService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrdersServiceImpl implements OrdersService {

    private final OrdersMapper ordersMapper;
    private final CartMapper cartMapper;
    private final OrderItemsMapper orderItemMapper;
    private final ProductsMapper productsMapper;

    public OrdersServiceImpl(OrdersMapper ordersMapper,
                             CartMapper cartMapper,
                             OrderItemsMapper orderItemMapper,
                             ProductsMapper productsMapper) {
        this.ordersMapper = ordersMapper;
        this.cartMapper = cartMapper;
        this.orderItemMapper = orderItemMapper;
        this.productsMapper = productsMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Orders create(Orders orders) {
        Long userId = orders.getUserId();
        if (userId == null) {
            throw new RuntimeException("userId 不能为空");
        }
        List<Cart> cartList = cartMapper.selectByUserId(userId);
        if (cartList == null || cartList.isEmpty()) {
            throw new RuntimeException("购物车为空");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (Cart cart : cartList) {
            Products product = productsMapper.selectProductById(cart.getProductId());
            if (product == null) {
                throw new RuntimeException("商品不存在，id=" + cart.getProductId());
            }
            if (product.getStock() == null || product.getStock() < cart.getQuantity()) {
                throw new RuntimeException("库存不足：" + product.getName());
            }
            BigDecimal line = product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
            total = total.add(line);
        }

        if (orders.getStatus() == null) {
            orders.setStatus(0); // 0-待支付
        }
        orders.setTotalPrice(total.doubleValue());
        ordersMapper.insert(orders);
        Long orderId = orders.getId();

        for (Cart cart : cartList) {
            Products product = productsMapper.selectProductById(cart.getProductId());
            OrderItems item = new OrderItems();
            item.setOrderId(orderId);
            item.setProductId(cart.getProductId());
            item.setQuantity(cart.getQuantity());
            item.setPrice(product.getPrice().doubleValue());
            orderItemMapper.insert(item);

            int rows = productsMapper.decreaseStock(product.getId(), cart.getQuantity());
            if (rows == 0) {
                throw new RuntimeException("扣减库存失败（库存不足）：" + product.getName());
            }
        }

        cartMapper.deleteByUserId(userId);
        return orders;
    }

    @Override
    public List<Orders> list(Long userId) {
        return ordersMapper.selectByUserId(userId);
    }

    @Override
    public Orders getById(Long id) {
        return ordersMapper.selectById(id);
    }

    @Override
    public void update(Orders orders) {
        ordersMapper.updateStatus(orders);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long id) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("只有待支付订单才能支付，当前状态：" + getStatusText(order.getStatus()));
        }
        order.setStatus(1); // 0 -> 1: 待支付 -> 已支付
        ordersMapper.updateStatus(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long id) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("只有待支付订单才能取消，当前状态：" + getStatusText(order.getStatus()));
        }

        // 恢复库存：查询订单项，恢复每个商品的库存
        List<OrderItems> orderItems = orderItemMapper.selectByOrderId(id);
        for (OrderItems item : orderItems) {
            int rows = productsMapper.increaseStock(item.getProductId(), item.getQuantity());
            if (rows == 0) {
                throw new RuntimeException("恢复库存失败，商品ID：" + item.getProductId());
            }
        }

        order.setStatus(4); // 0 -> 4: 待支付 -> 已取消
        ordersMapper.updateStatus(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void shipOrder(Long id) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("只有已支付订单才能发货，当前状态：" + getStatusText(order.getStatus()));
        }
        order.setStatus(2); // 1 -> 2: 已支付 -> 已发货
        ordersMapper.updateStatus(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeOrder(Long id) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new RuntimeException("只有已发货订单才能完成，当前状态：" + getStatusText(order.getStatus()));
        }
        order.setStatus(3); // 2 -> 3: 已发货 -> 已完成
        ordersMapper.updateStatus(order);
    }

    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待支付";
            case 1: return "已支付";
            case 2: return "已发货";
            case 3: return "已完成";
            case 4: return "已取消";
            default: return "未知状态(" + status + ")";
        }
    }
}
