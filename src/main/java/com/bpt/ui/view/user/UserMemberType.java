package com.bpt.ui.view.user;

import com.bpt.ui.view.user.company.query.QueryUserCompanyViewImpl;
import com.bpt.ui.view.user.department.query.QueryDepartmentViewImpl;
import com.bpt.ui.view.user.team.query.QueryTeamViewImpl;
import com.bpt.ui.view.user.user.query.QueryUserViewImpl;

public enum UserMemberType {

	USER_MANAGE("User", QueryUserViewImpl.USER_VIEW, "Manage User"),
	TEAM_MANAGE("Team",QueryTeamViewImpl.TEAM_VIEW, "Manage Team"),
	DEPARTMENT_MANAGE("Department", QueryDepartmentViewImpl.DEPARTMENT_VIEW, "Manage Department"),
	USER_COMPANY("Company", QueryUserCompanyViewImpl.USERCOMPANY_VIEW, "Manage Company");

	/**
	 * 模块
	 */
	private final String module;

	/**
	 * 视图名称
	 */
	private final String viewName;

	/**
	 * 描述
	 */
	private final String description;

	private UserMemberType(final String module, final String viewName, final String description) {
		this.module = module;
		this.viewName = viewName;
		this.description = description;
	}

	public String getModule() {
		return module;
	}


	public String getViewName() {
		return viewName;
	}

	public String getDescription() {
		return description;
	}

}
