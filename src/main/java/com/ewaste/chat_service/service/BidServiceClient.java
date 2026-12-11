package com.ewaste.chat_service.service;

import com.ewaste.chat_service.dto.AcceptedBidResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BidServiceClient {

    private final RestClient restClient;

    @Value("${bid-service.url}")
    private String bidServiceUrl;

    public AcceptedBidResponse getBidById(UUID bidId) {

        return restClient.get()
                .uri(bidServiceUrl + "/api/v1/bids/{bidId}", bidId)
                .retrieve()
                .body(AcceptedBidResponse.class);
    }
}