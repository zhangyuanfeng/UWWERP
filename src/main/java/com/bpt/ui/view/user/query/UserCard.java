package com.bpt.ui.view.user.query;

import com.bpt.entity.User;
import com.bpt.ui.view.user.edit.info.UserInfoView;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class UserCard extends CustomComponent{
	
	private Integer userId;
	
	public UserCard(User user){
		this.userId = user.getId();
        Panel panel=new Panel();
        panel.setHeight("150px");
        panel.setWidth("95%");
        panel.addStyleName("default-card");
        
		VerticalLayout mainlay=new VerticalLayout();
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		Label name=new Label(user.getUserid());
		name.addStyleName(ValoTheme.LABEL_HUGE);
		
		StringBuffer description = new StringBuffer();
		description.append(user.getFirstname() == null ? "" : user.getFirstname());
		
		if (user.getLastname() != null) {
			description.append(description.toString().equals("") ? "" : " ")
				.append(user.getLastname());
		}
		
		if (user.getRole() != null) {
			description.append(description.toString().equals("") ? "" : " / ")
				.append(user.getRole().getName() == null ? "" : user.getRole().getName());
		}
		
		Label desc=new Label(description.toString());
		desc.addStyleName(ValoTheme.LABEL_LARGE);
		mainlay.addComponents(name,desc);
				
		panel.setContent(mainlay);
		panel.addClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(UserInfoView.USER_INFO_VIEW);
				UserInfoView view = (UserInfoView) UI.getCurrent().getNavigator()
						.getCurrentView();
				view.getPresenter().findOne(userId);;				
			});
		
		setCompositionRoot(panel);
	}

}
