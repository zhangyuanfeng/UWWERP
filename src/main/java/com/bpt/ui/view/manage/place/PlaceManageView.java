package com.bpt.ui.view.manage.place;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.manage.Place.Place.query.QueryPlaceSheetImpl;
import com.bpt.ui.view.manage.Place.PlaceGroup.query.QueryPlaceGroupSheetImpl;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PlaceManageView.PLACE_MANAGE_VIEW)
public class PlaceManageView extends CustomComponent implements View {

	public final static String PLACE_MANAGE_VIEW = "placeManageView";
	private TabSheet tabSheet;

	public PlaceManageView(@Autowired ApplicationContext context) {
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("crm-tabs");
	
		setCompositionRoot(tabSheet);
		
		QueryPlaceSheetImpl placeSheet = context.getBean(QueryPlaceSheetImpl.class);
		tabSheet.addTab(placeSheet);

	}
	
	public void refresh() {
		PlaceRefresh districtRefresh = (PlaceRefresh) tabSheet.getSelectedTab();
		districtRefresh.refresh();		
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

}
