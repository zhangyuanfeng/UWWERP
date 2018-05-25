package com.bpt.ui.view.derivative.teamPorfit.derivativeswap;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.DerivativeSwap;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.DerivativeSwapService;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@Component
@Scope("prototype")
public class AddDerivativeSwapWindow extends Window {

	@Autowired
	private DerivativeSwapService derivativeSwapService;

	private DerivativeSwap derivativeSwap;

	private ComboBox swapTypeValue;
	private ComboBox swapContractValue;
	private ComboBox strategicValue;
	private DateField openDateValue;
	private DateField closeDateValue;
	private TextField openBrokerValue;
	private TextField closeBrokerValue;
	private TextField openPriceValue;
	private TextField closePriceValue;
	private TextField openQtyValue;
	private TextField closeQtyValue;
	private TextField openCommissionValue;
	private TextField closeCommissionValue;
	private TextField openTradecodeValue;
	private TextField closeTradecodeValue;
	private TextField currentPriceValue;
	private TextField clearFeeValue;
	private Button submitBtn;

	@PostConstruct
	private void init() {
		setWidth("800px");
		center();
		setModal(true);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		RegexpValidator regexpValidator = new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Value is a BigDecimal and has 1-3 decimal places.");

		RegexpValidator qtyRegexpValidator = new RegexpValidator("^[-+]?[0-9]*$", "The Value is a Integer.");

		GridLayout gridLayout = new GridLayout(4, 9);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		mainLayout.addComponent(gridLayout);

		// Swap Type
		Label swapTypeLabel = new Label(StringConstants.SWAP_TYPE);
		swapTypeValue = new ComboBox();
		swapTypeValue.addItems(getSwapType());
		swapTypeValue.setRequired(true);
		swapTypeValue.setRequiredError("Swap Type can not be null!");

		// Swap Contract
		Label swapContractLabel = new Label(StringConstants.SWAP_CONTRACT);
		swapContractValue = new ComboBox();
		swapContractValue.addItems(getSwapContract());
		swapContractValue.setRequired(true);
		swapContractValue.setRequiredError("Swap Contract can not be null!");

		// strategic
		Label strategicLabel = new Label(StringConstants.STRATEGIC);
		strategicValue = new ComboBox();
		strategicValue.addItems(getstrategic());
		strategicValue.setRequired(true);
		strategicValue.setRequiredError("Strategic can not be null!");

		// open_date
		Label openDateLabel = new Label(StringConstants.OPEN_DATE);
		openDateValue = new DateField();
		openDateValue.setRequired(true);
		openDateValue.setRequiredError("Open Date can not be null!");

		// close_date
		Label closeDateLabel = new Label(StringConstants.CLOSE_DATE);
		closeDateValue = new DateField();
		closeDateValue.addValueChangeListener((e) -> {
			boolean isRequired = closeDateValue.getValue() != null;
			closeDateValue.setRequired(isRequired);
			closeQtyValue.setRequired(isRequired);
			closePriceValue.setRequired(isRequired);
			closeCommissionValue.setRequired(isRequired);
		});

		// open_broker
		Label openBrokerLabel = new Label(StringConstants.OPEN_BROKER);
		openBrokerValue = new TextField();

		// close_broker
		Label closeBrokerLabel = new Label(StringConstants.CLOSE_BROKER);
		closeBrokerValue = new TextField();

		// open_price
		Label openPriceLabel = new Label(StringConstants.OPEN_PRICE);
		openPriceValue = new TextField();
		openPriceValue.addValidator(regexpValidator);
		openPriceValue.setRequired(true);
		openPriceValue.setRequiredError("Open Price can not be null!");

		// close_price
		Label closePriceLabel = new Label(StringConstants.CLOSE_PRICE);
		closePriceValue = new TextField();
		closePriceValue.addValidator(regexpValidator);
		closePriceValue.setRequiredError("Close Price can not be null!");

		// open_qty
		Label openQtyLabel = new Label(StringConstants.OPEN_QTY);
		openQtyValue = new TextField();
		openQtyValue.addValidator(qtyRegexpValidator);
		openQtyValue.setRequired(true);
		openQtyValue.setRequiredError("Open Qty can not be null!");

		// close_qty
		Label closeQtyLabel = new Label(StringConstants.CLOSE_QTY);
		closeQtyValue = new TextField();
		closeQtyValue.addValidator(qtyRegexpValidator);
		closeQtyValue.setRequiredError("Close Qty can not be null!");

		// open_commission
		Label openCommissionLabel = new Label(StringConstants.OPEN_COMMISSON);
		openCommissionValue = new TextField();
		openCommissionValue.addValidator(regexpValidator);
		openCommissionValue.setRequired(true);
		openCommissionValue.setRequiredError("Open Commisson can not be null!");

		// close_commission
		Label closeCommissionLabel = new Label(StringConstants.CLOSE_COMMISSON);
		closeCommissionValue = new TextField();
		closeCommissionValue.addValidator(regexpValidator);
		closeCommissionValue.setRequiredError("Close Commisson can not be null!");

		// open_tradecode
		Label openTradecodeLabel = new Label(StringConstants.OPEN_TRADECODE);
		openTradecodeValue = new TextField();

		// close_tradecode
		Label closeTradecodeLabel = new Label(StringConstants.CLOSE_TRADECODE);
		closeTradecodeValue = new TextField();

		// current_price:
		Label currentPriceLabel = new Label(StringConstants.CURRENT_PRICE);
		currentPriceValue = new TextField();
		currentPriceValue.addValidator(regexpValidator);
		currentPriceValue.setRequired(true);
		currentPriceValue.setRequiredError("Current Price can not be null!");

		// clear_fee
		Label clearFeeLabel = new Label(StringConstants.CLEAR_FEE);
		clearFeeValue = new TextField();
		clearFeeValue.addValidator(regexpValidator);

		gridLayout.addComponent(swapTypeLabel, 0, 0);
		gridLayout.addComponent(swapTypeValue, 1, 0);
		gridLayout.addComponent(swapContractLabel, 2, 0);
		gridLayout.addComponent(swapContractValue, 3, 0);

		gridLayout.addComponent(strategicLabel, 0, 1);
		gridLayout.addComponent(strategicValue, 1, 1);
		gridLayout.addComponent(currentPriceLabel, 2, 1);
		gridLayout.addComponent(currentPriceValue, 3, 1);

		gridLayout.addComponent(openDateLabel, 0, 2);
		gridLayout.addComponent(openDateValue, 1, 2);
		gridLayout.addComponent(closeDateLabel, 2, 2);
		gridLayout.addComponent(closeDateValue, 3, 2);

		gridLayout.addComponent(openPriceLabel, 0, 3);
		gridLayout.addComponent(openPriceValue, 1, 3);
		gridLayout.addComponent(closePriceLabel, 2, 3);
		gridLayout.addComponent(closePriceValue, 3, 3);

		gridLayout.addComponent(openQtyLabel, 0, 4);
		gridLayout.addComponent(openQtyValue, 1, 4);
		gridLayout.addComponent(closeQtyLabel, 2, 4);
		gridLayout.addComponent(closeQtyValue, 3, 4);

		gridLayout.addComponent(openCommissionLabel, 0, 5);
		gridLayout.addComponent(openCommissionValue, 1, 5);
		gridLayout.addComponent(closeCommissionLabel, 2, 5);
		gridLayout.addComponent(closeCommissionValue, 3, 5);

		gridLayout.addComponent(openBrokerLabel, 0, 6);
		gridLayout.addComponent(openBrokerValue, 1, 6);
		gridLayout.addComponent(closeBrokerLabel, 2, 6);
		gridLayout.addComponent(closeBrokerValue, 3, 6);

		gridLayout.addComponent(openTradecodeLabel, 0, 7);
		gridLayout.addComponent(openTradecodeValue, 1, 7);
		gridLayout.addComponent(closeTradecodeLabel, 2, 7);
		gridLayout.addComponent(closeTradecodeValue, 3, 7);

		gridLayout.addComponent(clearFeeLabel, 0, 8);
		gridLayout.addComponent(clearFeeValue, 1, 8);

		submitBtn = new Button(StringConstants.SUBMIT);
		submitBtn.setWidth("100%");
		submitBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submitBtn);
		submitBtn.addClickListener((e) -> {
			save();
		});
	}

	private void save() {
		submitBtn.setEnabled(false);
		try {
			swapTypeValue.validate();
			swapContractValue.validate();
			strategicValue.validate();
			currentPriceValue.validate();
			openDateValue.validate();
			closeDateValue.validate();
			openPriceValue.validate();
			closePriceValue.validate();
			openQtyValue.validate();
			closeQtyValue.validate();
			openCommissionValue.validate();
			closeCommissionValue.validate();
		} catch (InvalidValueException e) {
			NotificationUtil.error(e.getMessage());
			submitBtn.setEnabled(true);
			return;
		}

		if (!clearFeeValue.getValue().isEmpty())
			derivativeSwap.setClearFee(new BigDecimal(clearFeeValue.getValue()));
		derivativeSwap.setSwapType(swapTypeValue.getValue().toString());
		derivativeSwap.setSwapContract(swapContractValue.getValue().toString());
		derivativeSwap.setStrategic(strategicValue.getValue().toString());
		derivativeSwap.setOpenDate(openDateValue.getValue());
		derivativeSwap.setCloseDate(closeDateValue.getValue());
		if (!openBrokerValue.getValue().isEmpty())
			derivativeSwap.setOpenBroker(openBrokerValue.getValue());
		if (!closeBrokerValue.getValue().isEmpty())
			derivativeSwap.setCloseBroker(closeBrokerValue.getValue());
		if (!openPriceValue.getValue().isEmpty())
			derivativeSwap.setOpenPrice(new BigDecimal(openPriceValue.getValue()));
		if (!closePriceValue.isEmpty())
			derivativeSwap.setClosePrice(new BigDecimal(closePriceValue.getValue()));
		if (!openQtyValue.isEmpty())
			derivativeSwap.setOpenQty(new Integer(openQtyValue.getValue()));
		if (!closeQtyValue.isEmpty())
			derivativeSwap.setCloseQty(new Integer(closeQtyValue.getValue()));
		if (!openCommissionValue.isEmpty())
			derivativeSwap.setOpenCommisson(new BigDecimal(openCommissionValue.getValue()));
		if (!closeCommissionValue.isEmpty())
			derivativeSwap.setCloseCommisson(new BigDecimal(closeCommissionValue.getValue()));
		if (!openTradecodeValue.isEmpty())
			derivativeSwap.setOpenTradecode(openTradecodeValue.getValue());
		if (!closeTradecodeValue.isEmpty())
			derivativeSwap.setCloseTradecode(closeTradecodeValue.getValue());
		if (!currentPriceValue.isEmpty())
			derivativeSwap.setCurrentPrice(new BigDecimal(currentPriceValue.getValue()));

		derivativeSwapService.save(derivativeSwap);

		submitBtn.setEnabled(true);

		NotificationUtil.success("Save Derivative Cost success!");
		close();

	}

	private List<String> getstrategic() {
		List<String> swapStrategics = new ArrayList<>();
		swapStrategics.add("单边投机");
		swapStrategics.add("跨月价差");
		swapStrategics.add("套利");
		return swapStrategics;
	}

	private List<String> getSwapContract() {
		List<String> swapContracts = new ArrayList<>();

		SimpleDateFormat dateFormat = new SimpleDateFormat("yy-MMM", Locale.ENGLISH);
		// 月度
		Calendar calendar = Calendar.getInstance();
		calendar.set(Calendar.YEAR, 2018);
		calendar.set(Calendar.MONTH, 0);
		for (int i = 0; i < 24; i++) {
			swapContracts.add(dateFormat.format(calendar.getTime()));
			calendar.add(Calendar.MONTH, 1);
		}

		// 季度
		swapContracts.add("Q1-18");
		swapContracts.add("Q2-18");
		swapContracts.add("Q3-18");
		swapContracts.add("Q4-18");

		swapContracts.add("Q1-19");
		swapContracts.add("Q2-19");
		swapContracts.add("Q3-19");
		swapContracts.add("Q4-19");

		// 年度
		swapContracts.add("Cal-18");
		swapContracts.add("Cal-19");
		swapContracts.add("Cal-20");

		return swapContracts;
	}

	private List<String> getSwapType() {
		List<String> swapTypes = new ArrayList<>();
		swapTypes.add("铁矿");
		swapTypes.add("块矿溢价");
		return swapTypes;
	}

	public void initData(DerivativeSwap derivativeSwap) {
		this.derivativeSwap = derivativeSwap;
		if (derivativeSwap.getId() == null)
			setCaption("Add Derivative Swap");
		else
			setCaption("Edit Derivative Swap");

		updateUI();
	}

	private void updateUI() {
		if (derivativeSwap.getSwapType() != null)
			swapTypeValue.setValue(derivativeSwap.getSwapType());

		if (derivativeSwap.getSwapContract() != null)
			swapContractValue.setValue(derivativeSwap.getSwapContract());

		if (derivativeSwap.getStrategic() != null)
			strategicValue.setValue(derivativeSwap.getStrategic());

		if (derivativeSwap.getOpenDate() != null)
			openDateValue.setValue(derivativeSwap.getOpenDate());
		//
		if (derivativeSwap.getCloseDate() != null)
			closeDateValue.setValue(derivativeSwap.getCloseDate());

		if (derivativeSwap.getOpenBroker() != null)
			openBrokerValue.setValue(derivativeSwap.getOpenBroker());

		if (derivativeSwap.getCloseBroker() != null)
			closeBrokerValue.setValue(derivativeSwap.getCloseBroker());

		if (derivativeSwap.getOpenPrice() != null)
			openPriceValue.setValue(derivativeSwap.getOpenPrice().toString());

		if (derivativeSwap.getClosePrice() != null)
			closePriceValue.setValue(derivativeSwap.getClosePrice().toString());

		if (derivativeSwap.getOpenQty() != null)
			openQtyValue.setValue(derivativeSwap.getOpenQty().toString());

		if (derivativeSwap.getClosePrice() != null)
			closeQtyValue.setValue(derivativeSwap.getCloseQty().toString());

		if (derivativeSwap.getOpenCommisson() != null)
			openCommissionValue.setValue(derivativeSwap.getOpenCommisson().toString());

		if (derivativeSwap.getCloseCommisson() != null)
			closeCommissionValue.setValue(derivativeSwap.getCloseCommisson().toString());

		if (derivativeSwap.getOpenTradecode() != null)
			openTradecodeValue.setValue(derivativeSwap.getOpenTradecode());

		if (derivativeSwap.getCloseTradecode() != null)
			closeTradecodeValue.setValue(derivativeSwap.getCloseTradecode());

		if (derivativeSwap.getCurrentPrice() != null)
			currentPriceValue.setValue(derivativeSwap.getCurrentPrice().toString());

		if (derivativeSwap.getClearFee() != null)
			clearFeeValue.setValue(derivativeSwap.getClearFee().toString());

	}
}
