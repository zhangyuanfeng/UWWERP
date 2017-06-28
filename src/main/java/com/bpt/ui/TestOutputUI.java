package com.bpt.ui;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.ArApIntegrationData;
import com.bpt.fin.integration.ArApGenerator;
import com.bpt.service.ItemService;
import com.vaadin.annotations.Theme;
import com.vaadin.server.VaadinRequest;
import com.vaadin.spring.annotation.SpringUI;
import com.vaadin.ui.Button;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
@SuppressWarnings("serial")
@Theme("steward")
@SpringUI(path = "Test")
public class TestOutputUI extends UI {

	@Autowired
	private ItemService itemSerice;
	@Override
	protected void init(VaadinRequest request) {
		// TODO Auto-generated method stub
		
		VerticalLayout vl = new VerticalLayout();
		vl.addComponent(new Label("Test Show"));
		Button b = new Button("Click");
		b.addClickListener(e->click());
		vl.addComponent(b);
		
		setContent(vl);
		
	}
	public void click(){
//		ArApGenerator gen = new ArApGenerator();
//		Date d = new Date();
//		ArApIntegrationData data = new ArApIntegrationData("AR",
//				d,
//				"SS",
//				"RS",
//				"CC",
//				"VC",
//				null,
//				"CNY",
//				new Double(1.0),
//				new Double(10.0),
//				new Double(10.0),
//				new Double(10.0),
//				new Double(10.0),
//				new Double(0.0),
//				new Double(11.0),
//				new Double(1000.0),
//				"ACOUNT",
//				"Tax",
//				"oop",
//				new Integer(1),
//				"EXINV",
//				new Double(10.0),
//				"M",
//				d,
//				1);
//		
//		
//		gen.generateArAp(data);
	}

}
