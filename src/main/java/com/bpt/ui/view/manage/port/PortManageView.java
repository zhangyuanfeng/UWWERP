package com.bpt.ui.view.manage.port;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ManageView;
import com.bpt.ui.view.manage.port.port.query.QueryPortSheetImpl;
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
@SpringView(name = PortManageView.PORT_MANAGE_VIEW)
public class PortManageView extends CustomComponent implements BaseView {

	public final static String PORT_MANAGE_VIEW = "portManageView";
	private TabSheet tabSheet;

	public PortManageView(@Autowired ApplicationContext context) {
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("erp-tabs2");
	
		setCompositionRoot(tabSheet);
		
		QueryPortSheetImpl portSheet = context.getBean(QueryPortSheetImpl.class);
		tabSheet.addTab(portSheet);

	}
	
	public void refresh() {
		PortRefresh portRefresh = (PortRefresh) tabSheet.getSelectedTab();
		portRefresh.refresh();		
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.Port;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return PORT_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ManageView.MANAGE_VIEW;
	}

}
