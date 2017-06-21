package com.bpt.activiti.view;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import com.bpt.configure.FtpSource;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.User;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@UIScope
public class CostConfirmView extends CustomComponent {

	private Label PriceDetailLayer;

	private Label CostCenterLabel;
	private Label CommodityLabel;
	private Label CounterpartyLabel;
	private Label ChargeTimeLabel;
	private Label AmountLabel;
	private Label CurrencyLabel;
	private Label detailLabel;
	private Label paymentModeLabel;
	private Table attachmentTable;
	private Label unitPriceLabel;
	private Label quantityLabel;
	private Label resourceRefVal;
	private Label vesselVal;
	private Label commidityVal;
	private BeanItemContainer<ContractEventFile> paymentEventFileContainer;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	public CostConfirmView(@Autowired ApplicationContext context) {
		super(); // Set window caption

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		PriceDetailLayer = new Label(StringConstants.Commodity_Cost_Detail);
		mainLayout.addComponent(PriceDetailLayer);
		mainLayout.setComponentAlignment(PriceDetailLayer, Alignment.BOTTOM_CENTER);
		/**
		 *  显示资源号，船名，货物的布局
		 */
		GridLayout headgridLayout = new GridLayout(6,1);
		headgridLayout.addStyleName("erp-form-view");
		headgridLayout.setWidth("100%");
		Label resourceRef = new Label(StringConstants.RESOURCE_REF+":");
		resourceRef.addStyleName("erp-control-label erp-txt-orange erp-fb");
		resourceRefVal = new Label();
		resourceRefVal.addStyleName("erp-form-control");

		Label vessel = new  Label(StringConstants.Vessel+":");
		vessel.addStyleName("erp-control-label erp-txt-orange erp-fb");
		vesselVal = new Label();
		vesselVal.addStyleName("erp-form-control");

		Label commidity = new Label(StringConstants.COMMODITY+":");
		commidity.addStyleName("erp-control-label erp-txt-orange erp-fb");
		commidityVal = new Label();
		commidityVal.addStyleName("erp-form-control");

		headgridLayout.addComponent(resourceRef, 0, 0);
		headgridLayout.addComponent(resourceRefVal, 1, 0);
		headgridLayout.addComponent(vessel, 2, 0);
		headgridLayout.addComponent(vesselVal, 3, 0);
		headgridLayout.addComponent(commidity, 4, 0);
		headgridLayout.addComponent(commidityVal, 5, 0);
		mainLayout.addComponent(headgridLayout);
		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(4, 5);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("90%");
		mainLayout.addComponent(gridLayout);

		Label CostCenter = new Label(StringConstants.Commodity_Ref);
		CostCenter.addStyleName("erp-form-label");
		gridLayout.addComponent(CostCenter, 0, 0);
		CostCenterLabel = new Label();
		CostCenterLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(CostCenterLabel, 1, 0);

		Label Commodity = new Label(StringConstants.Cost_Type);
		Commodity.addStyleName("erp-form-label");
		gridLayout.addComponent(Commodity, 2, 0);
		CommodityLabel = new Label();
		CommodityLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(CommodityLabel, 3, 0);

		Label Counterparty = new Label(StringConstants.COUNTER_PARTY);
		gridLayout.addComponent(Counterparty, 0, 1);
		Counterparty.addStyleName("erp-form-label");
		CounterpartyLabel = new Label();
		CounterpartyLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(CounterpartyLabel, 1, 1);

		Label ChargeTime = new Label(StringConstants.Charge_Time);
		gridLayout.addComponent(ChargeTime, 2, 1);
		ChargeTimeLabel = new Label();
		ChargeTime.addStyleName("erp-form-label");
		ChargeTimeLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(ChargeTimeLabel, 3, 1);

		Label Amount = new Label(StringConstants.AMOUNT);
		gridLayout.addComponent(Amount, 0, 2);
		AmountLabel = new Label();
		Amount.addStyleName("erp-form-label");
		AmountLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(AmountLabel, 1, 2);

		Label Currency = new Label(StringConstants.Currency);
		gridLayout.addComponent(Currency, 2, 2);
		CurrencyLabel = new Label();
		Currency.addStyleName("erp-form-label");
		CurrencyLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(CurrencyLabel, 3, 2);

		Label unitPrice = new Label(StringConstants.Unit_Price);
		gridLayout.addComponent(unitPrice, 0, 3);
		unitPriceLabel = new Label();
		unitPrice.addStyleName("erp-form-label");
		unitPriceLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(unitPriceLabel, 1, 3);

		Label quantity = new Label(StringConstants.QUANTITY);
		gridLayout.addComponent(quantity, 2, 3);
		quantityLabel = new Label();
		quantity.addStyleName("erp-form-label");
		quantityLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(quantityLabel, 3, 3);

		Label detail = new Label(StringConstants.Detail);
		gridLayout.addComponent(detail, 0, 4);
		detailLabel = new Label();
		detail.addStyleName("erp-form-label");
		detailLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(detailLabel, 1, 4);

		Label paymentMode = new Label(StringConstants.Payment_Mode);
		gridLayout.addComponent(paymentMode, 2, 4);
		paymentModeLabel = new Label();
		paymentModeLabel.addStyleName("erp-form-label");
		paymentModeLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(paymentModeLabel, 3, 4);

		// 附件上传主布局
		VerticalLayout attachmentLayout = new VerticalLayout();
		attachmentLayout.setSpacing(true);

		Label name = new Label(StringConstants.Attachment_File);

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
		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setCompositionRoot(panel);
	}

