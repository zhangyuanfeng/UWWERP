package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHistory;
import com.bpt.repository.LetterofcreditHistoryRepository;

@Service
public class LetterofcreditHistoryService {

	@Autowired
	private LetterofcreditHistoryRepository letterofcreditHistoryRepository;

	public LetterofcreditHistory save(LetterofcreditHistory letterofcreditHistory) {
		return letterofcreditHistoryRepository.save(letterofcreditHistory);
	}

	public LetterofcreditHistory findById(Integer id) {
		return letterofcreditHistoryRepository.findById(id);
	}

	public int countBySourceId(Integer id) {
		return letterofcreditHistoryRepository.countByLcId(id);
	}
	
	public LetterofcreditHistory findByLcAndMaxVersion(Letterofcredit letterofcredit){
		return letterofcreditHistoryRepository.findByLcAndMaxVersion(letterofcredit);
		
	}

}
