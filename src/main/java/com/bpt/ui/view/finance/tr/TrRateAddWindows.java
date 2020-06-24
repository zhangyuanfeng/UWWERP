package com.bpt.ui.view.finance.tr;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.TrRate;
import com.bpt.service.BankAccountService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.TRRateService;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.view.finance.receivepayment.SelectContractAfter;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class TrRateAddWindows extends Window {
	
	private ApplicationContext context;
	
	private ErpComboBox bankBox;
	
	private ComboBox dataTypeBox;
	
	private DateField dataDateDate;
	
	private TextField onAmount;
	
	private TextField oneWAmount;
	
	private TextField twoWAmount;
	
	private TextField threeWAmount;
	
	private TextField oneMAmount;
	
	private TextField threeMAmount;
	
	@Autowired
	private TRRateService trRateService;
	
	@Autowired
	private CompanyService companyService;
	
	@Autowired
	private ApplicationConfiguration appConfig;
	
	@Autowired
	private BankAccountService bankAccountService;
	
	@Autowired
	private ItemService itemService;
	
	@Autowired
	private ItemGroupService itemGroupService;
	
	private Button submitBtn;
	
	private TrRate trRate;

	public TrRateAddWindows(@Autowired ApplicationContext context) {
		
		center();
		setCaption("SAVE TR RATE");
		setModal(true);
		this.context = context;
		
		companyService = context.getBean(CompanyService.class);
		
		trRateService = context.getBean(TRRateService.class);
		
		appConfig = context.getBean(ApplicationConfiguration.class);
		
		bankAccountService = context.getBean(BankAccountService.class);
		
		itemService = context.getBean(ItemService.class);
		
		itemGroupService = context.getBean(ItemGroupService.class);
		
		initUI();
		initEvent();
	}
	
	private void initUI() {
		Panel panel = new Panel();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		panel.setContent(mainLayout);

		// 编辑布局
		GridLayout grid = buidGrid();
		mainLayout.addComponent(grid);

		// 按钮
		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.setWidth("100%");
		submitBtn = new Button(StringConstants.SUBMIT);
		submitBtn.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(submitBtn);
		btnLayout.setComponentAlignment(submitBtn, Alignment.MIDDLE_CENTER);
		mainLayout.addComponent(btnLayout);

		setContent(panel);
	}
	
	public void initData(TrRate trRate) {
		
		this.trRate = trRate;
		
		if(trRate.getOverNightValue()!=null) {
			onAmount.setValue(trRate.getOverNightValue().toString());
		}
		
		if(trRate.getOneWeekValue()!=null) {
			oneWAmount.setValue(trRate.getOneWeekValue().toString());
		}
		
		if(trRate.getTwoWeekValue()!=null) {
			twoWAmount.setValue(trRate.getTwoWeekValue().toString());
		}
		
		if(trRate.getThreeWeekValue()!=null) {
			threeWAmount.setValue(trRate.getThreeWeekValue().toString());
		}
		
		if(trRate.getOneMonthValue()!=null) {
			oneMAmount.setValue(trRate.getOneMonthValue().toString());
		}
		
		if(trRate.getThreeMonthValue()!=null) {
			threeMAmount.setValue(trRate.getThreeMonthValue().toString());
		}
		
		bankBox.setValue(trRate.getBank());
		
		dataTypeBox.setValue(trRate.getDataType());
		
		dataDateDate.setValue(trRate.getDataDate());
	}
	
	private GridLayout buidGrid() {
		GridLayout editGrid = new GridLayout(2, 9);
		editGrid.addStyleName("erp-form");
		editGrid.setSpacing(true);
		editGrid.setWidth("100%");
		
		Label bankLabel = new Label(StringConstants.Bank);
		bankLabel.addStyleName("erp-form-label");
		editGrid.addComponent(bankLabel, 0, 0);
		bankBox = new ErpComboBox();
		bankBox.setRequired(true);
		bankBox.setRequiredError("Bank can not be null");
		bankBox.addStyleName("erp-form-control");
		editGrid.addComponent(bankBox, 1, 0);
		
		Company intLE = appConfig.getDefaultIntLE();
		List<Company> BankValueList = bankAccountService.findCompanyBank(intLE);
		BeanItemContainer<Company> BankValueContainer = new BeanItemContainer<Company>(Company.class);
		BankValueContainer.addAll(BankValueList);
		bankBox.setContainerDataSource(BankValueContainer);

		bankBox.setNullSelectionAllowed(false);
		
		Label currencyLabel = new Label("TR Rate Type");
		currencyLabel.addStyleName("erp-form-label");
		editGrid.addComponent(currencyLabel, 0, 1);
		dataTypeBox = new ComboBox();
		dataTypeBox.setRequired(true);
		dataTypeBox.setRequiredError("TR Rate Type can not be null");
		List<Item> dataTypeList = itemService.findByGroup(ItemConstants.GROUP_TR_RATE_TYPE);
		BeanItemContainer<Item> dataTypeContainer = new BeanItemContainer<Item>(Item.class);
		dataTypeContainer.addAll(dataTypeList);
		dataTypeBox.setContainerDataSource(dataTypeContainer);
		dataTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		dataTypeBox.setItemCaptionPropertyId("name");
		dataTypeBox.setNullSelectionAllowed(false);
		dataTypeBox.addStyleName("erp-form-control");
		editGrid.addComponent(dataTypeBox, 1, 1);
		
		Label paymentDateLabel = new Label(StringConstants.DATE);
		paymentDateLabel.addStyleName("erp-form-label");
		editGrid.addComponent(paymentDateLabel, 0, 2);
		dataDateDate = new DateField();
		dataDateDate.setRequired(true);
		dataDateDate.setRequiredError("Rate Date can not be null");
		dataDateDate.addStyleName("erp-form-control");
		editGrid.addComponent(dataDateDate, 1, 2);
		
		Label onAmountLabel = new Label("Over Night");
		onAmountLabel.addStyleName("erp-form-label");
		editGrid.addComponent(onAmountLabel, 0, 3);
		onAmount = new TextField();
		onAmount.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$",
				"The Amount is a BigDecimal and has 1-4 decimal places."));
		onAmount.addStyleName("erp-form-control");
		editGrid.addComponent(onAmount, 1, 3);
		
		Label oneWAmountLabel = new Label("One Week");
		oneWAmountLabel.addStyleName("erp-form-label");
		editGrid.addComponent(oneWAmountLabel, 0, 4);
		oneWAmount = new TextField();
		oneWAmount.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$",
				"The Amount is a BigDecimal and has 1-3 decimal places."));
		oneWAmount.addStyleName("erp-form-control");
		editGrid.addComponent(oneWAmount, 1, 4);
		
		Label twoWAmountLabel = new Label("Two Week");
		twoWAmountLabel.addStyleName("erp-form-label");
		editGrid.addComponent(twoWAmountLabel, 0, 5);
		twoWAmount = new TextField();
		twoWAmount.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$",
				"The Amount is a BigDecimal and has 1-4 decimal places."));
		twoWAmount.addStyleName("erp-form-control");
		editGrid.addComponent(twoWAmount, 1, 5);
		
		Label threeWAmountLabel = new Label("Three Week");
		threeWAmountLabel.addStyleName("erp-form-label");
		editGrid.addComponent(threeWAmountLabel, 0, 6);
		threeWAmount = new TextField();
		threeWAmount.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$",
				"The Amount is a BigDecimal and has 1-4 decimal places."));
		threeWAmount.addStyleName("erp-form-control");
		editGrid.addComponent(threeWAmount, 1, 6);
		
		Label oneMAmountLabel = new Label("One Month");
		oneMAmountLabel.addStyleName("erp-form-label");
		editGrid.addComponent(oneMAmountLabel, 0, 7);
		oneMAmount = new TextField();
		oneMAmount.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$",
				"The Amount is a BigDecimal and has 1-4 decimal places."));
		oneMAmount.addStyleName("erp-form-control");
		editGrid.addComponent(oneMAmount, 1, 7);
		
		Label threeMAmountLabel = new Label("Three Month");
		threeMAmountLabel.addStyleName("erp-form-label");
		editGrid.addComponent(threeMAmountLabel, 0, 8);
		threeMAmount = new TextField();
		threeMAmount.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$",
				"The Amount is a BigDecimal and has 1-4 decimal places."));
		threeMAmount.addStyleName("erp-form-control");
		editGrid.addComponent(threeMAmount, 1, 8);
		
		return editGrid;
	}
	
	private void initEvent() {
		bankBox.addValueChangeListener(e1 -> {
			try {
				bankBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				bankBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		onAmount.addValueChangeListener(e1 -> {
			try {
				String value = onAmount.getValue();
				String newstr = onAmount.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					onAmount.setValue(newstr);
					return;
				}

				onAmount.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				onAmount.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});
		
		oneWAmount.addValueChangeListener(e1 -> {
			try {
				String value = oneWAmount.getValue();
				String newstr = oneWAmount.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					onAmount.setValue(newstr);
					return;
				}

				onAmount.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				onAmount.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});
		
		twoWAmount.addValueChangeListener(e1 -> {
			try {
				String value = twoWAmount.getValue();
				String newstr = twoWAmount.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					twoWAmount.setValue(newstr);
					return;
				}

				twoWAmount.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				twoWAmount.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});
		
		threeWAmount.addValueChangeListener(e1 -> {
			try {
				String value = threeWAmount.getValue();
				String newstr = threeWAmount.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					threeWAmount.setValue(newstr);
					return;
				}

				threeWAmount.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				threeWAmount.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});
		
		oneMAmount.addValueChangeListener(e1 -> {
			try {
				String value = oneMAmount.getValue();
				String newstr = oneMAmount.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					oneMAmount.setValue(newstr);
					return;
				}

				oneMAmount.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				oneMAmount.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});
		
		threeMAmount.addValueChangeListener(e1 -> {
			try {
				String value = threeMAmount.getValue();
				String newstr = threeMAmount.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					threeMAmount.setValue(newstr);
					return;
				}

				threeMAmount.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				threeMAmount.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});
		
		submitBtn.addClickListener(e -> {
			
			if(trRate==null) {
				trRate = new TrRate();
			}
			
			trRate.setBank((Company) bankBox.getValue());
			
			trRate.setDataType((Item) dataTypeBox.getValue());
			
			trRate.setDataDate(dataDateDate.getValue());
			
			if(onAmount.getValue()!=null && NumberUtils.isFloatNumber(onAmount.getValue())) {
				trRate.setOverNightValue(new BigDecimal(onAmount.getValue()));
			}else {
				trRate.setOverNightValue(null);
			}
			
			if(oneWAmount.getValue()!=null && NumberUtils.isFloatNumber(oneWAmount.getValue())) {
				trRate.setOneWeekValue(new BigDecimal(oneWAmount.getValue()));
			}else {
				trRate.setOneWeekValue(null);
			}
			
			if(twoWAmount.getValue()!=null && NumberUtils.isFloatNumber(twoWAmount.getValue())) {
				trRate.setTwoWeekValue(new BigDecimal(twoWAmount.getValue()));
			}else {
				trRate.setTwoWeekValue(null );
			}
			
			if(threeWAmount.getValue()!=null && NumberUtils.isFloatNumber(threeWAmount.getValue())) {
				trRate.setThreeWeekValue(new BigDecimal(threeWAmount.getValue()));
			}else {
				trRate.setThreeWeekValue(null);
			}
			
			if(oneMAmount.getValue()!=null && NumberUtils.isFloatNumber(oneMAmount.getValue())) {
				trRate.setOneMonthValue(new BigDecimal(oneMAmount.getValue()));
			}else {
				trRate.setOneMonthValue(null);
			}
			
			if(threeMAmount.getValue()!=null && NumberUtils.isFloatNumber(threeMAmount.getValue())) {
				trRate.setThreeMonthValue(new BigDecimal(threeMAmount.getValue()));
			}else {
				trRate.setThreeMonthValue(null);
			}
			
			trRateService.save(trRate);
			
			close();
		});
		
	}
}
