package com.bpt.ui.view.physical.insurance;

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
import com.bpt.entity.User;
import com.bpt.service.BillLadingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FileTemplateService;
import com.bpt.service.FtpService;
import com.bpt.service.InsuranceService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.Insurance.ContractCostVo;
import com.bpt.ui.view.physical.insurance.requestrespond.InsuranceSearch;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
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
public class EditInsuranceMainWindow extends Window {
	private Label insuranceRefValue;
	private Label resourceValue;
	private DateField issueDateValue;
	private ErpComboBox companyValue;
	private ErpComboBox counterpartyValue;
	private TextField feeValue;
	private DateField paymentDateValue;
	private ComboBox statusValue;
	private Button submit;

	// 上传
	private Upload upload;
	// 接收器
	private FtpFileReceiver receiver;
	
	
	@Autowired
	private InsuranceService insuranceService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;	
	@Autowired
	private ContractCostService contractCostService;
	
	private BeanItemContainer<Contract> contractContainer;

	private Insurance insurance;
	
	private ContractShipmentEvent shipmentEvent;
	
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
		
		leftLayout.addComponents(gridLayout);
		
		// 右边的上传文件文件布局
		VerticalLayout rightlayout = buildRightLayout();
		// 添加左、右布局

		contentLayout.addComponent(rightlayout);
		

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");

		mainLayout.addComponents(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);

	}

	public GridLayout buildGrid() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 8);
		gridLayout.setWidth("100%");
		Label insuranceRef = new Label(StringConstants.Insurance_Ref);
		insuranceRefValue = new Label();

		Label resource = new Label(StringConstants.RESOURCE_REF);
		resourceValue = new Label();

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
		gridLayout.addComponent(fee, 0, 5);
		gridLayout.addComponent(feeValue, 1, 5);
		gridLayout.addComponent(paymentDate, 0, 6);
		gridLayout.addComponent(paymentDateValue, 1, 6);
		gridLayout.addComponent(status, 0, 7);
		gridLayout.addComponent(statusValue, 1, 7);
		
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

		submit.addClickListener(e -> {
			if (!submitBefore()) {
				return;
			}
			
			insurance.setUpdateBy(getCurrentUser());
			insurance.setUpdateTime(new Date());
			insurance.setInsuranceRef(insuranceRefValue.getValue());
			insurance.setIssueDate(issueDateValue.getValue());
			insurance.setCompany((Company) companyValue.getValue());
			insurance.setFee(new BigDecimal(feeValue.getValue()));
			insurance.setPaymentDate(paymentDateValue.getValue());
			insurance.setStatus((Item) statusValue.getValue());
		
			insurance = insuranceService.save(insurance);
			
			ContractInvoice invoice = insurance.getInvoice();
			
			if(invoice!=null){
				invoice.setCounterpartyId((Company) counterpartyValue.getValue());
				contractInvoiceService.save(invoice);
			}
			
			ContractCost cost = insurance.getInsuranceCost();
			if(cost!=null){
				cost.setCompany((Company) counterpartyValue.getValue());
				contractCostService.save(cost);
			}
			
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
				contractEventFile.setContractShipmentEvent(shipmentEvent);
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {
					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));
						contractEventFileList.add(contractEventFile);
						contractEventFileContainer.removeAllItems();
						contractEventFileContainer.addAll(contractEventFileList);
						
						contractEventFileService.save(contractEventFile);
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

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private void deleteFile(ContractEventFile contractEventFile) {
		// 删除
		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
			contractEventFileList.remove(contractEventFile);
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
			
			contractEventFileService.delete(contractEventFile);
			
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
		}
	}

	public void initEditData(Insurance insurance, Contract contract) {
		this.insurance = insurance;
		
		String eventName = "Invoice " + insurance.getInvoice().getInvoiceRef() + " File Upload";
		shipmentEvent = contractShipmentEventService.findByContractresourceAndEventName(insurance.getResource(), eventName);
		
		if(shipmentEvent==null){
			shipmentEvent = new ContractShipmentEvent();
			shipmentEvent.setContract(contract);
			Item docGenerate = new Item();
			docGenerate.setId(ItemConstants.ITEM_DOC_GENERATE);
			shipmentEvent.setEventId(docGenerate);
			shipmentEvent.setEventName(eventName);
			shipmentEvent.setEventTime(new Date());
		}
		
		contractEventFileList = contractEventFileService.findByContractShipmentEvent(shipmentEvent);
		
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
		
		insuranceRefValue.setValue(insurance.getInsuranceRef());
		
		issueDateValue.setValue(insurance.getIssueDate());
		companyValue.setValue(insurance.getCompany());
		if(insurance.getInvoice()!=null){
			counterpartyValue.setValue(insurance.getInvoice().getCounterpartyId());
		}
		resourceValue.setValue(insurance.getResource().getResourceRef());
		feeValue.setValue(insurance.getFee().toString());
		paymentDateValue.setValue(insurance.getPaymentDate());
		statusValue.setValue(insurance.getStatus());
	}

	public void submitAfter() {
		close();
		InsuranceSearch view = (InsuranceSearch) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}

	public Boolean submitBefore() {
		if (insuranceRefValue.getValue() == null || insuranceRefValue.getValue().equals("")) {
			NotificationUtil.error("Insurance Ref. can not be null ");
			return false;
		}
		return true;

	}

}
