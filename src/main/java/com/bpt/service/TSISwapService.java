package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.TSISwap;
import com.bpt.repository.TSISwapRepository;

@Service
public class TSISwapService {
	@Autowired
	private TSISwapRepository tsiSwapRepository;
	
	public TSISwap findByMonth(String month){
		return tsiSwapRepository.findByMonth(month);
	}

}
