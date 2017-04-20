package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractResourcePriceAmend;
import com.bpt.repository.ContractResourcePriceAmendRepository;

/**
 * 
 * @author zhangxiuzhi
 *
 */
@Service
public class ContractResourcePriceAmendService {
	
	@Autowired
	private ResourcePriceQpAmendService resourcePriceQpAmendService;
	
	@Autowired
	private ContractResourcePriceAmendRepository contractResourcePriceAmendRepository;
	
	public ContractResourcePriceAmend save(ContractResourcePriceAmend contractResourcePriceAmend){
		return contractResourcePriceAmendRepository.saveAndFlush(contractResourcePriceAmend);
	}
	
	public List<ContractResourcePriceAmend> save(Iterable<ContractResourcePriceAmend> entities){
		return contractResourcePriceAmendRepository.save(entities);
	}

	public ContractResourcePriceAmend findOne(int id){
		return contractResourcePriceAmendRepository.findOne(id);
	}
	
	public void delete(int id){
		contractResourcePriceAmendRepository.delete(id);
	}
	

	public void deleteByResourceId(int resourceId){
		resourcePriceQpAmendService.deleteByResourceId(resourceId);
		contractResourcePriceAmendRepository.deleteByResourceId(resourceId);
	}
	
	public List<ContractResourcePriceAmend> findByResourceIdType(int resourceId,int priceType){
		return contractResourcePriceAmendRepository.findByResourceIdType(resourceId,priceType);
	}
	
	public List<ContractResourcePriceAmend> findByResourceId(int resourceId){
		return contractResourcePriceAmendRepository.findByResourceId(resourceId);
	}
}
