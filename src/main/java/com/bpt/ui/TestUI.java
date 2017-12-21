package com.bpt.ui;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.Contract;
import com.bpt.fin.integration.InvPostingGenerator;
import com.bpt.fin.integration.PayRecPostingGenerator;
import com.bpt.interfaces.api.ContractController;
import com.bpt.service.ContractService;
import com.google.gwt.dom.client.Text;
import com.vaadin.annotations.Widgetset;
import com.vaadin.server.VaadinRequest;
import com.vaadin.spring.annotation.SpringUI;
import com.vaadin.ui.Button;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.VerticalLayout;
@SuppressWarnings("serial")
@SpringUI(path = "Test")
@Widgetset("com.vaadin.v7.Vaadin7WidgetSet")
public class TestUI extends UI {

	@Autowired
	private InvPostingGenerator arapGen;
	@Autowired
	private PayRecPostingGenerator payRecGen;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractController contractController;
	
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
		
		TextField contractTextField = new TextField();
		vl.addComponent(contractTextField);
		Button sendButton = new Button("Send");
		vl.addComponent(sendButton);
		sendButton.addClickListener((e)->{
			if(contractTextField.getValue().isEmpty())
				return;
			
			String id = contractTextField.getValue();
			Contract  contract = contractService.findById(Integer.parseInt(id));
			contractController.sendContract(contract);
			
		});
		
		setContent(vl);
	}

}
