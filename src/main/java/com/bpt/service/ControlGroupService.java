package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ControlGroup;
import com.bpt.repository.ControlGroupRepository;

@Service
public class ControlGroupService {
	@Autowired
	private ControlGroupRepository ctrlGrpRepo;
	
	public ControlGroup findByName(String name){
		return ctrlGrpRepo.findByName(name);
	}
}
