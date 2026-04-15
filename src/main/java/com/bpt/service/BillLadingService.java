package com.bpt.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.repository.BillLadingRepository;
import com.bpt.util.StringUtils;

@Service
public class BillLadingService {

	@Autowired
	private BillLadingRepository billLadingRepository;
	
	@Autowired
	private ContractCostService contractCostService;

	public Ladingbill findById(Integer id) {
		return billLadingRepository.findById(id);
	}

	public Ladingbill findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return billLadingRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public List<Ladingbill> findByResource(Contractresource contractresource) {
		return billLadingRepository.findByResource(contractresource);
	}
	
	public List<Ladingbill> findByContract(Contract contract) {
		return billLadingRepository.findByContract(contract);
	}

	public Ladingbill findByResourceAndBlRef(Contractresource contractresource, String blRef) {
		if (contractresource == null || StringUtils.isTrimEmpty(blRef))
			return null;

		return billLadingRepository.findByResourceAndBlRef(contractresource, blRef);
	}

	public Ladingbill findByContractCost(ContractCost contractCost) {
		if (contractCost == null)
			return null;

		if (contractCost.getBl() != null)
			return contractCost.getBl();

		if (!StringUtils.isTrimEmpty(contractCost.getQuantityPeriodName())) {
			String[] str_blRef = contractCost.getQuantityPeriodName().split("\\|");
			if (str_blRef.length > 0) {
				return findByResourceAndBlRef(contractCost.getContractresource(), str_blRef[0]);
			}
		}

		return null;
	}

	public Ladingbill findByResourceCounterpartyResourceAndBlRef(Contractresource contractresource, String blRef) {
		return billLadingRepository.findByResourceCounterpartyResourceAndBlRef(contractresource.getId(), blRef);
	}

	public Ladingbill save(Ladingbill bl) {
		return billLadingRepository.save(bl);
	}

	public void delete(Ladingbill bl) {
		
		//contractCostService.deleteByBl(bl);
		
		billLadingRepository.delete(bl);
	}

	public BigDecimal getLoadTotalQty(Contractresource contractresource) {
		List<Ladingbill> blList = findByResource(contractresource);
		BigDecimal totalAmount = new BigDecimal(0);
		for(Ladingbill bl:blList){
			totalAmount = totalAmount.add(bl.getWeight());
		}
		return totalAmount;
	}
}
