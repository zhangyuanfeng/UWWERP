package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.LetterofcreditHist;
import com.bpt.repository.LetterofcreditHistRepository;

@Service
public class LetterofcreditHistoryService {

	@Autowired
	private LetterofcreditHistRepository letterofcreditHistRepository;

	public LetterofcreditHist save(LetterofcreditHist letterofcreditHist) {
		return letterofcreditHistRepository.save(letterofcreditHist);
	}

	public LetterofcreditHist findById(Integer id) {
		return letterofcreditHistRepository.findById(id);
	}

	public int countBySourceId(Integer id) {
		return letterofcreditHistRepository.countByLcId(id);
	}

}
