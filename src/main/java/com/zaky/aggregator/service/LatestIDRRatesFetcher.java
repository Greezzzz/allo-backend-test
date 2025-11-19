package com.zaky.aggregator.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.zaky.aggregator.dto.LatestIDRDto;

@Service("latest_idr_rates")
public class LatestIDRRatesFetcher implements IDRDataFetcher{
	private static final Logger logger = LoggerFactory.getLogger(LatestIDRRatesFetcher.class);
	
	private final WebClient webClient;
	
	public LatestIDRRatesFetcher(WebClient webClient) {
		this.webClient = webClient;
	}

	@Override
	public Object fetch() {
		Map<String, Object> response = new HashMap<String, Object>();
		try {
			LatestIDRDto result = webClient.get()
					.uri(uriBuilder -> uriBuilder
							.path("/latest")
							.queryParam("base", "IDR")
							.build())
					.retrieve()
					.onStatus(HttpStatusCode::is4xxClientError, res -> res.bodyToMono(String.class).map(body -> new RuntimeException("Client error 4xx : " + body)))
					.onStatus(HttpStatusCode::is5xxServerError, res -> res.bodyToMono(String.class).map(body -> new RuntimeException("Server error 5xx : " + body)))
					.bodyToMono(LatestIDRDto.class)
					.log()
					.block();
			
			List<Map<String, String>> rates = result.getRates().entrySet().stream()
					.map(entry -> {
						Map<String, String> item = new HashMap<String, String>();
						item.put("currency", entry.getKey());
						item.put("amount", String.format("%6f", entry.getValue()));
						return item;
					}).toList();
			
			Double rateUsd = rates.isEmpty() ? 0.0 : result.getRates().get("USD");
			
			response.put("rates", rates);
			response.put("usdBuySpreadIdr",  1 / rateUsd * (1 + spreadIdr("Greezzz")));
			logger.info("1 / {} * (1 + {})", rateUsd, spreadIdr("Greezzz"));
		} catch (Exception e) {
			logger.error("Latest error ", e);
		}
		
		return response;
		
	}
	
	public double spreadIdr(String data) {
		int sum = data.chars().sum();
		double result = (sum % 1000) / 100000.0;
		logger.info("sum {} | result {}", sum, result);
		return result;
	}

}
