package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractCostPriceDetailService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.Item;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

import fr.expression4j.basic.MathematicalElement;

@SuppressWarnings("serial")
public class ViewPriceComponentDetailWindow extends Window {

	private Button Save;

	private ApplicationContext context;

	private Table table;

	private PriceIndexService priceComponentService;

	private ExpressionCalculateService expressionCalculateService;

	private ResourceComponentService resourceComponentService;

	private ContractCostPriceDetailService contractCostPriceDetailService;

	private ContractResourcePrice contractResourcePrice;

	private ResourcePriceQPService resourcePriceQPService;

	private Boolean editable;

	private BLDDMappingService blDDMappingService;

	private BLResourceMappingService blResourceMappingService;
	
	private BLMappingService blMappingService;
	
	public ViewPriceComponentDetailWindow(@Autowired ApplicationContext context, Boolean editable) {
		super(); // Set window caption
		center();
		setWidth("800px");
		this.context = context;
		this.editable = editable;
		expressionCalculateService = context.getBean(ExpressionCalculateService.class);
		priceComponentService = context.getBean(PriceIndexService.class);
		resourceComponentService = context.getBean(ResourceComponentService.class);
		contractCostPriceDetailService = context.getBean(ContractCostPriceDetailService.class);
		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);
		blDDMappingService = context.getBean(BLDDMappingService.class);
		blResourceMappingService  = context.getBean(BLResourceMappingService.class);
		blMappingService  = context.getBean(BLMappingService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(table);

		Save = new Button(StringConstants.SAVE);
		Save.addClickListener(e -> {
			Save.setEnabled(false);

			List<ContractCostPriceDetail> list = new ArrayList<ContractCostPriceDetail>();
			for (Iterator<?> iterator = table.getItemIds().iterator(); iterator.hasNext();) {

				int itemId = (Integer) iterator.next();

				Item item = table.getItem(itemId);

				Label IndexType = (Label) item.getItemProperty("IndexType").getValue();

				if (StringUtils.equals(IndexType.getValue(), "Commodity Component"))
					continue;

				TextField ActualValue = (TextField) item.getItemProperty("ActualValue").getValue();

				Label IndexValue = (Label) item.getItemProperty("IndexValue").getValue();
				try {
					ActualValue.validate();
				} catch (InvalidValueException e2) {
					NotificationUtil.error(e2.getMessage());
					ActualValue.setValidationVisible(true);
					Save.setEnabled(true);
					return;
				}

				if (StringUtils.isTrimEmpty(ActualValue.getValue()))
					continue;

				Label IndexName = (Label) item.getItemProperty("IndexName").getValue();
				String componentCode = com.bpt.util.StringUtils.trimSpaces(IndexName.getValue());
				PriceIndex priceIndex = priceComponentService.findByComponentCode(componentCode);
				if (priceIndex == null) {
					NotificationUtil.error("Index Name(" + componentCode + ") does not exist.");
					Save.setEnabled(true);
					return;
				}

				if (priceIndex.getComponentType().getId() == ItemConstants.ITEM_COMMODITY_COMPONENT)
					continue;

				ContractCostPriceDetail contractCostPriceDetail = new ContractCostPriceDetail();
				contractCostPriceDetail.setResourcePrice(contractResourcePrice);
				contractCostPriceDetail.setPriceIndex(priceIndex);
				contractCostPriceDetail.setPriceIndexValue(new BigDecimal(ActualValue.getValue()));
				contractCostPriceDetail.setPriceIndexCalValue(new BigDecimal(IndexValue.getValue()));

				list.add(contractCostPriceDetail);
			}

			contractCostPriceDetailService.save(list);

			NotificationUtil.success("The Actual Value was saved successfully.");

			close();
		});

		Button closebtn = new Button(StringConstants.Close);

		closebtn.addClickListener(e -> {
			close();
		});

		if (editable) {
			Save.setVisible(true);
			closebtn.setVisible(false);
		} else {
			Save.setVisible(false);
			closebtn.setVisible(true);
		}

		mainLayout.addComponent(Save);
		mainLayout.addComponent(closebtn);
		mainLayout.setComponentAlignment(Save, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	public void initData(ContractResourcePrice contractResourcePrice, String ParameterPeriod, String QuantityPeriod,
			List<String> quantityPeriods) {
		this.contractResourcePrice = contractResourcePrice;

		int j = 1;

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.0000");

		table.setColumnHeader("IndexName", StringConstants.Index_Name);
		table.setColumnHeader("IndexType", StringConstants.Index_Type);
		table.setColumnHeader("IndexValue", StringConstants.Index_Value);
		table.setColumnHeader("ActualValue", "Actual Value");
		table.setColumnHeader("Detail", StringConstants.Detail);

		table.addContainerProperty("IndexName", Label.class, null);
		table.addContainerProperty("IndexType", Label.class, null);
		table.addContainerProperty("IndexValue", Label.class, null);
		table.addContainerProperty("ActualValue", TextField.class, null);
		table.addContainerProperty("Detail", Button.class, null);

		table.setVisibleColumns("IndexName", "IndexType", "IndexValue", "ActualValue", "Detail");

		String userexpression = contractResourcePrice.getComponentDetail();

		StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/");

		PriceIndex priceIndexWMT = priceComponentService.findByComponentCode("WMT");
		ResourceComponent resourceComponent = new ResourceComponent();
		//仅为Declare服务
		Map<String, ResourceComponent> resourceComponentMap = new HashMap<>();
		BigDecimal wmt  = new BigDecimal("0");
		for (String quantityPeriod : quantityPeriods) {
			if(quantityPeriod.contains("|Declare|")){
				//要新增哦，注意All类型的指标
				resourceComponent = new ResourceComponent();
				List<Ladingbill> bllist = blResourceMappingService.findBLByResource(contractResourcePrice.getContractResource());
				for (Ladingbill ladingbill : bllist) {
					Boolean get = false;
					// 合同类型：买盘、卖盘
					Boolean isSell = contractResourcePrice.getContractResource().getContract().getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER);
					if (isSell) {// 卖盘
						List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(ladingbill);
						for (BLDDMapping bLDDMapping : bLDDMappings) {
							String DDpropertyName = ladingbill.getBlRef() + "|Declare|"
									+ bLDDMapping.getDisportDeclaration().getPort().getName();
							if(quantityPeriod.contains(ladingbill.getBlRef())&&quantityPeriod.contains(bLDDMapping.getDisportDeclaration().getPort().getName())){
								resourceComponent.setContractresource(contractResourcePrice.getContractResource());
								resourceComponent.setPriceComponent(priceIndexWMT);
								resourceComponent.setValue(bLDDMapping.getAmount());
								resourceComponent.setDisportDeclaration(bLDDMapping.getDisportDeclaration());
								resourceComponent.setBl(ladingbill);
								get = true;
								break;
							}
						}
					} else {// 买盘
						// 获取买盘提单对应的出口提单
						List<Ladingbill> ladingbills = blMappingService.findByParentBL(ladingbill);
						for (Ladingbill templadingbill : ladingbills) {
							List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(templadingbill);
							for (BLDDMapping bLDDMapping : bLDDMappings) {
								if(quantityPeriod.contains(templadingbill.getBlRef())&&quantityPeriod.contains(bLDDMapping.getDisportDeclaration().getPort().getName())){
									resourceComponent.setContractresource(contractResourcePrice.getContractResource());
									resourceComponent.setPriceComponent(priceIndexWMT);
									resourceComponent.setValue(bLDDMapping.getAmount());
									resourceComponent.setDisportDeclaration(bLDDMapping.getDisportDeclaration());
									resourceComponent.setBl(ladingbill);
									get = true;
									break;
								}
							}
							if(get){
								break;
							}
						}
					}
					if(get){
						break;
					}
				}
				BigDecimal wmtTemp =  new BigDecimal("0");
				if (resourceComponent.getValue() != null) {
					wmtTemp = resourceComponent.getValue();
				}
				wmt = wmt.add(wmtTemp);
				resourceComponentMap.put(quantityPeriod, resourceComponent);
			}else{
				 resourceComponent = resourceComponentService
						.findByContractresourceAndComponentNameAndPriceComponent(contractResourcePrice.getContractResource(),
								quantityPeriod, priceIndexWMT);
				BigDecimal wmtTemp =  new BigDecimal("0");
				if (resourceComponent != null && resourceComponent.getValue()!=null) {
					wmtTemp = resourceComponent.getValue();
				}
				wmt = wmt.add(wmtTemp);
			}
			
		}
		

		Object[] linesTypicalWMT = new Object[5];
		linesTypicalWMT[0] = new Label("WMT");
		linesTypicalWMT[1] = new Label("Commodity Component");
		linesTypicalWMT[2] = new Label(decimalFormat.format(wmt));

		table.addItem(linesTypicalWMT, new Integer(j));

		j++;

		PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");	
		PriceIndex priceIndexWater = priceComponentService.findByComponentCode("Moisture");
		BigDecimal DMT  = new BigDecimal("0");
		ResourceComponent resourceWaterComponent = resourceComponentService
				.findByContractresourceAndComponentNameAndPriceComponent(contractResourcePrice.getContractResource(),
						ParameterPeriod, priceIndexWater);
		
		for (String quantityPeriod : quantityPeriods) {
			if(quantityPeriod.contains("|Declare|")){
				resourceComponent = resourceComponentMap.get(quantityPeriod);
				if(resourceComponent != null&&resourceWaterComponent!=null){
					BigDecimal DMTTemp =  new BigDecimal("0");
					DMTTemp = resourceComponent.getValue().multiply(new BigDecimal("100").subtract(resourceWaterComponent.getValue())).divide(new BigDecimal("100"),3,BigDecimal.ROUND_HALF_UP);
					DMT = DMT.add(DMTTemp);
				}
				
			}else{
				resourceComponent = resourceComponentService
						.findByContractresourceAndComponentNameAndPriceComponent(contractResourcePrice.getContractResource(),
								quantityPeriod, priceIndexDMT);
				BigDecimal DMTTemp =  new BigDecimal("0");
				if (resourceComponent != null) {
					DMTTemp = resourceComponent.getValue();
				}
				DMT = DMT.add(DMTTemp);
			}
		}

		Object[] linesTypicalDMT = new Object[5];
		linesTypicalDMT[0] = new Label("DMT");
		linesTypicalDMT[1] = new Label("Commodity Component");
		linesTypicalDMT[2] = new Label(decimalFormat.format(DMT));

		table.addItem(linesTypicalDMT, new Integer(j));

		j++;
		
		BigDecimal BLWMT  = new BigDecimal("0");
		for (String quantityPeriod : quantityPeriods) {
			 resourceComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(contractResourcePrice.getContractResource(),
							quantityPeriod, priceIndexWMT);
			BigDecimal BLWMTTemp =  new BigDecimal("0");
			if(resourceComponent != null && resourceComponent.getDisportDeclaration()!=null&&resourceComponent.getBl() != null){
				BLDDMapping blDD = 
						blDDMappingService.findByBlAndDisportDeclaration(resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
				if(blDD!=null){
					BLWMTTemp = BLWMTTemp.add(blDD.getAmount());
				}else{
					BLWMTTemp = BLWMTTemp.add(resourceComponent.getBl().getWeight());
				}
			}
			else if (resourceComponent != null && resourceComponent.getBl() != null){
				BLWMTTemp = resourceComponent.getBl().getWeight();
			}
			else {
				ResourceComponent resourceContractComponent = resourceComponentService
						.findByContractresourceAndComponentNameAndPriceComponent(contractResourcePrice.getContractResource(),
								"Contract Value", priceIndexWMT);
				BLWMTTemp = resourceContractComponent.getValue();
			}
			BLWMT = BLWMT.add(BLWMTTemp);
		}
		
		Object[] linesTypicalBLWMT = new Object[5];
		linesTypicalBLWMT[0] = new Label("BL WMT");
		linesTypicalBLWMT[1] = new Label("Commodity Component");
		linesTypicalBLWMT[2] = new Label(decimalFormat.format(BLWMT));

		table.addItem(linesTypicalBLWMT, new Integer(j));

		j++;


		PriceIndex FeIndex = priceComponentService.findByComponentCode("Fe");
		ResourceComponent FeComponent = resourceComponentService
				.findByContractresourceAndComponentNameAndPriceComponent(contractResourcePrice.getContractResource(),
						ParameterPeriod, FeIndex);

		BigDecimal Fe = FeComponent == null ? new BigDecimal("0") : FeComponent.getValue();

		Object[] linesTypicalFe = new Object[5];
		linesTypicalFe[0] = new Label("Fe");
		linesTypicalFe[1] = new Label("Commodity Component");
		linesTypicalFe[2] = new Label(decimalFormat.format(Fe));

		table.addItem(linesTypicalFe, new Integer(j));

		j++;

		
		Object[] linesTypicalWater = new Object[5];
		linesTypicalFe[0] = new Label("Moisture");
		linesTypicalFe[1] = new Label("Commodity Component");
		linesTypicalFe[2] = new Label(decimalFormat.format(resourceWaterComponent!=null&&resourceWaterComponent.getValue()!=null?resourceWaterComponent.getValue():new BigDecimal(0)));

		table.addItem(linesTypicalFe, new Integer(j));

		j++;
		
		Vector elements = new Vector();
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

		for (int i = 0; i < elements.size(); i++) {
			String element = (String) elements.get(i);
			PriceIndex priceIndex = priceComponentService.findByComponentCode(element);

			if (priceIndex == null) {
				continue;
			}

			if (priceIndex.getComponentType().getId() == ItemConstants.ITEM_COMMODITY_COMPONENT
					|| priceIndex.getComponentType().getId() == ItemConstants.ITEM_PHYSICAL_COMPONENT) {
				continue;
			}

			Label IndexNameLabel = new Label(priceIndex.getComponentCode());

			Label IndexTypeLabel = new Label(priceIndex.getComponentType().getName());

			MathematicalElement value = expressionCalculateService.getValue(contractResourcePrice, ParameterPeriod,
					elements.get(i).toString());

			Label IndexValueLabel = new Label(new BigDecimal(value.toString()).toString());

			ContractCostPriceDetail contractCostPriceDetail = contractCostPriceDetailService
					.findByResourcePriceAndPriceIndex(contractResourcePrice, priceIndex);

			ResourcePriceQp resourcePriceQp = resourcePriceQPService
					.findByContractResourcePriceAndPriceIndexName(contractResourcePrice, priceIndex.getComponentCode());

			int precision = resourcePriceQp == null ? 2 : resourcePriceQp.getPrecisionValue();

			TextField ActualValue = new TextField();

			if (precision == 0)
				ActualValue.addValidator(new RegexpValidator("^[-+]?[0-9]+$", "Actual Value must be an Integer."));
			else
				ActualValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0," + precision + "})?$",
						"Actual Value must be a decimal up to " + precision + " places precision"));

