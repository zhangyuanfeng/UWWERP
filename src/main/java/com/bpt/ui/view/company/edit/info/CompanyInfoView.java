package com.bpt.ui.view.company.edit.info;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.ContractEventFile;
import com.bpt.service.FtpService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.company.edit.EditCompanyWindowImpl;
import com.bpt.ui.view.company.query.QueryCompanyViewImpl;
import com.bpt.ui.view.manage.bankaccount.create.AddBankAccount;
import com.bpt.ui.view.manage.bankaccount.create.AddBankAccountWindow;
import com.bpt.util.DateUtil;
import com.bpt.util.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = CompanyInfoView.COMPANY_INFO_VIEW)
public class CompanyInfoView extends CustomComponent implements BaseView {

	public final static String COMPANY_INFO_VIEW = "companyInfoView";

	private CompanyInfoViewPresenter presenter;

	private ApplicationContext context;
	private FtpService ftpService;

	private Label companyCode;
	private Label companyType;
	private Label companyStatus;
	private Label companyName;

	private Label companyNameCn;
	private Label companyAddress;
	private Label companyPhone;
	private Label companyFax;
	private Label companyEmail;
	private Label supplierCode;
	private Label customerCode;
	private Label supplierCodeLabel;
	private Label customerCodeLabel;
	
	private Label registeredPlaceLabel;
	private Label registeredPlaceValue;
	private Label registeredCapitalLabel;
	private Label registeredCapitalValue;
	
	private Label startDateLabel;
	private Label startDateValue;
	private Label expiredDateLabel;
	private Label expiredDateValue;

	private Button editComapny;

	private Table upLoadTable;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private List<ContractEventFile> contractEventFileeList;

	private GridLayout parytInfo;
	private BeanItemContainer<BankAccount> container;;

	public CompanyInfoView(@Autowired ApplicationContext context) {
		this.context = context;
		ftpService = context.getBean(FtpService.class);
		presenter = context.getBean(CompanyInfoViewPresenter.class, this);
		initUI();
		initEvent();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		HorizontalLayout infoLayout = new HorizontalLayout();
		infoLayout.setWidth("100%");
		infoLayout.setSpacing(true);
		mainLayout.addComponent(infoLayout);

		// 客户信息布局
		ERPPanel partyInfoLayout = buildPartyInfo();
		infoLayout.addComponent(partyInfoLayout);

		// 附件的表格
		VerticalLayout tableLayout = new VerticalLayout();
		infoLayout.addComponent(tableLayout);
		infoLayout.setExpandRatio(tableLayout, 1.0f);

		VerticalLayout bankAccountTable = buildBankAccountTable();
		tableLayout.addComponent(bankAccountTable);
		
		VerticalLayout filelayout = buildFileTable();
		tableLayout.addComponent(filelayout);
	}

