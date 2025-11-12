package com.cyborgforge.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;

import com.cyborgforge.order.model.CartDTO;

@FeignClient(name = "cart-service", url = "${cart-service.url}")
public interface CartServiceClient {

    @GetMapping("/mine") // Assumes Cart Service has this endpoint
    CartDTO getMyCart(); // JWT will be propagated by the interceptor

    @DeleteMapping("/mine") // Endpoint to clear the cart after order creation
    void clearMyCart(); // JWT will be propagated
}