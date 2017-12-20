package com.bpt.activiti.listener;

import java.util.Date;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractAmend;
import com.bpt.service.ContractAmendService;
import com.bpt.service.ContractService;

/**
 * amend合同审批通过的类
 * @author zhangxiuzhi
 *
 */
@SuppressWarnings("serial")
@Component
public class AmendApproveListener implements ExecutionListener {

	@Autowired
	private ContractAmendService contractAmendService;
	@Autowired
	private ContractService contractService;
	
	@Override
	public void notify(DelegateExecution execution) throws Exception {
	
		String contractId = (String)execution.getVariable("eventId");
		
		if (contractId!=null){
			Contract contract = contractService.findById(new Integer(contractId));
			ContractAmend contractAmend  = contractAmendService.findLatestAmend(new Integer(contractId));
			if(contractAmend!=null && contract!=null){
				contract.setStatusId(contractAmend.getStatusId());
				contract.setUpdateTime(new Date());
				contractService.save(contract);
			}
		}
	}



}
