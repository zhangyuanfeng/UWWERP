package com.bpt.ui.view.manage.team.team.query;

import com.bpt.entity.CompanyTeam;
import com.bpt.ui.view.manage.team.team.edit.EditTeamView;
import com.bpt.ui.view.manage.team.team.edit.EditTeamViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class TeamCard extends CustomComponent{
	
	private Integer teamId;
	
	public TeamCard(CompanyTeam team){
		this.teamId = team.getId();
        Panel panel=new Panel();
        panel.setHeight("150px");
        panel.setWidth("95%");
        panel.addStyleName("default-card");
        
		VerticalLayout mainlay=new VerticalLayout();
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		Label name=new Label(team.getName());
		name.addStyleName(ValoTheme.LABEL_HUGE);
		
		Label desc=new Label(team.getDepartment() == null ? "" : team.getDepartment().getCompany().getCompanyName());
		desc.addStyleName(ValoTheme.LABEL_LARGE);
		mainlay.addComponents(name,desc);
				
		panel.setContent(mainlay);
		panel.addClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(EditTeamViewImpl.EDITTEAM_VIEW);
				EditTeamView editView = (EditTeamView) UI.getCurrent().getNavigator()
						.getCurrentView();
				editView.init(teamId);				
			});
		
		setCompositionRoot(panel);
	}
}
