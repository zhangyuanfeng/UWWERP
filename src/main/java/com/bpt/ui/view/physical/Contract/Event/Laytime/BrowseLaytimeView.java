package com.bpt.ui.view.physical.Contract.Event.Laytime;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.Event.ResourceInfoCard;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
public class BrowseLaytimeView extends Window {

	private ApplicationContext context;
	private ShipCard shipCard;
	private ResourceInfoCard resourceInfoCard;
	private Label eventTypeLabel;
	private Label EventNameLabel;
	private Label EventTimeLabel;
	private Label movementTypeLabel;
	private Label operatorLabel;
	private Label resourceLabel;
	private Label disportStartLabel;
	private Label disportEndLabel;
	private Label costLabel;
	private Label costType;
	private Label demurrageLabel;
	private Label turnTimeLabel;
	private Label portValue;
	private Label disportNorLabel;
	private Label disportRateLabel;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ContractCostService contractCostService;
	@Autowired
	private FtpService ftpService;
	
	public BrowseLaytimeView(@Autowired ApplicationContext context) {
		this.context = context;
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		contractCostService = context.getBean(ContractCostService.class);
		ftpService =context.getBean(FtpService.class);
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
		GridLayout gridLayout = new GridLayout(4, 4);
		gridLayout.setWidth("100%");
		gridLayout.addStyleName("erp-form-view");

		Label eventType = new Label(StringConstants.Event_Type);
		eventType.addStyleName("erp-control-label");
		gridLayout.addComponent(eventType, 0, 0);
		gridLayout.setComponentAlignment(eventType, Alignment.MIDDLE_CENTER);
		eventTypeLabel = new Label();
		eventTypeLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(eventTypeLabel, 1, 0);

		// port
		Label portLabel = new Label(StringConstants.PORT_NAME);
		portLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(portLabel, 2, 0);

		portValue = new Label();
		portValue.addStyleName("erp-form-label");
		gridLayout.addComponent(portValue, 3, 0);

		Label disportRate = new Label(StringConstants.Dischange_Rate);
		disportRate.addStyleName("erp-control-label");
		gridLayout.addComponent(disportRate, 0, 1);
		gridLayout.setComponentAlignment(disportRate, Alignment.MIDDLE_CENTER);
		disportRateLabel = new Label();
		disportRateLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(disportRateLabel, 1, 1);

		Label turnTime = new Label(StringConstants.Turntime);
		turnTime.addStyleName("erp-control-label");
		gridLayout.addComponent(turnTime, 0, 2);
		gridLayout.setComponentAlignment(turnTime, Alignment.MIDDLE_CENTER);
		turnTimeLabel = new Label();
		turnTimeLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(turnTimeLabel, 1, 2);

		Label demurrage = new Label(StringConstants.Demurrage_Rate);
		demurrage.addStyleName("erp-control-label");
		gridLayout.addComponent(demurrage, 2, 2);

		demurrageLabel = new Label();
		demurrageLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(demurrageLabel, 3, 2);

		Label disportStart = new Label(StringConstants.LayTime_Start);
		disportStart.addStyleName("erp-control-label");
		gridLayout.addComponent(disportStart, 0, 3);
		gridLayout.setComponentAlignment(disportStart, Alignment.MIDDLE_CENTER);
		disportStartLabel = new Label();
		disportStartLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(disportStartLabel, 1, 3);

		Label dischargeEnd = new Label(StringConstants.LayTime_End);
		dischargeEnd.addStyleName("erp-control-label");
		gridLayout.addComponent(dischargeEnd, 2, 3);
		gridLayout.setComponentAlignment(dischargeEnd, Alignment.MIDDLE_CENTER);
		disportEndLabel = new Label();
		disportEndLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(disportEndLabel, 3, 3);

		return gridLayout;

	}

	// 初始化信息
	public void initData(ContractShipmentEvent contractShipmentEvent) {
		// event事件
		if (contractShipmentEvent.getEventId() != null)
			eventTypeLabel.setValue(contractShipmentEvent.getEventId().getName());
		if (contractShipmentEvent.getUnloadingPort() != null)
			portValue.setValue(contractShipmentEvent.getUnloadingPort().getName());
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm");

		if (contractShipmentEvent.getDischargeStart() != null)
			disportStartLabel.setValue(df.format(contractShipmentEvent.getDischargeStart()));

		if (contractShipmentEvent.getDischargeEnd() != null)
			disportEndLabel.setValue(df.format(contractShipmentEvent.getDischargeEnd()));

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
		resourceInfoCard.init(resource);

		// 附件信息
		if (contractShipmentEvent.getContractEventFileList() != null) {
			for (ContractEventFile contractEventFile : contractShipmentEvent.getContractEventFileList()) {
				contractEventFileList.add(contractEventFile);
				contractEventFileContainer.removeAllItems();
				contractEventFileContainer.addAll(contractEventFileList);
			}

		}

		demurrageLabel.setValue(contractShipmentEvent.getContractresource().getDemurrageRate());
		turnTimeLabel.setValue(contractShipmentEvent.getContractresource().getTurntime());
		disportRateLabel.setValue(contractShipmentEvent.getDischargeRate().toString());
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
							} catch (Exception e) {
								NotificationUtil.error(e.getMessage());
								return null;
							}
							return new ByteArrayInputStream(outputStream.toByteArray());
						}
					};
					FileDownloader fileDownloader = new FileDownloader(
							new StreamResource(streamSource, oldname));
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
