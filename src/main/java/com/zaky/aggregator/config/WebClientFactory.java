package com.zaky.aggregator.config;

import java.time.Duration;

import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import io.netty.channel.ChannelOption;
import reactor.netty.http.client.HttpClient;

@Component
public class WebClientFactory implements FactoryBean<WebClient>{
	
	private final FrankfuterProperties props;

	@Autowired
	public WebClientFactory(FrankfuterProperties props) {
		this.props = props;
	}
	
	@Override
	public WebClient getObject() throws Exception {
		HttpClient httpClient = HttpClient.create()
				.responseTimeout(Duration.ofMillis(props.getReadTimeout()))
				.option(ChannelOption.CONNECT_TIMEOUT_MILLIS, props.getConnectionTimeout());
		
		
		return WebClient.builder()
				.baseUrl(props.getBaseUrl())
				.clientConnector(new ReactorClientHttpConnector(httpClient))
				.defaultHeader("Accept", "application/json")
				.build();
	}

	@Override
	public Class<?> getObjectType() {
		return WebClient.class;
	}
	
	@Override
	public boolean isSingleton() {
		return true;
	}
	
}
