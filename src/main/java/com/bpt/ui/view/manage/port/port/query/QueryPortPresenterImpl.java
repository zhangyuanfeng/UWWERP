package com.bpt.ui.view.manage.port.port.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Port;
import com.bpt.service.PortService;

@Component
@Scope("prototype")
public class QueryPortPresenterImpl implements QueryPortPresenter {

	@Autowired
	private PortService portService;

	private QueryPortSheet queryPortSheet;

	public List<Port> findAll() {
		return portService.findAll();
	}

	public void queryByCondition(String condition) {
		if (condition.isEmpty()) {//判断查询条件是否为空，为空则全查
			queryPortSheet.setPortList(portService.findAll());
		} else {
			queryPortSheet.setPortList(portService.queryByCondition(condition));
		}
	}

	public QueryPortPresenterImpl(QueryPortSheet queryPortSheet) {
		this.queryPortSheet = queryPortSheet;
	}
}
