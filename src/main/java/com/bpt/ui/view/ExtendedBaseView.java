package com.bpt.ui.view;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.User;
import com.bpt.service.UserMenuAccessService;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.CustomComponent;

public abstract class ExtendedBaseView extends CustomComponent implements BaseView {

//	@Override
//	public void enter(ViewChangeEvent event) {
//		// TODO Auto-generated method stub
//
//	}

	@Autowired
	private UserMenuAccessService umaSvc;
	
	public boolean isAccessible(){
		if(umaSvc.isAllowed((User) VaadinSession.getCurrent().getAttribute(User.class.getName()), getViewName())){
			return true;
		}
		return false;
	}
}
