package com.bpt.ui.view.physical.Contract.Event;

import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.configure.FtpSource;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
public class BrowseContractEventWindow extends Window {
	
	private Label CommodityLabel;
	private Label EventNameLabel;
	private Label EventTimeLabel;
	private Label NeedUpdateLabel;
	private Label eventPlaceLabel;
	private Label vesselLabel;
	private Label detailLabel;
	private Label resourceLabel;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private ApplicationContext context;
	
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	public BrowseContractEventWindow(@Autowired ApplicationContext context){
		super();	
		this.context=context;
		center();		
		initUI();
	}
	
	private void initUI(){
		//主布局panel
		Panel panel = new Panel();
		setContent(panel);
		setModal(true);
		 //垂直布局放在Panel中
		
		VerticalLayout main = new VerticalLayout();
		HorizontalLayout  mainLayout=new HorizontalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(main);
		
		VerticalLayout btnLayout = new VerticalLayout();
		btnLayout.setWidth("100%");
		Button btnClose = new Button("Close");
		btnClose.setWidth("100px");
		btnLayout.addComponent(btnClose);
		btnLayout.setComponentAlignment(btnClose, Alignment.MIDDLE_CENTER);
		btnClose.addStyleName("crm-btn crm-dark");
		btnClose.addClickListener(e ->{
			close();
		});
		main.addComponents(mainLayout,btnLayout);
		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(2, 8);
		gridLayout.addStyleName("crm-form-view");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("500px");
		mainLayout.addComponent(gridLayout);
		
		Label Commodity = new Label("Event Type");
		Commodity.addStyleName("crm-control-label");
		gridLayout.addComponent(Commodity, 0, 0);
		gridLayout.setComponentAlignment(Commodity, Alignment.MIDDLE_CENTER); 
		CommodityLabel=new Label();
		CommodityLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(CommodityLabel, 1, 0);
		
		Label EventName = new Label("Event Name");
		EventName.addStyleName("crm-control-label");
		gridLayout.addComponent(EventName, 0, 1);
		gridLayout.setComponentAlignment(EventName, Alignment.MIDDLE_CENTER); 
		EventNameLabel=new Label();
		EventNameLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(EventNameLabel, 1, 1);
		
		Label EventTime = new Label("Event Time");
		EventTime.addStyleName("crm-control-label");
		gridLayout.addComponent(EventTime, 0, 2);
		gridLayout.setComponentAlignment(EventTime, Alignment.MIDDLE_CENTER);
		EventTimeLabel = new Label();
		EventTimeLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(EventTimeLabel, 1, 2);

		Label NeedUpdate = new Label("Need Update Parameter");
		NeedUpdate.addStyleName("crm-control-label");
		gridLayout.addComponent(NeedUpdate, 0, 3);
		gridLayout.setComponentAlignment(NeedUpdate, Alignment.MIDDLE_CENTER);
		NeedUpdateLabel = new Label();
		NeedUpdateLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(NeedUpdateLabel, 1, 3);

		Label eventPlace = new Label("Event Place");
		eventPlace.addStyleName("crm-control-label");
		gridLayout.addComponent(eventPlace, 0, 4);
		gridLayout.setComponentAlignment(eventPlace, Alignment.MIDDLE_CENTER); 
		eventPlaceLabel = new Label();
		eventPlaceLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(eventPlaceLabel, 1, 4);

		Label vessel = new Label("Vessel Name");
		vessel.addStyleName("crm-control-label");
		gridLayout.addComponent(vessel, 0, 5);
		gridLayout.setComponentAlignment(vessel, Alignment.MIDDLE_CENTER); 
		vesselLabel = new Label();
		vesselLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(vesselLabel, 1, 5);
		
		Label resource = new Label("Resource");
		resource.addStyleName("crm-control-label");
		gridLayout.addComponent(resource, 0, 6);
		gridLayout.setComponentAlignment(resource, Alignment.MIDDLE_CENTER);
		resourceLabel = new Label();
		resourceLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(resourceLabel, 1, 6);
		
		Label detail = new Label("Detail");
		detail.addStyleName("crm-control-label");
		gridLayout.addComponent(detail, 0, 7);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailLabel = new Label();
		detailLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(detailLabel, 1, 7);
		
		
		Table table = new Table();
		table.addStyleName("crm-table crm-table-striped crm-table-hover");
		table.setPageLength(7);
		table.setWidth("100%");
		// Right
        mainLayout.addComponent(table);
		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName","File Name");
		table.setColumnHeader("fileDescription","File Description");
		table.setColumnHeader("action","Action");
		
		table.setWidth("100%");
		table.addGeneratedColumn("action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				downloadButton.addClickListener(e -> {
					String oldname = contractEventFile.getFileName();
					String newName = contractEventFile.getFileLocation();
					FileDownloader fileDownloader = new FileDownloader(new StreamResource(context.getBean(FtpSource.class,newName),oldname));
					fileDownloader.extend(downloadButton);
				});				
				operationLayout.addComponents(downloadButton);
				return operationLayout;
			}
		});
		table.setVisibleColumns("fileName","fileDescription", "action");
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
		if(contractShipmentEvent.getContractresource()!=null){
			resourceLabel.setValue(contractShipmentEvent.getContractresource().getResourceRef());
		}
		
		
		if(contractShipmentEvent.getContractEventFileList()!=null){
			for (ContractEventFile contractEventFile : contractShipmentEvent.getContractEventFileList()) {
				contractEventFileList.add(contractEventFile);
				contractEventFileContainer.removeAllItems();
				contractEventFileContainer.addAll(contractEventFileList);
			}
		}
	}
}
