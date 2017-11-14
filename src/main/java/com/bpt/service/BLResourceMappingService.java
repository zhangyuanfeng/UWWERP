package com.bpt.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.repository.BLResourceMappingRepository;

@Service
public class BLResourceMappingService {

	@Autowired
	private BLResourceMappingRepository blResourceMappingRepository;

	public BLResourceMapping findById(Integer id) {
		return blResourceMappingRepository.findById(id);
	}

	public BLResourceMapping findByLadingbill(Ladingbill bl) {
		return blResourceMappingRepository.findByBl(bl);
	}

	public List<Ladingbill> findBLByResource(Contractresource contractresource) {
		return blResourceMappingRepository.findBLByContractResource(contractresource);
	}

	public void save(BLResourceMapping blm) {
		blResourceMappingRepository.save(blm);
	}

	public void delete(BLResourceMapping blm) {
		blResourceMappingRepository.delete(blm);
	}
	
	public void deleteByContractResource(Contractresource contractresource) {
		blResourceMappingRepository.deleteByContractResource(contractresource);
	}

	public BigDecimal getLoadTotalQty(Contractresource contractresource) {
		return blResourceMappingRepository.getLoadTotalQty(contractresource);
	}

	public List<BLResourceMapping> findByContractResource(Contractresource contractresource) {
		return blResourceMappingRepository.findByContractResource(contractresource);
	}
	
	public List<BLResourceMapping> findByContract(Contract contract) {
		return blResourceMappingRepository.findByContract(contract);
	}

	public List<Ladingbill> findBLByContract(Contract contract) {
		return blResourceMappingRepository.findBLByContract(contract);
	}

	public Integer countBLByContract(Contract contract) {
		return blResourceMappingRepository.countBLByContract(contract);
	}

	public List<Ladingbill> findBLByContractResourceAndBLRef(Contractresource contractresource, String BLRef) {
		return blResourceMappingRepository.findBLByContractResourceAndBLRef(contractresource, BLRef);
	}
}