			if (contractCostPriceDetail != null)
				ActualValue.setValue(contractCostPriceDetail.getPriceIndexValue().toString());
			else
				ActualValue.setValue(new BigDecimal(value.toString()).toString());

			ActualValue.addValueChangeListener(e -> {
				try {
					ActualValue.validate();
					Save.setEnabled(true);
				} catch (InvalidValueException e2) {
					NotificationUtil.error(e2.getMessage());
					ActualValue.setValidationVisible(true);
					Save.setEnabled(false);
					return;
				}
			});

			Button detail = new Button(StringConstants.Detail);

			Object[] linesTypical = new Object[5];
			linesTypical[0] = IndexNameLabel;
			linesTypical[1] = IndexTypeLabel;
			linesTypical[2] = IndexValueLabel;

			if (priceIndex.getComponentType().getId() != ItemConstants.ITEM_COMMODITY_COMPONENT
					&& priceIndex.getComponentType().getId() != ItemConstants.ITEM_PHYSICAL_COMPONENT) {
				linesTypical[3] = ActualValue;
				if (!editable) {
					ActualValue.setEnabled(false);
				} else {
					ActualValue.setEnabled(true);
				}
				linesTypical[4] = detail;
			}

			detail.addClickListener(e -> {
				ViewPriceComponentQPWindow viewPriceComponentQPWindow = new ViewPriceComponentQPWindow(context);
				viewPriceComponentQPWindow.setWidth("1200");
				viewPriceComponentQPWindow.initData(contractResourcePrice, priceIndex.getComponentCode(),
						new BigDecimal(value.toString()).toString());
				UI.getCurrent().addWindow(viewPriceComponentQPWindow);
			});

			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());
	}

}
