package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Company;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Loi;
import com.bpt.entity.LoiDetail;
import com.bpt.entity.Port;
import com.bpt.repository.LoiDetailRepository;

@Service
public class LoiDetailService {
	@Autowired
	private LoiDetailRepository loiDetailRepository;

	public List<LoiDetail> findAll() {
		return loiDetailRepository.findAll();
	}

	public List<LoiDetail> findByLoi(Loi loi) {
		return loiDetailRepository.findByLoi(loi);
	}
	
	public LoiDetail findById(Integer id) {
		return loiDetailRepository.findById(id);
	}
	
	public LoiDetail findByResourceAndDisportAndCounterparty(Loi loi, Contractresource resource, Port disport, Company counterparty) {
		return loiDetailRepository.findByLoiAndResourceAndDisportAndCounterparty(loi, resource, disport, counterparty);
	}

	public LoiDetail save(LoiDetail loiDetail) {
		LoiDetail tmp = 
				loiDetailRepository.findByLoiAndResourceAndDisportAndCounterparty(
						loiDetail.getLoi(), loiDetail.getResource(), loiDetail.getDisport(), loiDetail.getCounterparty());
		
		if (tmp != null)
			loiDetail.setId(tmp.getId());
			
		return loiDetailRepository.save(loiDetail);
	}
	
	public List<LoiDetail> save(List<LoiDetail> loiDetails) {
		List<LoiDetail> details = new ArrayList<LoiDetail>();
		
		if (ObjectUtils.isEmpty(loiDetails))
			return details;
		
		for (LoiDetail detail : loiDetails) {
			LoiDetail loiDetail = save(detail);
			
			if (loiDetail != null)
			details.add(loiDetail);
		}
		
		return details;
	}
	
	public void deleteByLoi(Loi loi) {
		loiDetailRepository.deleteByLoi(loi);
	}
}
