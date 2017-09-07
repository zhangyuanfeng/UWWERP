package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.repository.FunctionMenuDefRepo;

@Service
public class FunctionMenuDefService {

	@Autowired
	private FunctionMenuDefRepo fmdRepo;
}
