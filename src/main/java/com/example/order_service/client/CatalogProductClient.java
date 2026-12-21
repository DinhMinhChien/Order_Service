package com.example.order_service.client;

import com.example.order_service.common.BaseResponse;
import com.example.order_service.dto.response.CatalogProductSnapshot;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "catalog-service")
public interface CatalogProductClient {
    @GetMapping("/v1/public/products/{productId}")
    BaseResponse<CatalogProductSnapshot> getProduct(@PathVariable("productId") String productId);
}
