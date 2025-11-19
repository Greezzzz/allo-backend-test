package com.zaky.aggregator.service;

import java.util.Collections;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class FetchDataStore {

	private Map<String, Object> data = Collections.emptyMap();
	
	public void loadData(Map<String, Object> initialData) {
		this.data = Collections.unmodifiableMap(initialData);
	}
	
	public Object getData(String resourceType) {
		return data.get(resourceType);
	}
}
