package com.bpt.ui.view.physical.Contract.Event;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractConfirmedTransfer;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.service.ContractConfirmedTransferService;
import com.bpt.service.FtpService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.Event.transfer.BrowseTransferCard;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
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
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseContractEventWindow extends Window {

	private Label eventTypeLabel;
	private Label EventNameLabel;
	private Label EventTimeLabel;
	private Label resourceLabel;
	private Label resourceValue;
	private Label dhlValue;
	private Label confirmLcBankValue;
	private GridLayout dhlLayout;
	private GridLayout confirmLcBankLayout;
	private VerticalLayout cardLayout;
	private Label operatorLabel;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractConfirmedTransferService contractConfirmedTransferService;
	@Autowired
	private FtpService ftpService;

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setModal(true);
		center();
		setCaption(StringConstants.Browse);

		// 主布局panel
		Panel panel = new Panel();
		setContent(panel);
		
		ftpService = context.getBean(FtpService.class);

		// 垂直布局放在Panel中
		VerticalLayout main = new VerticalLayout();
		main.setWidth("800px");

		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(main);

		VerticalLayout btnLayout = new VerticalLayout();
		btnLayout.setWidth("100%");
		Button btnClose = new Button(StringConstants.Close);
		btnClose.setWidth("100px");
		btnClose.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(btnClose);
		btnLayout.setComponentAlignment(btnClose, Alignment.MIDDLE_CENTER);
		btnClose.addStyleName("crm-btn crm-dark");
		btnClose.addClickListener(e -> {
			close();
		});
		main.addComponents(mainLayout, btnLayout);

		// 左边表单布局
		VerticalLayout leftLayout = new VerticalLayout();
		mainLayout.addComponent(leftLayout);

		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(2, 6);
		gridLayout.addStyleName("crm-form-view");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		leftLayout.addComponent(gridLayout);

		Label eventType = new Label(StringConstants.Event_Type);
		eventType.addStyleName("crm-control-label");
		gridLayout.addComponent(eventType, 0, 0);
		gridLayout.setComponentAlignment(eventType, Alignment.MIDDLE_CENTER);
		eventTypeLabel = new Label();
		eventTypeLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(eventTypeLabel, 1, 0);

		Label EventName = new Label(StringConstants.Event_Name);
		EventName.addStyleName("crm-control-label");
		gridLayout.addComponent(EventName, 0, 1);
		gridLayout.setComponentAlignment(EventName, Alignment.MIDDLE_CENTER);
		EventNameLabel = new Label();
		EventNameLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(EventNameLabel, 1, 1);

		Label EventTime = new Label(StringConstants.Event_Time);
		EventTime.addStyleName("crm-control-label");
		gridLayout.addComponent(EventTime, 0, 2);
		gridLayout.setComponentAlignment(EventTime, Alignment.MIDDLE_CENTER);
		EventTimeLabel = new Label();
		EventTimeLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(EventTimeLabel, 1, 2);

		resourceLabel = new Label(StringConstants.RESOURCE_REF);
		resourceLabel.addStyleName("crm-control-label");
		gridLayout.addComponent(resourceLabel, 0, 3);
		gridLayout.setComponentAlignment(resourceLabel, Alignment.MIDDLE_CENTER);
		resourceValue = new Label();
		resourceValue.addStyleName("crm-form-control");
		gridLayout.addComponent(resourceValue, 1, 3);

		cardLayout = new VerticalLayout();
		leftLayout.addComponent(cardLayout);

		Label operator = new Label(StringConstants.OPERATION_USER);
		operator.addStyleName("crm-control-label");
		gridLayout.addComponent(operator, 0, 4);
		gridLayout.setComponentAlignment(operator, Alignment.MIDDLE_CENTER);
		operatorLabel = new Label();
		operatorLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(operatorLabel, 1, 4);

		dhlLayout = new GridLayout(2, 1);
		dhlLayout.addStyleName("crm-form-view");
		dhlLayout.setSpacing(true);
		dhlLayout.setWidth("100%");
		dhlLayout.setVisible(false);
		leftLayout.addComponent(dhlLayout);

		Label dhlLabel = new Label(StringConstants.DHL);
		dhlLabel.addStyleName("crm-control-label");
		dhlLayout.addComponent(dhlLabel, 0, 0);
		dhlLayout.setComponentAlignment(dhlLabel, Alignment.MIDDLE_CENTER);
		dhlValue = new Label();
		dhlValue.addStyleName("crm-form-control");
		dhlLayout.addComponent(dhlValue, 1, 0);

		confirmLcBankLayout = new GridLayout(2, 1);
		confirmLcBankLayout.addStyleName("crm-form-view");
		confirmLcBankLayout.setSpacing(true);
		confirmLcBankLayout.setWidth("100%");
		confirmLcBankLayout.setVisible(false);
		leftLayout.addComponent(confirmLcBankLayout);

		Label confirmLcBankLabel = new Label(StringConstants.CONFIRM_LC_BANK);
		confirmLcBankLabel.addStyleName("crm-control-label");
		confirmLcBankLayout.addComponent(confirmLcBankLabel, 0, 0);
		confirmLcBankLayout.setComponentAlignment(confirmLcBankLabel, Alignment.MIDDLE_CENTER);
		confirmLcBankValue = new Label();
		confirmLcBankValue.addStyleName("crm-form-control");
		confirmLcBankLayout.addComponent(confirmLcBankValue, 1, 0);

		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(5);
		table.setWidth("100%");
		// Right
		mainLayout.addComponent(table);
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
							System.out.println("Error"+e.toString());
							System.out.println(e.getStackTrace());
							NotificationUtil.error(e.getMessage());
							return null;
						}

					}
				};
				FileDownloader fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
				fileDownloader.extend(downloadButton);
				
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
	}

	public void initBrowseData(ContractShipmentEvent contractShipmentEvent) {

		int eventId = 0;
		if (contractShipmentEvent.getEventId() != null) {
			eventId = contractShipmentEvent.getEventId().getId();
			eventTypeLabel.setValue(contractShipmentEvent.getEventId().getName());
		}
		if (contractShipmentEvent.getEventName() != null)
			EventNameLabel.setValue(contractShipmentEvent.getEventName());
		if (contractShipmentEvent.getEventTime() != null)
			EventTimeLabel.setValue(contractShipmentEvent.getEventTime().toString());
		if (contractShipmentEvent.getContractresource() != null)
			resourceLabel.setValue(contractShipmentEvent.getContractresource().getResourceRef());
		if (contractShipmentEvent.getCreateBy() != null)
			operatorLabel.setValue(contractShipmentEvent.getCreateBy().getUserid());
		// 附件
		if (contractShipmentEvent.getContractEventFileList() != null) {
			contractEventFileList.addAll(contractShipmentEvent.getContractEventFileList());
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
		}
		
		if (contractShipmentEvent.getContract().getRoleId()
				.equals(ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem())) {
			dhlLayout.setVisible(true);
			if (contractShipmentEvent.getDhl() != null)
				dhlValue.setValue(contractShipmentEvent.getDhl());
		}

		if (contractShipmentEvent.getEventId()
				.equals(ItemEnum.getInstance().CONTRACT_EVENT_CONFIRM_LC_BANK.getItem())) {
			confirmLcBankLayout.setVisible(true);
			if (contractShipmentEvent.getConfirmLcBank() != null)
				confirmLcBankValue.setValue(contractShipmentEvent.getConfirmLcBank().getCompanyCode());
		}

		cardLayout.removeAllComponents();

		if (eventId == ItemEnum.getInstance().CONTRACT_EVENT_INTERNAL_TRANSFER.getId()) {
			resourceLabel.setVisible(false);
			resourceValue.setVisible(false);

			BrowseTransferCard transferCard = context.getBean(BrowseTransferCard.class);
			cardLayout.addComponent(transferCard);

			ContractConfirmedTransfer transfer = contractConfirmedTransferService
					.findByContractShipmentEvent(contractShipmentEvent);
			if (transfer != null) {
				transferCard.init(transfer);
			}
		} else {
			resourceLabel.setVisible(true);
			resourceValue.setVisible(true);
		}
	}
}
