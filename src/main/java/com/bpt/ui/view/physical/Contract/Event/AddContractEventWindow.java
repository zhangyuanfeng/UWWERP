package com.bpt.ui.view.physical.Contract.Event;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractConfirmedTransfer;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Port;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.User;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.FileTemplateService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Event.Laytime.LayTimeView;
import com.bpt.ui.view.physical.Contract.Event.LoadingQuantity.LoadingQuantityView;
import com.bpt.ui.view.physical.Contract.Event.VesselMovement.VesselMovementView;
import com.bpt.ui.view.physical.Contract.Event.VesselNomination.VesselNominationView;
import com.bpt.ui.view.physical.Contract.Event.dischargePortNor.DischargePortNorCard;
import com.bpt.ui.view.physical.Contract.Event.disportDeclaration.DisportDeclarationEventView;
import com.bpt.ui.view.physical.Contract.Event.transfer.TransferCard;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ContractStatusEnum;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.ItemGroupConst;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class AddContractEventWindow extends Window {

	private ComboBox eventTypeValue;
	private BeanItemContainer<Item> eventTypeContainer;
	private TextField eventNameValue;
	private GridLayout dateLayout;
	private DateField eventDateValue;
	private GridLayout resourceLayout;
	private ComboBox resourceValue;
	private BeanItemContainer<Contractresource> resourceValueContainer;
	private VerticalLayout cardLayout;
	private TransferCard transferCard;
	private VesselMovementEventCard vesselMovementCard;
	private DischargePortNorCard dischargePortNorCard;

	private Button submit;
	// 上传
	private Upload upload;
	// 接收器
	private FtpFileReceiver receiver;
	private ItemService itemService;
	private ItemGroupService itemGroupService;
	private ContractService contractService;

	private ContractShipmentEventService contractShipmentEventService;
	private ContractEventFileService contractEventFileService;
	private ContractresourceService contractresourceService;
	private BLResourceMappingService blResourceMappingService;
	private ResourceComponentService resourceComponentService;
	private BLDDMappingService blDDMappingService;
	private BLMappingService blMappingService;
	private DisportDeclarationService disportDeclarationService;
	private CompanyService companyService;
	private PortService portService;

	private FileTemplateService fileTemplateService;

	private Contract contract;
	private ContractShipmentEvent contractShipmentEvent;
	private Set<Integer> statusSet;
	// ERP-229, ERP-236
	private Set<Integer> movementSet;
	private Set<Integer> singleSet;
	private List<Item> eventTypeList;

	private ApplicationContext context;
	private FtpService ftpService;

	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	// 可能的事件集合
	private List<ContractShipmentEvent> contractShipmentEvents = new ArrayList<>();

	private final Logger logger = LoggerFactory.getLogger(AddContractEventWindow.class);
	private GridLayout dhlLayout;
	private TextField dhlField;
	private GridLayout confirmLcBankLayout;
	private ComboBox confirmLcBankComboBox;
	private GridLayout ftzportLayout;
	private ComboBox ftzportComboBox;

	private CommodityService commodityService;

	private BLDDMapping bLDDMapping;

	private BLDDMappingService bLDDMappingService;

	public AddContractEventWindow(@Autowired ApplicationContext context) {
		super();
		this.context = context;

		center();
		ftpService = context.getBean(FtpService.class);
		itemService = context.getBean(ItemService.class);
		itemGroupService = context.getBean(ItemGroupService.class);
		contractService = context.getBean(ContractService.class);
		bLDDMappingService = context.getBean(BLDDMappingService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		fileTemplateService = context.getBean(FileTemplateService.class);
		contractresourceService = context.getBean(ContractresourceService.class);
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		resourceComponentService = context.getBean(ResourceComponentService.class);
		blDDMappingService = context.getBean(BLDDMappingService.class);
		blMappingService = context.getBean(BLMappingService.class);
		disportDeclarationService = context.getBean(DisportDeclarationService.class);
		companyService = context.getBean(CompanyService.class);
		commodityService = context.getBean(CommodityService.class);
		portService = context.getBean(PortService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 水平布局
		HorizontalLayout contentLayout = new HorizontalLayout();
		mainLayout.addComponent(contentLayout);

		// 左边表单布局
		VerticalLayout leftLayout = new VerticalLayout();

		VerticalLayout gridLayout = buildLeftLayout();
		leftLayout.addComponent(gridLayout);

		cardLayout = new VerticalLayout();
		leftLayout.addComponent(cardLayout);

		cardLayout.setVisible(false);

		// 右边的上传文件文件布局
		VerticalLayout rightlayout = buildRightLayout();
		// 添加左、右布局

		contentLayout.addComponents(leftLayout, rightlayout);

		// submit
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");

		mainLayout.addComponents(contentLayout, submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);

		initEvent();
	}

	private VerticalLayout buildLeftLayout() {
		VerticalLayout leftlayout = new VerticalLayout();
		leftlayout.setSpacing(true);

		GridLayout eventLayout = new GridLayout(2, 2);
		leftlayout.addComponent(eventLayout);

		eventLayout.setSpacing(true);
		eventLayout.setWidth("400px");

		// Event Type
		Label Commodity = new Label(StringConstants.Event_Type);
		eventTypeValue = new ComboBox();
		eventTypeValue.setRequired(true);
		eventTypeContainer = new BeanItemContainer<Item>(Item.class);
		eventTypeValue.setContainerDataSource(eventTypeContainer);
		eventTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		eventTypeValue.setItemCaptionPropertyId("name");
		eventTypeValue.setNullSelectionAllowed(false);

		// Event Name
		Label EventName = new Label(StringConstants.Event_Name);
		eventNameValue = new TextField();
		eventNameValue.addValidator(new StringLengthValidator("The Event Name must be 0-50 characters.", 0, 50, true));

		// Event Time
		Label eventDateLabel = new Label(StringConstants.Event_Time);
		eventDateValue = new DateField();
		eventDateValue.setDateFormat("yyyy-MM-dd");

		// 资源
		Label resourceLabel = new Label(StringConstants.RESOURCE_REF);
		resourceValue = new ComboBox();
		resourceValueContainer = new BeanItemContainer<Contractresource>(Contractresource.class);
		resourceValue.setContainerDataSource(resourceValueContainer);
		resourceValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		resourceValue.setItemCaptionPropertyId("resourceRef");
		resourceValue.setNullSelectionAllowed(false);

		eventLayout.addComponent(Commodity, 0, 0);
		eventLayout.addComponent(eventTypeValue, 1, 0);
		eventLayout.addComponent(EventName, 0, 1);
		eventLayout.addComponent(eventNameValue, 1, 1);

		dateLayout = new GridLayout(2, 1);
		dateLayout.setSpacing(true);
		dateLayout.setWidth("400px");
		leftlayout.addComponent(dateLayout);

		dateLayout.addComponent(eventDateLabel, 0, 0);
		dateLayout.addComponent(eventDateValue, 1, 0);

		resourceLayout = new GridLayout(2, 1);
		resourceLayout.setSpacing(true);
		resourceLayout.setWidth("400px");
		leftlayout.addComponent(resourceLayout);

		resourceLayout.addComponent(resourceLabel, 0, 0);
		resourceLayout.addComponent(resourceValue, 1, 0);

		dhlLayout = new GridLayout(2, 1);
		dhlLayout.setSpacing(true);
		dhlLayout.setWidth("400px");
		dhlLayout.setVisible(false);
		leftlayout.addComponent(dhlLayout);

		Label dhlLabel = new Label(StringConstants.DHL);
		dhlLayout.addComponent(dhlLabel);

		dhlField = new TextField();
		dhlField.setRequired(true);
		dhlLayout.addComponent(dhlField);

		// confirm lc bank
		confirmLcBankLayout = new GridLayout(2, 1);
		confirmLcBankLayout.setSpacing(true);
		confirmLcBankLayout.setWidth("400px");
		confirmLcBankLayout.setVisible(false);
		leftlayout.addComponent(confirmLcBankLayout);

		Label confirmLcBankLabel = new Label(StringConstants.CONFIRM_LC_BANK);
		confirmLcBankLayout.addComponent(confirmLcBankLabel);

		confirmLcBankComboBox = new ComboBox();
		confirmLcBankComboBox.setRequired(true);

		List<Company> banks = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_BANK.getId());
		BeanItemContainer<Company> confirmLcBankContainer = new BeanItemContainer<>(Company.class);
		confirmLcBankContainer.addAll(banks);
		confirmLcBankComboBox.setContainerDataSource(confirmLcBankContainer);
		confirmLcBankComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		confirmLcBankComboBox.setItemCaptionPropertyId("companyCode");
		confirmLcBankComboBox.setNullSelectionAllowed(false);

		confirmLcBankLayout.addComponent(confirmLcBankComboBox);

		// confirm ftz port
		ftzportLayout = new GridLayout(2, 1);
		ftzportLayout.setSpacing(true);
		ftzportLayout.setWidth("400px");
		ftzportLayout.setVisible(false);
		leftlayout.addComponent(ftzportLayout);

		Label ftzportLayoutLabel = new Label(StringConstants.FTZ_PORT);
		ftzportLayout.addComponent(ftzportLayoutLabel);

		ftzportComboBox = new ComboBox();
		ftzportComboBox.setRequired(true);

		List<Port> ports = portService.findAll();
		BeanItemContainer<Port> ftzPortContainer = new BeanItemContainer<>(Port.class);
		ftzPortContainer.addAll(ports);
		ftzportComboBox.setContainerDataSource(ftzPortContainer);
		ftzportComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ftzportComboBox.setItemCaptionPropertyId("name");
		ftzportComboBox.setNullSelectionAllowed(false);
		ftzportComboBox.setRequired(true);
		
		ftzportLayout.addComponent(ftzportComboBox);

		return leftlayout;
	}

	private VerticalLayout buildRightLayout() {
		VerticalLayout rightlayout = new VerticalLayout();
		rightlayout.setSpacing(true);

		Label name = new Label(StringConstants.Attachment_upload);

		receiver = new FtpFileReceiver();

		// 点击上传
		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		/**
		 * 文件表格展示
		 */
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(7);
		table.setWidth("100%");

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.File_Description);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setWidth("100%");
		// 附件 描述
		table.addGeneratedColumn("fileDescription", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;

				TextField descriptiontxt = new TextField();

				descriptiontxt.setValue(contractEventFile.getFileDescription());

				descriptiontxt.addValueChangeListener(e -> {
					contractEventFile.setFileDescription(descriptiontxt.getValue());

				});
				return descriptiontxt;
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
							NotificationUtil.error(e.getMessage());
							return null;
						}

					}
				};
				FileDownloader fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
				fileDownloader.extend(downloadButton);

				// Delete Button
				ConfirmButton deleteBtn = new ConfirmButton(FontAwesome.TRASH_O, StringConstants.CONFIRM_DELETE);
				deleteBtn.addClickListener(e -> {
					deleteFile(contractEventFile);
				});
				operationLayout.addComponents(downloadButton, deleteBtn);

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
		table.setVisibleColumns("fileName", "fileDescription", "action");
		rightlayout.addComponents(name, upload, table);

		return rightlayout;
	}

	private void initEvent() {
		eventTypeValue.addValueChangeListener(e -> {

			// 当选择值之后，如果Event Name为空，将Event Name的值设置为Event Type的名称
			if (eventTypeValue.getValue() != null) {
				Item eventType = (Item) eventTypeValue.getValue();
				eventNameValue.setValue(eventType.getName());

				if (eventDateValue.getValue() == null) {
					eventDateValue.setValue(new Date());
				}

				dateLayout.setVisible(true);
				resourceLayout.setVisible(true);

				cardLayout.setVisible(false);
				cardLayout.removeAllComponents();

				dhlLayout.setVisible(false);
				dhlField.setValue("");

				confirmLcBankLayout.setVisible(false);
				confirmLcBankComboBox.setValue(null);

				ftzportLayout.setVisible(false);
				ftzportComboBox.setValue(null);

				// OBL Return Event
				eventTypeValue.setEnabled(true);
				resourceValue.setEnabled(true);
				eventDateValue.setEnabled(true);
				eventNameValue.setEnabled(true);

				submit.setCaption("Submit");

				if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_INTERNAL_TRANSFER.getId()
						&& transferCard != null) {
					resourceLayout.setVisible(false);

					cardLayout.setVisible(true);
					cardLayout.addComponent(transferCard);
				} else if (movementSet.contains(eventType.getId().intValue()) && vesselMovementCard != null) {
					if (contract.getRoleId().getId() == ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getId()) {
						dateLayout.setVisible(false);
						cardLayout.setVisible(true);
						cardLayout.addComponent(vesselMovementCard);
					} 
				} else if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_NOR.getId()
						&& dischargePortNorCard != null) {
					dateLayout.setVisible(false);
					cardLayout.setVisible(true);
					cardLayout.addComponent(dischargePortNorCard);
				} else if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_OBL_RETURN.getId()
						) {
					dhlLayout.setVisible(true);
					eventTypeValue.setEnabled(false);
					resourceValue.setEnabled(false);
					eventDateValue.setEnabled(true);
					eventNameValue.setEnabled(false);
				} else if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_DOC_TRANSFER.getId()) {
					dhlLayout.setVisible(true);
					eventTypeValue.setEnabled(true);
					resourceValue.setEnabled(true);
					eventDateValue.setEnabled(true);
					eventNameValue.setEnabled(true);
				}
				else if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_CONFIRM_LC_BANK
						.getId()) {
					confirmLcBankLayout.setVisible(true);
				} else if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_FTZ_PORT.getId()) {
					ftzportLayout.setVisible(true);

				} 
				
				eventDateValue.setResolution(DateField.RESOLUTION_DAY);
				eventDateValue.setDateFormat("yyyy-MM-dd");
				if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getId()) {
					eventDateValue.setResolution(DateField.RESOLUTION_MIN);
					eventDateValue.setDateFormat("yyyy-MM-dd HH:mm");
				} 


				if (eventType.getId().intValue() == ItemConstants.ITEM_DISPORT_DECLARATION) {
					submit.setCaption("Next");
					return;
				}

				// 修改
				if (contractShipmentEvent != null && contractShipmentEvent.getId() != null) {
					if (contractShipmentEvent.getEventId()
							.equals(ItemEnum.getInstance().CONTRACT_EVENT_LOAD_QUALITY.getItem())
							|| contractShipmentEvent.getEventId()
									.equals(ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem())
							|| contractShipmentEvent.getEventId()
									.equals(ItemEnum.getInstance().CONTRACT_EVENT_NOTICE_OF_ARRIVAL.getItem())) {
						eventTypeValue.setEnabled(false);
					}
				}
			}

			submit.setCaption(StringConstants.SUBMIT);
		});

		eventNameValue.addValueChangeListener(e -> {
			try {
				eventNameValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				eventNameValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {

				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setEventLinkType("Contract");
				contractEventFile.setEventLinkId(contract.getId());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setUpLoadUser(getCurrentUser());
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {

					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));

						contractEventFileList.add(contractEventFile);
						contractEventFileContainer.removeAllItems();
						contractEventFileContainer.addAll(contractEventFileList);
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
					}

				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}

			}

			private User getCurrentUser() {
				return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
			}
		});

		submit.addClickListener(e -> {
			// 禁用
			submit.setEnabled(false);

			// 验证
			if (eventTypeValue.getValue() == null) {
				NotificationUtil.error("Event Type can not be null!");
				submit.setEnabled(true);
				return;
			}
			if (eventNameValue.getValue() == null) {
				NotificationUtil.error("Event Name can not be null!");
				submit.setEnabled(true);
				return;
			}

			contractShipmentEvents.clear();

			// event类型
			Item eventType = (Item) eventTypeValue.getValue();

			if (eventType.getId() == ItemEnum.getInstance().CONTRACT_EVENT_OBL_RETURN.getId()) {
				if (dhlField.getValue() == null || dhlField.getValue().equals("")) {
					NotificationUtil.error("The OBL Return Event need the DHL!");
					submit.setEnabled(true);
					return;
				}

//				if (contractEventFileList.size() == 0) {
//					NotificationUtil.error("The OBL Return Event need a attachment!");
//					submit.setEnabled(true);
//					return;
//				}
			}

			if (eventType.getId() == ItemEnum.getInstance().CONTRACT_EVENT_CONFIRM_LC_BANK.getId()) {
				if (confirmLcBankComboBox.getValue() == null) {
					NotificationUtil.error("The Confirm LC Bank Event need the Bank!");
					submit.setEnabled(true);
					return;
				}
			}

			// 如果为空，表示新增
			if (contractShipmentEvent == null) {

				// 状态：Confirmed，Signed，Delivered 内部转让事件
				if (eventType.getId() == ItemEnum.getInstance().CONTRACT_EVENT_INTERNAL_TRANSFER.getId()) {
					if (!transferCard.checkSubmit()) {
						submit.setEnabled(true);
						return;
					}

					Contract tmp = contractService.findById(contract == null ? 0 : contract.getId());

					if (tmp == null || tmp.getStatusId() == null || !statusSet.contains(tmp.getStatusId().getId())) {
						NotificationUtil.error(
								"The Contract is not in the Confirmed, Signed and Signed state, can not be transferred.");

						submit.setEnabled(true);
						return;
					}

					ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();
					contractShipmentEvent.setContract(contract);
					contractShipmentEvent.setEventId((Item) eventTypeValue.getValue());
					contractShipmentEvent.setEventTime(eventDateValue.getValue());
					contractShipmentEvent.setCreateBy(getCurrentUser());
					contractShipmentEvent.setEventName(eventNameValue.getValue());
					contractShipmentEvent.setDhl(dhlField.getValue());
					if (confirmLcBankComboBox.getValue() != null)
						contractShipmentEvent.setConfirmLcBank((Company) confirmLcBankComboBox.getValue());
					else
						contractShipmentEvent.setConfirmLcBank(null);

					ContractConfirmedTransfer contractConfirmedTransfer = transferCard.getContractConfirmedTransfer();

					contractShipmentEvent = contractShipmentEventService.saveForTransfer(contractShipmentEvent,
							contractConfirmedTransfer, contractEventFileList);

					contract.setTraderId(contractConfirmedTransfer.getTrader());
					contract.setProfitCenter(contractConfirmedTransfer.getProfitCenter());

					commitAfter();

					return;

				}

				List<Contractresource> contractresources = new ArrayList<>();

				if (resourceValue.getValue() == null) {
					// 将合同所有的资源都添加进去
					contractresources.addAll(contractresourceService.findByContract(contract));
				} else {
					// 只添加选择的资源
					contractresources.add((Contractresource) resourceValue.getValue());
				}

				String eventName = eventNameValue.getValue();
				for (Contractresource contractresource : contractresources) {
					// Vessel Nomination, load quantity, load quality, Disport
					// declaration
					// 特殊Event type同资源下允许存在一条
					
					if (singleSet.contains(eventType.getId())) {
						List<ContractShipmentEvent> list = contractShipmentEventService
									.findByContractresourceAndEventId(contractresource, eventType);
						if (list.size() > 0) {
							NotificationUtil.error(StringConstants.THIS_EVENT_TYPE_HAS_EXIST);
							submit.setEnabled(true);
							return;
						}
					} else if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_SGS
							.getId()) {
						List<ContractShipmentEvent> sgsList = contractShipmentEventService
								.findByContractresourceAndEventId(contractresource, eventType);
						for (ContractShipmentEvent actualEvent : sgsList) {
							if (actualEvent.getEventName().equals(eventName)) {
								NotificationUtil.error("Resource:" + actualEvent.getContractresource().getResourceRef()
										+ " has an event-type event named " + eventName);
								submit.setEnabled(true);
								return;
							}
						}
					} else if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS
							.getId()) {
						List<ContractShipmentEvent> actualList = contractShipmentEventService
								.findByContractresourceAndEventId(contractresource, eventType);
						for (ContractShipmentEvent actualEvent : actualList) {
							if (actualEvent.getEventName().equals(eventName)) {
								NotificationUtil.error("Resource:" + actualEvent.getContractresource().getResourceRef()
										+ " has an event-type event named " + eventName);
								submit.setEnabled(true);
								return;
							}
						}
					} else if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_NOR
							.getId() && dischargePortNorCard != null) {
						// ERP-236
						if (!dischargePortNorCard.checkSubmit()) {
							submit.setEnabled(true);
							return;
						}
					} else if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_CONFIRM_LC_BANK
							.getId()) {
						List<ContractShipmentEvent> confirmLcBankEvents = contractShipmentEventService
								.findByContractresourceAndEventId(contractresource,
										ItemEnum.getInstance().CONTRACT_EVENT_CONFIRM_LC_BANK.getItem());
						if (confirmLcBankEvents.size() > 0) {
							NotificationUtil.error(
									"Resource:" + contractresource.getResourceRef() + " has this kind of event!");
							submit.setEnabled(true);
							return;
						}
					}

					// 装港事件，如果是出口（卖盘），必须确保相应的买盘资源存在，并且买盘资源存在提单
					if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_LOADING_QUANTITY
							.getId()) {
						if (contractresource.getContract().getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER)) {
							Contractresource buyRes = contractresource.getCounterpartyResource();
							if (buyRes == null) {
								NotificationUtil.error("Resource：" + contractresource.getResourceRef()
										+ " has not the Counterparty Resouce!");
								submit.setEnabled(true);
								return;
							}
							if (blResourceMappingService.findBLByResource(buyRes).size() == 0) {
								NotificationUtil.error("Resource：" + contractresource.getResourceRef()
										+ " it`s Counterparty Resouce has not any one BillLading!");
								submit.setEnabled(true);
								return;
							}
						}
					}

					if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_DISPORT_DECLARATION
							.getId()) {
						if (contractresource.getCounterpartyResource() == null) {
							NotificationUtil.error("Resource：" + contractresource.getResourceRef()
									+ " has not the Counterparty Resouce!");
							submit.setEnabled(true);
							return;
						}
						
						List<Ladingbill> ladingbillList = blResourceMappingService.findBLByResource(contractresource);
						BigDecimal loadTotalQty = blResourceMappingService.getLoadTotalQty(contractresource);

						if (ObjectUtils.isEmpty(ladingbillList) || loadTotalQty == null
								|| loadTotalQty.compareTo(new BigDecimal("0")) == 0) {
							NotificationUtil.error(contractresource.getResourceRef()
									+ " resource bill of lading can not be empty, and the total Qty of Bill is greater than 0.");
							submit.setEnabled(true);
							return;
						}
					}
					
					if (contractresource.getContract().getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER
							&& (eventType.getId().equals(ItemConstants.ITEM_VESSEL_NOMINATION)
									|| eventType.getId().equals(ItemConstants.ITEM_VESSEL_MOVEMENT))) {
						if (contractresource.getCounterpartyResource() == null) {
							NotificationUtil.error("Resource：" + contractresource.getResourceRef()
									+ " has not the Counterparty Resouce!");
							submit.setEnabled(true);
							return;
						}
					}
				}

				/*
				 * ZCX 出口合同 新增 Vessel Nomination 和 Vessel Movement 两种状态的 Event的时候， contract 和
				 * resource 使用 进口合同和资源 的 信息
				 */
				for (Contractresource contractresource : contractresources) {
					if (eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_NOR.getId()
							&& dischargePortNorCard != null) {
						// ERP-236
						ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();
						
						contractShipmentEvent.setContract(contract);
						contractShipmentEvent.setContractresource(contractresource);
						contractShipmentEvent.setEventId(eventType);

						contractShipmentEvent.setCreateBy(getCurrentUser());

						if (eventNameValue.getValue() != null && !eventNameValue.getValue().equals(""))
							contractShipmentEvent.setEventName(eventNameValue.getValue());

						dischargePortNorCard.submit(contractShipmentEvent, contractEventFileList);

						continue;
					}

					if (eventType.getId().intValue() != ItemEnum.getInstance().CONTRACT_EVENT_LAYTIME.getId()) {
						ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();

						// 结算指标
						Item aResultsEvent = ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem();

						if (contractresource.getContract().getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER
								&& (eventType.getId().equals(ItemConstants.ITEM_VESSEL_NOMINATION)
										|| eventType.getId().equals(ItemConstants.ITEM_VESSEL_MOVEMENT))) {
							// 使用 进口合同
							contractShipmentEvent.setContract(contractresource.getCounterpartyResource().getContract());
							// 使用 进口资源
							contractShipmentEvent.setContractresource(contractresource.getCounterpartyResource());
						} else {
							contractShipmentEvent.setContract(contract);
							contractShipmentEvent.setContractresource(contractresource);
						}

						contractShipmentEvent.setDhl(dhlField.getValue());
						contractShipmentEvent.setEventId((Item) eventTypeValue.getValue());
						contractShipmentEvent.setEventTime(eventDateValue.getValue());
						contractShipmentEvent.setCreateBy(getCurrentUser());
						if (bLDDMapping != null)
							contractShipmentEvent.setBdmId(bLDDMapping.getId());

						if (ftzportComboBox.getValue() != null) {
							contractShipmentEvent.setUnloadingPort((Port) ftzportComboBox.getValue());
						}

						if (confirmLcBankComboBox.getValue() != null)
							contractShipmentEvent.setConfirmLcBank((Company) confirmLcBankComboBox.getValue());
						else
							contractShipmentEvent.setConfirmLcBank(null);

						if (eventNameValue.getValue() != null && !eventNameValue.getValue().equals(""))
							contractShipmentEvent.setEventName(eventNameValue.getValue());


						if (eventType.getId().intValue() != ItemConstants.ITEM_DISPORT_DECLARATION){
							contractShipmentEvent = contractShipmentEventService.save(contractShipmentEvent,
									contractEventFileList);
						}
						
						if(eventType.getId().intValue() == ItemEnum.getInstance().CONTRACT_EVENT_SGS.getId()) {
							if(contractresource.getCounterpartyResource()!=null) {
								
								List<ContractShipmentEvent> sgsList = contractShipmentEventService
										.findByContractresourceAndEventId(contractresource.getCounterpartyResource(), eventType);
								
								if(sgsList.size() == 0) {
									ContractShipmentEvent importcontractShipmentEvent = new ContractShipmentEvent();
									
									importcontractShipmentEvent.setContract(contractresource.getCounterpartyResource().getContract());
									importcontractShipmentEvent.setContractresource(contractresource.getCounterpartyResource());
									importcontractShipmentEvent.setDhl(dhlField.getValue());
									importcontractShipmentEvent.setEventId((Item) eventTypeValue.getValue());
									importcontractShipmentEvent.setEventTime(eventDateValue.getValue());
									importcontractShipmentEvent.setCreateBy(getCurrentUser());
									importcontractShipmentEvent.setEventName(eventNameValue.getValue());
									contractShipmentEventService.save(importcontractShipmentEvent,
											contractEventFileList);
								}
							}
						}

						if (eventType.getId().intValue() == ItemConstants.ITEM_ACTUAL_RESULTS) {
							List<ResourceComponent> resourceComponentList = getActualResultsParameter(contractresource,
									contractShipmentEvent);
							if (!ObjectUtils.isEmpty(eventTypeContainer.getItemIds())) {
								for (ResourceComponent component : resourceComponentList) {
									resourceComponentService.save(component);
								}
							}
						}

						contractShipmentEvents.add(contractShipmentEvent);

						// ERP-229
						if (movementSet.contains(eventType.getId()) && vesselMovementCard != null) {
							vesselMovementCard.submit(contractShipmentEvent);
						}

						// special
						if (eventType.equals(ItemEnum.getInstance().CONTRACT_EVENT_LOADING_QUANTITY.getItem())) {
							// 新建Loading Quantity Event 以后自动生成一个 Loading Quality Event
							ContractShipmentEvent loadingQualityEvent = new ContractShipmentEvent();
							loadingQualityEvent.setContract(contract);
							loadingQualityEvent.setContractresource(contractresource);
							loadingQualityEvent.setDhl(dhlField.getValue());
							loadingQualityEvent
									.setEventId(ItemEnum.getInstance().CONTRACT_EVENT_LOAD_QUALITY.getItem());
							loadingQualityEvent.setEventTime(eventDateValue.getValue());
							loadingQualityEvent.setCreateBy(getCurrentUser());
							if (bLDDMapping != null)
								loadingQualityEvent.setBdmId(bLDDMapping.getId());

							if (ftzportComboBox.getValue() != null) {
								loadingQualityEvent.setUnloadingPort((Port) ftzportComboBox.getValue());
							}

							if (confirmLcBankComboBox.getValue() != null)
								loadingQualityEvent.setConfirmLcBank((Company) confirmLcBankComboBox.getValue());
							else
								loadingQualityEvent.setConfirmLcBank(null);

							loadingQualityEvent.setEventName(
									ItemEnum.getInstance().CONTRACT_EVENT_LOAD_QUALITY.getItem().getName());

							loadingQualityEvent = contractShipmentEventService.save(loadingQualityEvent,
									contractEventFileList);

						} else if (eventType.equals(ItemEnum.getInstance().CONTRACT_EVENT_DISPORT_QUALITY.getItem())) {
							// 对于Disport Results Event，如果当前资源没有做过结算事件的话则新增一笔
							List<ContractShipmentEvent> actualList = contractShipmentEventService
									.findByContractresourceAndEventId(contractresource,
											ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem());
							if (ObjectUtils.isEmpty(actualList)) {

								// 新增Disport Results Event以后自动生成一个Actual Results Event
								ContractShipmentEvent actualResultEvent = new ContractShipmentEvent();
								actualResultEvent.setContract(contract);
								actualResultEvent.setContractresource(contractresource);
								actualResultEvent.setDhl(dhlField.getValue());
								actualResultEvent
										.setEventId(ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem());
								actualResultEvent.setEventTime(eventDateValue.getValue());
								actualResultEvent.setCreateBy(getCurrentUser());
								if (bLDDMapping != null)
									actualResultEvent.setBdmId(bLDDMapping.getId());

								if (ftzportComboBox.getValue() != null) {
									actualResultEvent.setUnloadingPort((Port) ftzportComboBox.getValue());
								}

								if (confirmLcBankComboBox.getValue() != null)
									actualResultEvent.setConfirmLcBank((Company) confirmLcBankComboBox.getValue());
								else
									actualResultEvent.setConfirmLcBank(null);

								actualResultEvent.setEventName(
										ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem().getName());

								actualResultEvent = contractShipmentEventService.save(actualResultEvent,
										contractEventFileList);
								// 这里暂且不处理指标值，因为不确定有没有宣港事件								
							}
						} else if (eventType
								.equals(ItemEnum.getInstance().CONTRACT_EVENT_DISPORT_DECLARATION.getItem())) {
							// 对于Disport Declaration Event，如果当前资源没有做过结算事件的话则新增一笔
							ContractShipmentEvent arEvent;
							List<ContractShipmentEvent> actualList = contractShipmentEventService
									.findByContractresourceAndEventId(contractresource,
											ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem());
							if (ObjectUtils.isEmpty(actualList)) {

								// 新增宣港以后自动生成一个Actual Results Event
								ContractShipmentEvent actualResultEvent = new ContractShipmentEvent();
								actualResultEvent.setContract(contract);
								actualResultEvent.setContractresource(contractresource);
								actualResultEvent.setDhl(dhlField.getValue());
								actualResultEvent
										.setEventId(ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem());
								actualResultEvent.setEventTime(eventDateValue.getValue());
								actualResultEvent.setCreateBy(getCurrentUser());
								if (bLDDMapping != null)
									actualResultEvent.setBdmId(bLDDMapping.getId());

								if (ftzportComboBox.getValue() != null) {
									actualResultEvent.setUnloadingPort((Port) ftzportComboBox.getValue());
								}

								if (confirmLcBankComboBox.getValue() != null)
									actualResultEvent.setConfirmLcBank((Company) confirmLcBankComboBox.getValue());
								else
									actualResultEvent.setConfirmLcBank(null);

								actualResultEvent.setEventName(
										ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem().getName());

								arEvent = contractShipmentEventService.save(actualResultEvent,
										contractEventFileList);
							}else {
								arEvent = actualList.get(0);
							}

							// 处理指标值，如果结算事件不存在指标值就新增
							
							if (resourceComponentService.findByContractresourceAndEvent(contractresource, arEvent)
									.size() == 0) {
								List<ResourceComponent> resourceComponentList = getActualResultsParameter(
										contractresource, arEvent);
								for (ResourceComponent component : resourceComponentList) {
									resourceComponentService.save(component);
								}
							}

							// 同时处理对手（进口）资源的结算事件情况
							ContractShipmentEvent carEvent;
							List<ContractShipmentEvent> counterpartyResourceActualList = contractShipmentEventService
									.findByContractresourceAndEventId(contractresource.getCounterpartyResource(),
											ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem());
							if (ObjectUtils.isEmpty(counterpartyResourceActualList)) {

								// 新增宣港以后自动生成一个Actual Results Event
								ContractShipmentEvent actualResultEvent = new ContractShipmentEvent();
								actualResultEvent.setContract(contractresource.getCounterpartyResource().getContract());
								actualResultEvent.setContractresource(contractresource.getCounterpartyResource());
								actualResultEvent.setDhl(dhlField.getValue());
								actualResultEvent
										.setEventId(ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem());
								actualResultEvent.setEventTime(eventDateValue.getValue());
								actualResultEvent.setCreateBy(getCurrentUser());
								if (bLDDMapping != null)
									actualResultEvent.setBdmId(bLDDMapping.getId());

								if (ftzportComboBox.getValue() != null) {
									actualResultEvent.setUnloadingPort((Port) ftzportComboBox.getValue());
								}

								if (confirmLcBankComboBox.getValue() != null)
									actualResultEvent.setConfirmLcBank((Company) confirmLcBankComboBox.getValue());
								else
									actualResultEvent.setConfirmLcBank(null);

								actualResultEvent.setEventName(
										ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem().getName());

								carEvent = contractShipmentEventService.save(actualResultEvent,
										buildNewCollection(contractEventFileList,
												contractresource.getCounterpartyResource().getContract().getId()));								
							}else {
								carEvent = counterpartyResourceActualList.get(0);
							}
							
							// 处理指标值，如果结算事件不存在指标值就新增							
							if (resourceComponentService.findByContractresourceAndEvent(contractresource.getCounterpartyResource(), carEvent)
									.size() == 0) {
								List<ResourceComponent> resourceComponentList = getActualResultsParameter(
										contractresource.getCounterpartyResource(), carEvent);								
								for (ResourceComponent component : resourceComponentList) {
									resourceComponentService.save(component);
								}
								
							}
							
						} else if (eventType.equals(ItemEnum.getInstance().CONTRACT_EVENT_OBL_RETURN.getItem())) {
							// OBL Return 模块会新增OBL Return事件，该事件是针对宣泄港对应的出口资源。需要在对应的进口资源也生成一个事件
							Contractresource counterpartyResource = contractresource.getCounterpartyResource();
							ContractShipmentEvent oblReturnEvent = new ContractShipmentEvent();
							oblReturnEvent.setContract(counterpartyResource.getContract());
							oblReturnEvent.setContractresource(counterpartyResource);
							oblReturnEvent.setDhl(dhlField.getValue());
							oblReturnEvent.setEventId(ItemEnum.getInstance().CONTRACT_EVENT_OBL_RETURN.getItem());
							oblReturnEvent.setEventTime(eventDateValue.getValue());
							oblReturnEvent.setCreateBy(getCurrentUser());
							if (bLDDMapping != null)
								oblReturnEvent.setBdmId(bLDDMapping.getId());

							if (ftzportComboBox.getValue() != null) {
								oblReturnEvent.setUnloadingPort((Port) ftzportComboBox.getValue());
							}

							if (confirmLcBankComboBox.getValue() != null)
								oblReturnEvent.setConfirmLcBank((Company) confirmLcBankComboBox.getValue());
							else
								oblReturnEvent.setConfirmLcBank(null);

							oblReturnEvent
									.setEventName(ItemEnum.getInstance().CONTRACT_EVENT_OBL_RETURN.getItem().getName());

							contractShipmentEventService.save(oblReturnEvent, buildNewCollection(contractEventFileList,
									counterpartyResource.getContract().getId()));

						} else if(eventType.equals(ItemEnum.getInstance().CONTRACT_EVENT_FTZ_PORT.getItem())) {
							Contractresource counterpartyResource = contractresource.getCounterpartyResource();
							ContractShipmentEvent ftzoblReturnEvent = new ContractShipmentEvent();
							if(counterpartyResource!=null) {
								ftzoblReturnEvent.setContract(counterpartyResource.getContract());
								ftzoblReturnEvent.setContractresource(counterpartyResource);
							}else {
								ftzoblReturnEvent.setContract(contractresource.getContract());
								ftzoblReturnEvent.setContractresource(contractresource);
							}
							ftzoblReturnEvent.setEventId(ItemEnum.getInstance().CONTRACT_EVENT_FTZ_PORT.getItem());
							ftzoblReturnEvent.setEventTime(eventDateValue.getValue());
							ftzoblReturnEvent.setCreateBy(getCurrentUser());

							if (ftzportComboBox.getValue() != null) {
								ftzoblReturnEvent.setUnloadingPort((Port) ftzportComboBox.getValue());
							}else {
								NotificationUtil.error(contractresource.getResourceRef()
										+ " unload port can not be empty.");
								submit.setEnabled(true);
								return;
							}

							ftzoblReturnEvent
									.setEventName(ItemEnum.getInstance().CONTRACT_EVENT_FTZ_PORT.getItem().getName());
							if(counterpartyResource!=null) {
								contractShipmentEventService.save(ftzoblReturnEvent, buildNewCollection(contractEventFileList,
									counterpartyResource.getContract().getId()));
							}else {
								contractShipmentEventService.save(ftzoblReturnEvent, buildNewCollection(contractEventFileList,
									contractresource.getContract().getId()));
							}
						}

					} else {
						List<DisportDeclaration> ddports;
						if (contractresource.getContract().getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER) {
							ddports = disportDeclarationService.findByResourceCounterpartyResource(contractresource);
						} else {
							ddports = disportDeclarationService.findByResource(contractresource);
						}
						if (ddports.size() == 0) {
							NotificationUtil.error("No Disport Declaration Event!");
						}
						for (DisportDeclaration dd : ddports) {
							ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();
							contractShipmentEvent.setContract(contract);
							contractShipmentEvent.setContractresource(contractresource);
							contractShipmentEvent.setEventId((Item) eventTypeValue.getValue());
							contractShipmentEvent.setEventTime(eventDateValue.getValue());
							contractShipmentEvent.setCreateBy(getCurrentUser());
							contractShipmentEvent.setEventName(eventNameValue.getValue());
							contractShipmentEvent.setDhl(dhlField.getValue());
							contractShipmentEvent.setUnloadingPort(dd.getPort());
							if (confirmLcBankComboBox.getValue() != null)
								contractShipmentEvent.setConfirmLcBank((Company) confirmLcBankComboBox.getValue());
							else
								contractShipmentEvent.setConfirmLcBank(null);
							contractShipmentEvent = contractShipmentEventService.save(contractShipmentEvent,
									contractEventFileList);
							contractShipmentEvents.add(contractShipmentEvent);
						}
					}
				}
			} else {// 修改
				// 修改时，资源不允许为空
				if (resourceValue.getValue() == null) {
					NotificationUtil.error("Resource can not be null");
					submit.setEnabled(true);
					return;
				}

				// 同一资源项下不能有相同Event Name的 Actual Results Event
				// 选择的资源
				Contractresource selectRes = (Contractresource) resourceValue.getValue();

				if (eventType.getId().equals(ItemConstants.ITEM_ACTUAL_RESULTS)) {

					// 事件的名称
					String eventName = eventNameValue.getValue();
					List<ContractShipmentEvent> events = contractShipmentEventService
							.findByContractresourceAndEventId(selectRes, eventType);

					for (ContractShipmentEvent event : events) {
						if (event.getId().equals(contractShipmentEvent.getId()))
							continue;
						if (event.getEventName().equals(eventName)) {
							NotificationUtil.error("Current Resource has an event-type event named " + eventName);
							submit.setEnabled(true);
							return;
						}
					}
				} else if (eventType.getId().equals(ItemConstants.ITEM_LOADING_QUANTITY)) {
					// 装港事件，如果是出口（卖盘），必须确保相应的买盘资源存在，并且存在提单
					if (selectRes.getContract().getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER)) {
						Contractresource buyRes = selectRes.getCounterpartyResource();
						if (buyRes == null) {
							NotificationUtil.error("Current Resource has not the Counterparty Resouce!");
							submit.setEnabled(true);
							return;
						}
						if (blResourceMappingService.findBLByResource(buyRes).size() == 0) {
							NotificationUtil.error("Counterparty Resouce has not any one BillLading!");
							submit.setEnabled(true);
							return;
						}
					}
				}else if(eventType.equals(ItemEnum.getInstance().CONTRACT_EVENT_FTZ_PORT.getItem())) {
					if (ftzportComboBox.getValue() == null) {
						NotificationUtil.error("Unload port can not be empty.");
						submit.setEnabled(true);
						return;
					}else {
						contractShipmentEvent.setUnloadingPort((Port) ftzportComboBox.getValue());
					}
				}
				contractShipmentEvent.setDhl(dhlField.getValue());
				contractShipmentEvent.setEventId((Item) eventTypeValue.getValue());
				contractShipmentEvent.setEventTime(eventDateValue.getValue());
				if (eventNameValue.getValue() != null && !eventNameValue.getValue().equals(""))
					contractShipmentEvent.setEventName(eventNameValue.getValue());
				if (resourceValue.getValue() != null)
					contractShipmentEvent.setContractresource((Contractresource) resourceValue.getValue());
				if (confirmLcBankComboBox.getValue() != null)
					contractShipmentEvent.setConfirmLcBank((Company) confirmLcBankComboBox.getValue());
				else
					contractShipmentEvent.setConfirmLcBank(null);

				if (!checkSubmit((Item) eventTypeValue.getValue(), (Contractresource) resourceValue.getValue())) {
					submit.setEnabled(true);
					return;
				}

				if (eventType.getId().intValue() != ItemConstants.ITEM_DISPORT_DECLARATION) {
					contractShipmentEventService.save(contractShipmentEvent, contractEventFileList);
				}

				// ERP-229
				if (movementSet.contains(eventType.getId())) {
					vesselMovementCard = context.getBean(VesselMovementEventCard.class);
					vesselMovementCard.initEditEvent(contractShipmentEvent);
					vesselMovementCard.submit(contractShipmentEvent);
				}

				contractShipmentEvents.add(contractShipmentEvent);
			}

			commitAfter();
		});
	}

	private Set<ContractEventFile> buildNewCollection(Set<ContractEventFile> contractEventFileLis,
			Integer eventLinkId) {
		Set<ContractEventFile> newContractEventFileLis = new HashSet();
		for (ContractEventFile file : contractEventFileLis) {
			ContractEventFile newFile = new ContractEventFile();
			BeanUtils.copyProperties(file, newFile, "eventLinkId");
			newFile.setEventLinkId(eventLinkId);
			newContractEventFileLis.add(newFile);
		}
		return newContractEventFileLis;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private void deleteFile(ContractEventFile contractEventFile) {
		// 删除
		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
			if (contractEventFile.getId() != null) {
				contractEventFileService.delete(contractEventFile);
			}
			contractEventFileList.remove(contractEventFile);
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
		}

	}

	private boolean checkSubmit(Item eventType, Contractresource contractresource) {
		if (eventType == null || eventType.getId() == null || eventType.getId() == 0) {
			NotificationUtil.error("Event Type can not be null.");
			return false;
		}

		if (contractresource == null || contractresource.getId() == null) {
			return false;
		}

		switch (eventType.getId().intValue()) {
		case ItemConstants.ITEM_DISPORT_DECLARATION:
			List<Ladingbill> ladingbillList = blResourceMappingService.findBLByResource(contractresource);
			BigDecimal loadTotalQty = blResourceMappingService.getLoadTotalQty(contractresource);

			if (ObjectUtils.isEmpty(ladingbillList) || loadTotalQty == null
					|| loadTotalQty.compareTo(new BigDecimal("0")) == 0) {
				NotificationUtil.error(contractresource.getResourceRef()
						+ " resource bill of lading can not be empty, and the total Qty of Bill is greater than 0.");
				return false;
			}

			break;
		default:
			break;
		}

		return true;
	}

	// 查询出该合同关联的资源

	public void initNewEvent(Contract contract) {
		this.contract = contract;

		buildData();

		if (contract != null) {
			// 进口合同不可以新增Disport Declaration Event,BL Transfer Evnet
			if (contract.getRoleId() != null && contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_BUYER)) {
				Item item = itemService.findById(ItemConstants.ITEM_DISPORT_DECLARATION);
				eventTypeContainer.removeItem(item);

				Item it = itemService.findById(ItemConstants.ITEM_BL_TRANSFER);
				eventTypeContainer.removeItem(it);

			}

			if (contract.getStatusId() == null && !statusSet.contains(contract.getStatusId().getId())) {
				Item item = ItemEnum.getInstance().CONTRACT_EVENT_INTERNAL_TRANSFER.getItem();
				eventTypeContainer.removeItem(item);
			}

			cardLayout.removeAllComponents();

			transferCard = context.getBean(TransferCard.class);
			transferCard.init(contract);

			vesselMovementCard = context.getBean(VesselMovementEventCard.class);
			vesselMovementCard.initNewEvent();

			// ERP-236
			eventTypeContainer.addItem(ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_NOR.getItem());

			dischargePortNorCard = context.getBean(DischargePortNorCard.class);
			dischargePortNorCard.initNewEvent();
		}

		eventTypeContainer.removeItem(ItemEnum.getInstance().CONTRACT_EVENT_OBL_RETURN.getItem());
	}

	// OBL Return Event
	public void initNewEventForOblReturnEvent(BLDDMapping bLDDMapping) {
		//
		Contractresource resource = bLDDMapping.getDisportDeclaration().getResource();

		//
		initNewEvent(resource.getContract());

		// OBL RETURN TYPE EVENT
		eventTypeContainer.addItem(ItemEnum.getInstance().CONTRACT_EVENT_OBL_RETURN.getItem());
		eventTypeValue.setValue(ItemEnum.getInstance().CONTRACT_EVENT_OBL_RETURN.getItem());

		// Special Resource
		List<Contractresource> resoruces = resourceValueContainer.getItemIds();
		for (Contractresource res : resoruces) {
			if (res.getId().equals(resource.getId())) {
				resourceValue.setValue(res);
				break;
			}
		}

		//
		this.bLDDMapping = bLDDMapping;
	}

	public void initEditData(ContractShipmentEvent contractShipmentEvent) {
		this.contractShipmentEvent = contractShipmentEvent;
		this.contract = contractShipmentEvent.getContract();
		if (contractShipmentEvent.getBdmId() != null)
			this.bLDDMapping = bLDDMappingService.findById(contractShipmentEvent.getBdmId());
		buildData();

		// Loading Quality Event/Actual Results Event
		if (contractShipmentEvent.getEventId().equals(ItemEnum.getInstance().CONTRACT_EVENT_LOAD_QUALITY.getItem())) {
			eventTypeContainer.addBean(ItemEnum.getInstance().CONTRACT_EVENT_LOAD_QUALITY.getItem());

		} else if (contractShipmentEvent.getEventId()
				.equals(ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem())) {
			eventTypeContainer.addBean(ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem());
		} else if (contractShipmentEvent.getEventId()
				.equals(ItemEnum.getInstance().CONTRACT_EVENT_NOTICE_OF_ARRIVAL.getItem())) {
			eventTypeContainer.addBean(ItemEnum.getInstance().CONTRACT_EVENT_NOTICE_OF_ARRIVAL.getItem());
		}

		eventTypeValue.setValue(contractShipmentEvent.getEventId());
		eventNameValue.setValue(StringUtils.ObjectToString(contractShipmentEvent.getEventName()));
		eventDateValue.setValue(contractShipmentEvent.getEventTime());
		resourceValue.setValue(contractShipmentEvent.getContractresource());
		if (contractShipmentEvent.getDhl() != null)
			dhlField.setValue(contractShipmentEvent.getDhl());

		if (contractShipmentEvent.getConfirmLcBank() != null)
			confirmLcBankComboBox.setValue(contractShipmentEvent.getConfirmLcBank());
		// Init already exists attachment
		if (contractShipmentEvent.getContractEventFileList() != null) {
			contractEventFileList.addAll(contractShipmentEvent.getContractEventFileList());
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
		}

		if (contract != null) {
			// 进口合同不可以新增Disport Declaration Event,BL Transfer Evnet
			if (contract.getRoleId() != null && contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_BUYER)) {
				Item item = itemService.findById(ItemConstants.ITEM_DISPORT_DECLARATION);
				eventTypeContainer.removeItem(item);

				Item it = itemService.findById(ItemConstants.ITEM_BL_TRANSFER);
				eventTypeContainer.removeItem(it);
			}
		}
		
		if(contractShipmentEvent.getUnloadingPort()!=null) {
			ftzportComboBox.setValue(contractShipmentEvent.getUnloadingPort());
		}

		// 内部转让事件不支持修改
		Item item = ItemEnum.getInstance().CONTRACT_EVENT_INTERNAL_TRANSFER.getItem();
		eventTypeContainer.removeItem(item);

		// ERP-229, ERP-236不支持修改
		cardLayout.removeAllComponents();

		transferCard = null;
		vesselMovementCard = null;
		dischargePortNorCard = null;
	}

	/*
	 * 初始化基础数据
	 */
	private void buildData() {
		/*
		 * ERP-229 船动态在 Vessel Nomination, load quantity, load quality, Disport
		 * declaration中分别加入Vsl movement 的字段，设为必填项。
		 */
		movementSet = new HashSet<>();
		movementSet.add(ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getId());
		
		singleSet = new HashSet<>();
		singleSet.add(ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getId());
		singleSet.add(ItemEnum.getInstance().CONTRACT_EVENT_DISPORT_DECLARATION.getId());
		singleSet.add(ItemEnum.getInstance().CONTRACT_EVENT_LOADING_QUANTITY.getId());
		singleSet.add(ItemEnum.getInstance().CONTRACT_EVENT_SETTLEMENT_DATE.getId());

		ItemGroup eventTypeGroup = itemGroupService.findByName(ItemGroupConst.Contract_Event);
		eventTypeList = itemService.findByItemGroup(eventTypeGroup);

		// for (Item item : eventTypeList) {
		// if (item.getId().equals(ItemConstants.CONTRACT_CREATE)) {
		// eventTypeList.remove(item);
		// break;
		// }
		// if (item.getId().equals(ItemConstants.ITEM_NOTICE_OF_ARRIVAL)) {
		// eventTypeList.remove(item);
		// break;
		// }
		// }

		eventTypeList.remove(ItemEnum.getInstance().CONTRACT_CREATE.getItem());
		eventTypeList.remove(ItemEnum.getInstance().CONTRACT_EVENT_NOTICE_OF_ARRIVAL.getItem());
		eventTypeList.remove(ItemEnum.getInstance().CONTRACT_EVENT_LOAD_QUALITY.getItem());
		eventTypeList.remove(ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem());

		eventTypeContainer.removeAllItems();
		eventTypeContainer.addAll(eventTypeList);

		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		resourceValueContainer.removeAllItems();
		resourceValueContainer.addAll(resourceList);

		// 状态：Confirmed，Signed，Delivered 内部转让事件
		statusSet = new HashSet<>();
		statusSet.add(ContractStatusEnum.getInstance().Contract_Confirmed.getId());
		statusSet.add(ContractStatusEnum.getInstance().Contract_Signed.getId());
		statusSet.add(ContractStatusEnum.getInstance().Contract_Delivered.getId());
	}

	// 提交后关闭
	public void commitAfter() {
		close();

		// 如果未选择事件则刷新当前界面
		if (eventTypeValue.getValue() == null || contractShipmentEvents.size() == 0) {
			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.getContractDetailEventView().initDate(contract);
		}

		ContractDetail view;
		// 取出事件类型
		Item eventType = (Item) eventTypeValue.getValue();
		// 根据事件类型的不同跳转到不同的界面进行后续相关的处理
		switch ((int) eventType.getId()) {
		case ItemConstants.ITEM_VESSEL_NOMINATION:
			// 报船
			UI.getCurrent().getNavigator().navigateTo(VesselNominationView.VESSEL_NOMINATION_VIEW);
			VesselNominationView NominationView = (VesselNominationView) UI.getCurrent().getNavigator()
					.getCurrentView();
			NominationView.init(contractShipmentEvents);
			break;
		// 跳转
		case ItemConstants.ITEM_VESSEL_MOVEMENT:
			// 跳转到Vessel Movement处理界面
			UI.getCurrent().getNavigator().navigateTo(VesselMovementView.VESSEL_MOVEMENT_VIEW);
			VesselMovementView Movementview = (VesselMovementView) UI.getCurrent().getNavigator().getCurrentView();
			Movementview.init(contractShipmentEvents);
			break;
		case ItemConstants.ITEM_LOI:
			// 装港指标
			view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.setSelectedTab(view.getLoiView());
			break;
		case ItemConstants.ITEM_BL_TRANSFER:
			// 装港指标
			view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.setSelectedTab(view.getTransferView());
			break;
		case ItemConstants.ITEM_LOADING_QUALITY:
			view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.setSelectedTab(view.getParameterSheet());
			break;
		case ItemConstants.ITEM_DISPORT_RESULTS:
			view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.setSelectedTab(view.getParameterSheet());
			break;
		case ItemConstants.ITEM_ACTUAL_RESULTS:
			// Loading Quality
			view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.setSelectedTab(view.getParameterSheet());
			break;
		case ItemConstants.ITEM_LOADING_QUANTITY:
			// 报船
			UI.getCurrent().getNavigator().navigateTo(LoadingQuantityView.LOADING_QUANTITY_VIEW);
			LoadingQuantityView loadingQuantityView = (LoadingQuantityView) UI.getCurrent().getNavigator()
					.getCurrentView();
			loadingQuantityView.init(contractShipmentEvents);
			break;
		case ItemConstants.ITEM_DISPORT_DECLARATION:
			UI.getCurrent().getNavigator().navigateTo(DisportDeclarationEventView.DISPORT_DECLARATION_VIEW);
			DisportDeclarationEventView DisportDeclarationview = (DisportDeclarationEventView) UI.getCurrent()
					.getNavigator().getCurrentView();
			DisportDeclarationview.init(contractShipmentEvents);
			break;
		// 跳转
		case ItemConstants.ITEM_Laytime:
			UI.getCurrent().getNavigator().navigateTo(LayTimeView.LAYTIME_VIEW);
			LayTimeView layTimeView = (LayTimeView) UI.getCurrent().getNavigator().getCurrentView();
			layTimeView.init(contractShipmentEvents);
			break;
		default:
			// OBL Return View donot need refresh
			if (bLDDMapping != null)
				break;

			// 刷新当前界面
			view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.getContractDetailEventView().initDate(contract);

			if (eventType.getId() == ItemEnum.getInstance().CONTRACT_EVENT_INTERNAL_TRANSFER.getId()) {
				view.getMainSheet().initDate(contract);
			}

			if (eventType.getId() == ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_NOR.getId()) {
				view.getMainSheet().initDate(contract);
			}

			break;
		}

	}

	private List<ResourceComponent> getActualResultsParameter(Contractresource contractresource,
			ContractShipmentEvent event) {

		List<ResourceComponent> list = new ArrayList<ResourceComponent>();

		if (contractresource == null || contractresource.getId() == null || event == null || event.getId() == null)
			return list;

		// 合同类型：买盘、卖盘
		boolean isSell = contractresource.getContract().getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER);

		// 根据资源获取所有指标，包括合同值、装港、卸港、结算等。
		List<ResourceComponent> resourceComponents = resourceComponentService.findByContractresource(contractresource);

		if (ObjectUtils.isEmpty(resourceComponents))
			return list;

		// 根据提单值来过滤，刚好可以将合同指标排除在外，后续的操作基于此集合来处理。
		List<ResourceComponent> resourceComponentList = new ArrayList<ResourceComponent>();
		for (ResourceComponent component : resourceComponents) {
			if (component.getBl() == null)
				continue;
			if (StringUtils.isTrimEmpty(component.getComponentValueStage()))
				continue;
			resourceComponentList.add(component);
		}

		// 存值
		List<List<BigDecimal>> arrList = new ArrayList<>();
		// 存值对应的阶段类型
		List<List<Integer>> mrkList = new ArrayList<>();
		// 提单编号_宣港ID_#priceCode: index
		Map<String, Integer> count = new HashMap<>();
		// index: 提单编号_宣港ID_#priceCode
		Map<Integer, String> key = new HashMap<>();
		// index: resourceComponent
		Map<Integer, ResourceComponent> componentMap = new HashMap<>();

		// 索引，该值会自增长。
		int index = 0;

		for (ResourceComponent component : resourceComponentList) {
			// 提单编号
			String blRef = "";

			// 当前指标的阶段类型
			int mark = 0;

			String componentName = component.getComponentValueStage();
			StringTokenizer st = new StringTokenizer(componentName, "|");
			// 对名称进行分割，如“I/E SHP-083/2017|Load|SAN NICOLAS PORT,PERU”
			// 分割成：“I/ESHP-083/2017”、“Load”、“SAN NICOLAS PORT,PERU”。
			Vector<String> elements = new Vector<>();
			while (st.hasMoreElements()) {
				elements.addElement(st.nextToken().trim());
			}

			// 应该都是3个
			if (elements.size() >= 2) {
				blRef = (String) elements.get(0);
				String flag = (String) elements.get(1);
				if (flag.equals("Load")) {
					mark = 1;
				} else if (flag.equals("Disport")) {
					mark = 2;
				} else if (flag.equals("SGS Results")) {
					mark = 3;
				}
			}

			if (mark == 0)
				continue;

			String name = blRef + "_";

			// 装港逻辑，这里有点类似Parameter，以装港为主。
			// 对于一个装港指标来说，有几个宣港，就有几个对应的结算指标
			if (mark == 1 && bLDDMapping!=null) {
				Ladingbill bl = component.getBl();

				if (isSell) {// 卖盘
					List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(bl);
					if (ObjectUtils.isEmpty(bLDDMappings)) {
						componentName = bl.getBlRef() + "|Actual Results";

						if (bLDDMapping.getDisportDeclaration()!=null && bLDDMapping.getDisportDeclaration().getPort() != null)
							componentName += StringUtils
									.ObjectToString(bLDDMapping.getDisportDeclaration().getPort().getName());
						component.setComponentValueStage(componentName);
						component.setDisportDeclaration(null);

						// name += 0;
						String tempName = name + 0;

						// index = setList(name, mark, component, arrList,
						// mrkList, index, count, key, componentMap);
						index = setList(tempName, mark, component, arrList, mrkList, index, count, key, componentMap);
					} else {
						for (BLDDMapping bLDDMapping : bLDDMappings) {
							if (bLDDMapping.getDisportDeclaration() == null)
								continue;

							componentName = bLDDMapping.getBl().getBlRef() + "|Actual Results|";
							if (bLDDMapping.getDisportDeclaration().getPort() != null)
								componentName += StringUtils
										.ObjectToString(bLDDMapping.getDisportDeclaration().getPort().getName());

							component.setComponentValueStage(componentName);
							component.setDisportDeclaration(bLDDMapping.getDisportDeclaration());

							// name +=
							// bLDDMapping.getDisportDeclaration().getId();
							String tempName = name + bLDDMapping.getDisportDeclaration().getId();

							// index = setList(name, mark, component, arrList,
							// mrkList, index, count, key, componentMap);
							index = setList(tempName, mark, component, arrList, mrkList, index, count, key,
									componentMap);
						}
					}
				} else {// 买盘
					boolean nullDD = true;
					// 获取买盘提单对应的出口提单
					List<Ladingbill> ladingbills = blMappingService.findByParentBL(bl);
					for (Ladingbill tmp : ladingbills) {
						List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(tmp);
						if (ObjectUtils.isEmpty(bLDDMappings))
							continue;

						for (BLDDMapping bLDDMapping : bLDDMappings) {
							if (bLDDMapping.getDisportDeclaration() == null)
								continue;

							nullDD = false;

							componentName = bLDDMapping.getBl().getBlRef() + "|Actual Results|";
							if (bLDDMapping.getDisportDeclaration().getPort() != null)
								componentName += StringUtils
										.ObjectToString(bLDDMapping.getDisportDeclaration().getPort().getName());

							component.setComponentValueStage(componentName);
							component.setDisportDeclaration(bLDDMapping.getDisportDeclaration());
							component.setBl(bLDDMapping.getBl());

							// name +=
							// bLDDMapping.getDisportDeclaration().getId();
							String tempName = name + bLDDMapping.getDisportDeclaration().getId();

							// index = setList(name, mark, component, arrList,
							// mrkList, index, count, key, componentMap);
							index = setList(tempName, mark, component, arrList, mrkList, index, count, key,
									componentMap);
						}
					}

				}
			} else {
				// 下面的是宣港和结算
				if (component.getDisportDeclaration() == null)
					continue;

				// name += component.getDisportDeclaration().getId();
				String tempName = name + component.getDisportDeclaration().getId();

				// index = setList(name, mark, component, arrList, mrkList,
				// index, count, key, componentMap);
				index = setList(tempName, mark, component, arrList, mrkList, index, count, key, componentMap);
			}
		}

		return getResourceComponentList(contractresource, event, arrList, mrkList, count, key, componentMap);
	}

	private int setList(String name, int mark, ResourceComponent component, List<List<BigDecimal>> arrList,
			List<List<Integer>> mrkList, int index, Map<String, Integer> count, Map<Integer, String> key,
			Map<Integer, ResourceComponent> componentMap) {
		String code = name + "#" + component.getPriceComponent().getComponentCode();
		BigDecimal value = component.getValue() == null ? new BigDecimal("0") : component.getValue();

		List<BigDecimal> arr = null;
		List<Integer> mrk = null;
		if (count.containsKey(code)) {
			arr = arrList.get(count.get(code));
			mrk = mrkList.get(count.get(code));
		} else {
			arr = new ArrayList<BigDecimal>();
			arrList.add(arr);
			mrk = new ArrayList<Integer>();
			mrkList.add(mrk);

			count.put(code, index);
			key.put(index, code);
			componentMap.put(index, component);

			index++;
		}

		arr.add(value);
		mrk.add(mark);

		return index;
	}

	private List<ResourceComponent> getResourceComponentList(Contractresource contractresource,
			ContractShipmentEvent event, List<List<BigDecimal>> arrList, List<List<Integer>> mrkList,
			Map<String, Integer> count, Map<Integer, String> key, Map<Integer, ResourceComponent> componentMap) {
		List<ResourceComponent> list = new ArrayList<ResourceComponent>();

		if (contractresource == null || contractresource.getId() == null || event == null || event.getId() == null)
			return list;

		if (ObjectUtils.isEmpty(arrList) || ObjectUtils.isEmpty(mrkList) || arrList.size() != mrkList.size())
			return list;

		String WeightSettlement = "CIQ";
		if (contractresource.getSettlement() != null
				&& !StringUtils.isTrimEmpty(contractresource.getSettlement().getName()))
			WeightSettlement = contractresource.getSettlement().getName();

		String FeSettlement = "CIQ";
		if (contractresource.getFeSettlement() != null
				&& !StringUtils.isTrimEmpty(contractresource.getFeSettlement().getName()))
			FeSettlement = contractresource.getFeSettlement().getName();

		String ChemicalSettlement = "CIQ";
		if (contractresource.getChemicalSettlement() != null
				&& !StringUtils.isTrimEmpty(contractresource.getChemicalSettlement().getName()))
			ChemicalSettlement = contractresource.getChemicalSettlement().getName();

		int index = 0;
		for (List<BigDecimal> arr : arrList) {
			String code = key.get(index);

			if (code.split("#").length < 2)
				continue;

			String name = code.split("#")[0];
			String componentCode = code.split("#")[1];

			if (name.split("_").length < 2)
				continue;

			List<Integer> mrk = mrkList.get(count.get(code));

			if (ObjectUtils.isEmpty(mrk) || arr.size() != mrk.size())
				continue;

			ResourceComponent component = componentMap.get(index);
			if (component == null)
				continue;

			int componentType = 0;
			if (component.getPriceComponent() != null && component.getPriceComponent().getComponentType() != null)
				componentType = component.getPriceComponent().getComponentType().getId().intValue();

			if (componentType == 0)
				continue;

			ResourceComponent tmp = new ResourceComponent();
			list.add(tmp);

			String componentName = component.getComponentValueStage();
			componentName = componentName.replace("Load", "Actual Results");
			componentName = componentName.replace("Disport", "Actual Results");
			componentName = componentName.replace("SGS Results", "Actual Results");

			tmp.setComponentValueStage(componentName);
			tmp.setContractresource(contractresource);
			tmp.setDisportDeclaration(component.getDisportDeclaration());
			tmp.setBl(component.getBl());
			tmp.setEvent(event);
			tmp.setPriceComponent(component.getPriceComponent());

			Commodity commodity = commodityService.findById(contractresource.getCommodityId());

			switch (componentType) {
			case ItemConstants.ITEM_COMMODITY_COMPONENT:
				// 化学指标
				if (componentCode.toLowerCase().equals("fe"))
					tmp.setValue(average(arr, mrk, FeSettlement, commodity, componentType));
				else
					tmp.setValue(average(arr, mrk, ChemicalSettlement, commodity, componentType));
				break;
			case ItemConstants.ITEM_PHYSICAL_COMPONENT:
				// 物理指标
				tmp.setValue(average(arr, mrk, ChemicalSettlement, commodity, componentType));
				break;
			case ItemConstants.ITEM_QUANTITY_COMPONENT:
				// 重量指标
				tmp.setValue(average(arr, mrk, WeightSettlement, commodity, componentType));
				break;
			default:
				tmp.setValue(average(arr, mrk, "CIQ", commodity, componentType));
				break;
			}

			index++;
		}

		return list;
	}

	/**
	 * 平均值
	 * 
	 * @param arr
	 * @param mrk
	 * @return
	 */
	protected BigDecimal average(List<BigDecimal> arr, List<Integer> mrk, String settlement, Commodity commodity,
			int componentType) {
		BigDecimal ave = new BigDecimal(0);

		if (ObjectUtils.isEmpty(arr) || ObjectUtils.isEmpty(mrk) || arr.size() != mrk.size())
			return ave;

		BigDecimal sumLP = new BigDecimal(0);
		int countLP = 0;
		BigDecimal sumCIQ = new BigDecimal(0);
		int countCIQ = 0;
		BigDecimal sumSGS = new BigDecimal(0);
		int countSGS = 0;
		// 下面的循环代码没问题，但用汇总这个概念不太合适，各种类型的值，最多只会有一个。
		for (int i = 0; i < arr.size(); i++) {
			switch (mrk.get(i)) {
			case 1:
				if (countLP > 0)
					break;
				sumLP = sumLP.add(arr.get(i));
				countLP++;
				break;
			case 2:
				if (countCIQ > 0)
					break;
				sumCIQ = sumCIQ.add(arr.get(i));
				countCIQ++;
				break;
			case 3:
				if (countSGS > 0)
					break;
				sumSGS = sumSGS.add(arr.get(i));
				countSGS++;
				break;
			default:
				break;
			}
		}

		BigDecimal sum = new BigDecimal(0);
		int count = 0;

		switch (settlement) {
		case "LP":
			if (countLP > 0)
				ave = sumLP.divide(new BigDecimal(countLP), 3, BigDecimal.ROUND_HALF_UP);
			break;
		case "CIQ":
			if (countCIQ > 0)
				ave = sumCIQ.divide(new BigDecimal(countCIQ), 3, BigDecimal.ROUND_HALF_UP);
			break;
		case "LP VS CIQ":
			// 这里需要针对FMG、BHP这两种做特殊处理。
			if (commodity.getDescription().contains("FMG")) {
				if (componentType == ItemConstants.ITEM_QUANTITY_COMPONENT && sumLP.compareTo(new BigDecimal(0))>0) {
					// 重量指标：|CIQ QUANTITY-BL QUANTITY|/BL QUANTITY
					// >0.005时取平均，小于等于0.005时取CIQ值
					if (sumCIQ.subtract(sumLP).abs().divide(sumLP, 3, BigDecimal.ROUND_HALF_UP)
							.compareTo(new BigDecimal("0.005")) > 0) {
						sum = sumLP.add(sumCIQ);
						count = countLP + countCIQ;

						if (count > 0)
							ave = sum.divide(new BigDecimal(count), 3, BigDecimal.ROUND_HALF_UP);
					} else {
						ave = sumCIQ;
					}

				} else {
					// 其他指标：当CIQ与LOADPORT RESULT的差距>0.5时取平均，小于等于0.5时，取CIQ值；
					if (sumLP.subtract(sumCIQ).abs().compareTo(new BigDecimal("0.5")) > 0) {
						sum = sumLP.add(sumCIQ);
						count = countLP + countCIQ;

						if (count > 0)
							ave = sum.divide(new BigDecimal(count), 3, BigDecimal.ROUND_HALF_UP);
					} else {
						ave = sumCIQ;
					}
				}

			} else if (commodity.getDescription().contains("BHP")) {
				if (componentType == ItemConstants.ITEM_QUANTITY_COMPONENT&& sumLP.compareTo(new BigDecimal(0))>0) {
					// 重量指标：0.003<|bl quantity-ciq quantity|/bl
					// quantity<0.008时取平均，小于等于0.003时取CIQ值，>0.8时协商决定
					BigDecimal dv = sumCIQ.subtract(sumLP).abs().divide(sumLP, 3, BigDecimal.ROUND_HALF_UP);
					if (dv.compareTo(new BigDecimal("0.003")) > 0 && dv.compareTo(new BigDecimal("0.008")) < 0) {
						sum = sumLP.add(sumCIQ);
						count = countLP + countCIQ;

						if (count > 0)
							ave = sum.divide(new BigDecimal(count), 3, BigDecimal.ROUND_HALF_UP);
					} else if (dv.compareTo(new BigDecimal("0.003")) <= 0) {
						ave = sumCIQ;
					}

				} else {
					// 其他指标：0.3<load port
					// result与ciq值的差距<0.8时，取平均，小于等于0.3时取CIQ值，>0.8时双方协商决定
					BigDecimal dv = sumLP.subtract(sumCIQ).abs();
					if (dv.compareTo(new BigDecimal("0.3")) > 0 && dv.compareTo(new BigDecimal("0.8")) < 0) {
						sum = sumLP.add(sumCIQ);
						count = countLP + countCIQ;

						if (count > 0)
							ave = sum.divide(new BigDecimal(count), 3, BigDecimal.ROUND_HALF_UP);
					} else if (dv.compareTo(new BigDecimal("0.3")) <= 0) {
						ave = sumCIQ;
					} else {
						ave = new BigDecimal("0");
					}
				}
			} else {
				if (componentType == ItemConstants.ITEM_QUANTITY_COMPONENT && sumLP.compareTo(new BigDecimal(0))>0 ) {
					// 重量指标：|CIQ QUANTITY-BL QUANTITY|/BL QUANTITY
					// >0.005时取平均，小于等于0.005时取CIQ值
					if (sumCIQ.subtract(sumLP).abs().divide(sumLP, 3, BigDecimal.ROUND_HALF_UP)
							.compareTo(new BigDecimal("0.005")) > 0) {
						sum = sumLP.add(sumCIQ);
						count = countLP + countCIQ;

						if (count > 0)
							ave = sum.divide(new BigDecimal(count), 3, BigDecimal.ROUND_HALF_UP);
					} else {
						ave = sumCIQ;
					}

				} else {
					// 其他指标：当CIQ与LOADPORT RESULT的差距>0.5时取平均，小于等于0.5时，取CIQ值；
					if (sumLP.subtract(sumCIQ).abs().compareTo(new BigDecimal("0.5")) > 0) {
						sum = sumLP.add(sumCIQ);
						count = countLP + countCIQ;

						if (count > 0)
							ave = sum.divide(new BigDecimal(count), 3, BigDecimal.ROUND_HALF_UP);
					} else {
						ave = sumCIQ;
					}
				}
			}
			break;
		case "CIQ VS SGS":
			sum = sumCIQ.add(sumSGS);
			count = countCIQ + countSGS;

			if (count > 0)
				ave = sum.divide(new BigDecimal(count), 3, BigDecimal.ROUND_HALF_UP);
			break;
		default:
			break;
		}

		return ave;
	}
}
