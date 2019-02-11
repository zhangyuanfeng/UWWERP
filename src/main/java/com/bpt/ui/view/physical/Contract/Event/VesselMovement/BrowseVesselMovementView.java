package com.bpt.ui.view.physical.Contract.Event.VesselMovement;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.Event.ResourceInfoCard;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
public class BrowseVesselMovementView extends Window {

	private ApplicationContext context;
	private ShipCard shipCard;
	private ResourceInfoCard resourceInfoCard;
	private Label eventTypeLabel;
	private Label EventNameLabel;
	private Label EventTimeLabel;
	private Label movementTypeLabel;
	private Label portLabel;
	private Label operatorLabel;
	private Label resourceLabel;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private FtpService ftpService;

	public BrowseVesselMovementView(@Autowired ApplicationContext context) {
		this.context = context;
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		initUI();

	}

	public void initUI() {
		// 主布局panel
		Panel panel = new Panel();
		setContent(panel);
		setModal(true);
		setWidth("800px");
		setCaption(StringConstants.Browse);

		// 垂直布局放在Panel中
		VerticalLayout main = new VerticalLayout();
		main.setSpacing(true);
		main.setMargin(true);
		panel.setContent(main);

		// 资源信息
		resourceInfoCard = new ResourceInfoCard(context);
		main.addComponent(resourceInfoCard);

		// 船信息
		shipCard = new ShipCard();
		main.addComponent(shipCard);

		// Event信息
		HorizontalLayout horLayout = new HorizontalLayout();
		horLayout.setWidth("100%");
		main.addComponent(horLayout);
		GridLayout grid = buildGrid();
		horLayout.addComponent(grid);

		// 附件信息
		Table table = buildTable();
		horLayout.addComponent(table);

		// 关闭按钮
		Button btnClose = new Button(StringConstants.Close);
		btnClose.setWidth("100px");
		main.addComponent(btnClose);
		main.setComponentAlignment(btnClose, Alignment.MIDDLE_CENTER);
		btnClose.addStyleName("erp-btn crm-dark");
		btnClose.addClickListener(e -> {
			close();
		});
	}

	public GridLayout buildGrid() {
		GridLayout gridLayout = new GridLayout(2, 9);
		gridLayout.setWidth("100%");
		gridLayout.addStyleName("erp-form-view");

		Label eventType = new Label(StringConstants.Event_Type);
		eventType.addStyleName("erp-control-label");
		gridLayout.addComponent(eventType, 0, 0);
		gridLayout.setComponentAlignment(eventType, Alignment.MIDDLE_CENTER);
		eventTypeLabel = new Label();
		eventTypeLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(eventTypeLabel, 1, 0);

		Label EventName = new Label(StringConstants.Event_Name);
		EventName.addStyleName("erp-control-label");
		gridLayout.addComponent(EventName, 0, 1);
		gridLayout.setComponentAlignment(EventName, Alignment.MIDDLE_CENTER);
		EventNameLabel = new Label();
		EventNameLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(EventNameLabel, 1, 1);

		Label EventTime = new Label(StringConstants.Event_Time);
		EventTime.addStyleName("erp-control-label");
		gridLayout.addComponent(EventTime, 0, 2);
		gridLayout.setComponentAlignment(EventTime, Alignment.MIDDLE_CENTER);
		EventTimeLabel = new Label();
		EventTimeLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(EventTimeLabel, 1, 2);

		Label resource = new Label(StringConstants.RESOURCE_REF);
		resource.addStyleName("erp-control-label");
		gridLayout.addComponent(resource, 0, 3);
		gridLayout.setComponentAlignment(resource, Alignment.MIDDLE_CENTER);
		resourceLabel = new Label();
		resourceLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(resourceLabel, 1, 3);

		Label movementType = new Label(StringConstants.Movement_Type);
		movementType.addStyleName("erp-control-label");
		gridLayout.addComponent(movementType, 0, 4);
		gridLayout.setComponentAlignment(movementType, Alignment.MIDDLE_CENTER);
		movementTypeLabel = new Label();
		movementTypeLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(movementTypeLabel, 1, 4);

		Label port = new Label(StringConstants.PORT_NAME);
		port.addStyleName("erp-control-label");
		gridLayout.addComponent(port, 0, 5);
		gridLayout.setComponentAlignment(port, Alignment.MIDDLE_CENTER);
		portLabel = new Label();
		portLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(portLabel, 1, 5);

		Label operator = new Label(StringConstants.OPERATION_USER);
		operator.addStyleName("erp-control-label");
		gridLayout.addComponent(operator, 0, 6);
		gridLayout.setComponentAlignment(operator, Alignment.MIDDLE_CENTER);
		operatorLabel = new Label();
		operatorLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(operatorLabel, 1, 6);

		return gridLayout;

	}