	private VerticalLayout buildBankAccountTable() {
		VerticalLayout mainLayout = new VerticalLayout();

		Label caption = new Label("BankAccount");
		mainLayout.addComponent(caption);

		Table bankAccountTable = new Table();
		bankAccountTable.setWidth("100%");
		bankAccountTable.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(bankAccountTable);
		bankAccountTable.setPageLength(10);

		bankAccountTable.setColumnHeader("bankName", StringConstants.Bank);
		bankAccountTable.setColumnHeader("accountNo", StringConstants.Account_No);
		bankAccountTable.setColumnHeader("swiftCode", StringConstants.SwiftCode);
		bankAccountTable.setColumnHeader("currencyName", StringConstants.Currency);
		bankAccountTable.setColumnHeader("accountTypeName", StringConstants.Account_Type);
		bankAccountTable.setColumnHeader("action", StringConstants.ACTION);

		bankAccountTable.addGeneratedColumn("bankName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				return bankAccount.getBank().getCompanyName();
			}
		});

		bankAccountTable.addGeneratedColumn("currencyName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				return bankAccount.getAccountCcyType().getName();
			}
		});

		bankAccountTable.addGeneratedColumn("accountTypeName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				return bankAccount.getAccountType().getName();
			}
		});

		container = new BeanItemContainer<>(BankAccount.class);
		bankAccountTable.setContainerDataSource(container);

		bankAccountTable.setVisibleColumns("bankName", "accountNo", "swiftCode", "currencyName", "accountTypeName");

		return mainLayout;
	}

	private ERPPanel buildPartyInfo() {
		// 容器
		ERPPanel infoPanel = new ERPPanel();
		infoPanel.setSizeUndefined();
		infoPanel.setHeader(StringConstants.COMPANY_INFO);

		// 编辑
		editComapny = new Button(StringConstants.EDIT_COMPANY);
		editComapny.addStyleName("erp-btn erp-primary");
		infoPanel.addHeaderBtns(editComapny);

		// 客户基本信息
		parytInfo = new GridLayout(2, 15);
		parytInfo.setSizeUndefined();
		parytInfo.addStyleName("erp-form-view");
		infoPanel.addBodyContent(parytInfo);

		Label codeLabel = new Label(StringConstants.COMPANY_CODE + ":");
		codeLabel.addStyleName("erp-control-label");
		companyCode = new Label();
		companyCode.addStyleName("erp-form-control");
		parytInfo.addComponent(codeLabel, 0, 0);
		parytInfo.addComponent(companyCode, 1, 0);

		Label typeLabel = new Label(StringConstants.COMPANY_TYPE + ":");
		typeLabel.addStyleName("erp-control-label");
		companyType = new Label();
		companyType.addStyleName("erp-form-control");
		parytInfo.addComponent(typeLabel, 0, 1);
		parytInfo.addComponent(companyType, 1, 1);

		Label companyStatusLabel = new Label(StringConstants.COMPANY_STATUS + ":");
		companyStatusLabel.addStyleName("erp-control-label");
		companyStatus = new Label();
		companyStatus.addStyleName("erp-form-control");
		parytInfo.addComponent(companyStatusLabel, 0, 2);
		parytInfo.addComponent(companyStatus, 1, 2);

		Label nameLabel = new Label(StringConstants.COMPANY_NAME + ":");
		nameLabel.addStyleName("erp-control-label");
		companyName = new Label();
		companyName.addStyleName("erp-form-control");
		parytInfo.addComponent(nameLabel, 0, 3);
		parytInfo.addComponent(companyName, 1, 3);

		Label nameCnLabel = new Label(StringConstants.COMPANY_NAME_CN + ":");
		nameCnLabel.addStyleName("erp-control-label");
		companyNameCn = new Label();
		companyNameCn.addStyleName("erp-form-control");
		parytInfo.addComponent(nameCnLabel, 0, 4);
		parytInfo.addComponent(companyNameCn, 1, 4);

		Label addressLabel = new Label(StringConstants.COMPANY_ADDRESS + ":");
		addressLabel.addStyleName("erp-control-label");
		companyAddress = new Label();
		companyAddress.addStyleName("erp-form-control");
		parytInfo.addComponent(addressLabel, 0, 5);
		parytInfo.addComponent(companyAddress, 1, 5);

		Label phoneLabel = new Label(StringConstants.COMPANY_PHONE + ":");
		phoneLabel.addStyleName("erp-control-label");
		companyPhone = new Label();
		companyPhone.addStyleName("erp-form-control");
		parytInfo.addComponent(phoneLabel, 0, 6);
		parytInfo.addComponent(companyPhone, 1, 6);

		Label faxLabel = new Label(StringConstants.COMPANY_FAX + ":");
		faxLabel.addStyleName("erp-control-label");
		companyFax = new Label();
		companyFax.addStyleName("erp-form-control");
		parytInfo.addComponent(faxLabel, 0, 7);
		parytInfo.addComponent(companyFax, 1, 7);

		Label emailLabel = new Label(StringConstants.COMPANY_EMAIL + ":");
		emailLabel.addStyleName("erp-control-label");
		companyEmail = new Label();
		companyEmail.addStyleName("erp-form-control");
		parytInfo.addComponent(emailLabel, 0, 8);
		parytInfo.addComponent(companyEmail, 1, 8);

		supplierCodeLabel = new Label(StringConstants.Supplier_Code + ":");
		supplierCodeLabel.addStyleName("erp-control-label");
		supplierCode = new Label();
		supplierCode.addStyleName("erp-form-control");
		parytInfo.addComponent(supplierCodeLabel, 0, 9);
		parytInfo.addComponent(supplierCode, 1, 9);

		customerCodeLabel = new Label(StringConstants.Customer_Code + ":");
		customerCodeLabel.addStyleName("erp-control-label");
		customerCode = new Label();
		customerCode.addStyleName("erp-form-control");
		parytInfo.addComponent(customerCodeLabel, 0, 10);
		parytInfo.addComponent(customerCode, 1, 10);

		registeredPlaceLabel = new Label(StringConstants.Registered_Place + ":");
		registeredPlaceLabel.addStyleName("erp-control-label");
		registeredPlaceValue = new Label();
		registeredPlaceValue.addStyleName("erp-form-control");
		parytInfo.addComponent(registeredPlaceLabel, 0, 11);
		parytInfo.addComponent(registeredPlaceValue, 1, 11);
		
		registeredCapitalLabel = new Label(StringConstants.Registered_Capital + ":");
		registeredCapitalLabel.addStyleName("erp-control-label");
		registeredCapitalValue = new Label();
		registeredCapitalValue.addStyleName("erp-form-control");
		parytInfo.addComponent(registeredCapitalLabel, 0, 12);
		parytInfo.addComponent(registeredCapitalValue, 1, 12);
		
		startDateLabel = new Label(StringConstants.DC_Start_Date + ":");
		startDateLabel.addStyleName("erp-control-label");
		startDateValue = new Label();
		startDateValue.addStyleName("erp-form-control");
		parytInfo.addComponent(startDateLabel, 0, 13);
		parytInfo.addComponent(startDateValue, 1, 13);
		
		expiredDateLabel = new Label(StringConstants.DC_Expired_Date + ":");
		expiredDateLabel.addStyleName("erp-control-label");
		expiredDateValue = new Label();
		expiredDateValue.addStyleName("erp-form-control");
		parytInfo.addComponent(expiredDateLabel, 0, 14);
		parytInfo.addComponent(expiredDateValue, 1, 14);
		
		return infoPanel;
	}

	// 用于显示客户基本信息
	public void initCompanyInfo(Company company) {
		//是否是贸易客户
		boolean isShow = company.getCompanyType().getId() == ItemConstants.ITEM_TRADER;
		
		//贸易客户时可见
		supplierCode.setVisible(isShow);
		customerCode.setVisible(isShow);
		supplierCodeLabel.setVisible(isShow);
		customerCodeLabel.setVisible(isShow);

		registeredPlaceLabel.setVisible(isShow);
		registeredPlaceValue.setVisible(isShow);
		registeredCapitalLabel.setVisible(isShow);
		registeredCapitalValue.setVisible(isShow);
		
		startDateLabel.setVisible(isShow);
		startDateValue.setVisible(isShow);
		expiredDateLabel.setVisible(isShow);
		expiredDateValue.setVisible(isShow);
		
		if (company.getCompanyCode() != null)
			companyCode.setValue(company.getCompanyCode());

		if (company.getCompanyType() != null)
			companyType.setValue(company.getCompanyType().getName());
		else
			companyType.setValue("");

		if (company.getCompanyStatus() != null)
			companyStatus.setValue(company.getCompanyStatus().getName());
		else
			companyStatus.setValue("");

		if (company.getCompanyName() != null)
			companyName.setValue(company.getCompanyName());

		if (company.getCompanyNameCn() != null)
			companyNameCn.setValue(company.getCompanyNameCn());

		if (company.getCompanyAddress() != null)
			companyAddress.setValue(company.getCompanyAddress());

		if (company.getCompanyPhone() != null)
			companyPhone.setValue(company.getCompanyPhone());

		if (company.getCompanyFax() != null)
			companyFax.setValue(company.getCompanyFax());

		if (company.getCompanyEmail() != null)
			companyEmail.setValue(company.getCompanyEmail());

		if (company.getSupplierCode() != null)
			supplierCode.setValue(company.getSupplierCode());

		if (company.getCustomerCode() != null)
			customerCode.setValue(company.getCustomerCode());
		
		if(company.getRegisteredPlace()!=null)
			registeredPlaceValue.setValue(company.getRegisteredPlace());
		
		if(company.getRegisteredCapital()!=null)
			registeredCapitalValue.setValue(company.getRegisteredCapital());
		
		if(company.getStartDate()!=null)
			startDateValue.setValue(DateUtil.getDateString(company.getStartDate()));
		
		if(company.getExpiredDate()!=null)
			expiredDateValue.setValue(DateUtil.getDateString(company.getExpiredDate()));

		contractEventFileContainer.removeAllItems();
		contractEventFileeList = presenter.findByTypeAndId(company, "Company");
		contractEventFileContainer.addAll(contractEventFileeList);

		container.removeAllItems();
		container.addAll(presenter.findByCompany(company));

	}

	private void initEvent() {
		editComapny.addClickListener(e -> {
			EditCompanyWindowImpl window = context.getBean(EditCompanyWindowImpl.class);
			window.getPresenter().initCompany(presenter.getCompany().getId());
			UI.getCurrent().addWindow(window);
		});
	}

	private VerticalLayout buildFileTable() {
		VerticalLayout fileLayout = new VerticalLayout();
		Label name = new Label(StringConstants.Attachment_upload);

		upLoadTable = new Table();
		upLoadTable.addStyleName("erp-table erp-table-striped");
		// upLoadTable.setPageLength(3);
		upLoadTable.setWidth("100%");
		upLoadTable.setHeight("320px");

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		upLoadTable.setContainerDataSource(contractEventFileContainer);
		upLoadTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		upLoadTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		upLoadTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		upLoadTable.setColumnHeader("action", StringConstants.ACTION);

		upLoadTable.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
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
		upLoadTable.addGeneratedColumn("uploadTime", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUploadTime() == null)
					return null;
				else
					return new Label(sdf.format(contractEventFile.getUploadTime()));
			}
		});
		upLoadTable.addGeneratedColumn("action", new ColumnGenerator() {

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

				operationLayout.addComponent(downloadButton);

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
		upLoadTable.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "action");
		fileLayout.addComponents(name, upLoadTable);

		return fileLayout;
	}

	public CompanyInfoViewPresenter getPresenter() {
		return presenter;
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	@Override
	public String getPathName() {
		return StringConstants.Company_details;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return COMPANY_INFO_VIEW;
	}

	@Override
	public String getParentViewName() {
		return QueryCompanyViewImpl.COMPANY_VIEW;
	}
}
