package com.zaky.aggregator.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LatestIDRDto {

	private String base;
    private String date;
    private Map<String, Double> rates;
    private Double usdBuySpreadIdr;
}
