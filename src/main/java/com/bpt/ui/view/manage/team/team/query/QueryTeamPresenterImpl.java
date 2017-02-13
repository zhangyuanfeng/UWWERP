package com.bpt.ui.view.manage.team.team.query;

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

	private QueryTeamSheet querySheet;

	public List<CompanyTeam> findAll() {
		return teamService.findAll();
	}

	public void queryByCondition(String condition) {
		if (condition.isEmpty()) {//判断查询条件是否为空，为空则全查
			querySheet.setTeamList(teamService.findAll());
		} else {
			querySheet.setTeamList(teamService.queryByCondition(KeyDecodeUtil.decode(condition)));
		}
	}

	public QueryTeamPresenterImpl(QueryTeamSheet querySheet) {
		this.querySheet = querySheet;
	}
}
