package com.bpt.ui.view.physical.Contract.Cost;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Contractresource;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.DerivativeBalanceService;
import com.bpt.service.DerivativePositionService;
import com.bpt.service.FtpService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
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
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class BrowseContractCostWindow extends Window {

	private Label CostCenterLabel;
	private Label CommodityLabel;
	private Label CounterpartyLabel;
	private Label ChargeTimeLabel;
	private Label UnitPriceLabel;
	private Label QuantityLabel;
	private Label AmountLabel;
	private Label CurrencyLabel;
	private Label detailLabel;
	private Label paymentTermLabel;
	private Label paymentRoleLabel;
	private Label createUserLabel;
	private Label updateUserLabel;
	private Table attachmentTable;

	private BeanItemContainer<ContractEventFile> paymentEventFileContainer;

	ApplicationContext context;

	private ContractEventFileService contractEventFileService;

	private FtpService ftpService;

	public BrowseContractCostWindow(@Autowired ApplicationContext context) {
		super();
		this.context = context;
		contractEventFileService = context.getBean(ContractEventFileService.class);
		ftpService = context.getBean(FtpService.class);
	}

	@PostConstruct
	private void initMethod() {
		center();
		initUI();
	}

	private void initUI() {
		setCaption("Cost Detail");
		setModal(true);
		center();
		// 垂直布局放在Panel中
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoWidth erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(4, 7);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		gridLayout.setSpacing(false);
		mainLayout.addComponent(gridLayout);

		Label CostCenter = new Label(StringConstants.Cost_Center);
		CostCenter.addStyleName("erp-control-label");
		CostCenterLabel = new Label();
		CostCenterLabel.addStyleName("erp-form-control");

		Label Commodity = new Label(StringConstants.Cost_Type);
		Commodity.addStyleName("erp-control-label");
		CommodityLabel = new Label();
		CommodityLabel.addStyleName("erp-form-control");

		Label Counterparty = new Label(StringConstants.COUNTER_PARTY);
		Counterparty.addStyleName("erp-control-label");
		CounterpartyLabel = new Label();
		CounterpartyLabel.addStyleName("erp-form-control");

		Label ChargeTime = new Label(StringConstants.Charge_Time);
		ChargeTimeLabel = new Label();
		ChargeTime.addStyleName("erp-control-label");
		ChargeTimeLabel.addStyleName("erp-form-control");

		Label UnitPrice = new Label(StringConstants.Unit_Price);
		UnitPriceLabel = new Label();
		UnitPrice.addStyleName("erp-control-label");
		UnitPriceLabel.addStyleName("erp-form-control");

		Label Quantity = new Label(StringConstants.QUANTITY);
		QuantityLabel = new Label();
		Quantity.addStyleName("erp-control-label");
		QuantityLabel.addStyleName("erp-form-control");

		Label Amount = new Label(StringConstants.AMOUNT);
		AmountLabel = new Label();
		Amount.addStyleName("erp-control-label");
		AmountLabel.addStyleName("erp-form-control");

		Label Currency = new Label(StringConstants.Currency);
		CurrencyLabel = new Label();
		Currency.addStyleName("erp-control-label");
		CurrencyLabel.addStyleName("erp-form-control");

		Label detail = new Label(StringConstants.Detail);
		detailLabel = new Label();
		detail.addStyleName("erp-control-label");
		detail.setHeight("50px");
		detailLabel.addStyleName("erp-form-control");

		Label paymentTerm = new Label(StringConstants.Payment_Terms);
		paymentTermLabel = new Label();
		paymentTerm.addStyleName("erp-control-label");
		paymentTermLabel.addStyleName("erp-form-control");

		Label paymentRole = new Label(StringConstants.Payment_Role);
		paymentRoleLabel = new Label();
		paymentRole.addStyleName("erp-control-label");
		paymentRoleLabel.addStyleName("erp-form-control");

		Label createUser = new Label(StringConstants.CREATE_USER);
		createUserLabel = new Label();
		createUser.addStyleName("erp-control-label");
		createUserLabel.addStyleName("erp-form-control");

		Label updateUser = new Label(StringConstants.UPDATE_USER);
		updateUserLabel = new Label();
		updateUser.addStyleName("erp-control-label");
		updateUserLabel.addStyleName("erp-form-control");

		gridLayout.addComponent(CostCenter, 0, 0);
		gridLayout.addComponent(CostCenterLabel, 1, 0);
		gridLayout.addComponent(Commodity, 2, 0);
		gridLayout.addComponent(CommodityLabel, 3, 0);
		gridLayout.addComponent(Counterparty, 0, 1);
		gridLayout.addComponent(CounterpartyLabel, 1, 1);
		gridLayout.addComponent(ChargeTime, 2, 1);
		gridLayout.addComponent(ChargeTimeLabel, 3, 1);
		gridLayout.addComponent(UnitPrice, 0, 2);
		gridLayout.addComponent(UnitPriceLabel, 1, 2);
		gridLayout.addComponent(Quantity, 2, 2);
		gridLayout.addComponent(QuantityLabel, 3, 2);
		gridLayout.addComponent(Amount, 0, 3);
		gridLayout.addComponent(AmountLabel, 1, 3);
		gridLayout.addComponent(Currency, 2, 3);
		gridLayout.addComponent(CurrencyLabel, 3, 3);
		gridLayout.addComponent(paymentTerm, 0, 4);
		gridLayout.addComponent(paymentTermLabel, 1, 4);
		gridLayout.addComponent(paymentRole, 2, 4);
		gridLayout.addComponent(paymentRoleLabel, 3, 4);
		gridLayout.addComponent(createUser, 0, 5);
		gridLayout.addComponent(createUserLabel, 1, 5);
		gridLayout.addComponent(updateUser, 2, 5);
		gridLayout.addComponent(updateUserLabel, 3, 5);
		gridLayout.addComponent(detail, 0, 6);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_LEFT);
		gridLayout.addComponent(detailLabel, 1, 6, 3, 6);

		// 附件上传主布局
		VerticalLayout attachmentLayout = new VerticalLayout();
		attachmentLayout.setSpacing(true);

		Label name = new Label(StringConstants.Attachment_upload);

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

				StreamSource streamSource = new StreamSource() {

					@Override
					public InputStream getStream() {
						ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
						try {
							ftpService.retrieveFile("EventFile", newName, outputStream);
						} catch (Exception e) {
							NotificationUtil.error(e.getMessage());
							return null;
						}
						return new ByteArrayInputStream(outputStream.toByteArray());
					}
				};
				fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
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

		attachmentTable.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "action");

		attachmentLayout.addComponents(name, attachmentTable);
		mainLayout.addComponent(attachmentLayout);
	}

	public void initBrowseData(ContractCost contractCost) {

		// 显示该cost的附件
		// attachmentTable.setPageLength(attachmentTable.size());
		// paymentEventFileContainer.removeAllItems();
		// 查询该cost的附件
		List<ContractEventFile> list = contractEventFileService.findByEventLinkTypeAndEventLinkId("Cost",
				contractCost.getId());
		if (list.size() > 0) {
			paymentEventFileContainer.addAll(list);
			attachmentTable.setPageLength(paymentEventFileContainer.size());
		}

		Contractresource contractresource = null;

		if (contractCost.getContractresource() != null) {
			contractresource = contractCost.getContractresource();
			CostCenterLabel.setValue(contractresource.getResourceRef());
		} else if (contractCost.getContract() != null)
			CostCenterLabel.setValue(contractCost.getContract().getContractId());
		if (contractCost.getCostType() != null)
			CommodityLabel.setValue(contractCost.getCostType().getName());
		if (contractCost.getCompany() != null)
			CounterpartyLabel.setValue(contractCost.getCompany().getCompanyCode());
		if (contractCost.getDate() != null)
			ChargeTimeLabel.setValue(contractCost.getDate().toString());
		if (contractCost.getUnit_price() != null)
			UnitPriceLabel.setValue(FormatUtil.formatBigDecimal(contractCost.getUnit_price()));
		if (contractCost.getQuantity() != null) {
			QuantityLabel.setValue(FormatUtil.formatBigDecimal(contractCost.getQuantity()));
		}
		if (contractCost.getAmount() != null)
			AmountLabel.setValue(FormatUtil.formatBigDecimal(contractCost.getAmount()));
		if (contractCost.getCurrency() != null)
			CurrencyLabel.setValue(contractCost.getCurrency().getName());
		if (contractCost.getDetail() != null)
			detailLabel.setValue(contractCost.getDetail());
		if (contractCost.getPaymentTerm() != null)
			paymentTermLabel.setValue(contractCost.getPaymentTerm().getName());
		if (contractCost.getPaymentRole() != null)
			paymentRoleLabel.setValue(contractCost.getPaymentRole().getName());

		if (contractCost.getCreateBy() != null) {
			createUserLabel.setValue(contractCost.getCreateBy().getName());
		}
		if (contractCost.getUpdateBy() != null) {
			updateUserLabel.setValue(contractCost.getUpdateBy().getName());
		}
	}
}
