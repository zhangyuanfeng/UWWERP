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
import com.bpt.service.ContractResourcePriceAmendService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceAmendService;
import com.bpt.service.ContractresourceService;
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

	@Override
	public void notify(DelegateExecution execution) throws Exception {

		String contractId = (String) execution.getVariable("eventId");
		if (contractId != null) {
			Contract contract = contractService.findById(new Integer(contractId));
			ContractAmend amendContract = contractAmendService.findOne(new Integer(contractId));
			if (contract != null && amendContract != null) {
				contract.setStatusId(amendContract.getStatusId());
				contractService.save(contract);
				// 删除amend表中的所有的信息
				List<Contractresource> resources = this.contractresourceService.findByContract(contract);

				// 覆盖资源价格 价格QP信息
				for (Contractresource resource : resources) {
					ContractresourceAmend amendResource = this.contractresourceAmendService.findOne(resource.getId());
					if (amendResource == null) {
						continue;
					}
					BeanUtils.copyProperties(amendResource, resource);
					resource = this.contractresourceService.save(resource);
					List<ContractResourcePriceAmend> amendPrices = this.contractResourcePriceAmendService.findByResourceId(amendResource.getId());
					for (ContractResourcePriceAmend amendPrice : amendPrices) {
						List<ResourcePriceQpAmend> amendQpPrices = this.resourcePriceQpAmendService.findByPriceId(amendPrice.getId());
						this.resourcePriceQpAmendService.delete(amendQpPrices);
					}
					this.contractResourcePriceAmendService.deleteByResourceId(resource.getId());
					this.contractresourceAmendService.delete(resource.getId());

				}
				contractAmendService.delete(amendContract.getId());
			}

		}
	}

}
