package com.bpt.service;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceHistMapping;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHistory;
import com.bpt.repository.LCResourceHistRepository;
import com.bpt.repository.LCResourceRepository;
import com.constant.ItemConstants;

@Service
public class LCResourceHistService {

	@Autowired
	private LCResourceHistRepository lcResourceHistRepository;

	public LcResourceHistMapping findById(Integer id) {
		return lcResourceHistRepository.findById(id);
	}

	public List<LcResourceHistMapping> findByLetterofcreditHist(LetterofcreditHistory lcHist) {
		return lcResourceHistRepository.findByLetterofcreditHist(lcHist);
	}

	public LcResourceHistMapping save(LcResourceHistMapping lc) {
		return lcResourceHistRepository.save(lc);
	}

	public void delete(LcResourceHistMapping lc) {
		lcResourceHistRepository.delete(lc);
	}

	
}
