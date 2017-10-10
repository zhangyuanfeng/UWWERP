package com.bpt.ui.view.error;

import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ErrorView.ERROR_VIEW)
public class ErrorView extends CustomComponent implements View {

	public final static String ERROR_VIEW = "errorView";

	@Override
	public void enter(ViewChangeEvent event) {
		setSizeFull();
		setCompositionRoot(new Label("亲，这是哪里？"));
	}

}
