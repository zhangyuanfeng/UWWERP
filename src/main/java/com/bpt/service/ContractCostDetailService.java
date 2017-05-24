package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.repository.ContractCostDetailRepository;

@Service
public class ContractCostDetailService {

	@Autowired
	private ContractCostDetailRepository contractCostDetailRepository;
	
	public ContractCostDetail findById(Integer id) {
		return contractCostDetailRepository.findById(id);
	}
	
	public ContractCostDetail findByCostAndResourcePrice(ContractCost cost, ContractResourcePrice resourcePrice) {
		if (cost == null || cost.getId() == null
				|| resourcePrice == null || resourcePrice.getId() == null)
			return null;
		
		return contractCostDetailRepository.findByCostAndResourcePrice(cost, resourcePrice);
	}
	
	public void deleteByResourcePrice(ContractResourcePrice contractid){
		contractCostDetailRepository.deleteByResourcePrice(contractid);
	}
	
	public List<ContractCostDetail> findByCost(ContractCost cost) {
		if (cost == null || cost.getId() == null)
			return new ArrayList<ContractCostDetail>();
		
		return contractCostDetailRepository.findByCost(cost);
	}
	
	public ContractCostDetail save(ContractCostDetail contractCostDetail) {
		if (contractCostDetail == null
				|| contractCostDetail.getCost() == null || contractCostDetail.getCost().getId() == null
				|| contractCostDetail.getResourcePrice() == null || contractCostDetail.getResourcePrice().getId() == null)
			return null;
		
		ContractCostDetail tmp = 
				contractCostDetailRepository.findByCostAndResourcePrice(
						contractCostDetail.getCost(), contractCostDetail.getResourcePrice());
		
		if (tmp != null)
			contractCostDetail.setId(tmp.getId());
		
		return contractCostDetailRepository.save(contractCostDetail);
	}
	
	public List<ContractCostDetail> save(List<ContractCostDetail> list) {
		if (ObjectUtils.isEmpty(list))
			return new ArrayList<ContractCostDetail>();
		
		List<ContractCostDetail> details = new ArrayList<ContractCostDetail>();
		for (ContractCostDetail detail : list) {
			detail = save(detail);
			if (detail != null)
				details.add(save(detail));
		}
		
		return details;
	}
}
