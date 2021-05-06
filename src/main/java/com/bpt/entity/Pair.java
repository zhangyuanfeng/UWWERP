package com.bpt.entity;

import java.math.BigDecimal;

public class Pair {

	String key;
	
	BigDecimal value;

	public Pair(String key,BigDecimal value) {
		this.key = key;
		this.value = value;
	}
	
	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public BigDecimal getValue() {
		return value;
	}

	public void setValue(BigDecimal value) {
		this.value = value;
	}
	
	
}
