package com.bpt.service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLMapping;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.repository.BLMappingRepository;
import com.bpt.repository.BLResourceMappingRepository;

@Service
public class BLResourceMappingService {

	@Autowired
	private BLResourceMappingRepository blResourceMappingRepository;

	@Autowired
	private BLMappingRepository blMappingRepository;

	public BLResourceMapping findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return blResourceMappingRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public BLResourceMapping findById(Integer id) {
		return blResourceMappingRepository.findById(id);
	}

	public BLResourceMapping findByLadingbill(Ladingbill bl) {
		return blResourceMappingRepository.findByBl(bl);
	}

	public List<Ladingbill> findBLByResource(Contractresource contractresource) {
		return blResourceMappingRepository.findBLByContractResource(contractresource);
	}

	public BLResourceMapping save(BLResourceMapping blm) {
		return blResourceMappingRepository.save(blm);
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
	
	public boolean findDiffBLDateByContract(Contract contract, Date date){
		List<Ladingbill> blList = blResourceMappingRepository.findDiffBLDateByContract(contract, date);
		
		if(blList.size()==0) {
			return false;
		}else {
			return true;
		}
	}
	
	public Date findBLDateByContract(Contract contract) {
		List<Ladingbill> blList =  blResourceMappingRepository.findBLByContract(contract);
		
		if(blList.size() > 0) {
			return blList.get(0).getIssueDate();
		}else {
			return new Date();
		}
	}

	public void cancelResource(Contractresource resource) {
		List<Ladingbill> blList = findBLByResource(resource);
		for (Ladingbill bl : blList) {
			// dislink child bl and parent bl
//			BLMapping blmap = blMappingRepository.findByChildBL(bl);
//			blMappingRepository.delete(blmap);
			
			blMappingRepository.deleteByChildBL(bl);
		}
	}
}
