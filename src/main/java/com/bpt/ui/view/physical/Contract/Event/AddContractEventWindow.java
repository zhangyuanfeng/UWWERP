package com.bpt.ui.view.physical.Contract.Event;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.configure.FtpHelper;
import com.bpt.configure.FtpSource;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.FileTemplate;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Place;
import com.bpt.entity.Ship;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FileTemplateService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PlaceService;
import com.bpt.service.ShipService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractExcelTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractWordTemplate;
import com.vaadin.data.Validator.InvalidValueException;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.Upload;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;

@SuppressWarnings("serial")
public class AddContractEventWindow extends Window {

	private ComboBox eventTypeValue;
	private TextField eventNameValue;
	private DateField EventDateValue;
	private OptionGroup NeedUpdateValue;
	private ComboBox eventPlaceValue;
	private ComboBox vesslValue;
	private ComboBox resourceValue;
	private BeanItemContainer<Contractresource> resourceValueContainer;
	private TextField detailValue;
	private Button submit;
	// 上传
	private Upload upload;
	// 接收器
	private FtpFileReceiver receiver;

	private ItemService itemService;

	private ShipService shipService;

	private PlaceService placeService;

	private ContractShipmentEventService contractShipmentEventService;

	private ContractEventFileService contractEventFileService;

	private ContractresourceService contractresourceService;

	private BeanItemContainer<ContractEventFile> contractEventFileContainer;

	@SuppressWarnings("unused")
	private ApplicationContext context;

	@SuppressWarnings("unused")
	private Label ResourceRef;

	private Contract contract;

	private ContractShipmentEvent contractShipmentEvent;

	private FtpSource ftpSource;

	// private Map<ContractEventFile, FileNameCard> cardMap = new
	// HashMap<ContractEventFile, FileNameCard>();

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	private FileTemplateService fileTemplateService;
	private BeanItemContainer<FileTemplate> fileTemplateContainer;

	public AddContractEventWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		this.context = context;

		center();

		itemService = context.getBean(ItemService.class);

