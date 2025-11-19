package com.zaky.aggregator.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.zaky.aggregator.dto.HistoryIDRDto;


@Service("historical_idr_usd")
public class HistoricalIDRUSDFetcher implements IDRDataFetcher{
	private static final Logger logger = LoggerFactory.getLogger(HistoricalIDRUSDFetcher.class);
	
	private WebClient webClient;
	
	public HistoricalIDRUSDFetcher(WebClient webClient) {
		this.webClient = webClient;
	}

	@Override
	public Object fetch() {
		List<Map<String, Object>> response = null;
		try {
			HistoryIDRDto result = webClient.get()
					.uri(uriBuilder -> uriBuilder.path("/2025-11-01..2025-11-16")
							.queryParam("from","IDR")
							.queryParam("to", "USD")
							.build())
					.retrieve()
					.onStatus(HttpStatusCode::is4xxClientError, res -> res.bodyToMono(String.class).map(body -> new RuntimeException("Client error 4xx : " + body)))
					.onStatus(HttpStatusCode::is5xxServerError, res -> res.bodyToMono(String.class).map(body -> new RuntimeException("Server error 5xx : " + body)))
					.bodyToMono(HistoryIDRDto.class)
					.log()
					.block();
			
			Map<String, Map<String, Double>> rates = result.getRates();
			
			response = rates.entrySet().stream()
					.map(entry -> {
						Map<String, Object> item = new HashMap<String, Object>();
						item.put("date", entry.getKey());
						item.put("rate", String.format("%6f", entry.getValue().get("USD")));
						return item;
					}).toList();			
		} catch (Exception e) {
			logger.error("historycal error ", e);
		}
		
		
		return response;
	}

}
