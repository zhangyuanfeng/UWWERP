package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Company;
import com.bpt.entity.Contractresource;
import com.bpt.entity.LCMerginAdj;
import com.bpt.entity.LCRequest;
import com.bpt.entity.Letterofcredit;
import com.bpt.repository.LCRequestRepository;
import com.bpt.repository.LcMerginAdjRepository;

@Service
public class LCMerginAdjService {

	@Autowired
	private LcMerginAdjRepository lcMerginAdjRepository;

	public LCMerginAdj findById(Integer id) {
		return lcMerginAdjRepository.findById(id);
	}

	public LCMerginAdj save(LCMerginAdj entity){
		return lcMerginAdjRepository.save(entity);
	}
	
	public LCMerginAdj findByLC(Letterofcredit lc) {
		return lcMerginAdjRepository.findByLc(lc);
	}
	
	public LCMerginAdj findByWcBank(Company wcBank) {
		return lcMerginAdjRepository.findByWcBank(wcBank);
	}
}
