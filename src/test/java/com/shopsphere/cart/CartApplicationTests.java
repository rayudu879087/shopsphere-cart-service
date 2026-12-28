package com.shopsphere.cart;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CartApplicationTests {
    @Autowired
    MockMvc mvc;

    @Test
    void addsAnItem() throws Exception {
        mvc.perform(post("/api/v1/cart/items").header("X-User-Id", "ada")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":\"lamp\",\"quantity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lamp").value(2));
        mvc.perform(get("/api/v1/cart").header("X-User-Id", "ada"))
                .andExpect(status().isOk());
    }
}