	public void initData(ContractCost contractCost) {


		DecimalFormat df = new DecimalFormat("##,###.00"); 
		
		// 资源编号
		String resourceRefNo = "";
		// 船名
		String vesselName = "";
		// 货种
		String commidityName = "";
		// 资源编号-LC
		if (contractCost != null) {
			// 资源编号-Cost
			resourceRefNo = contractCost.getContractresource().getResourceRef();
			// 货       种 -Cost
			commidityName = contractCost.getContractresource().getCommodity().getShortName();
			// 船       名-Cost
			ContractShipmentEvent contractShipmentEvent = contractShipmentEventService.findByContractresourceAndEventName(contractCost.getContractresource(), "Vessel Nomination");
			if(contractShipmentEvent!= null && contractShipmentEvent.getVessel()!=null){
				vesselName = contractShipmentEvent.getVessel().getName();
			}
		}
		resourceRefVal.setValue(resourceRefNo);
	    vesselVal.setValue(vesselName);
		commidityVal.setValue(commidityName);
		
		if(contractCost.getContractresource()!=null)
			CostCenterLabel.setValue(contractCost.getContractresource().getResourceRef());
		else if (contractCost.getContract() != null)
			CostCenterLabel.setValue(contractCost.getContract().getContractId());
		else
			CostCenterLabel.setValue("");

		if (contractCost.getCostType() != null)
			CommodityLabel.setValue(contractCost.getCostType().getName());
		else
			CommodityLabel.setValue("");

		if (contractCost.getCompany() != null)
			CounterpartyLabel.setValue(contractCost.getCompany().getCompanyName());
		else
			CounterpartyLabel.setValue("");

		if (contractCost.getDate() != null)
			ChargeTimeLabel.setValue(contractCost.getDate().toString());
		else
			ChargeTimeLabel.setValue("");

		if (contractCost.getAmount() != null)
			AmountLabel.setValue(df.format(contractCost.getAmount()));
		else
			AmountLabel.setValue("");

		if (contractCost.getCurrency() != null)
			CurrencyLabel.setValue(contractCost.getCurrency().getName());
		else
			CurrencyLabel.setValue("");

		if (contractCost.getDetail() != null)
			detailLabel.setValue(contractCost.getDetail());
		else
			detailLabel.setValue("");

		if (contractCost.getPaymentTerm() != null)
			paymentModeLabel.setValue(contractCost.getPaymentTerm().getName());
		else
			paymentModeLabel.setValue("");

		if (contractCost.getUnit_price() != null)
			unitPriceLabel.setValue(NumberUtils.doubleToString(contractCost.getUnit_price()));
		else
			unitPriceLabel.setValue("");

		if (contractCost.getQuantity() != null)
			quantityLabel.setValue(NumberUtils.doubleToString(contractCost.getQuantity()));
		else
			quantityLabel.setValue("");

		// 显示该cost的附件
		attachmentTable.setPageLength(attachmentTable.getItemIds().size());
		paymentEventFileContainer.removeAllItems();
		// 查询该cost的附件
		List<ContractEventFile> list = contractEventFileService.findByEventLinkTypeAndEventLinkId("Cost",
				contractCost.getId());
		paymentEventFileContainer.addAll(list);

	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
