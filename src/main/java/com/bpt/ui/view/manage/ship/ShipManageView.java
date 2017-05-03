package com.bpt.ui.view.manage.ship;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ManageView;
import com.bpt.ui.view.manage.ship.ship.query.QueryShipSheetImpl;
import com.constant.StringConstants;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ShipManageView.SHIP_MANAGE_VIEW)
public class ShipManageView extends CustomComponent implements BaseView {

	public final static String SHIP_MANAGE_VIEW = "shipManageView";
	private TabSheet tabSheet;

	public ShipManageView(@Autowired ApplicationContext context) {
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("erp-tabs2");
	
		setCompositionRoot(tabSheet);
		
		QueryShipSheetImpl shipSheet = context.getBean(QueryShipSheetImpl.class);
		tabSheet.addTab(shipSheet);

	}
	
	public void refresh() {
		ShipRefresh shipRefresh = (ShipRefresh) tabSheet.getSelectedTab();
		shipRefresh.refresh();		
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.Ship;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.SHIP;
	}

	@Override
	public String getViewName() {
		return SHIP_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ManageView.MANAGE_VIEW;
	}

}
