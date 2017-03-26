package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.aop.history.BaseHistoryService;
import com.bpt.entity.LetterofcreditHistory;
import com.bpt.entity.history.CountryHistory;
import com.bpt.repository.LetterofcreditHistoryRepository;
import com.bpt.repository.history.CountryHistoryRepository;

@Service
public class LetterofcreditHistoryService implements BaseHistoryService {

	@Autowired
	private LetterofcreditHistoryRepository letterofcreditHistoryRepository;

	public LetterofcreditHistory save(LetterofcreditHistory letterofcreditHistory) {
		return letterofcreditHistoryRepository.save(letterofcreditHistory);
	}
	
	public LetterofcreditHistory findById(Integer id){
		return letterofcreditHistoryRepository.findById(id);
	}

	@Override
	public Integer countBySourceId(Integer id) {
		return letterofcreditHistoryRepository.countByLcId(id);
	}

	@Override
	public void save(BaseEntityHistory entryHistory) {
		letterofcreditHistoryRepository.save((LetterofcreditHistory) entryHistory);
	}

}