	// 初始化信息
	public void initData(ContractShipmentEvent contractShipmentEvent) {
		// event事件
		if (contractShipmentEvent.getEventId() != null)
			eventTypeLabel.setValue(contractShipmentEvent.getEventId().getName());
		if (contractShipmentEvent.getEventName() != null)
			EventNameLabel.setValue(contractShipmentEvent.getEventName());
		if (contractShipmentEvent.getEventTime() != null)
			EventTimeLabel.setValue(contractShipmentEvent.getEventTime().toString());
		if (contractShipmentEvent.getContractresource() != null) {
			resourceLabel.setValue(contractShipmentEvent.getContractresource().getResourceRef());
		}
		if (contractShipmentEvent.getCreateBy() != null) {
			operatorLabel.setValue(contractShipmentEvent.getCreateBy().getUserid());
		}

		if (contractShipmentEvent.getSubeventType() != null)
			movementTypeLabel.setValue(contractShipmentEvent.getSubeventType().getName());

		Item eventType = contractShipmentEvent.getEventId();
		if (eventType.getName().startsWith("Load")) {
			if (contractShipmentEvent.getLoadingPort() != null)
				portLabel.setValue(contractShipmentEvent.getLoadingPort().getName());
		} else {
			if (contractShipmentEvent.getUnloadingPort() != null)
				portLabel.setValue(contractShipmentEvent.getUnloadingPort().getName());
		}

		// 设置船信息
		Item vesselNomination = new Item();
		vesselNomination.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
		Contractresource resource = contractShipmentEvent.getContractresource();
		List<ContractShipmentEvent> contractShipmentEventList = contractShipmentEventService
				.findByContractresourceAndEventId(resource, vesselNomination);
		Ship shipp = null;
		for (ContractShipmentEvent contractShipmentEventt : contractShipmentEventList) {
			if (contractShipmentEventt.getVessel() != null) {
				shipp = contractShipmentEventt.getVessel();
				break;
			}
		}
		shipCard.init(shipp);

		// 资源信息
		if(resource!=null)
			resourceInfoCard.init(resource);

		// 附件信息
		if (contractShipmentEvent.getContractEventFileList() != null) {
			for (ContractEventFile contractEventFile : contractShipmentEvent.getContractEventFileList()) {
				contractEventFileList.add(contractEventFile);
				contractEventFileContainer.removeAllItems();
				contractEventFileContainer.addAll(contractEventFileList);
			}

		}
	}

	public Table buildTable() {
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(4);
		table.setWidth("100%");

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.File_Description);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setWidth("100%");

		table.addGeneratedColumn("upLoadUser", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUpLoadUser() == null)
					return null;
				else
					return new Label(contractEventFile.getUpLoadUser().getUserid());
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				downloadButton.addClickListener(e -> {
					String oldname = contractEventFile.getFileName();
					String newName = contractEventFile.getFileLocation();

					StreamSource streamSource = new StreamSource() {

						@Override
						public InputStream getStream() {
							ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
							try {
								ftpService.retrieveFile("EventFile", newName, outputStream);
								return new ByteArrayInputStream(outputStream.toByteArray());
							} catch (Exception e) {
								NotificationUtil.error(e.getMessage());
								return null;
							}							
						}
					};
					FileDownloader fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
					fileDownloader.extend(downloadButton);
				});
				operationLayout.addComponents(downloadButton);

				if (contractEventFile.getFileName().endsWith(".eml")) {
					Button filePreviewBtn = new Button(FontAwesome.SEARCH);
					operationLayout.addComponent(filePreviewBtn);
					filePreviewBtn.addClickListener((e) -> {
						UI.getCurrent().addWindow(context.getBean(FilePreviewWindow.class, contractEventFile));
					});
				}
				return operationLayout;
			}
		});
		table.setVisibleColumns("fileName", "fileDescription", "upLoadUser", "action");
		return table;

	}

}
