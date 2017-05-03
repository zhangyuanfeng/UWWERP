package com.bpt.ui.view.manage.price;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ManageView;
import com.bpt.ui.view.manage.price.query.QueryPriceSheetImpl;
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
@SpringView(name = PriceManageView.PRICE_MANAGE_VIEW)
public class PriceManageView extends CustomComponent implements BaseView {
	
	public final static String PRICE_MANAGE_VIEW = "priceManageView";
	private TabSheet tabSheet;
	
    public PriceManageView(@Autowired ApplicationContext context){
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("erp-tabs2");
	
		setCompositionRoot(tabSheet);
		
		QueryPriceSheetImpl priceSheet=context.getBean(QueryPriceSheetImpl.class);
		tabSheet.addTab(priceSheet);
	
    }
	
    public void  refresh(){
    	PriceRefresh priceRefresh =(PriceRefresh) tabSheet.getSelectedTab();
    	priceRefresh.refresh();
    }
    
    
	@Override
	public void enter(ViewChangeEvent event) {
				
	}

	@Override
	public String getPathName() {
		return StringConstants.PRICE;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.MONEY;
	}

	@Override
	public String getViewName() {
		return PRICE_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ManageView.MANAGE_VIEW;
	}

	
	
}
