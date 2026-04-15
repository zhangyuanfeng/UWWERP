package com.bpt.ui.view.physical.Contract.Parameter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bpt.entity.PriceIndex;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.FormatUtil;
import com.constant.ItemConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;

@SuppressWarnings("serial")
public class BLSummary extends CustomComponent {

	private List<BLParameter> bLParameters = new ArrayList<>();

	private BigDecimal wmtSum = new BigDecimal("0");
	private BigDecimal dmtSum = new BigDecimal("0");

	private BigDecimal ciqWmtSum = new BigDecimal("0");
	private BigDecimal ciqDmtSum = new BigDecimal("0");
	
	private BigDecimal actualWmtSum = new BigDecimal("0");
	private BigDecimal actualDmtSum = new BigDecimal("0");

	private BigDecimal ciqWmtPercentage = new BigDecimal("0");
	private BigDecimal ciqDmtPercentage = new BigDecimal("0");

	private Label wmtValueLabel;
	private Label dmtValueLabel;
	private Label ciqWmtValueLabel;
	private Label ciqDmtValueLabel;
	private Label ciqWmtPercentageValueLabel;
	private Label ciqDmtPercentageValueLabel;
	private Label actualWmtValueLabel;
	private Label actualDmtValueLabel;

	private static final Logger logger = LoggerFactory.getLogger(BLSummary.class);
	
	private ResourceComponentTemplete resourceComponentTemplete;

