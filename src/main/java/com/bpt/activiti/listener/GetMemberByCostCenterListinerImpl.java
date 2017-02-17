package com.bpt.activiti.listener;

import java.util.ArrayList;  
import java.util.List;

import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;  
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.test.ActivitiRule;
import org.junit.Rule;
import org.junit.Test;  
  
/** 
 * 指定组任务办理人 
 *  
 * @author ZHEN.L 
 *  
 */  
public class GetMemberByCostCenterListinerImpl implements TaskListener  {  
  
    private static final long serialVersionUID = -3323445775884905692L;  
  
//	@Rule
//	public ActivitiRule activitiRule = new ActivitiRule();
	
	@Test
    public void notify(DelegateTask delegateTask) { 
    	
    	String value = (String) delegateTask.getVariable("costCenter");
   
        delegateTask.addCandidateGroup(value+"01");
    }  
  
}  