package com.bpt.ui.view.physical.Contract.Cost;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddContractCostWindow extends Window {

	private ComboBox costTypeValue;
	private BeanItemContainer<Item> costValueContainer;
	private ErpComboBox counterpartyValue;
	private DateField costDateValue;
	private TextField unitPriceValue;
	private TextField quantityValue;
	private TextField amountValue;
	private ComboBox currencyValue;
	private TextField detailValue;
	private ComboBox paymentTermValue;
	private ComboBox paymentRoleValue;
	private ComboBox costStageValue;
	private ComboBox costCenterValue;
	private BeanItemContainer<Item> paymentTermContainer;
	private BeanItemContainer<Item> paymentRoleContainer;
	private BeanItemContainer<Item> costStageContainer;

	private BeanItemContainer<ContractEventFile> paymentEventFileContainer;

	private Button save;
	private Button submit;

	private ItemService itemService;

	private CompanyService companyService;

	private ContractresourceService contractresourceService;

	private ContractCostService contractCostService;

	private Contract contract;

	private ContractCost contractCost;

	private CostRefresh costRefresh;

	private Upload upload;

	private Table attachmentTable;

	@Autowired
	private RepositoryService repositoryService;

	private ContractShipmentEventService contractShipmentEventService;

	private ContractEventFileService contractEventFileService;
	@Autowired
	private FormService formService;
	@Autowired
	private FtpService ftpService;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private Map<ContractEventFile, byte[]> contractEventFileMap = new HashMap<>();

	public AddContractCostWindow(@Autowired ApplicationContext context, CostRefresh costRefresh) {
		super(); // Set window caption
		center();
		setCaption(StringConstants.New_Cost);

		itemService = context.getBean(ItemService.class);

		companyService = context.getBean(CompanyService.class);

		contractresourceService = context.getBean(ContractresourceService.class);
		ftpService = context.getBean(FtpService.class);
		contractCostService = context.getBean(ContractCostService.class);

		repositoryService = context.getBean(RepositoryService.class);

		formService = context.getBean(FormService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		contractEventFileService = context.getBean(ContractEventFileService.class);

		this.costRefresh = costRefresh;

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 4);
		gridLayout.setSpacing(true);

		Label CostCenter = new Label(StringConstants.Cost_Center);
		gridLayout.addComponent(CostCenter, 0, 0);

		costCenterValue = new ComboBox();
		costCenterValue.setRequired(true);
		costCenterValue.setRequiredError("Cost Center can not be null.");
		costCenterValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(costCenterValue, 1, 0);

		costCenterValue.addValueChangeListener(e -> {
			try {
				costCenterValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				costCenterValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label Commodity = new Label(StringConstants.Cost_Type);
		gridLayout.addComponent(Commodity, 2, 0);

		costTypeValue = new ComboBox();
		costTypeValue.setRequired(true);
		costTypeValue.setRequiredError("Cost Type can not be null.");
		costValueContainer = new BeanItemContainer<Item>(Item.class);
		costTypeValue.setContainerDataSource(costValueContainer);
		costTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		costTypeValue.setItemCaptionPropertyId("name");
		costTypeValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(costTypeValue, 3, 0);

		costTypeValue.addValueChangeListener(e -> {
			try {
				costTypeValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				costTypeValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label Counterparty = new Label(StringConstants.COUNTER_PARTY);
		gridLayout.addComponent(Counterparty, 4, 0);
		counterpartyValue = new ErpComboBox();
		counterpartyValue.setRequired(true);
		counterpartyValue.setRequiredError("Counterparty can not be null.");
		List<Company> counterpartyValueList = companyService.findActiveExcludeChinese();
		BeanItemContainer<Company> counterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		counterpartyValueContainer.addAll(counterpartyValueList);
		counterpartyValue.setContainerDataSource(counterpartyValueContainer);
		counterpartyValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(counterpartyValue, 5, 0);

		counterpartyValue.addValueChangeListener(e -> {
			try {
				counterpartyValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				counterpartyValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label ChargeTime = new Label(StringConstants.Charge_Time);
		gridLayout.addComponent(ChargeTime, 0, 1);
		gridLayout.setComponentAlignment(ChargeTime, Alignment.MIDDLE_CENTER);
		costDateValue = new DateField();
		costDateValue.setRequired(true);
		costDateValue.setRequiredError("Charge Time can not be null.");
		costDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(costDateValue, 1, 1);

		costDateValue.setValue(new Date());

		costDateValue.addValueChangeListener(e -> {
			try {
				costDateValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				costDateValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label UnitPrice = new Label(StringConstants.Unit_Price);
		gridLayout.addComponent(UnitPrice, 2, 1);
		unitPriceValue = new TextField();
		unitPriceValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,8})?$",
				"The Unit Price is a positive BigDecimal and has 1-8 decimal places."));
		gridLayout.addComponent(unitPriceValue, 3, 1);

		unitPriceValue.addValueChangeListener(e -> {
			try {
				String value = unitPriceValue.getValue();
				String newstr = unitPriceValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					unitPriceValue.setValue(newstr);
					return;
				}

				// 处理前后的值相等的情况下，再验证。
				unitPriceValue.validate();
				if (!unitPriceValue.getValue().equals("") && !quantityValue.getValue().equals("")) {
					updateAmount();
					amountValue.setEnabled(false);
				} else {
					amountValue.setEnabled(true);
				}

				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				unitPriceValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label Quantity = new Label(StringConstants.QUANTITY);
		gridLayout.addComponent(Quantity, 4, 1);
		quantityValue = new TextField();
		quantityValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,8})?$",
				"The Quality is a BigDecimal and has 1-8 decimal places."));
		gridLayout.addComponent(quantityValue, 5, 1);

		quantityValue.addValueChangeListener(e -> {
			try {
				String str = quantityValue.getValue();
				String newStr = quantityValue.getValue().trim().replaceAll(",", "");

				if (!str.equals(newStr)) {
					quantityValue.setValue(newStr);
					return;
				}

				quantityValue.validate();
				if (!unitPriceValue.getValue().equals("") && !quantityValue.getValue().equals("")) {
					updateAmount();
					amountValue.setEnabled(false);
				} else {
					amountValue.setEnabled(true);
				}

				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				quantityValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label Amount = new Label(StringConstants.AMOUNT);
		gridLayout.addComponent(Amount, 0, 2);
		amountValue = new TextField();
		amountValue.setRequired(true);
		amountValue.setRequiredError("Amount can not be null.");
		amountValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,2})?$",
				"The Amount is a BigDecimal and has 1-2 decimal places."));
		gridLayout.addComponent(amountValue, 1, 2);

		amountValue.addValueChangeListener(e -> {
			try {
				String str = amountValue.getValue();
				String newStr = amountValue.getValue().trim().replaceAll(",", "");

				if (!str.equals(newStr)) {
					amountValue.setValue(newStr);
					return;
				}

				amountValue.validate();
				// updateAmount();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				amountValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label Currency = new Label(StringConstants.Currency);
		gridLayout.addComponent(Currency, 2, 2);
		currencyValue = new ComboBox();
		currencyValue.setRequired(true);
		currencyValue.setRequiredError("Currency can not be null.");
		ItemGroup currencyValueGroup = new ItemGroup();
		currencyValueGroup.setId(ItemConstants.GROUP_CURRENCY_TYPE);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		currencyValue.setContainerDataSource(currencyValueContainer);
		currencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		currencyValue.setItemCaptionPropertyId("name");
		currencyValue.setNullSelectionAllowed(false);

		gridLayout.addComponent(currencyValue, 3, 2);

		currencyValue.addValueChangeListener(e -> {
			try {
				currencyValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				currencyValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label detail = new Label(StringConstants.Detail);
		gridLayout.addComponent(detail, 4, 2);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailValue = new TextField();
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-255 characters.", 0, 255, true));
		gridLayout.addComponent(detailValue, 5, 2);

		detailValue.addValueChangeListener(e -> {
			try {
				detailValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				detailValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label paymentTerm = new Label(StringConstants.Payment_Terms);
		gridLayout.addComponent(paymentTerm, 0, 3);
		gridLayout.setComponentAlignment(paymentTerm, Alignment.MIDDLE_CENTER);
		paymentTermValue = new ComboBox();
		paymentTermValue.setRequired(true);
		paymentTermValue.setRequiredError("Payment Term can not be null.");
		List<Item> paymentTermList = itemService.findByGroup(ItemConstants.GROUP_PAYMENT_TERM);
		paymentTermContainer = new BeanItemContainer<Item>(Item.class);
		paymentTermContainer.addAll(paymentTermList);
		paymentTermValue.setContainerDataSource(paymentTermContainer);
		paymentTermValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentTermValue.setItemCaptionPropertyId("name");
		paymentTermValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(paymentTermValue, 1, 3);

		paymentTermValue.addValueChangeListener(e -> {
			try {
				paymentTermValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				paymentTermValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label paymentRole = new Label(StringConstants.Payment_Role);
		gridLayout.addComponent(paymentRole, 2, 3);
		paymentRoleValue = new ComboBox();
		paymentRoleValue.setRequired(true);
		paymentRoleValue.setRequiredError("Payment Role can not be null.");
		List<Item> paymentRoleList = itemService.findByGroup(ItemConstants.Group_DN_Type);
		paymentRoleContainer = new BeanItemContainer<Item>(Item.class);
		paymentRoleContainer.addAll(paymentRoleList);
		paymentRoleValue.setContainerDataSource(paymentRoleContainer);
		paymentRoleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentRoleValue.setItemCaptionPropertyId("name");
		paymentRoleValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(paymentRoleValue, 3, 3);

		paymentRoleValue.addValueChangeListener(e -> {
			try {
				paymentRoleValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				paymentRoleValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		// 费用阶段
		Label costStage = new Label(StringConstants.Cost_Stage);
		gridLayout.addComponent(costStage, 4, 3);
		costStageValue = new ComboBox();
		costStageValue.setRequired(true);
		costStageValue.setRequiredError("Cost Stage can not be null.");
		List<Item> costStageList = itemService.findByGroup(ItemConstants.Group_COST_STAGE);
		costStageContainer = new BeanItemContainer<Item>(Item.class);
		costStageContainer.addAll(costStageList);
		costStageValue.setContainerDataSource(costStageContainer);
		costStageValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		costStageValue.setItemCaptionPropertyId("name");
		costStageValue.setNullSelectionItemId("");
		gridLayout.addComponent(costStageValue, 5, 3);
		/**
		 * ZCX 新增Payment时的文件上传功能
		 */
		// 附件上传主布局
		VerticalLayout attachmentLayout = new VerticalLayout();
		attachmentLayout.setSpacing(true);

		Label name = new Label(StringConstants.Attachment_upload);

		FtpFileReceiver receiver = new FtpFileReceiver();

		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		/**
		 * 文件表格展示
		 */
		attachmentTable = new Table();
		attachmentTable.addStyleName("erp-table erp-table-striped");
		attachmentTable.setWidth("100%");
		attachmentTable.setPageLength(3);

		// 配置文件列表
		paymentEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		attachmentTable.setContainerDataSource(paymentEventFileContainer);
		attachmentTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		attachmentTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		attachmentTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		attachmentTable.setColumnHeader("action", StringConstants.ACTION);

		// 文件列表
		attachmentTable.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUpLoadUser() == null)
					return null;
				else
					return new Label(contractEventFile.getUpLoadUser().getUserid());
			}
		});
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		attachmentTable.addGeneratedColumn("uploadTime", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUploadTime() == null)
					return null;
				else
					return new Label(sdf.format(contractEventFile.getUploadTime()));
			}
		});
		attachmentTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();

				FileDownloader fileDownloader = null;
				// 考虑到暂时可能还没有保存到FTP以及数据库中，所以先判断
				if (contractEventFile.getId() == null) { // 未存到FTP及数据库
					fileDownloader = new FileDownloader(new StreamResource(new StreamResource.StreamSource() {
						@Override
						public InputStream getStream() {
							return new ByteArrayInputStream(contractEventFileMap.get(contractEventFile));
						}
					}, oldname));
				} else { // 未存到FTP及数据库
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
					fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
				}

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

		attachmentTable.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "action");

		attachmentLayout.addComponents(name, upload, attachmentTable);

		// 点击上传

		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setEventLinkType("Cost");
				contractEventFile.setUpLoadUser(getCurrentUser());
				// 添加到set中
				contractEventFileList.add(contractEventFile);
				// 添加到Map中
				contractEventFileMap.put(contractEventFile, receiver.getFos().toByteArray());

				paymentEventFileContainer.removeAllItems();
				paymentEventFileContainer.addAll(contractEventFileList);
			}
		});

		detailValue.addValueChangeListener(e -> {
			try {
				detailValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				detailValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		// 操作Layout
		HorizontalLayout actionLayout = new HorizontalLayout();
		actionLayout.addStyleName("erp-mb-15 erp-mr-5");

		save = new Button(StringConstants.SAVE);
		save.addStyleName("erp-btn erp-dark");

		save.addClickListener(e -> {
			save.setEnabled(false);

			try {
				costCenterValue.validate();
				costTypeValue.validate();
				counterpartyValue.validate();
				costDateValue.validate();
				quantityValue.validate();
				amountValue.validate();
				currencyValue.validate();
				detailValue.validate();
				paymentTermValue.validate();
				costStageValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				costCenterValue.setValidationVisible(true);
				costTypeValue.setValidationVisible(true);
				counterpartyValue.setValidationVisible(true);
				quantityValue.setValidationVisible(true);
				amountValue.setValidationVisible(true);
				currencyValue.setValidationVisible(true);
				detailValue.setValidationVisible(true);
				paymentTermValue.setValidationVisible(true);
				costStageValue.setValidationVisible(true);

				save.setEnabled(true);

				return;
			}

			// 存储Cost相关数据
			saveCost(ItemEnum.getInstance().COST_STATUS_DRAFT.getId());

			commitAfter();
		});

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		// submit.setWidth("100px");

		submit.addClickListener(e -> {
			submit.setEnabled(false);

			try {
				costCenterValue.validate();
				costTypeValue.validate();
				counterpartyValue.validate();
				costDateValue.validate();
				quantityValue.validate();
				amountValue.validate();
				currencyValue.validate();
				detailValue.validate();
				paymentTermValue.validate();
				paymentRoleValue.validate();
				costStageValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				costCenterValue.setValidationVisible(true);
				costTypeValue.setValidationVisible(true);
				counterpartyValue.setValidationVisible(true);
				quantityValue.setValidationVisible(true);
				amountValue.setValidationVisible(true);
				currencyValue.setValidationVisible(true);
				detailValue.setValidationVisible(true);
				paymentTermValue.setValidationVisible(true);
				paymentRoleValue.setValidationVisible(true);
				costStageValue.setValidationVisible(true);
				submit.setEnabled(true);

				return;
			}

			// 存储Cost相关数据
			saveCost(ItemEnum.getInstance().COST_STATUS_UNCONFIRM.getId());

			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey("CostConfirm").latestVersion().singleResult();

			Map<String, String> variables = new HashMap<String, String>();
			variables.put("costCenter", contractCost.getContract().getCostCenter().getCostCenterCode());
			variables.put("eventType", StringConstants.Cost);
			variables.put("eventAction", StringConstants.SUBMIT);
			variables.put("eventUser", getCurrentUser().getUserid());
			variables.put("eventId", new Integer(contractCost.getId()).toString());

			formService.submitStartFormData(processDefintition.getId(), variables);

			commitAfter();
		});

		actionLayout.addComponents(save, submit);

		mainLayout.addComponents(gridLayout, attachmentLayout, actionLayout);
		mainLayout.setComponentAlignment(actionLayout, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);

		setContent(panel);
		setModal(true);
	}

	private void saveCost(int statusId) {
		String costCenter = "";
		
		costCenterValue.validate();
		
		if (costCenterValue.getValue() != null)
			costCenter = costCenterValue.getValue().toString();

		Contractresource contractresource = contractresourceService.findByResourceRef(costCenter);

		if (contractCost == null) {
			contractCost = new ContractCost();
			contractCost.setContract(contract);
			contractCost.setPayedAmount(new BigDecimal("0"));
			contractCost.setRequestedAmount(new BigDecimal("0"));
		}

		contractCost.setContractresource(contractresource);

		if (contractCost.getId() == null) {
			contractCost.setCreateBy(getCurrentUser());
			contractCost.setCreateTime(new Date());
		}

		contractCost.setUpdateBy(getCurrentUser());
		contractCost.setUpdateTime(new Date());

		Item status = new Item();
		status.setId(statusId);
		contractCost.setStatus(status);

		if (costTypeValue.getValue() != null)
			contractCost.setCostType((Item) costTypeValue.getValue());

		if (counterpartyValue.getValue() != null)
			contractCost.setCompany((Company) counterpartyValue.getValue());

		contractCost.setDate(costDateValue.getValue());

		if (unitPriceValue.getValue() != null && (!unitPriceValue.getValue().equals("")))
			contractCost.setUnit_price(new BigDecimal(unitPriceValue.getValue()));

		if (quantityValue.getValue() != null && (!quantityValue.getValue().equals("")))
			contractCost.setQuantity(new BigDecimal(quantityValue.getValue()));

		if (amountValue.getValue() != null && (!amountValue.getValue().equals("")))
			contractCost.setAmount(new BigDecimal(amountValue.getValue()));

		if (currencyValue.getValue() != null)
			contractCost.setCurrency((Item) currencyValue.getValue());

		if (!detailValue.getValue().trim().equals(""))
			contractCost.setDetail(detailValue.getValue());

		if (paymentTermValue.getValue() != null)
			contractCost.setPaymentTerm((Item) paymentTermValue.getValue());

		if (costStageValue.getValue() != null)
			contractCost.setCostStage((Item) costStageValue.getValue());

		contractCost.setPaymentRole((Item) paymentRoleValue.getValue());

		// 1.保存Cost
		contractCost = contractCostService.save(contractCost);

		// 关联当时创建合同 时 事件的event_id
		ContractShipmentEvent contractShipment = contractShipmentEventService
				.findByContractAndEventName(contractCost.getContract(), "Contract Create");

		// 3.保存付款及Event之后保存附件
		for (ContractEventFile contractEventFile : contractEventFileList) {
			contractEventFile.setEventLinkId(contractCost.getId());
			contractEventFile.setContractShipmentEvent(contractShipment);
			byte[] contractMap = contractEventFileMap.get(contractEventFile);
			// 上传到FTP
			try {
				ftpService.storeFile("EventFile", contractEventFile.getFileLocation(),
						new ByteArrayInputStream(contractMap));
				contractEventFileService.save(contractEventFile);
				NotificationUtil.success("操作成功");
			} catch (Exception e) {
				NotificationUtil.error(e.getMessage());
			}

		}
	}

	public void initNewCost(Contract contract, int costTypeId) {
		this.contract = contract;
		List<Contractresource> ContractresourceList = contractresourceService.findByContract(contract);
		costCenterValue.removeAllItems();
		// costCenterValue.addItem(contract.getContractId());
		for (Contractresource contractresource : ContractresourceList) {
			costCenterValue.addItem(contractresource.getResourceRef());
		}

		counterpartyValue.setValue(contract.getInvoiceCounterpartyId());
		Item it = itemService.findById(ItemConstants.ITEM_USD);
		currencyValue.setValue(it);

		List<Item> costTypeValueList = new ArrayList<Item>();
		if (costTypeId == ItemConstants.GROUP_COMODITY_COST_TYPE) {
			ItemGroup CommodityValueGroup = new ItemGroup();
			CommodityValueGroup.setId(ItemConstants.GROUP_COMODITY_COST_TYPE);
			List<Item> types = itemService.findByItemGroup(CommodityValueGroup);
			for (Item item : types) {
				if (!(item.getName().equals("Provisional Price Cost") || item.getName().equals("Price Adjustment Cost")
						|| item.getName().equals("Final Price Cost"))) {
					costTypeValueList.add(item);
				}
			}
		} else {
			ItemGroup CommodityValueGroup = new ItemGroup();
			CommodityValueGroup.setId(ItemConstants.GROUP_OTHER_COST_TYPE);
			List<Item> typeList = itemService.findByItemGroup(CommodityValueGroup);
			if (!ObjectUtils.isEmpty(typeList)) {
				costTypeValueList.addAll(typeList);
			}
		}

		costValueContainer.removeAllItems();
		costValueContainer.addAll(costTypeValueList);

		if (contract != null) {
			if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER) {
				paymentRoleValue.setValue(itemService.findById(ItemConstants.ITEM_COST_AP));
			} else if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) {
				paymentRoleValue.setValue(itemService.findById(ItemConstants.ITEM_COST_AR));
			}
		}

	}

	public void initEditData(ContractCost contractCost, int costTypeId) {
		this.contractCost = contractCost;
		this.contract = contractCost.getContract();

		List<Item> costTypeValueList = new ArrayList<Item>();
		if (costTypeId == ItemConstants.GROUP_COMODITY_COST_TYPE) {
			Item type = itemService.findById(ItemConstants.ITEM_Provisional_Price_Cost);
			costTypeValueList.add(type);
		} else {
			ItemGroup CommodityValueGroup = new ItemGroup();
			CommodityValueGroup.setId(ItemConstants.GROUP_OTHER_COST_TYPE);
			List<Item> typeList = itemService.findByItemGroup(CommodityValueGroup);
			if (!ObjectUtils.isEmpty(typeList)) {
				costTypeValueList.addAll(typeList);
			}
		}

		costValueContainer.removeAllItems();
		costValueContainer.addAll(costTypeValueList);

		List<Contractresource> ContractresourceList = contractresourceService.findByContract(contract);
		costCenterValue.removeAllItems();
		// costCenterValue.addItem(contract.getContractId());
		for (Contractresource contractresource : ContractresourceList) {
			costCenterValue.addItem(contractresource.getResourceRef());
		}
		// if (contractCost.getContractresource() != null) {
		costCenterValue.setValue(contractCost.getContractresource().getResourceRef());
		// } else {
		// costCenterValue.setValue(contract.getContractId());
		// }

		costTypeValue.select(contractCost.getCostType());

		counterpartyValue.setValue(contractCost.getCompany());
		costDateValue.setValue(contractCost.getDate());
		detailValue.setValue(contractCost.getDetail());
		if (contractCost.getUnit_price() != null)
			unitPriceValue.setValue(NumberUtils.bigDecimalToString(contractCost.getUnit_price()));
		if (contractCost.getQuantity() != null)
			quantityValue.setValue(NumberUtils.bigDecimalToString(contractCost.getQuantity()));
		if (contractCost.getAmount() != null)
			amountValue.setValue(NumberUtils.bigDecimalToString(contractCost.getAmount()));
		currencyValue.setValue(contractCost.getCurrency());
		paymentTermValue.setValue(contractCost.getPaymentTerm());
		costStageValue.setValue(contractCost.getCostStage());

		if (contractCost.getStatus() != null) {
			if (contractCost.getStatus().getId().intValue() == ItemConstants.ITEM_COST_DRAFT) {
				save.setVisible(true);
			} else {
				save.setVisible(false);
			}
		}

		if (contractCost.getStatus() != null) {
			if (contractCost.getStatus().getId().intValue() == ItemConstants.ITEM_COST_DRAFT) {
				save.setVisible(true);
			} else {
				save.setVisible(false);
			}
		}

		if (contractCost.getPaymentRole() != null)
			paymentRoleValue.setValue(contractCost.getPaymentRole());
	}

	private void updateAmount() {
		BigDecimal unitPrice = new BigDecimal("0");
		if (!unitPriceValue.getValue().equals("")) {
			unitPrice = new BigDecimal(unitPriceValue.getValue().trim());
		}

		BigDecimal quantity = new BigDecimal("0");
		if (!quantityValue.getValue().equals("")) {
			quantity = new BigDecimal(quantityValue.getValue().trim());
		}

		if (!unitPriceValue.getValue().equals("") && !quantityValue.getValue().equals("")) {
			BigDecimal amount = unitPrice.multiply(quantity);
			amount = amount.setScale(2, BigDecimal.ROUND_HALF_UP);
			amountValue.setValue(amount.toString());
		}
	}

	private void deleteFile(ContractEventFile contractEventFile) {

		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
			if (contractEventFile.getId() != null) {
				contractEventFileService.delete(contractEventFile);				
			}
			// 从set中删除
			contractEventFileList.remove(contractEventFile);
			// 从Map中删除
			contractEventFileMap.remove(contractEventFile);
			paymentEventFileContainer.removeAllItems();
			paymentEventFileContainer.addAll(contractEventFileList);
			attachmentTable.setPageLength(attachmentTable.getItemIds().size());
			NotificationUtil.error("删除成功。");
		} catch (Exception e) {
			NotificationUtil.error("删除失败。");
		}

	}

	// 提交后关闭
	public void commitAfter() {
		close();

		costRefresh.refresh(contract);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
