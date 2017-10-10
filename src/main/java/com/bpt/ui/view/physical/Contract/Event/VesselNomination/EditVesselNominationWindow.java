package com.bpt.ui.view.physical.Contract.Event.VesselNomination;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Event.ContractDetailEventView;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EditVesselNominationWindow  extends Window{
	
	private BeanItemContainer<Contractresource> resourceValueContainer;
	private Button submit;
	private VerticalLayout cardLayout;
		
	@Autowired
	private ContractresourceService contractresourceService;
	
	private ApplicationContext context;

	private EditVesselNominationCard card;
	

	public EditVesselNominationWindow(@Autowired ApplicationContext context){
		this.context=context;
		contractresourceService=context.getBean(ContractresourceService.class);		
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
		//mainLayout.setExpandRatio(cardLayout, 1f);
		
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
		// save
		submit.addClickListener(e -> {
			   Boolean bl = card.submit();	
			   if(bl == true){
				   submitAfter(); 
			   }
		});
	}
		
	public void initNewEvent(Contract contract) {
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		resourceValueContainer.removeAllItems();
		resourceValueContainer.addAll(resourceList);
	}

	public void initEditData(ContractShipmentEvent contractShipmentEvent) {
		cardLayout.removeAllComponents();
		card=context.getBean(EditVesselNominationCard.class);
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
