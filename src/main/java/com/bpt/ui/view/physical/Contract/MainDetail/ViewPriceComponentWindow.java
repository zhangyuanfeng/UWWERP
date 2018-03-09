package com.bpt.ui.view.physical.Contract.MainDetail;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.PriceComponentDetail;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.service.PriceComponentDetailService;
import com.bpt.service.ResourcePriceQPService;
import com.constant.StringConstants;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class ViewPriceComponentWindow extends Window {
	public final static String ADD_TradePriceComponent_VIEW = "addTradePriceCompnent";

	private PriceComponentDetailService priceComponentDetailService;

	private Label ComponentNameValue;

	private Label PriceFormulaValue;

	private Label PrecisionValue;

	private Label isFloorPriceValue;

	private Label uomTypeValue;

	private Table table;

	private ResourcePriceQPService resourcePriceQPService;

	private List<ResourcePriceQp> container;

	public ViewPriceComponentWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();

		priceComponentDetailService = context.getBean(PriceComponentDetailService.class);
		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		GridLayout gridLayout = new GridLayout(2, 5);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		gridLayout.setColumnExpandRatio(0, 1.0f);
		gridLayout.setColumnExpandRatio(1, 3.0f);

		Label ComponentName = new Label(StringConstants.COMPONENT_NAME);
		gridLayout.addComponent(ComponentName, 0, 0);

		ComponentNameValue = new Label();
		gridLayout.addComponent(ComponentNameValue, 1, 0);

		Label PriceFormula = new Label(StringConstants.COMPONENT_DETAIL);
		gridLayout.addComponent(PriceFormula, 0, 1);
		PriceFormulaValue = new Label();
		gridLayout.addComponent(PriceFormulaValue, 1, 1);

		Label uomType = new Label(StringConstants.UOM_TYPE);
		gridLayout.addComponent(uomType, 0, 2);

		uomTypeValue = new Label();
		gridLayout.addComponent(uomTypeValue, 1, 2);

		Label precision = new Label(StringConstants.PRECISION);
		gridLayout.addComponent(precision, 0, 3);
		PrecisionValue = new Label();
		gridLayout.addComponent(PrecisionValue, 1, 3);

		Label isFloorPriceLabel = new Label(StringConstants.Floor_Price_Applicable);
		gridLayout.addComponent(isFloorPriceLabel, 0, 4);

		isFloorPriceValue = new Label();
		gridLayout.addComponent(isFloorPriceValue, 1, 4);

		mainLayout.addComponent(gridLayout);

		table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		table.setCaption("QP Detail");

		table.setColumnHeader("priceIndexName", StringConstants.Index_Name);
		table.setColumnHeader("precision", StringConstants.Index_Precision);
		table.setColumnHeader("periodType", StringConstants.QP_Type);
		table.setColumnHeader("referenceEvent", StringConstants.QP_Event);
		table.setColumnHeader("daysBefore", StringConstants.Before_Days);
		table.setColumnHeader("daysAfter", StringConstants.After_Days);
		table.setColumnHeader("dateStart", StringConstants.Start_Date);
		table.setColumnHeader("dateEnd", StringConstants.End_Date);

		table.addStyleName("components-inside");

		table.addContainerProperty("priceIndexName", Label.class, null);
		table.addContainerProperty("precision", Label.class, null);
		table.addContainerProperty("periodType", Label.class, null);
		table.addContainerProperty("daysBefore", Label.class, null);
		table.addContainerProperty("daysAfter", Label.class, null);
		table.addContainerProperty("dateStart", Label.class, null);
		table.addContainerProperty("dateEnd", Label.class, null);
		table.addContainerProperty("referenceEvent", Label.class, null);

		table.setVisibleColumns("priceIndexName", "precision", "periodType", "referenceEvent", "daysBefore",
				"daysAfter", "dateStart", "dateEnd");
		table.setPageLength(table.getItemIds().size());
		mainLayout.addComponent(table);

		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	public void initValue(ContractResourcePrice contractResourcePrice) {
		if (contractResourcePrice == null)
			return ;
		
		PriceComponentDetail priceComponentDetail = priceComponentDetailService
				.findByComponentNameAndType(contractResourcePrice.getComponentName(), contractResourcePrice.getPriceType());

		if (priceComponentDetail != null)
			ComponentNameValue.setValue(priceComponentDetail.getComponentName());
		
		if (contractResourcePrice.getUomType() != null)
			uomTypeValue.setValue(contractResourcePrice.getUomType().getName());
		
		if (contractResourcePrice.getPrecision() != null)
			PrecisionValue.setValue(contractResourcePrice.getPrecision().toString());
		
		if (contractResourcePrice.getComponentDetail() != null)
			PriceFormulaValue.setValue(contractResourcePrice.getComponentDetail());

		boolean isFloorPrice = contractResourcePrice.getIsFloorPrice() == null ? false : contractResourcePrice.getIsFloorPrice();
		isFloorPriceValue.setValue(isFloorPrice ? "Y" : "N");

		container = resourcePriceQPService.findByContractResourcePrice(contractResourcePrice);

		List<ResourcePriceQp> qps = contractResourcePrice.getResourcePriceQps();

		if (qps != null && !qps.isEmpty()) {
			container = contractResourcePrice.getResourcePriceQps();
		}

		refreshQPTable();
	}

	private void refreshQPTable() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.removeAllItems();
		for (int i = 0; i < container.size(); i++) {
			ResourcePriceQp elementData = container.get(i);
			Label priceIndexName = new Label(elementData.getPriceIndexNameId().getComponentCode());
			
			Label precision = new Label();
			if (elementData.getPrecisionValue() != null)
				precision.setValue(elementData.getPrecisionValue().toString());

			Label periodTypeValue = new Label();
			if (elementData.getPeriodTypeId() != null) 
				periodTypeValue.setValue(elementData.getPeriodTypeId().getName());

			Label referenceEventValue = new Label();
			if (elementData.getReferenceEventId() != null) 
				referenceEventValue.setValue(elementData.getReferenceEventId().getName());

			Label daysBefore= new Label();
			if (elementData.getDayBefore() != null)
				daysBefore.setValue(elementData.getDayBefore().toString());			

			Label daysAfter= new Label();
			if (elementData.getDayAfter() != null)
				daysAfter.setValue(elementData.getDayAfter().toString());

			Label startDate = new Label();
			if (elementData.getStartDay() != null)
				startDate.setValue(sdf.format(elementData.getStartDay()));

			Label EndDay = new Label();
			if(elementData.getEndDay()!=null)
				EndDay.setValue(sdf.format(elementData.getEndDay()));
			
			table.addItem(new Object[] { priceIndexName, precision, periodTypeValue, referenceEventValue, daysBefore,
					daysAfter, startDate, EndDay }, new Integer(i));

		}
		
		table.setPageLength(table.getItemIds().size());
	}

	public void refreshPriceFormula(String formula) {
		PriceFormulaValue.setValue(formula);
	}
}
