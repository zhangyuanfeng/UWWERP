package com.bpt.activiti.listener;

import org.activiti.engine.delegate.DelegateTask;  
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.el.FixedValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.service.CompanyTeamService;
import com.constant.StringConstants;  
  
/** 
 * 指定组任务办理人 
 *  
 * @author ZHEN.L 
 *  
 */  

@Component
public class GetCandidateListinerImpl implements TaskListener  {  
  
    private static final long serialVersionUID = -3323445775884905692L;  
    
    @Autowired
    private CompanyTeamService companyTeamService;
    
    @Autowired
    private CompanyDepartmentService companyDepartmentService;
    
    private FixedValue department;
    
    private FixedValue role;
    
    public void notify(DelegateTask delegateTask) { 
    	
    	String value = (String) delegateTask.getVariable("costCenter");
    	
    	CompanyTeam team = companyTeamService.findByCostCenterCode(value);
    	
    	CompanyDepartment departmentValue = companyDepartmentService.findByCompanyAndName(team.getDepartment().getCompany(),department.getValue(delegateTask).toString());
    	   	
        delegateTask.addCandidateGroup(departmentValue.getDepartmentCode()+role.getValue(delegateTask).toString());
    }

	public FixedValue getDepartment() {
		return department;
	}

	public void setDepartment(FixedValue department) {
		this.department = department;
	}

	public FixedValue getRole() {
		return role;
	}

	public void setRole(FixedValue role) {
		this.role = role;
	}  
  
    
}  