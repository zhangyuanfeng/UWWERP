package com.bpt.ui.view.physical.Contract.Cost;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpSource;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.service.ContractEventFileService;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.Table.ColumnGenerator;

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
	private Table attachmentTable;
	ApplicationContext context;
	private ContractEventFileService contractEventFileService;
	private BeanItemContainer<ContractEventFile> paymentEventFileContainer;
	// private Set<ContractEventFile> contractEventFileList = new
	// HashSet<ContractEventFile>();
	// private Map<ContractEventFile,byte[]> contractEventFileMap = new
	// HashMap<>();

	public BrowseContractCostWindow(@Autowired ApplicationContext context) {
		super();
		this.context = context;
		contractEventFileService = context.getBean(ContractEventFileService.class);
	}

	@PostConstruct
	private void initMethod() {
		
		center();
		initUI();
		
	}

	private void initUI() {
		//setWidth("1000px");
		setModal(true);
		center();
		// 垂直布局放在Panel中
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoWidth erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(4, 6);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		gridLayout.setSpacing(false);
		mainLayout.addComponent(gridLayout);

		Label CostCenter = new Label(StringConstants.Cost_Center);
		CostCenter.addStyleName("erp-control-label");
		gridLayout.addComponent(CostCenter, 0, 0);
		CostCenterLabel = new Label();
		CostCenterLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(CostCenterLabel, 1, 0);

		Label Commodity = new Label(StringConstants.Cost_Type);
		gridLayout.addComponent(Commodity, 2, 0);
		Commodity.addStyleName("erp-control-label");
		CommodityLabel = new Label();
		CommodityLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(CommodityLabel, 3, 0);

		Label Counterparty = new Label(StringConstants.COUNTER_PARTY);
		gridLayout.addComponent(Counterparty, 0, 1);
		Counterparty.addStyleName("erp-control-label");
		CounterpartyLabel = new Label();
		CounterpartyLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(CounterpartyLabel, 1, 1);

		Label ChargeTime = new Label(StringConstants.Charge_Time);
		gridLayout.addComponent(ChargeTime, 2, 1);
		ChargeTimeLabel = new Label();
		ChargeTime.addStyleName("erp-control-label");
		ChargeTimeLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(ChargeTimeLabel, 3, 1);

		Label UnitPrice = new Label(StringConstants.Unit_Price);
		gridLayout.addComponent(UnitPrice, 0, 2);
		UnitPriceLabel = new Label();
		UnitPrice.addStyleName("erp-control-label");
		UnitPriceLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(UnitPriceLabel, 1, 2);

		Label Quantity = new Label(StringConstants.QUANTITY);
		gridLayout.addComponent(Quantity, 2, 2);
		QuantityLabel = new Label();
		Quantity.addStyleName("erp-control-label");
		QuantityLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(QuantityLabel, 3, 2);

		Label Amount = new Label(StringConstants.AMOUNT);
		gridLayout.addComponent(Amount, 0, 3);
		AmountLabel = new Label();
		Amount.addStyleName("erp-control-label");
		AmountLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(AmountLabel, 1, 3);

		Label Currency = new Label(StringConstants.Currency);
		gridLayout.addComponent(Currency, 2, 3);
		CurrencyLabel = new Label();
		Currency.addStyleName("erp-control-label");
		CurrencyLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(CurrencyLabel, 3, 3);

		Label detail = new Label(StringConstants.Detail);
		gridLayout.addComponent(detail, 0, 4);
		detailLabel = new Label();
		detail.addStyleName("erp-control-label");
		detailLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(detailLabel, 1, 4);

		Label paymentTerm = new Label(StringConstants.Payment_Terms);
		gridLayout.addComponent(paymentTerm, 2, 4);
		paymentTermLabel = new Label();
		paymentTerm.addStyleName("erp-control-label");
		paymentTermLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentTermLabel, 3, 4);
		
		Label paymentRole = new Label(StringConstants.Payment_Role);
		gridLayout.addComponent(paymentRole, 0, 5);
		paymentRoleLabel = new Label();
		paymentRole.addStyleName("erp-control-label");
		paymentRoleLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentRoleLabel, 1, 5);
		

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

				fileDownloader = new FileDownloader(
						new StreamResource(context.getBean(FtpSource.class, newName), oldname));
				fileDownloader.extend(downloadButton);

				operationLayout.addComponents(downloadButton);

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
		if(list.size()>0){
			paymentEventFileContainer.addAll(list);
			attachmentTable.setPageLength(paymentEventFileContainer.size());
		}
		

		DecimalFormat df = new DecimalFormat("##,###.00");
		if (contractCost.getContractresource() != null)
			CostCenterLabel.setValue(contractCost.getContractresource().getResourceRef());
		else if (contractCost.getContract() != null)
			CostCenterLabel.setValue(contractCost.getContract().getContractId());
		if (contractCost.getCostType() != null)
			CommodityLabel.setValue(contractCost.getCostType().getName());
		if (contractCost.getCompany() != null)
			CounterpartyLabel.setValue(contractCost.getCompany().getCompanyName());
		if (contractCost.getDate() != null)
			ChargeTimeLabel.setValue(contractCost.getDate().toString());
		if (contractCost.getUnit_price() != null)
			UnitPriceLabel.setValue(df.format(contractCost.getUnit_price()));
		if (contractCost.getQuantity() != null)
			QuantityLabel.setValue(df.format(contractCost.getQuantity()));
		if (contractCost.getAmount() != null)
			AmountLabel.setValue(df.format(contractCost.getAmount()));
		if (contractCost.getCurrency() != null)
			CurrencyLabel.setValue(contractCost.getCurrency().getName());
		if (contractCost.getDetail() != null)
			detailLabel.setValue(contractCost.getDetail());
		if (contractCost.getPaymentTerm() != null)
			paymentTermLabel.setValue(contractCost.getPaymentTerm().getName());
		if(contractCost.getPaymentRole() !=null)
			paymentRoleLabel.setValue(contractCost.getPaymentRole().getName());
	}
}
