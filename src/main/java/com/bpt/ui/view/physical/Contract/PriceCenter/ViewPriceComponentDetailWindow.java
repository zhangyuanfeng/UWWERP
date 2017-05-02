package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.NumberUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.core.Parameters;
import fr.expression4j.factory.ExpressionFactory;

@SuppressWarnings("serial")
public class ViewPriceComponentDetailWindow extends Window {

	private Button close;

	private ContractCostService contractCostService;

	private ApplicationContext context;

	private Table table;

	private PriceComponentService priceComponentService;

	private ExpressionCalculateService expressionCalculateService;

	private ContractShipmentEventService contractShipmentEventService;

	private ResourceComponentService resourceComponentService;

	public ViewPriceComponentDetailWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();
		setWidth("800px");
		this.context = context;
		expressionCalculateService = context.getBean(ExpressionCalculateService.class);

		priceComponentService = context.getBean(PriceComponentService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		resourceComponentService = context.getBean(ResourceComponentService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(table);

		close = new Button(StringConstants.Close);
		close.addClickListener(e -> {
			close();
		});

		mainLayout.addComponent(close);
		mainLayout.setComponentAlignment(close, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	public void initData(ContractResourcePrice contractResourcePrice, String ParameterPeriod, String QuantityPeriod) {
		int j = 1;

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.000");

		table.setColumnHeader("IndexName", StringConstants.Index_Name);
		table.setColumnHeader("IndexType", StringConstants.Index_Type);
		table.setColumnHeader("IndexValue", StringConstants.Index_Value);
		table.setColumnHeader("Detail", StringConstants.Detail);

		table.addContainerProperty("IndexName", Label.class, null);
		table.addContainerProperty("IndexType", Label.class, null);
		table.addContainerProperty("IndexValue", Label.class, null);
		table.addContainerProperty("Detail", Button.class, null);

		table.setVisibleColumns("IndexName", "IndexType", "IndexValue", "Detail");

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

		Object[] linesTypicalDMT = new Object[4];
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

			Button detail = new Button(StringConstants.Detail);

			Object[] linesTypical = new Object[4];
			linesTypical[0] = IndexNameLabel;
			linesTypical[1] = IndexTypeLabel;
			linesTypical[2] = IndexValueLabel;

			if (priceIndex.getComponentType().getId() != ItemConstants.ITEM_COMMODITY_COMPONENT) {
				linesTypical[3] = detail;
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
