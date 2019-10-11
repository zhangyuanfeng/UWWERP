package com.bpt.service;

import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.LcResourceHistMapping;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.repository.LetterofcreditHistRepository;

@Service
public class LetterofcreditHistoryService {

	@Autowired
	private LetterofcreditHistRepository letterofcreditHistRepository;
	@Autowired
	private LCService lcService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private LCResourceHistService lcResourceHistService;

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
	
	public boolean orverRideContract(int lcId) {
		Letterofcredit lc = lcService.findById(lcId);
		LetterofcreditHist lchistory = letterofcreditHistRepository.findByLcAndMaxVersion(lc);
		
		lc.paste(lchistory);
		
		lcService.save(lc);
		
		List<LcResourceHistMapping> LcOldResourceMappingList = lcResourceHistService.findByLetterofcreditHist(lchistory);
		
		List<LcResourceMapping> LcResourceMappingList = new Vector();
		
		for(LcResourceHistMapping lcResourceHist:LcOldResourceMappingList) {
			LcResourceMapping lcResourceMapping = new LcResourceMapping();
			lcResourceMapping.paste(lcResourceHist);
			
			LcResourceMappingList.add(lcResourceMapping);
		}
		
		lcResourceService.deleteByLetterofcredit(lc);
		lcResourceService.save(LcResourceMappingList);
		
		return true;
	}

}
