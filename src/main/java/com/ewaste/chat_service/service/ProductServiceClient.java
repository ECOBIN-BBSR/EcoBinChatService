package com.ewaste.chat_service.service;

import com.ewaste.chat_service.dto.ProductOwnerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.http.HttpHeaders;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProductServiceClient {

    private final RestClient restClient;

    @Value("${product-service.url}")
    private String productServiceUrl;

    public ProductOwnerResponse getProductById(UUID productId, String accessToken) {

        return restClient.get()
                .uri(productServiceUrl + "/api/v1/products/{id}", productId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(ProductOwnerResponse.class);
    }
}