package com.bpt.ui.view.physical.Contract.Cost;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpSource;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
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
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.VerticalLayout;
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
	private Table attachmentTable;
	
	private Label moistureLabel;
	private Label quantityDryLabel;
	
	private BeanItemContainer<ContractEventFile> paymentEventFileContainer;
	
	ApplicationContext context;
	
	private ContractEventFileService contractEventFileService;
	private BillLadingService blService;
	private PriceIndexService priceIndexService;
	private ResourceComponentService resourceComponentService;

	// private Set<ContractEventFile> contractEventFileList = new
	// HashSet<ContractEventFile>();
	// private Map<ContractEventFile,byte[]> contractEventFileMap = new
	// HashMap<>();

	public BrowseContractCostWindow(@Autowired ApplicationContext context) {
		super();
		this.context = context;
		contractEventFileService = context.getBean(ContractEventFileService.class);
		blService = context.getBean(BillLadingService.class);
		priceIndexService = context.getBean(PriceIndexService.class);
		resourceComponentService = context.getBean(ResourceComponentService.class);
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
		
		Label moisture = new Label(StringConstants.WATER);
		moistureLabel = new Label();
		moisture.addStyleName("erp-control-label");
		moistureLabel.addStyleName("erp-form-control");

		Label quantityDry = new Label(StringConstants.QUANTITY + "(Dry)");
		quantityDryLabel = new Label();
		quantityDry.addStyleName("erp-control-label");
		quantityDryLabel.addStyleName("erp-form-control");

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
		detailLabel.addStyleName("erp-form-control");

		Label paymentTerm = new Label(StringConstants.Payment_Terms);
		paymentTermLabel = new Label();
		paymentTerm.addStyleName("erp-control-label");
		paymentTermLabel.addStyleName("erp-form-control");
		
		Label paymentRole = new Label(StringConstants.Payment_Role);
		paymentRoleLabel = new Label();
		paymentRole.addStyleName("erp-control-label");
		paymentRoleLabel.addStyleName("erp-form-control");
		
		gridLayout.addComponent(CostCenter, 0, 0);
		gridLayout.addComponent(CostCenterLabel, 1, 0);
		gridLayout.addComponent(Commodity, 2, 0);
		gridLayout.addComponent(CommodityLabel, 3, 0);
		gridLayout.addComponent(Counterparty, 0, 1);
		gridLayout.addComponent(CounterpartyLabel, 1, 1);
		gridLayout.addComponent(ChargeTime, 2, 1);
		gridLayout.addComponent(ChargeTimeLabel, 3, 1);
		gridLayout.addComponent(moisture, 0, 2);
		gridLayout.addComponent(moistureLabel, 1, 2);
		gridLayout.addComponent(quantityDry, 2, 2);
		gridLayout.addComponent(quantityDryLabel, 3, 2);
		gridLayout.addComponent(UnitPrice, 0, 3);
		gridLayout.addComponent(UnitPriceLabel, 1, 3);
		gridLayout.addComponent(Quantity, 2, 3);
		gridLayout.addComponent(QuantityLabel, 3, 3);
		gridLayout.addComponent(Amount, 0, 4);
		gridLayout.addComponent(AmountLabel, 1, 4);
		gridLayout.addComponent(Currency, 2, 4);
		gridLayout.addComponent(CurrencyLabel, 3, 4);
		gridLayout.addComponent(detail, 0, 5);
		gridLayout.addComponent(detailLabel, 1, 5);
		gridLayout.addComponent(paymentTerm, 2, 5);
		gridLayout.addComponent(paymentTermLabel, 3, 5);
		gridLayout.addComponent(paymentRole, 0, 6);
		gridLayout.addComponent(paymentRoleLabel, 1, 6);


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
		
		Contractresource contractresource = null;
		
		Double quantity = 0D;
		
		if (contractCost.getContractresource() != null) {
			contractresource = contractCost.getContractresource();
			CostCenterLabel.setValue(contractresource.getResourceRef());
		}
		else if (contractCost.getContract() != null)
			CostCenterLabel.setValue(contractCost.getContract().getContractId());
		if (contractCost.getCostType() != null)
			CommodityLabel.setValue(contractCost.getCostType().getName());
		if (contractCost.getCompany() != null)
			CounterpartyLabel.setValue(contractCost.getCompany().getCompanyCode());
		if (contractCost.getDate() != null)
			ChargeTimeLabel.setValue(contractCost.getDate().toString());
		if (contractCost.getUnit_price() != null)
			UnitPriceLabel.setValue(NumberUtils.numberToString(contractCost.getUnit_price(), true));
		if (contractCost.getQuantity() != null) {
			quantity = contractCost.getQuantity();
			QuantityLabel.setValue(NumberUtils.numberToString(contractCost.getQuantity(), true));
		}
		if (contractCost.getAmount() != null)
			AmountLabel.setValue(NumberUtils.numberToString(contractCost.getAmount(), true));
		if (contractCost.getCurrency() != null)
			CurrencyLabel.setValue(contractCost.getCurrency().getName());
		if (contractCost.getDetail() != null)
			detailLabel.setValue(contractCost.getDetail());
		if (contractCost.getPaymentTerm() != null)
			paymentTermLabel.setValue(contractCost.getPaymentTerm().getName());
		if(contractCost.getPaymentRole() !=null)
			paymentRoleLabel.setValue(contractCost.getPaymentRole().getName());
		
		Ladingbill bl = contractCost.getBl();
		String componentName = StringUtils.ObjectToString(contractCost.getQuantityPeriodName());
		if (bl == null) {
			StringTokenizer st = new StringTokenizer(componentName, "|");
			Vector<String> elements = new Vector<>();
			while (st.hasMoreElements()) {
				elements.addElement(st.nextToken().trim());
			}

			if (elements.size() > 1) {
				bl = blService.findByResourceAndBlRef(contractresource, (String) elements.get(0));
			}
		}
		
		if (bl == null)
			return ;
		
		Double moisture = null;
		
		PriceIndex priceIndex = priceIndexService.findByCode(StringConstants.WATER);
		List<ResourceComponent> resourceComponentList = 
				resourceComponentService.findByBlAndPriceComponent(bl, priceIndex);
		for (ResourceComponent component : resourceComponentList) {
			componentName = StringUtils.ObjectToString(component.getComponentName());
			if (componentName.toLowerCase().equals("contract value")) {
				continue;
			} else {
				StringTokenizer st = new StringTokenizer(componentName, "|");
				Vector<String> elements = new Vector<>();
				while (st.hasMoreElements()) {
					elements.addElement(st.nextToken().trim());
				}

				if (elements.size() >= 2) {
					String flag = (String) elements.get(1);
					if (!flag.equals("Load")) {
						continue;
					}
				}
			}

			if (component.getValue() != null)
				moisture = component.getValue();
		}
		
		moistureLabel.setValue(NumberUtils.numberToString(moisture, true));
		
		if (moisture != null && quantity != null) {
			BigDecimal quantityDry = new BigDecimal(100).subtract(new BigDecimal(moisture));
			quantityDry = quantityDry.multiply(new BigDecimal(quantity))
					.divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
			
			quantityDryLabel.setValue(quantityDry.toString());
		}
	}
}
