package com.bpt.activiti.listener;

import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyTeam;
import com.bpt.service.CompanyTeamService;

/**
 * 指定组任务办理人
 * 
 * @author ZHEN.L
 * 
 */

@Component
public class GetSelfCandidateListinerImpl implements TaskListener {

	private static final long serialVersionUID = -3323445775884905692L;

	@Autowired
	private CompanyTeamService companyTeamService;

	public void notify(DelegateTask delegateTask) {

		String value = (String) delegateTask.getVariable("costCenter");

		CompanyTeam team = companyTeamService.findByCostCenterCode(value);

		delegateTask.addCandidateGroup(team.getCostCenterCode() + "01");

		delegateTask.addCandidateGroup(team.getCostCenterCode() + "02");

		delegateTask.addCandidateGroup(team.getCostCenterCode() + "03");

	}

}