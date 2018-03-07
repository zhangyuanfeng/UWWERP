package com.bpt.service;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.FinPostingLog;
import com.bpt.repository.FinPostingLogRepo;

@Service
public class FinPostingLogService {
	@Autowired
	private FinPostingLogRepo finPostingLogRepo;
	
	// returns the id of the created entry
	public FinPostingLog startNewLog(String postingType, Date queryStartTime, Date queryEndTime){
		FinPostingLog log = new FinPostingLog(postingType,new Date(),queryStartTime,queryEndTime);
		finPostingLogRepo.save(log);
		return log;
	}
	public void updateEndTime(FinPostingLog log){
		//FinPostingLog log = finPostingLogRepo.findById(id);
		log.setRunEndTime(new Date());
		finPostingLogRepo.save(log);
	}
	
}
