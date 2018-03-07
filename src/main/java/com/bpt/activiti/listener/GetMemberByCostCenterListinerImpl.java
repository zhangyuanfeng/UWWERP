
package com.bpt.activiti.listener;

import org.activiti.engine.delegate.DelegateTask;  
import org.activiti.engine.delegate.TaskListener;  
  
/** 
 * 指定组任务办理人 
 *  
 * @author ZHEN.L 
 *  
 */  
public class GetMemberByCostCenterListinerImpl implements TaskListener  {  
  
    private static final long serialVersionUID = -3323445775884905692L;  
  
    public void notify(DelegateTask delegateTask) { 
    	
    	String value = (String) delegateTask.getVariable("costCenter");
   
        delegateTask.addCandidateGroup(value+"01");
    }  
  
}  