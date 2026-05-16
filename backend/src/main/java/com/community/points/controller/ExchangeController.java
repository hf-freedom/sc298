package com.community.points.controller;

import com.community.points.common.Result;
import com.community.points.entity.ExchangeOrder;
import com.community.points.entity.ExchangeProduct;
import com.community.points.service.ExchangeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exchange")
@CrossOrigin(origins = "http://localhost:3003")
public class ExchangeController {

    @Autowired
    private ExchangeService exchangeService;

    @PostMapping("/products")
    public Result<ExchangeProduct> createProduct(@RequestBody Map<String, Object> request) {
        ExchangeProduct product = exchangeService.createProduct(
                (String) request.get("name"),
                (String) request.get("description"),
                (Integer) request.get("pointsRequired"),
                (Integer) request.get("stock")
        );
        return Result.success(product);
    }

    @GetMapping("/products")
    public Result<List<ExchangeProduct>> getAllProducts() {
        return Result.success(exchangeService.getAllProducts());
    }

    @PostMapping("/orders")
    public Result<ExchangeOrder> createOrder(@RequestBody Map<String, Object> request) {
        ExchangeOrder order = exchangeService.createOrder(
                (String) request.get("residentId"),
                (String) request.get("productId"),
                (Integer) request.get("quantity")
        );
        return Result.success(order);
    }

    @PutMapping("/orders/{orderId}/complete")
    public Result<ExchangeOrder> completeOrder(@PathVariable String orderId) {
        return Result.success(exchangeService.completeOrder(orderId));
    }

    @PutMapping("/orders/{orderId}/cancel")
    public Result<ExchangeOrder> cancelOrder(@PathVariable String orderId) {
        return Result.success(exchangeService.cancelOrder(orderId));
    }

    @GetMapping("/orders")
    public Result<List<ExchangeOrder>> getAllOrders() {
        return Result.success(exchangeService.getAllOrders());
    }

    @GetMapping("/orders/resident/{residentId}")
    public Result<List<ExchangeOrder>> getResidentOrders(@PathVariable String residentId) {
        return Result.success(exchangeService.getResidentOrders(residentId));
    }
}