	public BLSummary() {
		ERPPanel panel = new ERPPanel();
		panel.setHeader("BL Summary");
		setCompositionRoot(panel);

		GridLayout gridLayout = new GridLayout(4, 3);
		//gridLayout.setWidth("1000px");
		gridLayout.addStyleName("erp-form-view");
		panel.addBodyContent(gridLayout);

		Label wmtLabel = new Label("WMT SUM");
		wmtLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(wmtLabel, 0, 0);

		wmtValueLabel = new Label();
		wmtValueLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(wmtValueLabel, 1, 0);

		Label dmtLabel = new Label("DMT SUM");
		dmtLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(dmtLabel, 2, 0);
		dmtValueLabel = new Label();
		dmtValueLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(dmtValueLabel, 3, 0);
		//
		Label ciqWmtLabel = new Label("CIQ WMT SUM");
		ciqWmtLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(ciqWmtLabel, 0, 1);

		HorizontalLayout ciqWmtLayout = new HorizontalLayout();
		ciqWmtLayout.addStyleName("erp-form-control");
		gridLayout.addComponent(ciqWmtLayout, 1, 1);

		ciqWmtValueLabel = new Label();
		ciqWmtLayout.addComponent(ciqWmtValueLabel);

		ciqWmtPercentageValueLabel = new Label();
		ciqWmtLayout.addComponent(ciqWmtPercentageValueLabel);

		Label ciqWmtpercentageLabel = new Label("%");
		ciqWmtLayout.addComponent(ciqWmtpercentageLabel);

		//
		Label ciqDmtLabel = new Label("CIQ DMT SUM");
		ciqDmtLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(ciqDmtLabel, 2, 1);

		HorizontalLayout ciqDmtLayout = new HorizontalLayout();
		ciqDmtLayout.addStyleName("erp-form-control");
		gridLayout.addComponent(ciqDmtLayout, 3, 1);

		ciqDmtValueLabel = new Label();
		ciqDmtLayout.addComponent(ciqDmtValueLabel);

		ciqDmtPercentageValueLabel = new Label();
		ciqDmtLayout.addComponent(ciqDmtPercentageValueLabel);
		// ciqDmtLayout.setComponentAlignment(ciqDmtPercentageValueLabel,
		// Alignment.MIDDLE_RIGHT);
		
		Label ciqDmtpercentageLabel = new Label("%");
		ciqDmtLayout.addComponent(ciqDmtpercentageLabel);
		// ciqDmtLayout.setComponentAlignment(ciqDmtpercentageLabel,
		// Alignment.MIDDLE_RIGHT);
		
		Label actualWmtLabel = new Label("Actual WMT SUM");
		actualWmtLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(actualWmtLabel, 0, 2);

		actualWmtValueLabel = new Label();
		actualWmtValueLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(actualWmtValueLabel, 1, 2);

		Label actualDmtLabel = new Label("Actual DMT SUM");
		actualDmtLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(actualDmtLabel, 2, 2);
		
		actualDmtValueLabel = new Label();
		actualDmtValueLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(actualDmtValueLabel, 3, 2);

		wmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(wmtSum));
		dmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(dmtSum));
		ciqWmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(ciqWmtSum));
		ciqDmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(ciqDmtSum));
		ciqWmtPercentageValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(ciqWmtPercentage));
		ciqDmtPercentageValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(ciqDmtPercentage));
		actualWmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(ciqWmtSum));
		actualDmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(ciqDmtSum));
	}

	public void refreshSummary() {
		logger.debug("refreshSummary...");

		wmtSum = new BigDecimal("0");
		dmtSum = new BigDecimal("0");
		ciqWmtSum = new BigDecimal("0");
		ciqDmtSum = new BigDecimal("0");
		actualWmtSum = new BigDecimal("0");
		actualDmtSum = new BigDecimal("0");
	
		PriceIndex wmt = new PriceIndex();
		wmt.setId(ItemConstants.PRICE_INDEX_WMT);
		PriceIndex dmt = new PriceIndex();
		dmt.setId(ItemConstants.PRICE_INDEX_DMT);
		if(resourceComponentTemplete!=null){
			wmtSum = resourceComponentTemplete.getTotalQuantity("|Load|", wmt);
			dmtSum = resourceComponentTemplete.getTotalQuantity("|Load|", dmt);
			ciqWmtSum = resourceComponentTemplete.getTotalQuantity("|Disport|", wmt);
			ciqDmtSum = resourceComponentTemplete.getTotalQuantity("|Disport|", dmt);
			actualWmtSum = resourceComponentTemplete.getTotalQuantity("|Actual Results|", wmt);
			actualDmtSum = resourceComponentTemplete.getTotalQuantity("|Actual Results|", dmt);
			
			if(ciqWmtSum==null||ciqWmtSum.compareTo(new BigDecimal("0.01"))<0) {
				ciqWmtSum = resourceComponentTemplete.getTotalQuantity("|FTZPort|", wmt);
			}
			
			if(ciqDmtSum==null||ciqDmtSum.compareTo(new BigDecimal("0.01"))<0) {
				ciqDmtSum = resourceComponentTemplete.getTotalQuantity("|FTZPort|", dmt);
			}
			
			if(actualWmtSum==null||actualWmtSum.compareTo(new BigDecimal("0.01"))<0) {
				actualWmtSum = resourceComponentTemplete.getTotalQuantity("|FTZActual Results|", wmt);
			}
			
			if(actualDmtSum==null||actualDmtSum.compareTo(new BigDecimal("0.01"))<0) {
				actualDmtSum = resourceComponentTemplete.getTotalQuantity("|FTZActual Results|", dmt);
			}
		}
		
		if(wmtSum.compareTo(new BigDecimal("0"))>0)
			ciqWmtPercentage = ciqWmtSum.subtract(wmtSum).divide(wmtSum, 5, BigDecimal.ROUND_HALF_UP)
				.multiply(new BigDecimal("100"));
		if(dmtSum.compareTo(new BigDecimal("0"))>0)
			ciqDmtPercentage = ciqDmtSum.subtract(dmtSum).divide(dmtSum, 5, BigDecimal.ROUND_HALF_UP)
				.multiply(new BigDecimal("100"));
		
		wmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(wmtSum));
		dmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(dmtSum));
		ciqWmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(ciqWmtSum));
		ciqDmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(ciqDmtSum));
		ciqWmtPercentageValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(ciqWmtPercentage));
		ciqDmtPercentageValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(ciqDmtPercentage));
		actualWmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(actualWmtSum));
		actualDmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(actualDmtSum));
	}

	public void addBLParameter(BLParameter bLParameter) {
		bLParameters.add(bLParameter);
	}

	public ResourceComponentTemplete getResourceComponentTemplete() {
		return resourceComponentTemplete;
	}

	public void setResourceComponentTemplete(ResourceComponentTemplete resourceComponentTemplete) {
		this.resourceComponentTemplete = resourceComponentTemplete;
	}
	
	
}
