package com.shopsphere.cart;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "shopsphere.redis.enabled", havingValue = "false", matchIfMissing = true)
class MemoryCartStore implements CartStore {
    private final Map<String, Map<String, Integer>> carts = new ConcurrentHashMap<>();

    @Override
    public Map<String, Integer> get(String userId) {
        return Map.copyOf(carts.getOrDefault(userId, Map.of()));
    }

    @Override
    public Map<String, Integer> add(String userId, String productId, int quantity) {
        carts.computeIfAbsent(userId, ignored -> new ConcurrentHashMap<>())
                .merge(productId, quantity, Integer::sum);
        return get(userId);
    }

    @Override
    public Map<String, Integer> update(String userId, String productId, int quantity) {
        carts.computeIfAbsent(userId, ignored -> new ConcurrentHashMap<>()).put(productId, quantity);
        return get(userId);
    }

    @Override
    public Map<String, Integer> remove(String userId, String productId) {
        Map<String, Integer> cart = carts.get(userId);
        if (cart != null) {
            cart.remove(productId);
        }
        return get(userId);
    }

    @Override
    public void clear(String userId) {
        carts.remove(userId);
    }
}
