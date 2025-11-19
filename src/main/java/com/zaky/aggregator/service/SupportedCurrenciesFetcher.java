package com.zaky.aggregator.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service("supported_currencies")
public class SupportedCurrenciesFetcher implements IDRDataFetcher{
	private static final Logger logger = LoggerFactory.getLogger(SupportedCurrenciesFetcher.class);
	
	private WebClient webClient;
	
	public SupportedCurrenciesFetcher(WebClient webClient) {
		this.webClient = webClient;
	}

	@Override
	public Object fetch() {
		List<Map<String,String>> response = null;
		try {
			Map<String, String> result = webClient.get()
					.uri("/currencies")
					.retrieve()
					.onStatus(HttpStatusCode::is4xxClientError, res -> res.bodyToMono(String.class).map(body -> new RuntimeException("Client error 4xx : " + body)))
					.onStatus(HttpStatusCode::is5xxServerError, res -> res.bodyToMono(String.class).map(body -> new RuntimeException("Server error 5xx : " + body)))
					.bodyToMono(new ParameterizedTypeReference<Map<String, String>>() {})
					.log()
					.block();
			
			response = result.entrySet().stream()
					.map(entry -> {
						Map<String, String> item = new HashMap<String, String>();
						item.put("code", entry.getKey());
						item.put("name", entry.getValue());
						return item;
					}).toList();
		} catch (Exception e) {
			logger.error("currency error e", e);
		}
		
		return response;
	}

}
