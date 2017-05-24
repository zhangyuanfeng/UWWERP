package com.bpt.service;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractAmend;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractResourcePriceAmend;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.ResourcePriceQpAmend;
import com.bpt.repository.ContractAmendRepository;

/**
 * amend 合同结果处理页面
 * @author zhangxiuzhi
 *
 */
@Service
public class ContractAmendService {

	@Autowired
	private ContractAmendRepository contractAmendRepository;
	
	@Autowired
	private ContractService contractService;

	@Autowired
	private ContractresourceService contractresourceService;
	
	@Autowired
	private ContractCostDetailService contractCostDetailService;
	
	@Autowired
	private ContractCostPriceDetailService contractCostPriceDetailService;
	
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	
	@Autowired
	private ResourcePriceQPService resourcePriceQPService;
	
	@Autowired
	private ContractresourceAmendService contractresourceAmendService;
	
	@Autowired
	private ContractResourcePriceAmendService contractResourcePriceAmendService;
	
	@Autowired
	private ResourcePriceQpAmendService resourcePriceQpAmendService;
	
	public ContractAmend save(ContractAmend contractAmend){
		ContractAmend tmp = contractAmendRepository.findOne(contractAmend.getId());
		return contractAmendRepository.save(contractAmend);
	}
	
	public ContractAmend findOne(int id){
		return contractAmendRepository.findOne(id);
	}

	public void delete(int id){
		contractAmendRepository.delete(id);
	}
	
	
	/**
	 * BE-342 amend以后 覆盖原有的合同
	 * @param contractId
	 */
	
	public boolean orverRideContract(int contractId){
			
		Contract contract = contractService.findById(contractId);

		ContractAmend contractAmend = this.findOne(contractId);
		if ( contractAmend == null){
			return false;
		}
			
		
		//删除原合同中所有的价格 价格QP信息
		
		List<Contractresource> list = this.contractresourceService.findByContract(contract);
		for (Contractresource resource:list){
			List<ContractResourcePrice> prices = this.contractresourcePriceService.findByContractRresource(resource);
			for (ContractResourcePrice price:prices){
				this.resourcePriceQPService.deleteByContractResourcePrice(price);
				this.contractCostDetailService.deleteByResourcePrice(price);
				this.contractCostPriceDetailService.deleteByResourcePrice(price);
				this.contractresourcePriceService.delete(price);
			}
		}
		
		
		//覆盖主合同信息
		BeanUtils.copyProperties(contractAmend, contract);
		this.contractService.save(contract);
		
		List<Contractresource> resources = this.contractresourceService.findByContract(contract);
		

		
		//	覆盖资源价格 价格QP信息
		for (Contractresource resource:resources){
			ContractresourceAmend amendResource = this.contractresourceAmendService.findOne(resource.getId());
			
			if (amendResource==null){
				continue;
			}
			
			BeanUtils.copyProperties(amendResource, resource);
			resource = this.contractresourceService.save(resource);
			
			List<ContractResourcePriceAmend> amendPrices = this.contractResourcePriceAmendService.findByResourceId(amendResource.getId());
			for (ContractResourcePriceAmend amendPrice:amendPrices){
				
				ContractResourcePrice price = new ContractResourcePrice();
				BeanUtils.copyProperties(amendPrice, price);
				price.setContractResource(resource);
				price.setId(null);
				price = this.contractresourcePriceService.save(price);
				
				List<ResourcePriceQpAmend> amendQpPrices = this.resourcePriceQpAmendService.findByPriceId(amendPrice.getId());
				
				for (ResourcePriceQpAmend amendPriceQp : amendQpPrices){
					ResourcePriceQp priceQp = new ResourcePriceQp();
					BeanUtils.copyProperties(amendPriceQp, priceQp);
					priceQp.setId(null);
					priceQp.setContractResourcePrice(price);
					this.resourcePriceQPService.save(priceQp );
				}
				
				this.resourcePriceQpAmendService.delete(amendQpPrices);
			}
			this.contractResourcePriceAmendService.deleteByResourceId(resource.getId());
			this.contractresourceAmendService.delete(resource.getId());	
		}

		this.delete(contract.getId());
		
		return true;		
	}
}
