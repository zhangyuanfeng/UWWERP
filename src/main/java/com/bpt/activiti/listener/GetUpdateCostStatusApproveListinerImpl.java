package com.bpt.activiti.listener;

import java.util.ArrayList;  
import java.util.List;

import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;  
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.test.ActivitiRule;
import org.junit.Rule;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.ContractCost;
import com.bpt.entity.Item;
import com.bpt.service.ContractCostService;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;  
  
public class GetUpdateCostStatusApproveListinerImpl implements TaskListener  {  
  
    private static final long serialVersionUID = -3323445775884905692L;  
  
    @Autowired
	public ContractCostService contractCostService = new ContractCostService();
	
    public void notify(DelegateTask delegateTask) { 
    	
    	String costId = (String) delegateTask.getVariable("eventValue");
    	
    	ContractCost contractCost = contractCostService.findById(NumberUtils.parseInt(costId));
   
        if(contractCost !=null){
        	Item status = new Item();
        	status.setId(ItemConstants.ITEM_COST_CONFIRM);
        	contractCost.setStatus(status);
        	contractCostService.save(contractCost);
        }
    }  
  
}  