package com.bpt.ui.view.physical.Contract.Event;

import com.bpt.entity.ContractShipmentEvent;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class BrowseContractEventWindow extends Window {
	
	private Label CommodityLabel;
	private Label EventNameLabel;
	private Label EventTimeLabel;
	private Label NeedUpdateLabel;
	private Label eventPlaceLabel;
	private Label vesselLabel;
	private Label detailLabel;

	public BrowseContractEventWindow(){
		super();	
		center();		
		initUI();
	}
	
	private void initUI(){
		//主布局panel
		Panel panel = new Panel();
		setContent(panel);
		setModal(true);
		 //垂直布局放在Panel中
		VerticalLayout  mainLayout=new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(2, 7);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("90%");
		mainLayout.addComponent(gridLayout);
		
		Label Commodity = new Label("Event Type");
		gridLayout.addComponent(Commodity, 0, 0);
		gridLayout.setComponentAlignment(Commodity, Alignment.MIDDLE_CENTER); 
		CommodityLabel=new Label();
		gridLayout.addComponent(CommodityLabel, 1, 0);
		
		Label EventName = new Label("Event Name");
		gridLayout.addComponent(EventName, 0, 1);
		gridLayout.setComponentAlignment(EventName, Alignment.MIDDLE_CENTER); 
		EventNameLabel=new Label();
		gridLayout.addComponent(EventNameLabel, 1, 1);
		
		Label EventTime = new Label("Event Time");
		gridLayout.addComponent(EventTime, 0, 2);
		gridLayout.setComponentAlignment(EventTime, Alignment.MIDDLE_CENTER);
		EventTimeLabel = new Label();
		gridLayout.addComponent(EventTimeLabel, 1, 2);

		Label NeedUpdate = new Label("Need Update Parameter");
		gridLayout.addComponent(NeedUpdate, 0, 3);
		gridLayout.setComponentAlignment(NeedUpdate, Alignment.MIDDLE_CENTER);
		NeedUpdateLabel = new Label();
		gridLayout.addComponent(NeedUpdateLabel, 1, 3);

		Label eventPlace = new Label("Event Place");
		gridLayout.addComponent(eventPlace, 0, 4);
		gridLayout.setComponentAlignment(eventPlace, Alignment.MIDDLE_CENTER); 
		eventPlaceLabel = new Label();
		gridLayout.addComponent(eventPlaceLabel, 1, 4);

		Label vessel = new Label("Vessel Name");
		gridLayout.addComponent(vessel, 0, 5);
		gridLayout.setComponentAlignment(vessel, Alignment.MIDDLE_CENTER); 
		vesselLabel = new Label();
		gridLayout.addComponent(vesselLabel, 1, 5);
		
		Label detail = new Label("Detail");
		gridLayout.addComponent(detail, 0, 6);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailLabel = new Label();
		gridLayout.addComponent(detailLabel, 1, 6);
	}
	
	public void initBrowseData(ContractShipmentEvent contractShipmentEvent){
		
		if(contractShipmentEvent.getEventId()!=null)
		CommodityLabel.setValue(contractShipmentEvent.getEventId().getName());
		if(contractShipmentEvent.getEventName()!=null)
		EventNameLabel.setValue(contractShipmentEvent.getEventName());
		if(contractShipmentEvent.getEventTime()!=null)
		EventTimeLabel.setValue(contractShipmentEvent.getEventTime().toString());

		if(contractShipmentEvent.getParamenterUpdateNeed()!=null&&contractShipmentEvent.getParamenterUpdateNeed()==1){	
			NeedUpdateLabel.setValue("Yes");
		}else{
			NeedUpdateLabel.setValue("No");
		}

		if(contractShipmentEvent.getLocation()!=null)
		eventPlaceLabel.setValue(contractShipmentEvent.getLocation().getName());
		if(contractShipmentEvent.getVessel()!=null)
		vesselLabel.setValue(contractShipmentEvent.getVessel().getName());
		if(contractShipmentEvent.getDetail()!=null)
		detailLabel.setValue(contractShipmentEvent.getDetail());
	}
}
