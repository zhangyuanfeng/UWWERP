package com.bpt.ui.view.physical.Contract.Event.VesselNomination;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ship;
import com.bpt.service.CompanyService;
import com.bpt.service.FtpService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.Event.ResourceInfoCard;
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
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
public class BrowseVesselNominationView extends Window {

	private ApplicationContext context;
	private ShipInfoCard shipInfoCard;
	private ResourceInfoCard resourceInfoCard;
	private Label eventTypeLabel;
	private Label EventNameLabel;
	private Label EventTimeLabel;
	private Label shipLabel;
	private Label demurrageRateLabel;
	private Label resourceLabel;
	private Label insuredAmountLabel;
	private Label insuranceCoverLabel;
	private Label uponOBLLabel;
	private Label needLOA;
	private Label operatorLabel;
	private Label brokerLabel;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private FtpService ftpService;
	private CompanyService companyService;
	
	public BrowseVesselNominationView(@Autowired ApplicationContext context) {
		ftpService = context.getBean(FtpService.class);
		companyService = context.getBean(CompanyService.class);
		this.context = context;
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
		shipInfoCard = new ShipInfoCard();
		main.addComponent(shipInfoCard);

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
		GridLayout gridLayout = new GridLayout(2, 12);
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

		Label ship = new Label(StringConstants.SHIP_NAME);
		ship.addStyleName("erp-control-label");
		gridLayout.addComponent(ship, 0, 4);
		gridLayout.setComponentAlignment(ship, Alignment.MIDDLE_CENTER);
		shipLabel = new Label();
		shipLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(shipLabel, 1, 4);

		Label broker = new Label(StringConstants.Broker);
		broker.addStyleName("erp-control-label");
		gridLayout.addComponent(broker, 0, 5);
		gridLayout.setComponentAlignment(broker, Alignment.MIDDLE_CENTER);
		brokerLabel = new Label();
		brokerLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(brokerLabel, 1, 5);
		
		Label demurrageRate = new Label(StringConstants.Demurrage_Rate);
		demurrageRate.addStyleName("erp-control-label");
		gridLayout.addComponent(demurrageRate, 0, 6);
		gridLayout.setComponentAlignment(demurrageRate, Alignment.MIDDLE_CENTER);
		demurrageRateLabel = new Label();
		demurrageRateLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(demurrageRateLabel, 1, 6);

		Label insuredAmoun = new Label(StringConstants.Insured_Amount);
		insuredAmoun.addStyleName("erp-control-label");
		gridLayout.addComponent(insuredAmoun, 0, 7);
		gridLayout.setComponentAlignment(insuredAmoun, Alignment.MIDDLE_CENTER);
		insuredAmountLabel = new Label();
		insuredAmountLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(insuredAmountLabel, 1, 7);

		Label insuredAmount = new Label(StringConstants.Insurance_Cover);
		insuredAmount.addStyleName("erp-control-label");
		gridLayout.addComponent(insuredAmount, 0, 8);
		gridLayout.setComponentAlignment(insuredAmount, Alignment.MIDDLE_CENTER);
		insuranceCoverLabel = new Label();
		insuranceCoverLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(insuranceCoverLabel, 1, 8);

		Label uponOBL = new Label(StringConstants.Upon_OBL);
		uponOBL.addStyleName("erp-control-label");
		gridLayout.addComponent(uponOBL, 0, 9);
		gridLayout.setComponentAlignment(uponOBL, Alignment.MIDDLE_CENTER);
		uponOBLLabel = new Label();
		uponOBLLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(uponOBLLabel, 1, 9);
		
		needLOA = new Label();
		needLOA.addStyleName("erp-control-label");
		gridLayout.addComponent(needLOA, 0, 10);
		gridLayout.setComponentAlignment(needLOA, Alignment.MIDDLE_CENTER);


		Label operator = new Label(StringConstants.OPERATION_USER);
		operator.addStyleName("erp-control-label");
		gridLayout.addComponent(operator, 0, 11);
		gridLayout.setComponentAlignment(operator, Alignment.MIDDLE_CENTER);
		operatorLabel = new Label();
		operatorLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(operatorLabel, 1, 11);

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
		if (contractShipmentEvent.getVessel() != null)
			shipLabel.setValue(contractShipmentEvent.getVessel().getName());
		if (contractShipmentEvent.getDemurrageRate() != null && !contractShipmentEvent.getDemurrageRate().equals(""))
			demurrageRateLabel.setValue(contractShipmentEvent.getDemurrageRate().toString());
		if (contractShipmentEvent.getInsuredAmount() != null && !contractShipmentEvent.getInsuredAmount().equals(""))
			insuredAmountLabel.setValue(contractShipmentEvent.getInsuredAmount().toString());
		if (contractShipmentEvent.getInsuranceCover() != null && !contractShipmentEvent.getInsuranceCover().equals(""))
			insuranceCoverLabel.setValue(contractShipmentEvent.getInsuranceCover().getName());
		if (contractShipmentEvent.getUponObl() != null && !contractShipmentEvent.getUponObl().equals(""))
			uponOBLLabel.setValue(contractShipmentEvent.getUponObl());
		if(contractShipmentEvent.getBroker()!=null) {
			brokerLabel.setValue(contractShipmentEvent.getBroker().getCompanyName());
		}
		
		Ship ship = contractShipmentEvent.getVessel();
		Company oldendorff = companyService.findByCodeAndCompanyType("OLDENDORFF",ItemEnum.getInstance().COMPANY_TYPE_SHIPMENT_OWNER.getItem());
		if(ship!=null&&oldendorff!=null&&ship.getOwnerId().intValue()==oldendorff.getId().intValue()){
			needLOA.setValue("Need LOA");
		}else{
			needLOA.setValue("");
		}

		// 设置船信息
		shipInfoCard.init(contractShipmentEvent.getVessel());

		// 资源信息
		Contractresource resource = contractShipmentEvent.getContractresource();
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
		table.setColumnHeader("attachmentType", StringConstants.Attachment_Type);
		table.setColumnHeader("fileDescription", StringConstants.File_Description);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setWidth("100%");
		table.addGeneratedColumn("attachmentType", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile)itemId;
				if(contractEventFile.getAttachmentType()==null)
					return null;
				return contractEventFile.getAttachmentType().getName();
			}
		});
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
		table.setVisibleColumns("fileName","attachmentType",  "fileDescription","upLoadUser", "action");

		return table;

	}

}
