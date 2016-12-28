package com.bpt.ui.view.home;


import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = HomeView.HOME_VIEW)
public class HomeView extends CustomComponent implements View {

	public final static String HOME_VIEW = "homeView";

	@Override
	public void enter(ViewChangeEvent event) {
		setSizeFull();
		setCompositionRoot(new Label("MainPage"));
	}

}
