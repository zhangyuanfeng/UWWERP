package com.bpt.activiti.listener;

import java.util.List;

import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.UserMemeber;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.UserMemeberService;

@Component
public class GetTeamByCostCenterListinerImpl implements TaskListener {

	private static final long serialVersionUID = -3870356112124231089L;

	@Autowired
	private CompanyTeamService companyTeamService;

	@Autowired
	private UserMemeberService userMemeberService;

	@Override
	public void notify(DelegateTask delegateTask) {

		String value = (String) delegateTask.getVariable("costCenter");

		CompanyTeam team = companyTeamService.findByCostCenterCode(value);

		List<UserMemeber> userMemebers = userMemeberService.findByTeam(team);

		// 将Team中的所有成员作为该任务的候选人，这里不使用候选组的原因是，会动态的删除候选人
		for (UserMemeber userMemeber : userMemebers) {
			delegateTask.addCandidateUser(userMemeber.getUser().getUserid());
		}

	}
}
