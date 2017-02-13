package com.bpt.ui.view.manage.department;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.manage.department.department.query.QueryDepartmentSheetImpl;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = DepartmentManageView.DEPARTMENT_MANAGE_VIEW)
public class DepartmentManageView extends CustomComponent implements View {

	public final static String DEPARTMENT_MANAGE_VIEW = "departmentManageView";
	private TabSheet tabSheet;

	public DepartmentManageView(@Autowired ApplicationContext context) {
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("crm-tabs");
	
		setCompositionRoot(tabSheet);
		
		QueryDepartmentSheetImpl shipSheet = context.getBean(QueryDepartmentSheetImpl.class);
		tabSheet.addTab(shipSheet);

	}
	
	public void refresh() {
		DepartmentRefresh shipRefresh = (DepartmentRefresh) tabSheet.getSelectedTab();
		shipRefresh.refresh();		
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}
}
