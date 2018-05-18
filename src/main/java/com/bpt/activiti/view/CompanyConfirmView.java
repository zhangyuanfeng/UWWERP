package com.bpt.activiti.view;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import com.bpt.entity.Company;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.User;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.FtpService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@UIScope
public class CompanyConfirmView extends CustomComponent {

	private TextField companyCode;
	private Label companyType;
	private TextField companyName;

	private TextField companyNameCn;
	private TextField companyAddress;
	private TextField companyPhone;
	private TextField companyFax;
	private TextField companyEmail;

	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Table upLoadTable;
	private ContractEventFileService contractEventFileService;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private ApplicationContext context;
	private FtpService ftpService;

	private GridLayout grid;

	public CompanyConfirmView(@Autowired ApplicationContext context) {
		super(); // Set window caption

		this.context = context;
		ftpService = context.getBean(FtpService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		// 替代panel并使垂直布局具有滚动条的效果，
		VerticalLayout replacePanel = buildPanel();
		mainLayout.addComponent(replacePanel);

		// 附件的表格
		VerticalLayout filelayout = buildFileTable();
		mainLayout.addComponent(filelayout);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setCompositionRoot(panel);

	}

	public void initCompany(Company company) {
		companyType.setValue(company.getCompanyType().getName());

		if (company.getCompanyCode() == null)
			companyCode.clear();
		else
			companyCode.setValue(company.getCompanyCode());

		/*
		 * if (company.getCompanyTypeId() > 0 && companyType != null &&
		 * companyType.getName() != null)
		 * companyTypeComboBox.setValue(companyType); else
		 * companyTypeComboBox.clear();
		 */
		if (company.getCompanyName() == null)
			companyName.clear();
		else
			companyName.setValue(company.getCompanyName());

		if (company.getCompanyNameCn() == null)
			companyNameCn.clear();
		else
			companyNameCn.setValue(company.getCompanyNameCn());

		if (company.getCompanyAddress() == null)
			companyAddress.clear();
		else
			companyAddress.setValue(company.getCompanyAddress());

		if (company.getCompanyPhone() == null)
			companyPhone.clear();
		else
			companyPhone.setValue(company.getCompanyPhone());

		if (company.getCompanyFax() == null)
			companyFax.clear();
		else
			companyFax.setValue(company.getCompanyFax());

		if (company.getCompanyEmail() == null)
			companyEmail.clear();
		else
			companyEmail.setValue(company.getCompanyEmail());

		contractEventFileContainer.removeAllItems();
		List<ContractEventFile> contractEventFileeList = contractEventFileService
				.findByEventLinkTypeAndEventLinkId("Company", company.getId());
		contractEventFileContainer.addAll(contractEventFileeList);

		contractEventFileList.clear();
		for (ContractEventFile contractEventFilee : contractEventFileeList) {
			contractEventFileList.add(contractEventFilee);
		}
	}

	private VerticalLayout buildFileTable() {
		VerticalLayout fileLayout = new VerticalLayout();
		Label name = new Label(StringConstants.Attachment_upload);

		upLoadTable = new Table();
		upLoadTable.addStyleName("erp-table erp-table-striped");
		upLoadTable.setPageLength(3);
		upLoadTable.setWidth("100%");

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
					return "";
				else
					return new Label(sdf.format(contractEventFile.getUploadTime()));
			}
		});
		upLoadTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();

				StreamSource streamSource = new StreamSource() {

					@Override
					public InputStream getStream() {
						ByteArrayOutputStream buffer = new ByteArrayOutputStream();
						try {
							ftpService.retrieveFile("EventFile", newName, buffer);

							return new ByteArrayInputStream(buffer.toByteArray());
						} catch (Exception e) {
							NotificationUtil.error(e.getMessage());
							return null;
						}
					}
				};
				FileDownloader fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
				fileDownloader.extend(downloadButton);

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

	public VerticalLayout buildPanel() {
		// 放置一个垂直布局，代替Panel，使具有滚动条的效果
		VerticalLayout replacePanel = new VerticalLayout();
		// replacePanel.setWidth("400px");
		replacePanel.addStyleName("vertical-layout-scroll-hight");

		// 用于放置GridLayout的布局
		VerticalLayout replacePanelItem = buildInfo();
		replacePanel.addComponent(replacePanelItem);

		return replacePanel;
	}

	// 放置表格的布局
	public VerticalLayout buildInfo() {
		VerticalLayout replacePanelItem = new VerticalLayout();
		replacePanelItem.setWidth("100%");
		// 表格布局
		grid = buildGrid();
		replacePanelItem.addComponent(grid);

		return replacePanelItem;
	}

	public GridLayout buildGrid() {
		// 表格布局
		grid = new GridLayout(4, 4);
		grid.addStyleName("erp-form");
		grid.setWidth("100%");
		grid.setSpacing(true);

		Label companyTypeLabel = new Label(StringConstants.COMPANY_TYPE);
		companyTypeLabel.addStyleName("erp-control-label");
		companyType = new Label();

		Label companyCodeLabel = new Label(StringConstants.COMPANY_CODE);
		companyCodeLabel.addStyleName("erp-form-label");
		companyCode = new TextField();
		// companyCode.addStyleName("erp-form-control");
		companyCode.setRequired(true);
		companyCode.setRequiredError(StringConstants.COMPANY_CODE_CANNOT_BE_NULL);
		companyCode.addValidator(new StringLengthValidator("The Company Code must be 1-20 characters.", 1, 20, false));
		companyCode.setImmediate(true);

		Label companyNameLabel = new Label(StringConstants.COMPANY_NAME);
		companyNameLabel.addStyleName("erp-form-label");
		companyName = new TextField();
		companyName.setWidth("250px");
		companyName.setRequired(true);
		companyName.setRequiredError(StringConstants.COMPANY_NAME_CANNOT_BE_NULL);
		companyName
				.addValidator(new StringLengthValidator("The Company Name must be 1-255 characters.", 1, 255, false));
		companyName.setImmediate(true);

		Label companyNameCnLabel = new Label(StringConstants.COMPANY_NAME_CN);
		companyNameCnLabel.addStyleName("erp-form-label");
		companyNameCn = new TextField();
		companyNameCn.setWidth("250px");
		companyNameCn
				.addValidator(new StringLengthValidator("The Company Name Cn must be 1-255 characters.", 0, 255, true));

		Label companyAddressLabel = new Label(StringConstants.COMPANY_ADDRESS);
		companyAddressLabel.addStyleName("erp-form-label");
		companyAddress = new TextField();
		companyAddress.setWidth("250px");
		companyAddress
				.addValidator(new StringLengthValidator("The Company Address must be 1-255 characters.", 0, 255, true));

		Label companyPhoneLabel = new Label(StringConstants.COMPANY_PHONE);
		companyPhoneLabel.addStyleName("erp-form-label");
		companyPhone = new TextField();
		companyPhone.addValidator(new StringLengthValidator("The Company Phone must be 1-50 characters.", 0, 50, true));

		Label companyFaxLabel = new Label(StringConstants.COMPANY_FAX);
		companyFaxLabel.addStyleName("erp-form-label");
		companyFax = new TextField();
		companyFax.addValidator(new StringLengthValidator("The Company Fax must be 1-50 characters.", 0, 50, true));

		Label companyEmailLabel = new Label(StringConstants.COMPANY_EMAIL);
		companyEmailLabel.addStyleName("erp-form-label");
		companyEmail = new TextField();
		companyEmail.setWidth("250px");
		companyEmail
				.addValidator(new StringLengthValidator("The Company Email must be 1-100 characters.", 0, 100, true));

		grid.addComponent(companyTypeLabel, 0, 0);
		grid.addComponent(companyType, 1, 0);

		grid.addComponent(companyCodeLabel, 2, 0);
		grid.addComponent(companyCode, 3, 0);

		grid.addComponent(companyNameLabel, 0, 1);
		grid.addComponent(companyName, 1, 1);

		grid.addComponent(companyNameCnLabel, 2, 1);
		grid.addComponent(companyNameCn, 3, 1);

		grid.addComponent(companyAddressLabel, 0, 2);
		grid.addComponent(companyAddress, 1, 2);

		grid.addComponent(companyPhoneLabel, 2, 2);
		grid.addComponent(companyPhone, 3, 2);

		grid.addComponent(companyFaxLabel, 0, 3);
		grid.addComponent(companyFax, 1, 3);

		grid.addComponent(companyEmailLabel, 2, 3);
		grid.addComponent(companyEmail, 3, 3);

		return grid;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
