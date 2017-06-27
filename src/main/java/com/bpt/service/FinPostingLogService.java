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
	public Integer createLog(String postingType, Date targetDate){
		FinPostingLog log = new FinPostingLog(postingType,new Date(),targetDate);
		finPostingLogRepo.save(log);
		return log.getId();
	}
	public void updateEndTime(Integer id){
		FinPostingLog log = finPostingLogRepo.findById(id);
		log.setRunEndTime(new Date());
		finPostingLogRepo.save(log);
	}
	
}
