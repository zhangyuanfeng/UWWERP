package com.bpt.ui.view.manage.item.item;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.item.ItemManageView;
import com.bpt.ui.view.manage.item.item.query.QueryItemByGroupSheetImpl;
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
@SpringView(name = ItemView.ITEM_VIEW)
public class ItemView extends CustomComponent implements BaseView {

	public final static String ITEM_VIEW = "itemView";
	private TabSheet tabSheet;
	
	private QueryItemByGroupSheetImpl itemSheet;

	public ItemView(@Autowired ApplicationContext context) {
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("erp-tabs2");
	
		setCompositionRoot(tabSheet);
		
		itemSheet = context.getBean(QueryItemByGroupSheetImpl.class);
		tabSheet.addTab(itemSheet);
	}
	
	public void refresh() {
		ItemRefresh itemRefresh = (ItemRefresh) tabSheet.getSelectedTab();
		itemRefresh.refresh();		
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	public void setItemGroupId(int itemGroupId) {
		itemSheet.initItemGroup(itemGroupId);
	}
	
	public void setCaption(String caption) {
		itemSheet.setCaption(caption);
	}

	@Override
	public String getPathName() {
		return StringConstants.Item_List;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return ITEM_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ItemManageView.MANAGE_ITEM;
	}
}
