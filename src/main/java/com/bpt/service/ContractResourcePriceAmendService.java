package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractResourcePriceAmend;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.entity.Item;
import com.bpt.repository.ContractResourcePriceAmendRepository;
import com.bpt.repository.ResourcePriceQpAmendRepository;

/**
 * 
 * @author zhangxiuzhi
 *
 */
@Service
public class ContractResourcePriceAmendService {
	
	@Autowired
	private ResourcePriceQpAmendRepository resourcePriceQpAmendRepository;
	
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
		resourcePriceQpAmendRepository.deleteByResourceId(resourceId);
		contractResourcePriceAmendRepository.deleteByResourceId(resourceId);
	}
	
	public List<ContractResourcePriceAmend> findByResourceIdType(int resourceId,int priceType){
		return contractResourcePriceAmendRepository.findByResourceIdType(resourceId,priceType);
	}
	
	public List<ContractResourcePriceAmend> findByResourceId(int resourceId){
		return contractResourcePriceAmendRepository.findByResourceId(resourceId);
	}
	
	public List<ContractResourcePriceAmend> findByContractResourceAmendAndPriceType(ContractresourceAmend resourceAmend, Item priceType) {
		List<ContractResourcePriceAmend> list = 
				contractResourcePriceAmendRepository.findByContractResourceAmendAndPriceType(resourceAmend, priceType);
		// 取资源单价格数据时 直接把对应的qp信息也取出 方便显示
		for (ContractResourcePriceAmend price : list) {
			price.addResourcePriceQpAmend(resourcePriceQpAmendRepository.findByPriceId(price.getId()));
		}
		return list;

	}
}
