package com.bpt.activiti.view;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostDetail;
import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractCostDetailService;
import com.bpt.service.ContractCostPriceDetailService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.Cost.ViewCostPriceComponentDetailWindow;
import com.bpt.ui.view.physical.Contract.PriceCenter.ViewPriceComponentDetailWindow;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class CostConfirmComponent extends CustomComponent {

	private Label CostCenterLabel;
	private Label CommodityLabel;
	private Label CounterpartyLabel;
	private Label ChargeTimeLabel;
	private Label AmountLabel;
	private Label CurrencyLabel;
	private Label detailLabel;
	private Label unitPriceLabel;
	private Label quantityLabel;
	private Label paymentModeLabel;
	private Label paymentRoleLabel;
	private Label counterPartyLabel;
	private Label moistureLabel;
	private Label quantityDryLabel;
	private Label createUserLabel;
	private Label updateUserLabel;
	private String QuantityPeriod;
	private Label QuantityPeriodLabel;
	private String ParameterPeriod;
	private Label ParameterPeriodLabel;

	private Table pricetable;
	private BeanItemContainer<ContractCostDetail> container;
	private Table changedValueTable = new Table();
	private Table attachmentTable;
	private BeanItemContainer<ContractEventFile> paymentEventFileContainer;
	private Label TotalPrice;

	private ContractCost contractCost;

	private ContractCostPriceDetailService contractCostPriceDetailService;
	private PriceIndexService priceComponentService;
	private ContractCostDetailService contractCostDetailService;
	private BLResourceMappingService blResourceMappingService;
	private ContractresourcePriceService contractresourcePriceService;
	private PriceIndexService priceIndexService;
	private ResourceComponentService resourceComponentService;
	private BLMappingService blmap;
	private BLResourceMappingService blResourcemap;
	private ContractresourceService crSvc;
	private FtpService ftpService;
	private ContractEventFileService contractEventFileService;

	public CostConfirmComponent(@Autowired ApplicationContext context) {
		super(); // Set window caption
		contractEventFileService = context.getBean(ContractEventFileService.class);
		ftpService = context.getBean(FtpService.class);
		contractCostPriceDetailService = context.getBean(ContractCostPriceDetailService.class);
		priceComponentService = context.getBean(PriceIndexService.class);
		contractCostDetailService = context.getBean(ContractCostDetailService.class);
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);
		priceIndexService = context.getBean(PriceIndexService.class);
		resourceComponentService = context.getBean(ResourceComponentService.class);
		blmap = context.getBean(BLMappingService.class);
		blResourcemap = context.getBean(BLResourceMappingService.class);
		crSvc = context.getBean(ContractresourceService.class);
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);

		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(4, 9);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setSpacing(false);
		gridLayout.setWidth("100%");
		mainLayout.addComponent(gridLayout);

		gridLayout.setColumnExpandRatio(0, 1f);
		gridLayout.setColumnExpandRatio(1, 1.5f);
		gridLayout.setColumnExpandRatio(2, 1f);
		gridLayout.setColumnExpandRatio(3, 1.5f);

		Label CostCenter = new Label(StringConstants.CONTRACT_REFERENCE);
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

		Label Amount = new Label(StringConstants.AMOUNT);
		AmountLabel = new Label();
		Amount.addStyleName("erp-control-label");
		AmountLabel.addStyleName("erp-form-control");

		Label Currency = new Label(StringConstants.Currency);
		CurrencyLabel = new Label();
		Currency.addStyleName("erp-control-label");
		CurrencyLabel.addStyleName("erp-form-control");

		Label unitPrice = new Label(StringConstants.Unit_Price);
		unitPriceLabel = new Label();
		unitPrice.addStyleName("erp-control-label");
		unitPriceLabel.addStyleName("erp-form-control");

		Label quantity = new Label(StringConstants.QUANTITY);
		quantityLabel = new Label();
		quantity.addStyleName("erp-control-label");
		quantityLabel.addStyleName("erp-form-control");

		Label detail = new Label(StringConstants.Detail);
		detailLabel = new Label();
		detail.addStyleName("erp-control-label");
		detail.setHeight("50px");
		detailLabel.addStyleName("erp-form-control");

		Label paymentMode = new Label(StringConstants.Payment_Mode);
		paymentModeLabel = new Label();
		paymentMode.addStyleName("erp-control-label");
		paymentModeLabel.addStyleName("erp-form-control");

		Label moisture = new Label(StringConstants.WATER);
		moistureLabel = new Label();
		moisture.addStyleName("erp-control-label");
		moistureLabel.addStyleName("erp-form-control");

		Label quantityDry = new Label(StringConstants.QUANTITY + "(Dry)");
		quantityDryLabel = new Label();
		quantityDry.addStyleName("erp-control-label");
		quantityDryLabel.addStyleName("erp-form-control");

		Label paymentRole = new Label(StringConstants.Payment_Role);
		paymentRoleLabel = new Label();
		paymentRole.addStyleName("erp-control-label");
		paymentRoleLabel.addStyleName("erp-form-control");

		Label counterParty = new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel = new Label();
		counterParty.addStyleName("erp-control-label");
		counterPartyLabel.addStyleName("erp-form-control");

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
		gridLayout.addComponent(Amount, 0, 2);
		gridLayout.addComponent(AmountLabel, 1, 2);
		gridLayout.addComponent(Currency, 2, 2);
		gridLayout.addComponent(CurrencyLabel, 3, 2);
		gridLayout.addComponent(unitPrice, 0, 3);
		gridLayout.addComponent(unitPriceLabel, 1, 3);
		gridLayout.addComponent(quantity, 2, 3);
		gridLayout.addComponent(quantityLabel, 3, 3);
		gridLayout.addComponent(moisture, 0, 4);
		gridLayout.addComponent(moistureLabel, 1, 4);
		gridLayout.addComponent(quantityDry, 2, 4);
		gridLayout.addComponent(quantityDryLabel, 3, 4);
		gridLayout.addComponent(paymentMode, 0, 5);
		gridLayout.addComponent(paymentModeLabel, 1, 5);
		gridLayout.addComponent(paymentRole, 2, 5);
		gridLayout.addComponent(paymentRoleLabel, 3, 5);
		gridLayout.addComponent(counterParty, 0, 6);
		gridLayout.addComponent(counterPartyLabel, 1, 6, 3, 6);
		gridLayout.addComponent(createUser, 0, 7);
		gridLayout.addComponent(createUserLabel, 1, 7);
		gridLayout.addComponent(updateUser, 2, 7);
		gridLayout.addComponent(updateUserLabel, 3, 7);
		gridLayout.addComponent(detail, 0, 8);
		gridLayout.addComponent(detailLabel, 1, 8, 3, 8);

		HorizontalLayout periodLayout = new HorizontalLayout();
		periodLayout.setWidth("100%");
		periodLayout.setHeight("33px");
		mainLayout.addComponent(periodLayout);

		QuantityPeriodLabel = new Label();
		QuantityPeriodLabel.addStyleName("erp-fs-14");
		periodLayout.addComponent(QuantityPeriodLabel);

		ParameterPeriodLabel = new Label();
		ParameterPeriodLabel.addStyleName("erp-fs-14");
		periodLayout.addComponent(ParameterPeriodLabel);

		pricetable = new Table();
		pricetable.setWidth("100%");
		pricetable.setPageLength(5);
		pricetable.setCaption("Price Detail");
		pricetable.addStyleName("erp-table erp-table-striped erp-mb-10");
		pricetable.addStyleName("components-inside");

		pricetable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
		pricetable.setColumnHeader("componentDetail", StringConstants.Formula);
		pricetable.setColumnHeader("uom", StringConstants.UOM);
		pricetable.setColumnHeader("precision", StringConstants.PRECISION);
		pricetable.setColumnHeader("calculateFormula", "Cal." + StringConstants.Formula);
		pricetable.setColumnHeader("calculateUnitValue", "Cal." + StringConstants.Unit_Value);
		pricetable.setColumnHeader("calculateTotalValue", "Cal." + StringConstants.Total_Value);
		pricetable.setColumnHeader("action", StringConstants.ACTION);

		container = new BeanItemContainer<ContractCostDetail>(ContractCostDetail.class);
		pricetable.setContainerDataSource(container);

		pricetable.addGeneratedColumn("componentName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getComponentName() == null) {
					return null;
				}
				return new Label(costDetail.getComponentName());
			}
		});

		pricetable.addGeneratedColumn("componentDetail", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getComponentDetail() == null) {
					return null;
				}
				return new Label(costDetail.getComponentDetail());
			}
		});

		pricetable.addGeneratedColumn("precision", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getPrecision() == null) {
					return null;
				}
				return new Label(costDetail.getPrecision().toString());
			}
		});

		pricetable.addGeneratedColumn("uom", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getUomType() == null)
					return null;
				return new Label(costDetail.getUomType().getName());
			}
		});

		pricetable.addGeneratedColumn("calculateFormula", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getCalculateFormula() == null) {
					return null;
				}
				return new Label(costDetail.getCalculateFormula());
			}
		});

		pricetable.addGeneratedColumn("calculateUnitValue", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getCalculateUnitValue() == null) {
					return null;
				}
				return new Label(costDetail.getCalculateUnitValue().toString());

			}
		});

		pricetable.addGeneratedColumn("calculateTotalValue", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getCalculateTotalValue() == null) {
					return null;
				}
				return new Label(FormatUtil.formatBigDecimal(costDetail.getCalculateTotalValue()));
			}
		});

		pricetable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;

				// 先查询出资源价格
				ContractResourcePrice contractResourcePrice = contractresourcePriceService
						.findByContractResourceAndComponentNameAndComponentDetailAndPriceType(
								costDetail.getCost().getContractresource(), costDetail.getComponentName(),
								costDetail.getComponentDetail(), costDetail.getPriceType());

				if (contractResourcePrice == null)
					return null;
				String QuantityPeriod = contractCost.getQuantityPeriodName();

				HorizontalLayout operationLayout = new HorizontalLayout();
				Button componentDetail = new Button(StringConstants.Detail);
				componentDetail.addStyleName("link erp-txt-blue");
				operationLayout.addComponent(componentDetail);
				componentDetail.addClickListener(e -> {
					ViewCostPriceComponentDetailWindow viewPriceComponentDetailWindow = new ViewCostPriceComponentDetailWindow(
							context);
					viewPriceComponentDetailWindow.setWidth("1000");
					List<String> auantityPeriods = getQuantityPeriod(QuantityPeriod,
							contractResourcePrice.getContractResource());
					viewPriceComponentDetailWindow.initData(contractCost,contractResourcePrice, ParameterPeriod, QuantityPeriod,
							auantityPeriods);
					UI.getCurrent().addWindow(viewPriceComponentDetailWindow);

				});
				return operationLayout;
			}
		});

		pricetable.setVisibleColumns("componentName", "componentDetail", "precision", "uom", "calculateFormula",
				"calculateUnitValue", "calculateTotalValue", "action");

		mainLayout.addComponent(pricetable);

		changedValueTable.setWidth("100%");
		changedValueTable.setPageLength(5);
		changedValueTable.setCaption("The changed value of Price Index");

		changedValueTable.addStyleName("erp-table erp-table-striped erp-mb-10");

		changedValueTable.setColumnHeader("ComponentName", StringConstants.COMPONENT_NAME);
		changedValueTable.setColumnHeader("IndexName", StringConstants.Index_Name);
		changedValueTable.setColumnHeader("IndexValue", "Cal. Value");
		changedValueTable.setColumnHeader("ActualValue", "Actual Value");

		changedValueTable.addStyleName("components-inside");

		changedValueTable.addContainerProperty("ComponentName", Label.class, null);
		changedValueTable.addContainerProperty("IndexName", Label.class, null);
		changedValueTable.addContainerProperty("IndexValue", Label.class, null);
		changedValueTable.addContainerProperty("ActualValue", Label.class, null);

		changedValueTable.setVisibleColumns("ComponentName", "IndexName", "IndexValue", "ActualValue");

		mainLayout.addComponent(changedValueTable);

		TotalPrice = new Label();
		TotalPrice.setWidth("100%");
		TotalPrice.addStyleName("erp-txt-red erp-fs-22 txt-right");
		mainLayout.addComponent(TotalPrice);

		// 附件
		attachmentTable = new Table();
		attachmentTable.setCaption("Attachment");
		mainLayout.addComponent(attachmentTable);
		attachmentTable.addStyleName("erp-table erp-table-striped");
		attachmentTable.setWidth("100%");
		attachmentTable.setPageLength(3);
		paymentEventFileContainer = new BeanItemContainer<>(ContractEventFile.class);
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
				operationLayout.addComponents(downloadButton);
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

		setCompositionRoot(mainLayout);
	}

	private List<String> getQuantityPeriod(String QuantityPeriod, Contractresource resource) {
		List<String> quantityPeriods = new ArrayList<>();

		//
		List<String> quantityPeriodList = new ArrayList<>(); 
		quantityPeriodList.addAll(resourceComponentService.buildComponentList(resource));
		quantityPeriodList.addAll(resourceComponentService.buildDeclearComponentList(resource));
		if (QuantityPeriod.equals(StringConstants.ALL_LOAD)
				|| QuantityPeriod.equals(StringConstants.ALL_ACTUAL)
				|| QuantityPeriod.equals(StringConstants.ALL_DISPORT_CIQ)
				|| QuantityPeriod.equals(StringConstants.ALL_DISPORT_SGS)) {
			String separator = resourceComponentService.getSeparatorByQuantityPeriod(QuantityPeriod);
			for (String quantityPeriod : quantityPeriodList) {
				// 取所有提单
				if (quantityPeriod.contains(separator)) {
					quantityPeriods.add(quantityPeriod);
				}
			}
		} else if (QuantityPeriod.contains(StringConstants.ALL_DISPORT)) {
			String separator = "|Disport|" + QuantityPeriod.replace("All Disport ", "");
			for (String quantityPeriod : quantityPeriodList) {
				// 取所有提单
				if (quantityPeriod.contains(separator)) {
					quantityPeriods.add(quantityPeriod);
				}
			}

		} else if (QuantityPeriod.contains(StringConstants.ALL_DECLARE)) {
			String separator = "|Declare|" + QuantityPeriod.replace("All Declare ", "");
			for (String quantityPeriod : quantityPeriodList) {
				// 取所有提单
				if (quantityPeriod.contains(separator)) {
					quantityPeriods.add(quantityPeriod);
				}
			}

		} else {
			quantityPeriods.add(QuantityPeriod);
		}
		//

		return quantityPeriods;
	}

	public void initData(ContractCost contractCost) {
		this.contractCost = contractCost;
		changedValueTable.getContainerDataSource().removeAllItems();

		if (contractCost.getContractresource() != null)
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
			AmountLabel.setValue(FormatUtil.formatBigDecimal(contractCost.getAmount()));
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

		if (contractCost.getCreateBy() != null) {
			createUserLabel.setValue(contractCost.getCreateBy().getName());
		} else {
			createUserLabel.setValue("");
		}

		if (contractCost.getUpdateBy() != null) {
			updateUserLabel.setValue(contractCost.getUpdateBy().getName());
		} else {
			updateUserLabel.setValue("");
		}

		if (contractCost.getCompany() != null) {
			counterPartyLabel.setValue(contractCost.getCompany().getCompanyCode());
		} else {
			counterPartyLabel.setValue("");
		}

		if (contractCost.getPaymentTerm() != null)
			paymentModeLabel.setValue(contractCost.getPaymentTerm().getName());
		else
			paymentModeLabel.setValue("");

		if (contractCost.getUnit_price() != null)
			unitPriceLabel.setValue(FormatUtil.formatBigDecimal(contractCost.getUnit_price()));
		else
			unitPriceLabel.setValue("");

		Contractresource contractresource = contractCost.getContractresource();
		Ladingbill bl = contractCost.getBl();
		PriceIndex priceIndex = priceIndexService.findByCode(StringConstants.WATER);
		String parameterPeriodName = contractCost.getParameterPeriodName();
		String quantityPeriodName = contractCost.getQuantityPeriodName();
		ResourceComponent resourceComponent = null;

		resourceComponent = resourceComponentService.findByContractresourceAndPriceComponentAndComponentName(
				contractresource, priceIndex, parameterPeriodName);

		BigDecimal moisture = null;
		if (resourceComponent != null) {
			moisture = resourceComponent.getValue();
			moistureLabel.setValue(FormatUtil.formatBigDecimal(moisture));
		} else {
			moistureLabel.setValue("");
		}

		String priceUint = "";
		if (contractresource != null && contractresource.getPriceUint() != null)
			priceUint = contractCost.getContractresource().getPriceUint().getName();

		BigDecimal quantity = null;
		BigDecimal quantityDry = null;

		BigDecimal dry = null;
		if (moisture != null)
			dry = new BigDecimal(100).subtract(moisture);
		else
			dry = new BigDecimal(100);

		if (priceUint.equals(StringConstants.DMT)) {
			quantityDry = contractCost.getQuantity();

			if (quantityDry != null)
				quantity = quantityDry.multiply(new BigDecimal(100)).divide(dry, 3, BigDecimal.ROUND_HALF_UP);
		} else {
			quantity = contractCost.getQuantity();

			if (quantity != null)
				quantityDry = quantity.multiply(dry).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
		}

		quantityLabel.setValue(FormatUtil.formatBigDecimalForValue(quantity));

		quantityDryLabel.setValue(FormatUtil.formatBigDecimalForValue(quantityDry));

		if (contractCost.getPaymentRole() != null)
			paymentRoleLabel.setValue(contractCost.getPaymentRole().getName());
		else
			paymentRoleLabel.setValue("");

		QuantityPeriod = StringUtils.ObjectToString(contractCost.getQuantityPeriodName());
		QuantityPeriodLabel.setValue("Quantity Period:" + QuantityPeriod);

		ParameterPeriod = StringUtils.ObjectToString(contractCost.getParameterPeriodName());
		ParameterPeriodLabel.setValue("Parameter Period:" + ParameterPeriod);

		List<ContractCostDetail> costDetailList = contractCostDetailService.findByCost(contractCost);

		container.removeAllItems();
		if (ObjectUtils.isEmpty(costDetailList)) {
		} else {
			container.addAll(costDetailList);

			pricetable.setPageLength(pricetable.getItemIds().size());

			int j = 0;
			for (ContractCostDetail costDetail : costDetailList) {

				String userexpression = costDetail.getComponentDetail();
				StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/");

				Vector<String> elements = new Vector<String>();
				while (st.hasMoreElements()) {
					String element = st.nextToken().trim();
					if (!element.equals("Round")) {
						Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
						if (!pattern.matcher(element).matches()) {
							if (!elements.contains(element) && !elements.equals("WMT") && !elements.equals("DMT")
									&& !elements.equals("Fe")) {
								elements.addElement(element);
							}
						}
					}
				}

				for (String element : elements) {
					priceIndex = priceComponentService.findByComponentCode(element);

					if (priceIndex == null) {
						continue;
					}

					if (priceIndex.getComponentType().getId() == ItemConstants.ITEM_COMMODITY_COMPONENT
							|| priceIndex.getComponentType().getId() == ItemConstants.ITEM_PHYSICAL_COMPONENT) {
						continue;
					}

					// 先查询出资源价格
					ContractResourcePrice contractResourcePrice = contractresourcePriceService
							.findByContractResourceAndComponentNameAndComponentDetailAndPriceType(
									costDetail.getCost().getContractresource(), costDetail.getComponentName(),
									costDetail.getComponentDetail(), costDetail.getPriceType());

					ContractCostPriceDetail contractCostPriceDetail = contractCostPriceDetailService
							.findByResourcePriceAndPriceIndex(contractResourcePrice, priceIndex);

					if (contractCostPriceDetail == null) {
						continue;
					}

					BigDecimal calValue = contractCostPriceDetail.getPriceIndexCalValue();

					BigDecimal actualValue = contractCostPriceDetail.getPriceIndexValue();

					if (calValue.equals(actualValue)) {
						continue;
					}

					Object[] linesTypical = new Object[4];

					linesTypical[0] = new Label(costDetail.getComponentName());
					linesTypical[1] = new Label(priceIndex.getComponentCode());

					linesTypical[2] = new Label(FormatUtil.formatBigDecimal(calValue));
					linesTypical[3] = new Label(FormatUtil.formatBigDecimal(actualValue));

					changedValueTable.addItem(linesTypical, new Integer(j));
					j++;
				}
			}

			changedValueTable.setPageLength(changedValueTable.getItemIds().size());
		}

		// 查询该cost的附件
		List<ContractEventFile> list = contractEventFileService.findByEventLinkTypeAndEventLinkId("Cost",
				contractCost.getId());
		paymentEventFileContainer.removeAllItems();
		paymentEventFileContainer.addAll(list);
	}
}
