package com.bpt.activiti.listener;

import java.util.ArrayList;  
import java.util.List;

import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;  
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.el.FixedValue;
import org.activiti.engine.test.ActivitiRule;
import org.junit.Rule;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;  
  
public class UpdateStatusListinerImpl implements TaskListener  {  
  
    private static final long serialVersionUID = -3323445775884905692L;  
  
    @Autowired
	public ContractCostService contractCostService;
    
    @Autowired
	public ContractPaymentService contractPaymentService;
    
    @Autowired
	public ContractInvoiceService contractInvoiceService;
    
    @Autowired
	public ContractService contractService;
    
    @Autowired
	public ContractStatusService contractStatusService;
    
    @Autowired
	public ItemService itemService;
    
    private FixedValue statusUpdate;
	
    public void notify(DelegateTask delegateTask) { 
    	
    	String costId = (String) delegateTask.getVariable("eventValue");
    	
    	String costType = (String) delegateTask.getVariable("eventType");
    	
    	if(costType.equals("Cost")){
    		
	    	ContractCost contractCost = contractCostService.findById(NumberUtils.parseInt(costId));
	   
	        if(contractCost !=null){
	        	ItemGroup statusGroup = new ItemGroup();
	        	statusGroup.setId(ItemConstants.GROUP_COST_STATUS);
	        	Item status = itemService.findByItemGroupAndName(statusGroup, statusUpdate.getValue(delegateTask).toString());
	        	if(status!=null){
		        	contractCost.setStatus(status);
		        	contractCostService.save(contractCost);
	        	}
	        }
    	}
    	
    	if(costType.equals("Payment")){
    		
	    	ContractPayment contractPayment = contractPaymentService.findById(NumberUtils.parseInt(costId));
	   
	        if(contractPayment !=null){
	        	ItemGroup statusGroup = new ItemGroup();
	        	statusGroup.setId(ItemConstants.GROUP_PAYMENT_STATUS);
	        	Item status = itemService.findByItemGroupAndName(statusGroup, statusUpdate.getValue(delegateTask).toString());
	        	if(status!=null){
	        		contractPayment.setPaymentStatus(status);
	        		contractPaymentService.save(contractPayment);
	        	}
	        }
    	}
    	
    	if(costType.equals("Invoice")){
    		
	    	ContractInvoice contractInvoice = contractInvoiceService.findById(NumberUtils.parseInt(costId));
	   
	        if(contractInvoice !=null){
	        	ItemGroup statusGroup = new ItemGroup();
	        	statusGroup.setId(ItemConstants.GROUP_INVOICE_STATUS);
	        	Item status = itemService.findByItemGroupAndName(statusGroup, statusUpdate.getValue(delegateTask).toString());
	        	if(status!=null){
	        		contractInvoice.setInvoiceStatusId(status);
	        		contractInvoiceService.save(contractInvoice);
	        	}
	        }
    	}
    	
    	if(costType.equals("Contract")){
    		
	    	Contract contract = contractService.findById(NumberUtils.parseInt(costId));
	   
	        if(contract !=null){
	        	ContractStatus status = contractStatusService.findByName(statusUpdate.getValue(delegateTask).toString());
	        	if(status!=null){
	        		contract.setStatusId(status);
		        	contractService.save(contract);
	        	}
	        }
    	}
    }

	public FixedValue getStatusUpdate() {
		return statusUpdate;
	}

	public void setStatusUpdate(FixedValue statusUpdate) {
		this.statusUpdate = statusUpdate;
	}  
  
    
}  