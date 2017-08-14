package com.constant;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.Item;
import com.bpt.repository.ItemGroupRepository;
import com.bpt.service.ItemService;
import com.bpt.util.EnumUtil;

public enum LCStatus {
	
	completed ("Completed"),
	Expired ("Expired"),
	issued ("Issued"),
	AmendSubmit ("Amend Submitted");
	
	private int id;
	private String name;
	@Autowired
	private ItemService is = new ItemService();
	private LCStatus(String name){
		this.name = name;
	}
	public String getName() {
		return name;
	}
	
}
