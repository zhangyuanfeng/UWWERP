package com.constant;

public enum TRStatus {
	active ("Active"),
	settled("Settled");
	private String name;
	private TRStatus(String name){
		this.name = name;
	}
	public String getName() {
		return name;
	}
	
}
