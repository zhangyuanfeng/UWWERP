package com.bpt.ui.view.manage.item;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.manage.item.item.query.QueryItemSheetImpl;
import com.bpt.ui.view.manage.item.itemGroup.query.QueryItemGroupSheetImpl;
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

	public ItemManageView(@Autowired ApplicationContext context) {
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("crm-tabs");
	
		setCompositionRoot(tabSheet);
		
		QueryItemGroupSheetImpl itemGroupSheet = context.getBean(QueryItemGroupSheetImpl.class);
		tabSheet.addTab(itemGroupSheet);

		QueryItemSheetImpl itemSheet = context.getBean(QueryItemSheetImpl.class);
		tabSheet.addTab(itemSheet);

	}
	
	public void refresh() {
		ItemRefresh districtRefresh = (ItemRefresh) tabSheet.getSelectedTab();
		districtRefresh.refresh();		
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

}