		shipService = context.getBean(ShipService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		contractEventFileService = context.getBean(ContractEventFileService.class);
		fileTemplateService = context.getBean(FileTemplateService.class);
		contractresourceService = context.getBean(ContractresourceService.class);

		placeService = context.getBean(PlaceService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 水平布局
		HorizontalLayout contentLayout = new HorizontalLayout();
		mainLayout.addComponent(contentLayout);
		// 左边表单布局
		GridLayout gridLayout = new GridLayout(2, 8);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("400px");

		Label Commodity = new Label("Event Type");
		gridLayout.addComponent(Commodity, 0, 0);

		eventTypeValue = new ComboBox();
		ItemGroup CommodityValueGroup = new ItemGroup();
		CommodityValueGroup.setId(ItemConstants.GROUP_CONTRACT_EVENT);
		List<Item> CommodityValueList = itemService.findByItemGroup(CommodityValueGroup);
		BeanItemContainer<Item> CommodityValueContainer = new BeanItemContainer<Item>(Item.class);
		CommodityValueContainer.addAll(CommodityValueList);
		eventTypeValue.setContainerDataSource(CommodityValueContainer);
		eventTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		eventTypeValue.setItemCaptionPropertyId("name");
		eventTypeValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(eventTypeValue, 1, 0);

		Label EventName = new Label("Event Name");
		gridLayout.addComponent(EventName, 0, 1);
		gridLayout.setComponentAlignment(EventName, Alignment.MIDDLE_CENTER);
		eventNameValue = new TextField();
		eventNameValue.addValidator(new StringLengthValidator("The Event Name must be 0-50 characters.", 0, 50, true));
		gridLayout.addComponent(eventNameValue, 1, 1);
		eventNameValue.addValueChangeListener(e -> {
			try {
				eventNameValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				eventNameValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label EventTime = new Label("Event Time");
		gridLayout.addComponent(EventTime, 0, 2);
		gridLayout.setComponentAlignment(EventTime, Alignment.MIDDLE_CENTER);
		EventDateValue = new DateField();
		gridLayout.addComponent(EventDateValue, 1, 2);

		Label NeedUpdate = new Label("Need Update Parameter");
		gridLayout.addComponent(NeedUpdate, 0, 3);
		gridLayout.setComponentAlignment(NeedUpdate, Alignment.MIDDLE_CENTER);
		NeedUpdateValue = new OptionGroup();
		NeedUpdateValue.addStyleName("erp-radio");
		NeedUpdateValue.addItem("Yes");
		NeedUpdateValue.addItem("No");
		NeedUpdateValue.setValue("No");
		NeedUpdateValue.addStyleName("horizontal");
		gridLayout.addComponent(NeedUpdateValue, 1, 3);

		Label eventPlace = new Label("Event Place");
		gridLayout.addComponent(eventPlace, 0, 4);

		eventPlaceValue = new ComboBox();
		List<Place> eventPlaceValueList = placeService.findAll();
		BeanItemContainer<Place> eventPlaceValueContainer = new BeanItemContainer<Place>(Place.class);
		eventPlaceValueContainer.addAll(eventPlaceValueList);
		eventPlaceValue.setContainerDataSource(eventPlaceValueContainer);
		eventPlaceValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		eventPlaceValue.setItemCaptionPropertyId("name");
		eventPlaceValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(eventPlaceValue, 1, 4);

		Label vessel = new Label("Vessel Name");
		gridLayout.addComponent(vessel, 0, 5);

		vesslValue = new ComboBox();
		List<Ship> vesslValueList = shipService.findAll();
		BeanItemContainer<Ship> vesslValueContainer = new BeanItemContainer<Ship>(Ship.class);
		vesslValueContainer.addAll(vesslValueList);
		vesslValue.setContainerDataSource(vesslValueContainer);
		vesslValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		vesslValue.setItemCaptionPropertyId("name");
		vesslValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(vesslValue, 1, 5);

		Label resource = new Label("Contract Resource");
		gridLayout.addComponent(resource, 0, 6);

		resourceValue = new ComboBox();
		List<Contractresource> resourceList = contractresourceService.findAll();
		BeanItemContainer<Contractresource> resourceValueContainer = new BeanItemContainer<Contractresource>(
				Contractresource.class);
		resourceValueContainer.addAll(resourceList);
		resourceValue.setContainerDataSource(resourceValueContainer);
		resourceValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		resourceValue.setItemCaptionPropertyId("resourceRef");
		resourceValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(resourceValue, 1, 6);

		Label detail = new Label("Detail");
		gridLayout.addComponent(detail, 0, 7);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailValue = new TextField();
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-50 characters.", 0, 50, true));
		gridLayout.addComponent(detailValue, 1, 7);

		detailValue.addValueChangeListener(e -> {
			try {
				detailValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				detailValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// 提交
		// 右边的上传文件文件布局
		VerticalLayout rightlayout = new VerticalLayout();
		rightlayout.setSpacing(true);

		Label name = new Label("Attachment upload");

		receiver = new FtpFileReceiver();

		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");
		// 已经选择上传的文件
		// tagLayout = new VerticalLayout();
		// tagLayout.setSpacing(true);

		// 自动生成模版文件到附件中
		HorizontalLayout fileTemplateLayout = new HorizontalLayout();
		fileTemplateLayout.setWidth("100%");
		// 选择文件模版
		fileTemplateContainer = new BeanItemContainer<>(FileTemplate.class);
		fileTemplateContainer.addAll(fileTemplateService.findAll());
		ComboBox fileTemplateComboBox = new ComboBox();
		fileTemplateComboBox.setContainerDataSource(fileTemplateContainer);
		fileTemplateComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		fileTemplateComboBox.setItemCaptionPropertyId("name");
		fileTemplateLayout.addComponent(fileTemplateComboBox);

		// 生成模版文件
		Button createFileBtn = new Button("Create Template File");
		createFileBtn.addStyleName("erp-btn erp-primary");
		fileTemplateLayout.addComponent(createFileBtn);
		createFileBtn.addClickListener(e -> {
			FileTemplate template = (FileTemplate) fileTemplateComboBox.getValue();
			if (template == null) {
				NotificationUtil.error("Plase select a file template to create a file");
				return;
			}

			// 生成模版文件
			// 获取模版文件名称
			String filename = template.getPath();

			// 合同模版
			ContractTemplate contractTemplate = null;
			if (filename.equals("Contract.docx")) {
				contractTemplate = context.getBean(ContractWordTemplate.class);
			} else if (filename.equals("Contract.xlsx")) {
				contractTemplate = context.getBean(ContractExcelTemplate.class);
			} else {
				NotificationUtil.error("Template not found!");
				return;
			}

			// 根据合同数据以及模板文件，进行初始化
			contractTemplate.initData(contract, filename);
			// 生成处理后的数据
			ByteArrayInputStream inputStream = (ByteArrayInputStream) contractTemplate.getStream();
			// 生成新文件名，保存到FTP中的文件名
			String newFilename = UUID.randomUUID().toString() + "." + FileUtil.getExtensionName(filename);
			// FTP文件处理器
			FtpHelper ftpHelper = context.getBean(FtpHelper.class, "/ERP/EventFile/");
			ftpHelper.storeFile(newFilename, inputStream);

			ContractEventFile contractEventFile = new ContractEventFile();
			contractEventFile.setFileLocation(newFilename);
			contractEventFile.setFileDescription("模版生成文件");
			contractEventFile.setFileName(newFilename);
			contractEventFileList.add(contractEventFile);
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
			// System.out.println(contractEventFile.getFileName() +
			// "上传成功！更名为:->" + contractEventFile.getFileLocation());

		});
		/**
		 * 文件表格展示
		 */
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(7);
		table.setWidth("100%");

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", "File Name");
		table.setColumnHeader("fileDescription", "File Description");
		table.setColumnHeader("action", "Action");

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
		table.addGeneratedColumn("action", new ColumnGenerator() { // or instead
																	// of
																	// "Action"
																	// you can
																	// add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				downloadButton.addClickListener(e -> {
					String oldname = contractEventFile.getFileName();
					String newName = contractEventFile.getFileLocation();
					FileDownloader fileDownloader = new FileDownloader(
							new StreamResource(context.getBean(FtpSource.class, newName), oldname));
					fileDownloader.extend(downloadButton);
				});
				// Delete Button
				Button deleteBtn = new Button(FontAwesome.TRASH_O);
				deleteBtn.addClickListener(e -> {
					// 删除
					if (contractEventFile.getId() == null) {
						// Delete this file from FTP
						ftpSource.deleteFileFtp(contractEventFile.getFileLocation());
					} else {
						// Delete this file from FTP
						ftpSource.deleteFileFtp(contractEventFile.getFileLocation());
						// Delete this file from FTP
						contractEventFileService.delete(contractEventFile);
					}
					contractEventFileList.remove(contractEventFile);
					contractEventFileContainer.removeAllItems();
					contractEventFileContainer.addAll(contractEventFileList);
				});
				operationLayout.addComponents(downloadButton, deleteBtn);
				return operationLayout;
			}
		});
		table.setVisibleColumns("fileName", "fileDescription", "action");
		rightlayout.addComponents(name, upload, fileTemplateLayout, table);
		// 添加左、右布局
		contentLayout.addComponents(gridLayout, rightlayout);
		// 点击上传
		ftpSource = context.getBean(FtpSource.class, receiver);
		upload.addSucceededListener(new SucceededListener() {

			@Override
			public void uploadSucceeded(SucceededEvent event) {

				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {
					ftpSource.uploadFileFtp();
					contractEventFileList.add(contractEventFile);
					contractEventFileContainer.removeAllItems();
					contractEventFileContainer.addAll(contractEventFileList);
					System.out.println(
							contractEventFile.getFileName() + "上传成功！更名为:->" + contractEventFile.getFileLocation());
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}

			}
		});
		// submit
		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-dark");
		//submit.setWidth("100px");
		// save
		submit.addClickListener(e -> {

			submit.setEnabled(false);
			if (contractShipmentEvent == null) {
				contractShipmentEvent = new ContractShipmentEvent();
				contractShipmentEvent.setContract(contract);
			}
			contractShipmentEvent.setEventId((Item) eventTypeValue.getValue());
			contractShipmentEvent.setEventName(eventNameValue.getValue());
			contractShipmentEvent.setEventTime(EventDateValue.getValue());
			if (NeedUpdateValue.getValue().equals("Yes")) {
				contractShipmentEvent.setParamenterUpdateNeed(1);
			} else {
				contractShipmentEvent.setParamenterUpdateNeed(0);
			}

			contractShipmentEvent.setLocation((Place) eventPlaceValue.getValue());

			contractShipmentEvent.setVessel((Ship) vesslValue.getValue());

			contractShipmentEvent.setContractresource((Contractresource) resourceValue.getValue());

			contractShipmentEvent.setDetail(detailValue.getValue());
			// save attachment

			contractShipmentEventService.save(contractShipmentEvent, contractEventFileList);

			commitAfter();
		});

		mainLayout.addComponents(contentLayout, submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	public void initNewEvent(Contract contract) {
		this.contract = contract;
		
		resourceValueContainer.removeAllItems();
		resourceValueContainer.addAll(contractresourceService.findByContract(contract));
	}

	public void initEditData(ContractShipmentEvent contractShipmentEvent) {

		this.contractShipmentEvent = contractShipmentEvent;
		this.contract = contractShipmentEvent.getContract();
		
		resourceValueContainer.removeAllItems();
		resourceValueContainer.addAll(contractresourceService.findByContract(contract));
		
		eventTypeValue.setValue(contractShipmentEvent.getEventId());
		eventNameValue.setValue(contractShipmentEvent.getEventName());
		EventDateValue.setValue(contractShipmentEvent.getEventTime());
		detailValue.setValue(contractShipmentEvent.getDetail());
		vesslValue.setValue(contractShipmentEvent.getVessel());
		eventPlaceValue.setValue(contractShipmentEvent.getLocation());
		resourceValue.setValue(contractShipmentEvent.getContractresource());

		if (contractShipmentEvent.getParamenterUpdateNeed() != null
				&& contractShipmentEvent.getParamenterUpdateNeed() == 1) {
			NeedUpdateValue.setValue("Yes");
		} else {
			NeedUpdateValue.setValue("No");
		}
		// Init already exists attachment
		if (contractShipmentEvent.getContractEventFileList() != null) {
			for (ContractEventFile contractEventFile : contractShipmentEvent.getContractEventFileList()) {
				contractEventFileList.add(contractEventFile);
				contractEventFileContainer.removeAllItems();
				contractEventFileContainer.addAll(contractEventFileList);
			}
		}
	}

	// 提交后关闭
	public void commitAfter() {
		close();
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getContractDetailEventView().initDate(contract);
	}

}
