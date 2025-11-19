package com.zaky.aggregator.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zaky.aggregator.service.FetchDataStore;

@RestController
@RequestMapping("/api/finance/data")
public class FrankfurterController {

	private FetchDataStore dataStore;
	
	public FrankfurterController(FetchDataStore dataStore) {
		this.dataStore = dataStore;
	}
	
	@GetMapping("/{resourceType}")
	public Object latestIdr(@PathVariable String resourceType) {
		Object data = dataStore.getData(resourceType);
		if(data == null) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", "resourceType or data temporarily unavailable"));
		}
		
		return data;
	}
}
