package com.bpt.ui.view.physical.confirmPreInsurance;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Insurance;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.User;
import com.bpt.service.BillLadingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FileTemplateService;
import com.bpt.service.FtpService;
import com.bpt.service.InsuranceService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.confirmPreInsurance.search.ConfirmPreInsuranceResponse;
import com.bpt.ui.view.physical.insurance.InsuranceMainView;
import com.bpt.ui.view.physical.insurance.requestrespond.InsuranceSearch;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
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
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.Upload;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BuyInsuranceWindow extends Window {
	private TextField insuranceRefValue;
	private ComboBox resourceValue;
	private BeanItemContainer<Contractresource> resourceContainer;
	private DateField issueDateValue;
	private ErpComboBox companyValue;
	private ErpComboBox counterpartyValue;
	private OptionGroup resourceInvoiceValue;
	private BeanItemContainer<ContractInvoice> resourceInvoiceContainer;
	private TextField ratioValue;
	private TextField feeValue;
	private DateField paymentDateValue;
	private ComboBox statusValue;
	private Button submit;
	
	// 上传
	private Upload upload;
	// 接收器
	private FtpFileReceiver receiver;
	
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private InsuranceService insuranceService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;	
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private BillLadingService blService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractCostService contractCostService;
	@Autowired
	private FileTemplateService fileTemplateService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	private Contract contract;

	private Insurance insurance;
	
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	@PostConstruct
	public void init() {
		initUI();
		initEvent();
	}

	public void initUI() {
		setWidth("850px");
		setCaption(StringConstants.ADD_INSURANCE);
		center();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		// 水平布局
		HorizontalLayout contentLayout = new HorizontalLayout();
		mainLayout.addComponent(contentLayout);
		
		// 左边表单布局
		VerticalLayout leftLayout = new VerticalLayout();
		contentLayout.addComponent(leftLayout);


		// 表单布局
		GridLayout gridLayout = buildGrid();
		gridLayout.setSpacing(true);

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");

		leftLayout.addComponents(gridLayout);
		
		// 右边的上传文件文件布局
		VerticalLayout rightlayout = buildRightLayout();
		
		// 添加左、右布局
		contentLayout.addComponent(rightlayout);
		
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);

	}

	public GridLayout buildGrid() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 10);
		gridLayout.setWidth("100%");
		Label insuranceRef = new Label(StringConstants.Insurance_Ref);
		insuranceRefValue = new TextField();
		insuranceRefValue.setRequired(true);
		insuranceRefValue.setRequiredError("Insurance Ref. can not be null.");
		insuranceRefValue.addValidator(
				new StringLengthValidator("The Insurance Ref. must be 1-50 characters.", 0, 50, false));

		Label resource = new Label(StringConstants.RESOURCE_REF);
		resourceValue = new ComboBox();
		resourceContainer = new BeanItemContainer<Contractresource>(Contractresource.class);
		resourceValue.setContainerDataSource(resourceContainer);
		resourceValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		resourceValue.setItemCaptionPropertyId("resourceRef");
		resourceValue.setNullSelectionAllowed(false);

		Label issueDate = new Label(StringConstants.ISSUE_DATE);
		issueDateValue = new DateField();

		Label company = new Label(StringConstants.DEPARTMENT_COMPANY);
		companyValue = new ErpComboBox();
		BeanItemContainer<Company> companyContainer = new BeanItemContainer<Company>(Company.class);
		companyContainer.addAll(companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_INSURANCE.getId()));
		companyValue.setContainerDataSource(companyContainer);
		companyValue.setNullSelectionAllowed(false);
		//Insurance Company Default AS SWISSRE
		Company swissRe = companyService.findByCodeAndCompanyType("SwissRe",ItemEnum.getInstance().COMPANY_TYPE_INSURANCE.getItem());
		companyValue.setValue(swissRe);
		
		Label counterparty = new Label(StringConstants.COUNTER_PARTY);
		counterpartyValue = new ErpComboBox();
		BeanItemContainer<Company> counterpartyContainer = new BeanItemContainer<Company>(Company.class);
		counterpartyContainer.addAll(companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_INSURANCE.getId()));
		counterpartyValue.setContainerDataSource(counterpartyContainer);
		counterpartyValue.setNullSelectionAllowed(false);

		Label resourceInvoice = new Label(StringConstants.Resource_Invoice);
		resourceInvoiceValue = new OptionGroup();
		resourceInvoiceContainer = new BeanItemContainer<ContractInvoice>(ContractInvoice.class);
		resourceInvoiceValue.setContainerDataSource(resourceInvoiceContainer);
		resourceInvoiceValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		resourceInvoiceValue.setItemCaptionPropertyId("invoiceRef");
		resourceInvoiceValue.setNullSelectionAllowed(false);
		resourceInvoiceValue.setMultiSelect(true);

		Label ratio = new Label(StringConstants.Ratio);

		HorizontalLayout ratioLayout = new HorizontalLayout();
		ratioValue = new TextField();
		ratioValue.setValue("0.019");
		ratioLayout.addComponent(ratioValue);
		ratioValue.setRequired(true);
		ratioValue.setRequiredError("Ratio can not be null.");
		ratioValue.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,5})?$", "The Amount is a BigDecimal and has 1-5 decimal places."));
		Label symbol = new Label("%");
		ratioLayout.addComponent(symbol);
		ratioLayout.setComponentAlignment(symbol, Alignment.MIDDLE_LEFT);

		Label fee = new Label(StringConstants.Fee);
		feeValue = new TextField();

		Label paymentDate = new Label(StringConstants.Payment_Date);
		paymentDateValue = new DateField();

		Label status = new Label(StringConstants.Insurance_Status);
		statusValue = new ComboBox();
		ItemGroup itemGroup = new ItemGroup();
		itemGroup.setId(ItemConstants.GROUP_INSURANCE_STATUS);
		List<Item> itemList = itemService.findByItemGroup(itemGroup);
		BeanItemContainer<Item> statusContainer = new BeanItemContainer<Item>(Item.class);
		statusContainer.addAll(itemList);
		statusValue.setContainerDataSource(statusContainer);
		statusValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		statusValue.setItemCaptionPropertyId("name");
		statusValue.setNullSelectionAllowed(false);

		gridLayout.addComponent(insuranceRef, 0, 0);
		gridLayout.addComponent(insuranceRefValue, 1, 0);
		gridLayout.addComponent(resource, 0, 1);
		gridLayout.addComponent(resourceValue, 1, 1);
		gridLayout.addComponent(issueDate, 0, 2);
		gridLayout.addComponent(issueDateValue, 1, 2);
		gridLayout.addComponent(company, 0, 3);
		gridLayout.addComponent(companyValue, 1, 3);
		gridLayout.addComponent(counterparty,0,4);
		gridLayout.addComponent(counterpartyValue, 1, 4);
		gridLayout.addComponent(resourceInvoice, 0, 5);
		gridLayout.addComponent(resourceInvoiceValue, 1, 5);
		gridLayout.addComponent(ratio, 0, 6);
		gridLayout.addComponent(ratioLayout, 1, 6);
		gridLayout.addComponent(fee, 0, 7);
		gridLayout.addComponent(feeValue, 1, 7);
		gridLayout.addComponent(paymentDate, 0, 8);
		gridLayout.addComponent(paymentDateValue, 1, 8);
		gridLayout.addComponent(status, 0, 9);
		gridLayout.addComponent(statusValue, 1, 9);
		
		return gridLayout;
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
	
	public void initEvent() {
		insuranceRefValue.addValueChangeListener(e -> {
			try {
				insuranceRefValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				insuranceRefValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		resourceInvoiceValue.addValueChangeListener(e -> {
			if (StringUtils.isTrimEmpty(ratioValue.getValue()))
				return ;
			
			feeValue.setValue(calculateFee());
		});

		ratioValue.addValueChangeListener(e -> {
			try {
				String str = ratioValue.getValue();
				String newStr = ratioValue.getValue().trim().replaceAll(",", "");
				
				if(!str.equals(newStr)){
					ratioValue.setValue(newStr);
					return;
				}
				ratioValue.validate();

				if (new BigDecimal(ratioValue.getValue()).compareTo(new BigDecimal(0)) <= 0) {
					submit.setEnabled(false);
					return;
				}

				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ratioValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
			
			if (resourceInvoiceValue.getValue() == null) {
				submit.setEnabled(false);
				
				return;
			}
				
			feeValue.setValue(calculateFee());
		});

		resourceValue.addValueChangeListener(e -> {
			List<ContractInvoice> contractInvoiceList = contractInvoiceService.findUnCancelByContract(contract);

			resourceInvoiceContainer.removeAllItems();
			resourceInvoiceContainer.addAll(contractInvoiceList);

			if (ObjectUtils.isEmpty(contractInvoiceList)) {
				submit.setEnabled(false);
			} else {
				submit.setEnabled(true);
			}
		});

		submit.addClickListener(e -> {
            if(!submitBefore()){
            	return;
            }
            
            if(insurance == null){
            	insurance = new Insurance();
            	insurance.setCreateBy(getCurrentUser());
            	insurance.setCreateTime(new Date());
            }
            
			insurance.setUpdateBy(getCurrentUser());
			insurance.setUpdateTime(new Date());

			insurance.setInsuranceRef(insuranceRefValue.getValue());
			insurance.setResource((Contractresource) resourceValue.getValue());
			insurance.setIssueDate(issueDateValue.getValue());
			insurance.setCompany((Company) companyValue.getValue());
			insurance.setRatio(new BigDecimal(ratioValue.getValue()));
			insurance.setFee(new BigDecimal(feeValue.getValue()));
			insurance.setPaymentDate(paymentDateValue.getValue());
			insurance.setStatus((Item) statusValue.getValue());
			
			insurance = createCostAndInvoiceByInsurance(insurance);

			insurance = insuranceService.save(insurance);
			
			submitAfter();
		});
		
		upload.addSucceededListener(new SucceededListener() {

			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setEventLinkType("Invoice");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setUploadTime(new Date());
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {

					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));
						contractEventFileList.add(contractEventFile);
						contractEventFileContainer.removeAllItems();
						contractEventFileContainer.addAll(contractEventFileList);
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
						return;
					}
					
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}
			}
		});
	}

	// 在保存前一步调用
		private Insurance createCostAndInvoiceByInsurance(Insurance insurance) {
			if (insurance.getId() != null) {
				// 不等于空说明为编辑
				return insurance;
			}
			// 新增确认状态的Cost
			ContractCost contractCost = new ContractCost();
			contractCost.setContract(insurance.getResource().getCounterpartyResource().getContract());
			contractCost.setContractresource(insurance.getResource().getCounterpartyResource());

			contractCost.setAmount(insurance.getFee());
			contractCost.setPayedAmount(new BigDecimal("0"));
			contractCost.setRequestedAmount(new BigDecimal("0"));
			contractCost.setCurrency(ItemEnum.getInstance().CURRENCY_USD.getItem());

			contractCost.setCreateBy(getCurrentUser());
			contractCost.setCreateTime(new Date());
			contractCost.setUpdateBy(getCurrentUser());
			contractCost.setUpdateTime(new Date());
			contractCost.setDate(new Date());

			// 确认状态
			contractCost.setStatus(ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem());
			contractCost.setCostType(ItemEnum.getInstance().OTHER_COST_TYPE_INSURANCE.getItem());
			contractCost.setCompany((Company) counterpartyValue.getValue());

			contractCost.setDetail(StringConstants.SYSTEM_GENERATED);
			contractCost.setPaymentTerm(ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_TT.getItem());
			contractCost.setPaymentRole(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem());
			contractCost.setCostStage(ItemEnum.getInstance().CONTRACT_COST_STAGE_OTHER.getItem());

			
			contractCost = contractCostService.save(contractCost);

			// 新增草稿状态下的Invoice

			List<ContractInvoiceDetail> contractInvoiceDetails = new ArrayList<>();
			ContractInvoiceDetail contractInvoiceDetail = new ContractInvoiceDetail();
			contractInvoiceDetail.setContractCost(contractCost);
			contractInvoiceDetail.setAmount(insurance.getFee());
			contractInvoiceDetail.setCurrency(ItemEnum.getInstance().CURRENCY_USD.getItem());
			contractInvoiceDetail.setPercentage(new BigDecimal(100));
			contractInvoiceDetails.add(contractInvoiceDetail);

			// 发票主项
			ContractInvoice contractInvoice = new ContractInvoice();

			contractInvoice.setCreateBy(getCurrentUser());
			contractInvoice.setCreateTime(new Date());
			contractInvoice.setUpdateBy(getCurrentUser());
			contractInvoice.setUpdateTime(new Date());
			contractInvoice.setCreateDate(new Date());

			contractInvoice.setCounterpartyId((Company) counterpartyValue.getValue());
			contractInvoice.setInvoiceType(ItemEnum.getInstance().INV_TYPE_CREDIT_NOTE.getItem());

			contractInvoice.setPercentage(new BigDecimal("100"));
			contractInvoice.setAmount(insurance.getFee());
			contractInvoice.setCurrency(ItemEnum.getInstance().CURRENCY_USD.getItem());

			// 草稿状态
			contractInvoice.setInvoiceStatusId(ItemEnum.getInstance().INV_STATUS_Completed.getItem());
			contractInvoice.setPaymentRole(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem());
			contractInvoice.setDetail(StringConstants.SYSTEM_GENERATED);
			// 发票编号
			contractInvoice.setInvoiceRef(getInvoiceRef(contractInvoice, contractInvoiceDetails));
			contractInvoice.setSupplierInvoiceNumber(insuranceRefValue.getValue());
			contractInvoice.setPaymentDueDate(paymentDateValue.getValue());
			contractInvoice.setPaymentMode(ItemEnum.getInstance().PAYMENT_TERM_TT.getItem());
			contractInvoice.setContract(insurance.getResource().getCounterpartyResource().getContract());
			
			contractInvoiceService.save(contractInvoice);

			// 发票明细
			contractInvoiceDetail.setContractInvoice(contractInvoice);
			contractInvoiceDetailService.save(contractInvoiceDetails);
			
			Set<ContractEventFile> fileList = new HashSet<>();
			
			ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();
			contractShipmentEvent.setContract(contract);
			Item docGenerate = new Item();
			docGenerate.setId(ItemConstants.ITEM_DOC_GENERATE);
			contractShipmentEvent.setEventId(docGenerate);
			contractShipmentEvent.setEventName("Invoice " + contractInvoice.getInvoiceRef() + " File Upload");
			contractShipmentEvent.setEventTime(new Date());
			contractShipmentEvent.setContractresource(insurance.getResource());
			
			for (ContractEventFile contractEventFile : contractEventFileList) {
				contractEventFile.setEventLinkId(contractInvoice.getId());
				contractEventFile.setEventLinkType("Invoice");
				fileList.add(contractEventFile);
			}
			
			contractShipmentEventService.save(contractShipmentEvent, fileList);
			
			insurance.setInsuranceCost(contractCost);
			insurance.setInvoice(contractInvoice);
			
			return insurance;
		}
		
		private String getInvoiceRef(ContractInvoice contractInvoice, List<ContractInvoiceDetail> contractInvoiceDetails) {
			String invoiceRef = "";
			Contractresource resource = null;
			Contract contractTmp = null;
			if (!ObjectUtils.isEmpty(contractInvoiceDetails)) {
				for (ContractInvoiceDetail ciDetail : contractInvoiceDetails) {
					if (resource == null && ciDetail.getContractCost() != null) {
						resource = ciDetail.getContractCost().getContractresource();
					}

					if (contractTmp == null && ciDetail.getContractCost() != null) {
						contractTmp = ciDetail.getContractCost().getContract();
					}
				}
			}

			if (contractTmp == null)
				contractTmp = contract;

			invoiceRef = contractInvoiceService.findInvoiceRef(resource, contractTmp, contractInvoice);

			return invoiceRef;
		}
		
	private String calculateFee() {
		String fee_s = "0.0";

		if (resourceInvoiceValue.getValue() != null) {
			List<ContractInvoice> invoiceList = new Vector();
			invoiceList.addAll((Collection) resourceInvoiceValue.getValue());
			BigDecimal amount_bd = new BigDecimal(0);
			for(ContractInvoice invoice:invoiceList){
				List<ContractInvoiceDetail> invoiceDetailList = contractInvoiceDetailService.findByContractInvoice(invoice);
				for(ContractInvoiceDetail invoiceDetail:invoiceDetailList){
					ContractCost cost = invoiceDetail.getContractCost();
					if(cost.getCostType().getId().intValue() == ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getId() ||
							cost.getCostType().getId().intValue() == ItemEnum.getInstance().COST_TYPE_PRICE_ADJUSTMENT.getId() ||
							cost.getCostType().getId().intValue() == ItemEnum.getInstance().COST_TYPE_FINAL.getId() 
							){
						if(cost.getPaymentRole().getId().intValue() == ItemConstants.ITEM_COST_AR){
							amount_bd = amount_bd.add(cost.getAmount());
						}else{
							amount_bd = amount_bd.subtract(cost.getAmount());
						}
					}
				}
			}

			BigDecimal ratio_bd = new BigDecimal(0);
			if (!StringUtils.isTrimEmpty(ratioValue.getValue())) {
				ratio_bd = new BigDecimal(ratioValue.getValue());
			} else {
				return "0.0";
			}

			// Invoice Amount * ratio% * 1.1
			BigDecimal fee = amount_bd.multiply(ratio_bd).multiply(new BigDecimal(1.1))
					.divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP);
			
			DecimalFormat df = new DecimalFormat("###############0.0####");
			fee_s = df.format(fee);
		}

		return fee_s;
	}
	
	private void deleteFile(ContractEventFile contractEventFile) {
		// 删除
		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
			contractEventFileList.remove(contractEventFile);
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
		}

	}
	
	public void initData(Insurance insurance, Contract contract) {
		
		Contract sellContract = contract;
		
		resourceContainer.removeAllItems();
		List<Contractresource> crList = contractresourceService.findByContract(sellContract);
		for(Contractresource cr:crList){
			if(insuranceService.findByResource(cr).size()==0){
				resourceContainer.addItem(cr);
			}
		}
		
		this.contract = sellContract;

		Item item = itemService.findById(ItemConstants.ITEM_INSURANCE_DRAFT);
		statusValue.setValue(item);
		statusValue.setEnabled(false);
		
		//issueDate default as BL issue Date
		List<Ladingbill> blList = blService.findByContract(contract);
		
		for(Ladingbill bl:blList){		
			if(bl.getIssueDate()!=null){
				issueDateValue.setValue(bl.getIssueDate());
				break;
			}
		}
		
		submit.setEnabled(false);
	}
	
	public void initData(ConfirmPreInsuranceResponse response) {
		Contract sellContract = contractService.findById(response.getSellContractId());
		if (sellContract == null) {
			sellContract = new Contract();
			sellContract.setId(0);
		}
		
		resourceContainer.removeAllItems();
		List<Contractresource> crList = contractresourceService.findByContract(sellContract);
		for(Contractresource cr:crList){
			if(insuranceService.findByResource(cr).size()==0){
				resourceContainer.addItem(cr);
			}
		}
		
		this.contract = sellContract;

		Item item = itemService.findById(ItemConstants.ITEM_INSURANCE_DRAFT);
		statusValue.setValue(item);
		statusValue.setEnabled(false);
		
		//issueDate default as BL issue Date
		List<Ladingbill> blList = blService.findByContract(contract);
		
		for(Ladingbill bl:blList){		
			if(bl.getIssueDate()!=null){
				issueDateValue.setValue(bl.getIssueDate());
				break;
			}
		}
		
		submit.setEnabled(false);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void submitAfter(){
		close();
	}
	
	public Boolean submitBefore(){
		if(StringUtils.isTrimEmpty(insuranceRefValue.getValue())){
			NotificationUtil.error(StringConstants.INSURANCE_REF + " can not be null.");
			return false;
		}
		
		//check duplicate
		if(insuranceService.findByResource((Contractresource) resourceValue.getValue()).size() > 0 ){
			NotificationUtil.error("This Vessel has purchase insurance.");
			return false;
		}
			
		return true;
	}

}
