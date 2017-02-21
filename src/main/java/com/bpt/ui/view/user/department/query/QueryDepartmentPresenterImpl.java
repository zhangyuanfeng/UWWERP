package com.bpt.ui.view.user.department.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyDepartment;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.util.KeyDecodeUtil;

@Component
@Scope("prototype")
public class QueryDepartmentPresenterImpl implements QueryDepartmentPresenter {

	@Autowired
	private CompanyDepartmentService departmentService;

	private QueryDepartmentView departmentView;

	public List<CompanyDepartment> findAll() {
		return departmentService.findAll();
	}

	public void queryByCondition(String condition) {
		if (condition.isEmpty()) {//判断查询条件是否为空，为空则全查
			departmentView.setDepartmentList(departmentService.findAll());
		} else {
			departmentView.setDepartmentList(departmentService.queryByCondition(KeyDecodeUtil.decode(condition)));
		}
	}

	public QueryDepartmentPresenterImpl(QueryDepartmentView departmentView) {
		this.departmentView = departmentView;
	}
}
