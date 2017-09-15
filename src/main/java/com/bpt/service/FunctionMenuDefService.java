package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.FunctionMenuDef;
import com.bpt.repository.FunctionMenuDefRepository;

@Service
public class FunctionMenuDefService {
	@Autowired
	private FunctionMenuDefRepository functionMenuDefRepository;

	public List<FunctionMenuDef> findAll() {
		return functionMenuDefRepository.findAll();
	}
	
	public List<FunctionMenuDef> findByLevel(Integer level) {
		return functionMenuDefRepository.findByLevel(level);
	}
}
