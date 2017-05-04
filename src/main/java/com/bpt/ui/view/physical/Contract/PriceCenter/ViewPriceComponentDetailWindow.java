package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.ContractCostPriceDetailService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.Item;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

import fr.expression4j.basic.MathematicalElement;

@SuppressWarnings("serial")
public class ViewPriceComponentDetailWindow extends Window {

	private Button Save;

	private ApplicationContext context;

	private Table table;

	private PriceComponentService priceComponentService;

	private ExpressionCalculateService expressionCalculateService;

	private ResourceComponentService resourceComponentService;
	
	private ContractCostPriceDetailService contractCostPriceDetailService;
	
	private ContractResourcePrice contractResourcePrice;

	public ViewPriceComponentDetailWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();
		setWidth("800px");
		this.context = context;
		expressionCalculateService = context.getBean(ExpressionCalculateService.class);
		priceComponentService = context.getBean(PriceComponentService.class);
		resourceComponentService = context.getBean(ResourceComponentService.class);
		contractCostPriceDetailService = context.getBean(ContractCostPriceDetailService.class);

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
			for(Iterator<?> iterator = table.getItemIds().iterator(); iterator.hasNext();) {
				
				Integer itemId = (Integer) iterator.next();
				
				Item item = table.getItem(itemId);
				
				Label IndexValue = (Label) item.getItemProperty("IndexValue");
				
				if (StringUtils.equals(IndexValue.getValue(), "Commodity Component")
						|| StringUtils.equals(IndexValue.getValue(), "Fe"))
					continue;
				
				TextField ActualValue = (TextField) item.getItemProperty("ActualValue");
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
				
				Label IndexName = (Label) item.getItemProperty("IndexName");
				String componentCode = com.bpt.util.StringUtils.trimSpaces(IndexName.getValue());
				PriceIndex priceIndex = priceComponentService.findByComponentCode(componentCode);
				if (priceIndex == null) {
					NotificationUtil.error("Index Name("+ componentCode +") does not exist.");
					Save.setEnabled(true);
					return;
				}
				
				if (priceIndex.getComponentType().getId() == ItemConstants.ITEM_COMMODITY_COMPONENT)
					continue;
				
				ContractCostPriceDetail contractCostPriceDetail = new ContractCostPriceDetail();
				contractCostPriceDetail.setResourcePrice(contractResourcePrice);
				contractCostPriceDetail.setPriceIndex(priceIndex);
				contractCostPriceDetail.setPriceIndexValue(NumberUtils.parseDouble(ActualValue.getValue()));
				
				list.add(contractCostPriceDetail);
			}
			
			contractCostPriceDetailService.save(list);
			
			NotificationUtil.success("The Actual Value was saved successfully.");
			
			close();
		});

		mainLayout.addComponent(Save);
		mainLayout.setComponentAlignment(Save, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	public void initData(ContractResourcePrice contractResourcePrice, String ParameterPeriod, String QuantityPeriod) {
		this.contractResourcePrice = contractResourcePrice;
		
		int precision = NumberUtils.parseInt(contractResourcePrice.getPrecision());
		int j = 1;

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.000");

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
		ResourceComponent resourceComponent = resourceComponentService
				.findByContractresourceAndComponentNameAndPriceComponent(contractResourcePrice.getContractResource(),
						QuantityPeriod, priceIndexWMT);

		Double WMT = resourceComponent.getValue();

		if (contractResourcePrice.getComponentName().contains("Freight") && resourceComponent.getBl() != null) {
			WMT = resourceComponent.getBl().getWeight();
		} else {
			WMT = resourceComponent.getValue();
		}

		Object[] linesTypicalWMT = new Object[4];
		linesTypicalWMT[0] = new Label("WMT");
		linesTypicalWMT[1] = new Label("Commodity Component");
		linesTypicalWMT[2] = new Label(decimalFormat.format(WMT));

		table.addItem(linesTypicalWMT, new Integer(j));

		j++;

		PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
		ResourceComponent unitComponent = resourceComponentService
				.findByContractresourceAndComponentNameAndPriceComponent(contractResourcePrice.getContractResource(),
						ParameterPeriod, unitIndex);
		Double DMT = 0D;
		if (unitComponent != null) {
			DMT = (new BigDecimal(resourceComponent.getValue() * ((100 - unitComponent.getValue()) / 100)))
					.setScale(3, BigDecimal.ROUND_HALF_UP).doubleValue();
		}

		Object[] linesTypicalDMT = new Object[5];
		linesTypicalDMT[0] = new Label("DMT");
		linesTypicalDMT[1] = new Label("Commodity Component");
		linesTypicalDMT[2] = new Label(decimalFormat.format(DMT));

		table.addItem(linesTypicalDMT, new Integer(j));

		j++;

		PriceIndex FeIndex = priceComponentService.findByComponentCode("Fe");
		ResourceComponent FeComponent = resourceComponentService
				.findByContractresourceAndComponentNameAndPriceComponent(contractResourcePrice.getContractResource(),
						ParameterPeriod, FeIndex);
		
		Double Fe = FeComponent==null?0:FeComponent.getValue();

		Object[] linesTypicalFe = new Object[4];
		linesTypicalFe[0] = new Label("Fe");
		linesTypicalFe[1] = new Label("Commodity Component");
		linesTypicalFe[2] = new Label(decimalFormat.format(Fe));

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

			if(priceIndex == null){
				break;
			}
			
			Label IndexNameLabel = new Label(priceIndex.getComponentCode());
			
			Label IndexTypeLabel = new Label(priceIndex.getComponentType().getName());

			MathematicalElement value = expressionCalculateService.getValue(contractResourcePrice, ParameterPeriod,
					elements.get(i).toString());

			Label IndexValueLabel = new Label(NumberUtils.doubleToString(new Double(value.getRealValue())));
			
			ContractCostPriceDetail contractCostPriceDetail = 
					contractCostPriceDetailService.findByResourcePriceAndPriceIndex(contractResourcePrice, priceIndex);
			
			TextField ActualValue = new TextField();
			if (precision == 0)
				ActualValue.addValidator(new RegexpValidator("^[-+]?[0-9]+$", "Actual Value must be an Integer."));
			else
				ActualValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,"+ precision +"})?$", "Actual Value must be a decimal up to "+ precision +" places precision"));
			
			ActualValue.setValue(NumberUtils.doubleToString(new Double(value.getRealValue())));
			if (contractCostPriceDetail != null)
				ActualValue.setValue(NumberUtils.doubleToString(contractCostPriceDetail.getPriceIndexValue()));
			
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

			Object[] linesTypical = new Object[4];
			linesTypical[0] = IndexNameLabel;
			linesTypical[1] = IndexTypeLabel;
			linesTypical[2] = IndexValueLabel;

			if (priceIndex.getComponentType().getId() != ItemConstants.ITEM_COMMODITY_COMPONENT) {
				linesTypical[3] = ActualValue;
				linesTypical[4] = detail;
			}

			detail.addClickListener(e -> {
				ViewPriceComponentQPWindow viewPriceComponentQPWindow = new ViewPriceComponentQPWindow(context);
				viewPriceComponentQPWindow.setWidth("1200");
				viewPriceComponentQPWindow.initData(contractResourcePrice,priceIndex.getComponentCode(),NumberUtils.doubleToString(new Double(value.getRealValue())));
				UI.getCurrent().addWindow(viewPriceComponentQPWindow);
			});

			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());
	}

}
