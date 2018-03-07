package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.repository.LetterofcreditHistRepository;

@Service
public class LetterofcreditHistoryService {

	@Autowired
	private LetterofcreditHistRepository letterofcreditHistRepository;

	public LetterofcreditHist save(LetterofcreditHist letterofcreditHistory) {
		return letterofcreditHistRepository.save(letterofcreditHistory);
	}

	public LetterofcreditHist findById(Integer id) {
		return letterofcreditHistRepository.findById(id);
	}
	
	public List<LetterofcreditHist> findByLcIdOrderById(Integer id) {
		return letterofcreditHistRepository.findByLcIdOrderById(id);
	}

	public int countBySourceId(Integer id) {
		return letterofcreditHistRepository.countByLcId(id);
	}
	
	public LetterofcreditHist findByLcAndMaxVersion(Letterofcredit letterofcredit){
		return letterofcreditHistRepository.findByLcAndMaxVersion(letterofcredit);
		
	}

}
