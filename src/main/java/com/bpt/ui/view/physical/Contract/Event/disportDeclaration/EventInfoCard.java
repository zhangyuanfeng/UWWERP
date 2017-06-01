package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.text.SimpleDateFormat;

import com.bpt.entity.ContractShipmentEvent;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;

@SuppressWarnings("serial")
public class EventInfoCard extends CustomComponent {

	private Label EventTypeLabel;
	private Label EventNameLabel;
	private Label EventTimeLabel;
	private Label operatorLabel;
	
	public EventInfoCard() {
		// gridview
		GridLayout eventInfo = new GridLayout(2, 4);
		setCompositionRoot(eventInfo);
		eventInfo.addStyleName("erp-form-view");
		eventInfo.setWidth("100%");
		eventInfo.setColumnExpandRatio(0, 1.0f);
		eventInfo.setColumnExpandRatio(1, 2 * 1.0f);

		// ************* Line 1 *****************
		Label EventType = new Label(StringConstants.Event_Type);
		EventType.addStyleName("erp-control-label");
		EventTypeLabel = new Label();
		EventTypeLabel.addStyleName("erp-form-control");
		eventInfo.addComponent(EventType, 0, 0);
		eventInfo.addComponent(EventTypeLabel, 1, 0);

		Label EventName = new Label(StringConstants.Event_Name);
		EventName.addStyleName("erp-control-label");
		EventNameLabel = new Label();
		EventNameLabel.addStyleName("erp-form-control");
		eventInfo.addComponent(EventName, 0, 1);
		eventInfo.addComponent(EventNameLabel, 1, 1);

		// ************* Line 2 *****************
		Label EventTime = new Label(StringConstants.Event_Time);
		EventTime.addStyleName("erp-control-label");
		EventTimeLabel = new Label();
		EventTimeLabel.addStyleName("erp-form-control");
		eventInfo.addComponent(EventTime, 0, 2);
		eventInfo.addComponent(EventTimeLabel, 1, 2);
		
		
		Label operator = new Label(StringConstants.OPERATION_USER);
		operator.addStyleName("erp-control-label");
		eventInfo.addComponent(operator, 0, 3);
		operatorLabel = new Label();
		operatorLabel.addStyleName("erp-form-control");
		eventInfo.addComponent(operatorLabel, 1 ,3);
	}

	// 初始化数据
	public void init(ContractShipmentEvent contractShipmentEvent) {

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		if(contractShipmentEvent.getEventId()!=null)
			EventTypeLabel.setValue(contractShipmentEvent.getEventId().getName());
		
		if(contractShipmentEvent.getEventName()!=null)
			EventNameLabel.setValue(contractShipmentEvent.getEventName());
		
		if(contractShipmentEvent.getEventTime()!=null)
			EventTimeLabel.setValue(sdf.format(contractShipmentEvent.getEventTime()));
	
		if (contractShipmentEvent.getCreateBy() != null)
			operatorLabel.setValue(contractShipmentEvent.getCreateBy().getLastname()
					+ contractShipmentEvent.getCreateBy().getFirstname());
	}

}
