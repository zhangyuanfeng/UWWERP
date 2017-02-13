package com.bpt.ui.view.manage.group;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.manage.group.group.query.QueryItemGroupSheetImpl;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = GroupManageView.GROUP_MANAGE_VIEW)
public class GroupManageView extends CustomComponent implements View {

	public final static String GROUP_MANAGE_VIEW = "groupManageView";
	private TabSheet tabSheet;

	public GroupManageView(@Autowired ApplicationContext context) {
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("crm-tabs");
	
		setCompositionRoot(tabSheet);
		
		QueryItemGroupSheetImpl itemGroupSheet = context.getBean(QueryItemGroupSheetImpl.class);
		tabSheet.addTab(itemGroupSheet);

//		QueryItemSheetImpl itemSheet = context.getBean(QueryItemSheetImpl.class);
//		tabSheet.addTab(itemSheet);

	}
	
	public void refresh() {
		GroupRefresh itemGroupRefresh = (GroupRefresh) tabSheet.getSelectedTab();
		itemGroupRefresh.refresh();		
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

}
