package com.bpt.ui.view.physical.Contract.Event.VesselNomination;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractShipmentEvent;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Event.ContractDetailEventView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EditVesselNominationWindow extends Window {

	private Button submit;

	private VerticalLayout cardLayout;

	private ApplicationContext context;

	private List<EditVesselNominationCard> cards = new ArrayList<>();
	private ContractShipmentEventService contractShipmentEventService;

	public EditVesselNominationWindow(@Autowired ApplicationContext context) {
		this.context = context;
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		initUI();
		initEvent();
	}

	public void initUI() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		Panel panel = new Panel();
		panel.setHeight("580px");
		panel.addStyleName("erp-p-0 erp-nobackground erp-noshadow erp-noborder");
		mainLayout.addComponent(panel);
		mainLayout.setExpandRatio(panel, 1.0f);

		cardLayout = new VerticalLayout();
		cardLayout.setSpacing(true);
		panel.setContent(cardLayout);

		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		setContent(mainLayout);
		setModal(true);
		center();
	}

	public void initEvent() {
		// save
		submit.addClickListener(e -> {
			Boolean isRight = true;
			for (EditVesselNominationCard card : cards) {
				Boolean result = card.submit();
				if (result.equals(false)) {
					isRight = false;
					break;
				}
			}

			if (isRight == true) {
				submitAfter();
			} else {
				NotificationUtil.error("数据填写有误，请确认！");
			}
		});
	}

	public void initEditData(ContractShipmentEvent contractShipmentEvent) {

		cardLayout.removeAllComponents();
		cards.clear();

		List<ContractShipmentEvent> events = contractShipmentEventService.findByContractAndEventIdOrderByEventTime(
				contractShipmentEvent.getContract(), contractShipmentEvent.getEventId());

		for (ContractShipmentEvent event : events) {
			EditVesselNominationCard card = context.getBean(EditVesselNominationCard.class);
			card.init(event);

			cardLayout.addComponent(card);
			cards.add(card);
		}

	}

	public void submitAfter() {
		close();
		UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		ContractDetailEventView eventView = view.getContractDetailEventView();
		view.setSelectedTab(eventView);
		view.refresh();
	}

}
