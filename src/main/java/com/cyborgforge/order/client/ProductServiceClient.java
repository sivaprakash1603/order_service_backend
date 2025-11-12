package com.cyborgforge.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.cyborgforge.order.model.ProductDTO;

// The FeignClientJwtAuthInterceptor @Component should apply globally
@FeignClient(name = "product-service", url = "${product-service.url}")
public interface ProductServiceClient {

    @GetMapping("/{productId}")
    ProductDTO getProductById(@PathVariable("productId") String productId);

    // Optional: Endpoint to decrease stock, if Order Service handles it directly
    // This might be better handled by Product Service consuming an order event later
    /*
    @PostMapping("/{productId}/stock/decrease")
    void decreaseStock(@PathVariable("productId") String productId, @RequestBody Integer quantity);
    */
}