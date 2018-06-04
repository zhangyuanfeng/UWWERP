package com.bpt.ui.view.manage.commodity.commodity.edit.typical;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceIndex;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.ui.view.manage.commodity.commodity.edit.info.CommodityInfoView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class SaveOrUpdateTypicalValueWindow extends Window {

	private SaveTypicalValuePresenter presenter;

	private ComboBox priceComponentComboBox;
	private BeanItemContainer<PriceIndex> priceComponentContainer;
	private TextField standardValue;
	private TextField maxValue;
	private TextField minValue;
	@Autowired
	private CommodityTypicalValueService typicalValueService;
	private Button submit;

	public SaveOrUpdateTypicalValueWindow() {
		initUI();
		initEvent();
	}

	public void initUI() {
		center();
		setModal(true);

		Panel panel = new Panel();
		setContent(panel);

		// 主布局
		VerticalLayout mianLayout = new VerticalLayout();
		mianLayout.setWidth("240px");
		mianLayout.setMargin(true);
		mianLayout.setSpacing(true);
		panel.setContent(mianLayout);
		// 表格
		GridLayout gridLayout = buildGrid();
		// 提交按钮
		submit = new Button(StringConstants.SUBMIT);
		submit.setWidth("100px");
		submit.addStyleName("erp-btn erp-dark");
		mianLayout.addComponents(gridLayout, submit);
		mianLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	public GridLayout buildGrid() {
		// 用于放置字段的表单布局
		GridLayout gridLayout = new GridLayout(1, 2);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		priceComponentComboBox = new ComboBox(StringConstants.TYPICALVALUE_PARAMETERCODE);
		priceComponentComboBox.addStyleName("erp-form-control");
		priceComponentComboBox.setRequired(true);
		priceComponentComboBox.setRequiredError(StringConstants.TYPICALVALUE_PARAMETERCODE_CANNOT_BE_NULL);
		priceComponentContainer = new BeanItemContainer<PriceIndex>(PriceIndex.class);
		priceComponentComboBox.setContainerDataSource(priceComponentContainer);
		priceComponentComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceComponentComboBox.setItemCaptionPropertyId("componentCode");
		priceComponentComboBox.setNullSelectionItemId("");

		standardValue = new TextField(StringConstants.TYPICALVALUE_STANDARDVALUE);
		standardValue.addStyleName("erp-form-control");
		standardValue.setRequired(true);
		standardValue.setRequiredError(StringConstants.TYPICALVALUE_STANDARDVALUE_CANNOT_BE_NULL);
		standardValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Standard Value is a BigDecimal and has 1-3 decimal places."));
		standardValue.setImmediate(true);

		maxValue = new TextField(StringConstants.MAX_VALUE);
		maxValue.addStyleName("erp-form-control");
		maxValue.setRequired(true);
		// maxValue.setRequiredError(StringConstants.TYPICALVALUE_STANDARDVALUE_CANNOT_BE_NULL);
		// maxValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$","The
		// maxValue Value is a BigDecimal and has 1-3 decimal places."));
		maxValue.setImmediate(true);

		minValue = new TextField(StringConstants.MIN_VALUE);
		minValue.addStyleName("erp-form-control");
		minValue.setRequired(true);
		// minValue.setRequiredError(StringConstants.TYPICALVALUE_STANDARDVALUE_CANNOT_BE_NULL);
		// minValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$","The
		// minValue Value is a BigDecimal and has 1-3 decimal places."));
		minValue.setImmediate(true);

		gridLayout.addComponents(priceComponentComboBox, standardValue, maxValue, minValue);

		return gridLayout;
	}

	public SaveTypicalValuePresenter getPresenter() {
		return presenter;
	}

	public void setPresenter(SaveTypicalValuePresenter presenter) {
		this.presenter = presenter;
	}

	public void initEvent() {
		priceComponentComboBox.addValueChangeListener(e -> {
			try {
				priceComponentComboBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				priceComponentComboBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		standardValue.addValueChangeListener(e -> {
			try {
				String value = standardValue.getValue();
				String newstr = standardValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					standardValue.setValue(newstr);
					return;
				}

				standardValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				standardValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// 提交
		submit.addClickListener(e -> {
			submit.setEnabled(false);

			if (priceComponentComboBox.getValue() == null) {
				showInfo(StringConstants.TYPICALVALUE_PARAMETERCODE_CANNOT_BE_NULL);
				return;
			}

			CommodityTypicalValue typicalValue = presenter.getCommodityTypicalValue();
			if (typicalValue == null) { // 新增
				CommodityTypicalValue commodityTypicalValue = new CommodityTypicalValue();
				commodityTypicalValue.setPriceComponent((PriceIndex) priceComponentComboBox.getValue());
				if (!ObjectUtils.isEmpty(standardValue.getValue()))
					commodityTypicalValue.setStandardValue(standardValue.getValue());
				if (!ObjectUtils.isEmpty(maxValue.getValue()))
					commodityTypicalValue.setMaxValue(maxValue.getValue());
				if (!ObjectUtils.isEmpty(minValue.getValue()))
					commodityTypicalValue.setMinValue(minValue.getValue());
				presenter.save(commodityTypicalValue);
			} else { // 修改
				typicalValue.setPriceComponent((PriceIndex) priceComponentComboBox.getValue());
				if (!ObjectUtils.isEmpty(standardValue.getValue()))
					typicalValue.setStandardValue(standardValue.getValue());
				if (!ObjectUtils.isEmpty(maxValue.getValue()))
					typicalValue.setMaxValue(maxValue.getValue());
				if (!ObjectUtils.isEmpty(minValue.getValue()))
					typicalValue.setMinValue(minValue.getValue());
				presenter.save(typicalValue);
			}

		});
	}

	public void updatePriceComponentList(List<PriceIndex> priceComponentList) {
		priceComponentContainer.removeAllItems();
		priceComponentContainer.addAll(priceComponentList);
	}

	public void setPriceComponent(PriceIndex priceComponent) {
		priceComponentComboBox.setValue(priceComponent);
	}

	public void setStandardValue(String value) {
		standardValue.setValue(value);
	}

	public void setMaxVal(String max) {
		maxValue.setValue(max);
	}

	public void setMinVal(String min) {
		minValue.setValue(min);
	}

	public void showInfo(String info) {
		NotificationUtil.show(info);
	}

	public void submitAfter() {
		close();
		CommodityInfoView commodityInfoView = (CommodityInfoView) UI.getCurrent().getNavigator().getCurrentView();
		commodityInfoView.getPresenter().updateTypicalValueList();
	}

	public void submitEnable() {
		submit.setEnabled(true);
	}

}
