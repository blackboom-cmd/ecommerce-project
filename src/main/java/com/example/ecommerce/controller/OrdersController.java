package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Orders;
import com.example.ecommerce.service.OrdersService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import com.example.ecommerce.dto.OrderDTO;
import com.example.ecommerce.vo.OrderVO;
import com.example.ecommerce.vo.Result;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.List;

@RestController
@RequestMapping("/orders")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class OrdersController {

    private final OrdersService ordersService;

    public OrdersController(OrdersService ordersService) {
        this.ordersService = ordersService;
    }

    @PostMapping
    public Result<OrderVO> create(@RequestBody OrderDTO orderDTO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        // 如果request中没有用户ID，则尝试从DTO中获取
        if (userId == null) {
            userId = orderDTO.getUserId();
        }
        if (userId == null) {
            return Result.fail("未登录或缺少 userId");
        }

        Orders orders = new Orders();
        orders.setUserId(userId);
        Orders createdOrder = ordersService.create(orders);

        OrderVO orderVO = new OrderVO();
        orderVO.setId(createdOrder.getId());
        orderVO.setTotalPrice(createdOrder.getTotalPrice());
        orderVO.setStatus(createdOrder.getStatus());
        orderVO.setCreateTime(createdOrder.getCreateTime());
        // productIds 需要从订单项查询，这里先设置为空列表
        orderVO.setProductIds(orderDTO.getProductIds());

        return Result.success(orderVO);
    }

    @GetMapping
    public Result<List<OrderVO>> list(@RequestParam(required = false) String userId, HttpServletRequest request) {
        Long uid = (Long) request.getAttribute("userId");
        // 如果request中没有用户ID，则尝试从请求参数中获取
        if (uid == null && userId != null && !userId.trim().isEmpty()) {
            try {
                uid = Long.parseLong(userId.trim());
            } catch (NumberFormatException e) {
                return Result.fail("userId 参数格式错误");
            }
        }
        if (uid == null) {
            return Result.fail("未登录或缺少 userId");
        }

        List<Orders> orders = ordersService.list(uid);
        List<OrderVO> orderVOs = orders.stream()
            .map(order -> {
                OrderVO vo = new OrderVO();
                vo.setId(order.getId());
                vo.setTotalPrice(order.getTotalPrice());
                vo.setStatus(order.getStatus());
                vo.setCreateTime(order.getCreateTime());
                // productIds 需要从订单项查询，这里先设置为空列表
                vo.setProductIds(new ArrayList<>());
                return vo;
            })
            .collect(Collectors.toList());

        return Result.success(orderVOs);
    }

    @GetMapping("/{id}")
    public Result<OrderVO> getById(@PathVariable String id) {
        try {
            Long orderId = Long.parseLong(id.trim());
            Orders order = ordersService.getById(orderId);
            if (order == null) {
                return Result.fail("订单不存在");
            }
            OrderVO vo = new OrderVO();
            vo.setId(order.getId());
            vo.setTotalPrice(order.getTotalPrice());
            vo.setStatus(order.getStatus());
            vo.setCreateTime(order.getCreateTime());
            // productIds 需要从订单项查询，这里先设置为空列表
            vo.setProductIds(new ArrayList<>());
            return Result.success(vo);
        } catch (NumberFormatException e) {
            return Result.fail("订单ID格式错误");
        }
    }

    @PutMapping
    public Result<Void> update(@RequestBody Orders orders) {
        try {
            ordersService.update(orders);
            return Result.success(null);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/{id}/pay")
    public Result<Void> payOrder(@PathVariable String id) {
        try {
            Long orderId = Long.parseLong(id.trim());
            ordersService.payOrder(orderId);
            return Result.success(null);
        } catch (NumberFormatException e) {
            return Result.fail("订单ID格式错误");
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable String id) {
        try {
            Long orderId = Long.parseLong(id.trim());
            ordersService.cancelOrder(orderId);
            return Result.success(null);
        } catch (NumberFormatException e) {
            return Result.fail("订单ID格式错误");
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/{id}/ship")
    public Result<Void> shipOrder(@PathVariable String id) {
        try {
            Long orderId = Long.parseLong(id.trim());
            ordersService.shipOrder(orderId);
            return Result.success(null);
        } catch (NumberFormatException e) {
            return Result.fail("订单ID格式错误");
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/{id}/complete")
    public Result<Void> completeOrder(@PathVariable String id) {
        try {
            Long orderId = Long.parseLong(id.trim());
            ordersService.completeOrder(orderId);
            return Result.success(null);
        } catch (NumberFormatException e) {
            return Result.fail("订单ID格式错误");
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
}
