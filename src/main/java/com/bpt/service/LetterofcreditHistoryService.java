package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.entity.history.CountryHistory;
import com.bpt.repository.LetterofcreditHistoryRepository;
import com.bpt.repository.history.CountryHistoryRepository;

@Service
public class LetterofcreditHistoryService{

	@Autowired
	private LetterofcreditHistoryRepository letterofcreditHistoryRepository;

	public LetterofcreditHist save(LetterofcreditHist letterofcreditHistory) {
		return letterofcreditHistoryRepository.save(letterofcreditHistory);
	}
	
	public LetterofcreditHist findById(Integer id){
		return letterofcreditHistoryRepository.findById(id);
	}

	public int countBySourceId(Integer id) {
		return letterofcreditHistoryRepository.countByLcId(id);
	}

}
