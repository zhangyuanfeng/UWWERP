package com.bpt.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLMapping;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.repository.BLMappingRepository;

@Service
public class BLMappingService {

	@Autowired
	private BLMappingRepository blMappingRepository;

	public BLMapping findById(Integer id) {
		return blMappingRepository.findById(id);
	}

	public List<Ladingbill> findBLByParent(Contractresource contractresource) {
		return blMappingRepository.findBLByParent(contractresource);
	}

	public BLMapping findByChildBL(Ladingbill ladingbill) {
		return blMappingRepository.findByChildBL(ladingbill);
	}

	public BigDecimal findParentUsedAmount(Contractresource contractresource) {
		return blMappingRepository.findParentUsedAmount(contractresource);
	}

	public void save(BLMapping blm) {
		blMappingRepository.save(blm);
	}

	public void delete(BLMapping blm) {
		blMappingRepository.delete(blm);
	}

	public List<Ladingbill> findByParentBL(Ladingbill ladingbill) {
		return blMappingRepository.findByParentBL(ladingbill);
	}
	
	public List<Ladingbill> findByParentBLId(Integer blid) {
		return blMappingRepository.findByParentBLId(blid);
	}


	public Ladingbill findParentByChildBL(Ladingbill ladingbill) {
		return blMappingRepository.findParentByChildBL(ladingbill);
	}
	
	public void deleteByChildBL(Ladingbill ladingbill) {
		blMappingRepository.deleteByChildBL(ladingbill);
	}
}
