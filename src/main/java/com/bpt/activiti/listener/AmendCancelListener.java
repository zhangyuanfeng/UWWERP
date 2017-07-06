package com.bpt.activiti.listener;

import java.util.List;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractAmend;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractResourcePriceAmend;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.ResourcePriceQpAmend;
import com.bpt.service.ContractAmendService;
import com.bpt.service.ContractCostPriceDetailService;
import com.bpt.service.ContractResourcePriceAmendService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceAmendService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.service.ResourcePriceQpAmendService;

/**
 * amend合同审批流程 取消后的处理
 * 
 * @author zhangxiuzhi
 *
 */
@Component
public class AmendCancelListener implements ExecutionListener {

	// amend的操作服务类
	@Autowired
	private ContractAmendService contractAmendService;

	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractresourceAmendService contractresourceAmendService;

	@Autowired
	private ContractResourcePriceAmendService contractResourcePriceAmendService;

	@Autowired
	private ResourcePriceQpAmendService resourcePriceQpAmendService;

	@Autowired
	private ContractService contractService;

	@Autowired
	private ContractCostPriceDetailService contractCostPriceDetailService;

	@Autowired
	private ContractresourcePriceService contractresourcePriceService;

	@Autowired
	private ResourcePriceQPService resourcePriceQPService;
	
	@Override
	public void notify(DelegateExecution execution) throws Exception {

		String contractId = (String) execution.getVariable("eventId");
		if (contractId != null) {
			Contract contract = contractService.findById(new Integer(contractId));
			ContractAmend amendContract = contractAmendService.findLatestAmend(new Integer(contractId));
			if (contract != null && amendContract != null) {
				BeanUtils.copyProperties(amendContract, contract);
				contract.setId(new Integer(contractId));
				contractService.save(contract);
				
				// 删除amend表中的所有的信息
				List<Contractresource> resources = this.contractresourceService.findByContract(contract);
				List<ContractresourceAmend> resourceAmends = this.contractresourceAmendService.findByContractId(amendContract);
				
				// 覆盖资源价格 价格QP信息
				for (ContractresourceAmend resourceAmend : resourceAmends) {
					Contractresource resource = contractresourceService.findByResourceRef(resourceAmend.getResourceRef());
					if(resource!=null){
						Integer resourceId = resource.getId();
						BeanUtils.copyProperties(resourceAmend, resource);
						resource.setContract(contract);
						resource.setId(resourceId);
						contractresourceService.save(resource);
					}else{
						resource = new Contractresource();
						BeanUtils.copyProperties(resourceAmend, resource);
						resource.setId(null);
						resource.setContract(contract);
						contractresourceService.save(resource);
					}
					
					List<ContractResourcePriceAmend> amendPrices = this.contractResourcePriceAmendService.findByResourceId(resourceAmend.getId());
					List<ContractResourcePrice> prices = this.contractresourcePriceService.findByContractRresource(resource);
					for (ContractResourcePrice price : prices) {
						
						this.resourcePriceQPService.deleteByContractResourcePrice(price);
						this.contractCostPriceDetailService.deleteByResourcePrice(price);
						this.contractresourcePriceService.delete(price);
					}
					
					for (ContractResourcePriceAmend amendPrice : amendPrices) {
						ContractResourcePrice contractResourcePrice = new ContractResourcePrice();
						BeanUtils.copyProperties(amendPrice, contractResourcePrice);
						contractResourcePrice.setId(null);
						contractResourcePrice.setContractResource(resource);
						contractresourcePriceService.save(contractResourcePrice);	
						
						List<ResourcePriceQpAmend> amendQpPrices = this.resourcePriceQpAmendService.findByPriceId(amendPrice.getId());
						for(ResourcePriceQpAmend resourcePriceQpAmend:amendQpPrices){
							ResourcePriceQp resourcePriceQp = new ResourcePriceQp();
							BeanUtils.copyProperties(resourcePriceQpAmend, resourcePriceQp);
							resourcePriceQp.setId(null);
							resourcePriceQp.setContractResourcePrice(contractResourcePrice);
							resourcePriceQPService.save(resourcePriceQp);
						}
						this.resourcePriceQpAmendService.delete(amendQpPrices);
					}
					this.contractResourcePriceAmendService.deleteByResourceId(resourceAmend.getId());
					contractresourceAmendService.delete(resourceAmend.getId());
				}
				
				contractAmendService.delete(amendContract.getId());
			}

		}
	}

}
