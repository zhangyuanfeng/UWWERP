package com.bpt.ui.view.manage.ship.ship.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Ship;
import com.bpt.service.ShipService;

@Component
@Scope("prototype")
public class QueryShipPresenterImpl implements QueryShipPresenter {

	@Autowired
	private ShipService shipService;

	private QueryShipSheet queryShipSheet;

	public List<Ship> findAll() {
		return shipService.findAll();
	}

	public void queryByCondition(String condition) {
		if (condition.isEmpty()) {//判断查询条件是否为空，为空则全查
			queryShipSheet.setShipList(shipService.findList());
		} else {
			queryShipSheet.setShipList(shipService.queryByCondition(condition));
		}
	}

	public QueryShipPresenterImpl(QueryShipSheet queryShipSheet) {
		this.queryShipSheet = queryShipSheet;
	}
}
