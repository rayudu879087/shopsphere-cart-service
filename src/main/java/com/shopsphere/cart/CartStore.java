package com.shopsphere.cart;

import java.util.Map;

public interface CartStore {
    Map<String, Integer> get(String userId);

    Map<String, Integer> add(String userId, String productId, int quantity);

    Map<String, Integer> update(String userId, String productId, int quantity);

    Map<String, Integer> remove(String userId, String productId);

    void clear(String userId);
}
