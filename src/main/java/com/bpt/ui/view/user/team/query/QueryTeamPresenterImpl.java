package com.bpt.ui.view.user.team.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyTeam;
import com.bpt.service.CompanyTeamService;
import com.bpt.util.KeyDecodeUtil;

@Component
@Scope("prototype")
public class QueryTeamPresenterImpl implements QueryTeamPresenter {

	@Autowired
	private CompanyTeamService teamService;

	private QueryTeamView teamView;

	public List<CompanyTeam> findAll() {
		return teamService.findAll();
	}

	public void queryByCondition(String condition) {
		if (condition.isEmpty()) {//判断查询条件是否为空，为空则全查
			teamView.setTeamList(teamService.findAll());
		} else {
			teamView.setTeamList(teamService.queryByCondition(KeyDecodeUtil.decode(condition)));
		}
	}

	public QueryTeamPresenterImpl(QueryTeamView teamView) {
		this.teamView = teamView;
	}
}
