package com.constant;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.service.ItemService;

public enum TRStatus {
	active ("Active"),
	settled("Settled");
	private int id;
	private String name;
	@Autowired
	private ItemService is = new ItemService();
	private TRStatus(String name){
		this.name = name;
	}
	public String getName() {
		return name;
	}
	
}
