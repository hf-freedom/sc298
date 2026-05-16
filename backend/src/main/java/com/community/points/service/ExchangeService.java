package com.community.points.service;

import com.community.points.entity.ExchangeOrder;
import com.community.points.entity.ExchangeProduct;
import com.community.points.entity.Resident;
import com.community.points.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExchangeService {

    @Autowired
    private PointsService pointsService;

    public ExchangeProduct createProduct(String name, String description, Integer pointsRequired, Integer stock) {
        ExchangeProduct product = new ExchangeProduct();
        product.setId(InMemoryStorage.generateId("P"));
        product.setName(name);
        product.setDescription(description);
        product.setPointsRequired(pointsRequired);
        product.setStock(stock);
        product.setLockedStock(0);
        product.setStatus("AVAILABLE");

        InMemoryStorage.EXCHANGE_PRODUCTS.put(product.getId(), product);
        return product;
    }

    public ExchangeProduct getProduct(String id) {
        return InMemoryStorage.EXCHANGE_PRODUCTS.get(id);
    }

    public List<ExchangeProduct> getAllProducts() {
        return new ArrayList<>(InMemoryStorage.EXCHANGE_PRODUCTS.values());
    }

    public ExchangeOrder createOrder(String residentId, String productId, Integer quantity) {
        ExchangeProduct product = InMemoryStorage.EXCHANGE_PRODUCTS.get(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        if (!"AVAILABLE".equals(product.getStatus())) {
            throw new RuntimeException("商品不可兑换");
        }

        int availableStock = product.getStock() - product.getLockedStock();
        if (availableStock < quantity) {
            throw new RuntimeException("库存不足");
        }

        Resident resident = InMemoryStorage.RESIDENTS.get(residentId);
        if (resident == null) {
            throw new RuntimeException("居民不存在");
        }

        int totalPoints = product.getPointsRequired() * quantity;
        if (resident.getAvailablePoints() < totalPoints) {
            throw new RuntimeException("积分不足");
        }

        product.setLockedStock(product.getLockedStock() + quantity);

        ExchangeOrder order = new ExchangeOrder();
        order.setId(InMemoryStorage.generateId("O"));
        order.setResidentId(residentId);
        order.setResidentName(resident.getName());
        order.setProductId(productId);
        order.setProductName(product.getName());
        order.setPointsUsed(totalPoints);
        order.setQuantity(quantity);
        order.setStatus("LOCKED");
        order.setCreatedAt(LocalDateTime.now());

        InMemoryStorage.EXCHANGE_ORDERS.put(order.getId(), order);

        return order;
    }

    public ExchangeOrder completeOrder(String orderId) {
        ExchangeOrder order = InMemoryStorage.EXCHANGE_ORDERS.get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!"LOCKED".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }

        ExchangeProduct product = InMemoryStorage.EXCHANGE_PRODUCTS.get(order.getProductId());
        if (product != null) {
            product.setStock(product.getStock() - order.getQuantity());
            product.setLockedStock(product.getLockedStock() - order.getQuantity());
        }

        pointsService.deductPoints(order.getResidentId(), "EXCHANGE", "兑换商品: " + order.getProductName(), order.getPointsUsed());

        order.setStatus("COMPLETED");
        order.setCompletedAt(LocalDateTime.now());

        return order;
    }

    public ExchangeOrder cancelOrder(String orderId) {
        ExchangeOrder order = InMemoryStorage.EXCHANGE_ORDERS.get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!"LOCKED".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }

        ExchangeProduct product = InMemoryStorage.EXCHANGE_PRODUCTS.get(order.getProductId());
        if (product != null) {
            product.setLockedStock(product.getLockedStock() - order.getQuantity());
        }

        order.setStatus("CANCELLED");
        return order;
    }

    public List<ExchangeOrder> getAllOrders() {
        return new ArrayList<>(InMemoryStorage.EXCHANGE_ORDERS.values());
    }

    public List<ExchangeOrder> getResidentOrders(String residentId) {
        List<ExchangeOrder> result = new ArrayList<>();
        for (ExchangeOrder order : InMemoryStorage.EXCHANGE_ORDERS.values()) {
            if (order.getResidentId().equals(residentId)) {
                result.add(order);
            }
        }
        return result;
    }
}
