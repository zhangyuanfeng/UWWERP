package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.LcResourceHistMapping;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.repository.LCResourceHistRepository;

@Service
public class LCResourceHistService {

	@Autowired
	private LCResourceHistRepository lcResourceHistRepository;

	public LcResourceHistMapping findById(Integer id) {
		return lcResourceHistRepository.findById(id);
	}

	public List<LcResourceHistMapping> findByLetterofcreditHist(LetterofcreditHist lcHist) {
		return lcResourceHistRepository.findByLetterofcreditHist(lcHist);
	}

	public LcResourceHistMapping save(LcResourceHistMapping lc) {
		return lcResourceHistRepository.save(lc);
	}

	public void delete(LcResourceHistMapping lc) {
		lcResourceHistRepository.delete(lc);
	}

}
