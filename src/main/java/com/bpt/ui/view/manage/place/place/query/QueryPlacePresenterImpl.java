package com.bpt.ui.view.manage.place.place.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Place;
import com.bpt.service.PlaceService;
import com.bpt.util.KeyDecodeUtil;

@Component
@Scope("prototype")
public class QueryPlacePresenterImpl implements QueryPlacePresenter {

	@Autowired
	private PlaceService placeService;

	private QueryPlaceSheet queryPlaceSheet;

	public List<Place> findAll() {
		return placeService.findAll();
	}

	public void queryByCondition(String condition) {
		if (condition.isEmpty()) {//判断查询条件是否为空，为空则全查
			queryPlaceSheet.setPlaceList(placeService.findAll());
		} else {
			queryPlaceSheet.setPlaceList(placeService.queryByCondition(KeyDecodeUtil.decode(condition)));
		}
	}

	public QueryPlacePresenterImpl(QueryPlaceSheet queryPlaceSheet) {
		this.queryPlaceSheet = queryPlaceSheet;
	}
}
