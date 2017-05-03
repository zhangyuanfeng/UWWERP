package com.bpt.ui.view.manage.pricetemplate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ManageView;
import com.bpt.ui.view.manage.pricetemplate.query.QueryPriceTemplateSheetImpl;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PriceTemplateManageView.PRICETEMPLATE_MANAGE_VIEW)
public class PriceTemplateManageView extends CustomComponent implements BaseView,PriceTemplateRefresh{
	public final static String PRICETEMPLATE_MANAGE_VIEW = "priceTemplateManageView";
	private TabSheet tabSheet;
	private QueryPriceTemplateSheetImpl queryPriceTemplateSheetImpl;
	
	public PriceTemplateManageView(@Autowired ApplicationContext context){
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("erp-tabs2");
		
		queryPriceTemplateSheetImpl=context.getBean(QueryPriceTemplateSheetImpl.class);
		tabSheet.addTab(queryPriceTemplateSheetImpl);
		
		setCompositionRoot(tabSheet);
	}
	
	public void refresh() {
		PriceTemplateRefresh riceTemplateRefresh = (PriceTemplateRefresh) tabSheet.getSelectedTab();
		riceTemplateRefresh.refresh();		
	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub		
	}
	
	public QueryPriceTemplateSheetImpl getMainSheet(){
		return queryPriceTemplateSheetImpl;		
	}
	
	public void setMainSheet(QueryPriceTemplateSheetImpl queryPriceTemplateSheetImpl){
		this.queryPriceTemplateSheetImpl=queryPriceTemplateSheetImpl;		
	}

	@Override
	public String getPathName() {
		return StringConstants.Price_Template;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return PRICETEMPLATE_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ManageView.MANAGE_VIEW;
	}

}
