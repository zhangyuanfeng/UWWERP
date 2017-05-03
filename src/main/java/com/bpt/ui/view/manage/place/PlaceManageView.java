package com.bpt.ui.view.manage.place;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ManageView;
import com.bpt.ui.view.manage.place.city.query.QueryCitySheetImpl;
import com.bpt.ui.view.manage.place.country.query.QueryCountrySheetImpl;
import com.bpt.ui.view.manage.place.place.query.QueryPlaceSheetImpl;
import com.bpt.ui.view.manage.place.province.query.QueryProvinceSheetImpl;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PlaceManageView.PLACE_MANAGE_VIEW)
public class PlaceManageView extends CustomComponent implements BaseView {

	public final static String PLACE_MANAGE_VIEW = "placeManageView";
	private TabSheet tabSheet;

	public PlaceManageView(@Autowired ApplicationContext context) {
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("erp-tabs2");
	
		setCompositionRoot(tabSheet);
		
		QueryPlaceSheetImpl placeSheet = context.getBean(QueryPlaceSheetImpl.class);
		tabSheet.addTab(placeSheet);
		
		QueryCitySheetImpl citySheet = context.getBean(QueryCitySheetImpl.class);
		tabSheet.addTab(citySheet);
		
		QueryProvinceSheetImpl provinceSheet = context.getBean(QueryProvinceSheetImpl.class);
		tabSheet.addTab(provinceSheet);

		QueryCountrySheetImpl countrySheet = context.getBean(QueryCountrySheetImpl.class);
		tabSheet.addTab(countrySheet);
	}
	
	public void refresh() {
		PlaceRefresh districtRefresh = (PlaceRefresh) tabSheet.getSelectedTab();
		districtRefresh.refresh();		
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.Place;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.MAP_MARKER;
	}

	@Override
	public String getViewName() {
		return PLACE_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ManageView.MANAGE_VIEW;
	}

}
