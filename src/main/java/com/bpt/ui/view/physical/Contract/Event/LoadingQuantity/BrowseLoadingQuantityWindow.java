package com.bpt.ui.view.physical.Contract.Event.LoadingQuantity;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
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
@Component
@Scope("prototype")
public class BrowseLoadingQuantityWindow extends Window {

	private ResourceInfoCard resourceInfoCard;
	private Label shipNameValue;
	private Label portOfLoadingValue;
	private Label portOfDischargeValue;
	private Label operatorValue;
	private Table mappingTable;
	private SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
	private BeanItemContainer<Ladingbill> mappingContainer;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private BLMappingService bLMappingService;
	@Autowired
	private FtpService ftpService;
	
	public BrowseLoadingQuantityWindow() {
		initUI();
	}

	public BrowseLoadingQuantityWindow(@Autowired ApplicationContext context){
		this.context = context;
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		bLResourceMappingService = context.getBean(BLResourceMappingService.class);
		bLMappingService = context.getBean(BLMappingService.class);
		ftpService = context.getBean(FtpService.class);
		initUI();
	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("1200px");
		setCaption(StringConstants.Browse);
		Panel panel = new Panel();
		setContent(panel);

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		panel.setContent(mainLayout);

		// 资源常规信息
		resourceInfoCard = new ResourceInfoCard(context);
		mainLayout.addComponent(resourceInfoCard);

		// 船、装港
		GridLayout infoLayout = buildInfo();
		mainLayout.addComponent(infoLayout);

		HorizontalLayout tableLayout = buildTable();
		mainLayout.addComponent(tableLayout);
	}

	// 提单表格、附件表格
	private HorizontalLayout buildTable() {
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setWidth("100%");

		mappingTable = buildBLResourceMappingTable();
		mainLayout.addComponent(mappingTable);

		Table fileTable = buildFileTable();
		mainLayout.addComponent(fileTable);

		return mainLayout;
	}

