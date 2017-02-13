package com.bpt.ui.view.manage.team;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.manage.team.team.query.QueryTeamSheetImpl;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = TeamManageView.TEAM_MANAGE_VIEW)
public class TeamManageView extends CustomComponent implements View {

	public final static String TEAM_MANAGE_VIEW = "teamManageView";
	private TabSheet tabSheet;

	public TeamManageView(@Autowired ApplicationContext context) {
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("crm-tabs");
	
		setCompositionRoot(tabSheet);
		
		QueryTeamSheetImpl shipSheet = context.getBean(QueryTeamSheetImpl.class);
		tabSheet.addTab(shipSheet);

	}
	
	public void refresh() {
		TeamRefresh shipRefresh = (TeamRefresh) tabSheet.getSelectedTab();
		shipRefresh.refresh();		
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}
}
