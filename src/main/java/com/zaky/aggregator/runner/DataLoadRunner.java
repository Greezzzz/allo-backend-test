package com.zaky.aggregator.runner;

import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.zaky.aggregator.service.FetchDataStore;
import com.zaky.aggregator.service.IDRDataFetcher;

@Component
public class DataLoadRunner implements ApplicationRunner {
	private static final Logger logger = LoggerFactory.getLogger(DataLoadRunner.class);

	private Map<String, IDRDataFetcher> fetchers;
	private FetchDataStore dataStore;

	public DataLoadRunner(Map<String, IDRDataFetcher> fetchers, FetchDataStore dataStore) {
		this.fetchers = fetchers;
		this.dataStore = dataStore;
	}

	@Override
	public void run(ApplicationArguments args) throws Exception {
		try {
			Map<String, Object> data = fetchers.entrySet().stream()
					.collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().fetch()));
			dataStore.loadData(data);	
			logger.info("data loaded to memory" + data.keySet());
		} catch (Exception e) {
			logger.error("error ", e);
		}
	}

}
