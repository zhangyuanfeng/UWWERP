package com.bpt.ui.view.physical.Contract.Event.VesselMovement;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractShipmentEvent;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Event.ContractDetailEventView;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EditVesselMoveMentWindow extends Window{
	
	private Button submit;
	private VerticalLayout cardLayout;
	private EditVesselMoveMentCard card;
	@Autowired
	private ApplicationContext context;
	
	public EditVesselMoveMentWindow(){
	
	}
	@PostConstruct
	public void init(){
		initUI();
		initEvent();

	}

	public void initUI(){
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		cardLayout = new VerticalLayout();
		mainLayout.addComponent(cardLayout);
		
		submit=new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		
		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);

	}
	
	public void initEvent(){
		submit.addClickListener(e -> {
			if(card.getFail()){	
				return;	
			}				
		    card.submit();		
			submitAfter();
	});

	}
	
	public void initEditData(ContractShipmentEvent contractShipmentEvent){
		cardLayout.removeAllComponents();
		card=context.getBean(EditVesselMoveMentCard.class);
		card.init(contractShipmentEvent);
		cardLayout.addComponent(card);				
	}
	
	public void submitAfter(){
	    close();
	  	UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		ContractDetailEventView eventView = view.getContractDetailEventView();
		view.setSelectedTab(eventView);
		view.refresh();

	}

}