	// 附件表格
	private Table buildFileTable() {

		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(5);
		table.setWidth("100%");
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.File_Description);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		table.setColumnHeader("action", StringConstants.ACTION);

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);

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

		// 操作
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);

				// 为组件绑定下载事件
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

	// 提单表格
	private Table buildBLResourceMappingTable() {

		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(5);
		table.setWidth("100%");
		table.setColumnHeader("sourceBLRef", StringConstants.Source_BL_NO);
		table.setColumnHeader("blRef", StringConstants.BL_NO);
		table.setColumnHeader("issueDate", StringConstants.BL_Date);
		table.setColumnHeader("issuedPlace", StringConstants.BL_Issued_Place);
		table.setColumnHeader("weight", StringConstants.Load_Qty);

		mappingContainer = new BeanItemContainer<Ladingbill>(Ladingbill.class);
		table.setContainerDataSource(mappingContainer);

		// 买盘提单号
		table.addGeneratedColumn("sourceBLRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				if (ladingbill == null)
					return null;
				Ladingbill parentLadingbill = bLMappingService.findParentByChildBL(ladingbill);
				if (parentLadingbill == null)
					return null;
				return new Label(parentLadingbill.getBlRef());
			}
		});

		// 提单号
		table.addGeneratedColumn("blRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				if (ladingbill.getBlRef() == null)
					return null;
				return new Label(ladingbill.getBlRef());
			}
		});

		// 提单日
		table.addGeneratedColumn("issueDate", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				if (ladingbill.getIssueDate() == null)
					return null;
				return new Label(format.format(ladingbill.getIssueDate()));
			}
		});
		// 提单地点
		table.addGeneratedColumn("issuedPlace", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				if (ladingbill.getIssuedPlace() == null || ladingbill.getIssuedPlace().isEmpty())
					return null;
				return new Label(ladingbill.getIssuedPlace());
			}
		});
		// 提单量
		table.addGeneratedColumn("weight", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				if (ladingbill.getWeight() == null)
					return null;
				return new Label(ladingbill.getWeight().toString());
			}
		});
		table.setVisibleColumns("sourceBLRef", "blRef", "issueDate", "issuedPlace", "weight");

		return table;

	}

	private GridLayout buildInfo() {
		// gridview
		GridLayout mainLayout = new GridLayout(4, 2);
		mainLayout.addStyleName("erp-form-view");
		mainLayout.setWidth("100%");

		// ************* Line 1 *****************
		Label shipNameLabel = new Label(StringConstants.Vessel);
		shipNameLabel.addStyleName("erp-control-label");
		mainLayout.addComponent(shipNameLabel, 0, 0);
		shipNameValue = new Label();
		shipNameValue.addStyleName("erp-form-control");
		mainLayout.addComponent(shipNameValue, 1, 0);

		// Port of Loading
		Label portOfLoadingLabel = new Label(StringConstants.Port_of_Loading);
		portOfLoadingLabel.addStyleName("erp-control-label");
		mainLayout.addComponent(portOfLoadingLabel, 2, 0);
		portOfLoadingValue = new Label();
		portOfLoadingValue.addStyleName("erp-form-control");
		mainLayout.addComponent(portOfLoadingValue, 3, 0);

		// ************* Line 2 *****************
		// Port of Discharge
		Label portOfDischargeLabel = new Label(StringConstants.Port_of_Discharge);
		portOfDischargeLabel.addStyleName("erp-control-label");
		mainLayout.addComponent(portOfDischargeLabel, 0, 1);
		portOfDischargeValue = new Label();
		portOfDischargeValue.addStyleName("erp-form-control");
		mainLayout.addComponent(portOfDischargeValue, 1, 1);

		Label operatorLabel = new Label(StringConstants.OPERATION_USER);
		operatorLabel.addStyleName("erp-control-label");
		mainLayout.addComponent(operatorLabel, 2, 1);
		operatorValue = new Label();
		operatorValue.addStyleName("erp-form-control");
		mainLayout.addComponent(operatorValue, 3, 1);

		return mainLayout;
	}

	public void init(ContractShipmentEvent contractShipmentEvent) {
		Contractresource resource = contractShipmentEvent.getContractresource();
		if (!contractShipmentEvent.getContract().getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER))
			mappingTable.removeGeneratedColumn("sourceBLRef");
		// 设置资源信息
		resourceInfoCard.init(resource);
		// 初始化船只
		initShip(resource);

		// 初始化附件信息
		contractEventFileContainer.addAll(contractShipmentEvent.getContractEventFileList());
		// 初始化提单信息
		List<Ladingbill> ladings = bLResourceMappingService.findBLByResource(resource);
		mappingContainer.addAll(ladings);

		// 初始化装港
		if (!ladings.isEmpty()) {
			Ladingbill ladingbill = ladings.get(0);
			String portOfLoading = null;
			String portOfDischarge = null;
			if (ladingbill.getLoadingPort() != null)
				portOfLoading = ladingbill.getLoadingPort().getName();
			if (ladingbill.getDischargePort() != null)
				portOfDischarge = ladingbill.getDischargePort().getName();
			initPort(portOfLoading, portOfDischarge);
		}

	}

	private void initPort(String portOfLoading, String portOfDischarge) {
		if (portOfLoading != null)
			portOfLoadingValue.setValue(portOfLoading);
		if (portOfDischarge != null)
			portOfDischargeValue.setValue(portOfDischarge);
	}

	private void initShip(Contractresource resource) {
		// 设置船信息
		Item eventType = new Item();
		eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
		List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(resource,
				eventType);
		Ship ship = null;

		for (ContractShipmentEvent event : events) {
			if (event.getCreateBy() != null) {
				operatorValue.setValue(event.getCreateBy().getUserid());
			} else {
				operatorValue.setValue("");
			}

			if (event.getVessel() != null) {
				ship = event.getVessel();
				break;
			}
		}
		if (ship != null) {
			shipNameValue.setValue(ship.getName());
		} else {
			shipNameValue.setValue("");
		}

	}

}
