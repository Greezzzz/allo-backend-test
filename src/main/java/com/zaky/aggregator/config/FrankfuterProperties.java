package com.zaky.aggregator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@ConfigurationProperties(prefix = "webclient.frankfurter")
@Setter
@Getter
public class FrankfuterProperties {
	
	private String baseUrl;
	private int connectionTimeout;
	private int readTimeout;
}
