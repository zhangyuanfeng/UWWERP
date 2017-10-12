package com.bpt.ui.view.physical.Contract.Parameter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bpt.ui.component.ERPPanel;
import com.bpt.util.FormatUtil;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;

@SuppressWarnings("serial")
public class BLSummary extends CustomComponent {

	private List<BLParameter> bLParameters = new ArrayList<>();

	private BigDecimal wmtSum = new BigDecimal("0");
	private BigDecimal dmtSum = new BigDecimal("0");

	private Label wmtValueLabel;
	private Label dmtValueLabel;

	private static final Logger logger = LoggerFactory.getLogger(BLSummary.class);

	public BLSummary() {
		ERPPanel panel = new ERPPanel();
		panel.setHeader("BL Summary");
		setCompositionRoot(panel);

		GridLayout gridLayout = new GridLayout(4, 1);
		gridLayout.setWidth("800px");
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
		
		wmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(wmtSum));
		dmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(dmtSum));
	}

	public void refreshSummary() {
		logger.debug("updateVariance...");

		wmtSum = new BigDecimal("0");
		dmtSum = new BigDecimal("0");

		for (BLParameter bLParameter : bLParameters) {
			TextField wmtLoadTextField = bLParameter.getWmtLoadTextField();
			if (wmtLoadTextField != null && !wmtLoadTextField.getValue().trim().isEmpty()) {
				wmtSum = wmtSum.add(new BigDecimal(wmtLoadTextField.getValue().trim()));
			}

			TextField dmtLoadTextField = bLParameter.getDmtLoadTextField();
			if (dmtLoadTextField != null && !dmtLoadTextField.getValue().trim().isEmpty()) {
				dmtSum = dmtSum.add(new BigDecimal(dmtLoadTextField.getValue().trim()));
			}
		}

		wmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(wmtSum));
		dmtValueLabel.setValue(FormatUtil.formatBigDecimalForNumber(dmtSum));
	}

	public void addBLParameter(BLParameter bLParameter) {
		bLParameters.add(bLParameter);
	}
}
