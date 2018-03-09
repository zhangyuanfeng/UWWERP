package com.bpt.ui;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.fin.integration.InvPostingGenerator;
import com.bpt.fin.integration.PayRecPostingGenerator;
import com.vaadin.annotations.Widgetset;
import com.vaadin.server.VaadinRequest;
import com.vaadin.spring.annotation.SpringUI;
import com.vaadin.ui.Button;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.VerticalLayout;
@SuppressWarnings("serial")
@SpringUI(path = "ManualFinGen")
@Widgetset("com.vaadin.v7.Vaadin7WidgetSet")
public class ManualFinGen extends UI {

	@Autowired
	private InvPostingGenerator arapGen;
	@Autowired
	private PayRecPostingGenerator payRecGen;
	@Override
	protected void init(VaadinRequest request) {
		// TODO Auto-generated method stub

		VerticalLayout vl = new VerticalLayout();
		
		DateField startDate = new DateField("Start");
		
		DateField endDate = new DateField("End");

		Button arapButton = new Button("Gen ArAp");
		
		Button payRecButton = new Button ("Gen PayRec");
		
		arapButton.addClickListener(e->arapGen.process(startDate.getValue(), endDate.getValue()));
		
		payRecButton.addClickListener(e->payRecGen.process(startDate.getValue(), endDate.getValue()));
		
		vl.addComponent(startDate);
		vl.addComponent(endDate);
		vl.addComponent(arapButton);
		vl.addComponent(payRecButton);
		
		vl.setMargin(true);
		vl.setSpacing(true);
		
		setContent(vl);
	}

}
