package com.shopsphere.cart;

import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
class CartController {
    private final CartStore carts;

    CartController(CartStore carts) {
        this.carts = carts;
    }

    @GetMapping("/health")
    Map<String, String> health() {
        return Map.of("status", "healthy", "service", "cart-service");
    }

    @GetMapping("/api/v1/cart")
    Map<String, Integer> get(@RequestHeader("X-User-Id") String userId) {
        return carts.get(userId);
    }

    @PostMapping("/api/v1/cart/items")
    Map<String, Integer> add(@RequestHeader("X-User-Id") String userId, @RequestBody Map<String, Object> body) {
        return carts.add(userId, String.valueOf(body.get("productId")), Integer.parseInt(String.valueOf(body.get("quantity"))));
    }

    @PutMapping("/api/v1/cart/items/{productId}")
    Map<String, Integer> update(@RequestHeader("X-User-Id") String userId, @PathVariable String productId, @RequestBody Map<String, Object> body) {
        return carts.update(userId, productId, Integer.parseInt(String.valueOf(body.get("quantity"))));
    }

    @DeleteMapping("/api/v1/cart/items/{productId}")
    Map<String, Integer> remove(@RequestHeader("X-User-Id") String userId, @PathVariable String productId) {
        return carts.remove(userId, productId);
    }

    @DeleteMapping("/api/v1/cart")
    void clear(@RequestHeader("X-User-Id") String userId) {
        carts.clear(userId);
    }
}
