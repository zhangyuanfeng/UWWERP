package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.repository.LetterofcreditHistoryRepository;

@Service
public class LetterofcreditHistoryService {

	@Autowired
	private LetterofcreditHistoryRepository letterofcreditHistRepository;

	public LetterofcreditHist save(LetterofcreditHist letterofcreditHistory) {
		return letterofcreditHistRepository.save(letterofcreditHistory);
	}

	public LetterofcreditHist findById(Integer id) {
		return letterofcreditHistRepository.findById(id);
	}

	public int countBySourceId(Integer id) {
		return letterofcreditHistRepository.countByLcId(id);
	}
	
	public LetterofcreditHist findByLcAndMaxVersion(Letterofcredit letterofcredit){
		return letterofcreditHistRepository.findByLcAndMaxVersion(letterofcredit);
		
	}

}
