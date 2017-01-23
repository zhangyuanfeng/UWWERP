package com.bpt.ui.view.manage.item;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.manage.item.itemByGroup.query.QueryItemByGroupSheetImpl;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ItemManageView.ITEM_MANAGE_VIEW)
public class ItemManageView extends CustomComponent implements View {

	public final static String ITEM_MANAGE_VIEW = "itemManageView";
	private TabSheet tabSheet;
	
	private QueryItemByGroupSheetImpl itemSheet;

	public ItemManageView(@Autowired ApplicationContext context) {
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("crm-tabs");
	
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
}
