package com.bpt.ui.view.physical.Contract.Parameter;

import java.math.BigDecimal;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.ResourceComponentPenalty;
import com.bpt.service.ItemService;
import com.bpt.service.ResourceComponentPenaltyService;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddResourceComponentPenaltyWindow extends Window {

	private TextField greaterThanValue;
	private TextField lessThanValue;
	private TextField adjustFactorPriceValue;
	private TextField adjustUnitValue;
	private CheckBox greaterIncludeValue;
	private CheckBox lessIncludeValue;
	private ComboBox adjustFactorUnitValue;
	private Button saveBtn;

	private ResourceComponentPenalty resourceComponentPenalty;

	@Autowired
	private ResourceComponentPenaltyService resourceComponentPenaltyService;
	@Autowired
	private ItemService itemService;

	@PostConstruct
	public void init() {
		initUI();
		initEvent();
	}

	private void initUI() {
		setCaption(StringConstants.ADD);
		setModal(true);
		center();

		Panel panel = new Panel();
		setContent(panel);

		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.setMargin(true);
		mainlayout.setSpacing(true);
		panel.setContent(mainlayout);

		// 表格布局
		GridLayout grid = buildGrid();
		mainlayout.addComponent(grid);

		// 保存按钮
		saveBtn = new Button(StringConstants.SAVE);
		saveBtn.addStyleName("erp-btn erp-primary");
		mainlayout.addComponent(saveBtn);
		mainlayout.setComponentAlignment(saveBtn, Alignment.MIDDLE_CENTER);

	}

	private void initEvent() {

		greaterThanValue.addValueChangeListener(e -> {
			try {
				greaterThanValue.validate();
				saveBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				greaterThanValue.setValidationVisible(true);
				saveBtn.setEnabled(false);
			}
		});

		lessThanValue.addValueChangeListener(e -> {
			try {
				lessThanValue.validate();
				saveBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				lessThanValue.setValidationVisible(true);
				saveBtn.setEnabled(false);
			}
		});

		adjustUnitValue.addValueChangeListener(e -> {
			try {
				adjustUnitValue.validate();
				saveBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				adjustUnitValue.setValidationVisible(true);
				saveBtn.setEnabled(false);
			}
		});

		adjustFactorPriceValue.addValueChangeListener(e -> {
			try {
				adjustFactorPriceValue.validate();
				saveBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				adjustFactorPriceValue.setValidationVisible(true);
				saveBtn.setEnabled(false);
			}
		});

		saveBtn.addClickListener(e -> {
			// 判断必输
			if (!judge()) {
				return;
			}

			// 新增、编辑
			if (!greaterThanValue.getValue().equals("")) {
				resourceComponentPenalty.setGreaterThan(new BigDecimal(greaterThanValue.getValue()));
				resourceComponentPenalty.setGreaterInclude(greaterIncludeValue.getValue());
			} else {
				resourceComponentPenalty.setGreaterThan(null);
				resourceComponentPenalty.setGreaterInclude(false);
			}

			if (!lessThanValue.getValue().equals("")) {
				resourceComponentPenalty.setLessThan(new BigDecimal(lessThanValue.getValue()));
				resourceComponentPenalty.setLessInclude(lessIncludeValue.getValue());
			} else {
				resourceComponentPenalty.setLessThan(null);
				resourceComponentPenalty.setLessInclude(false);
			}

			resourceComponentPenalty.setAdjustUnit(new BigDecimal(adjustUnitValue.getValue()));
			resourceComponentPenalty.setAdjustFactorPrice(new BigDecimal(adjustFactorPriceValue.getValue()));
			resourceComponentPenalty.setAdjustFactorUnit((Item) adjustFactorUnitValue.getValue());
			resourceComponentPenaltyService.save(resourceComponentPenalty);

			saveAfter();
		});
	}

	public void initData(ResourceComponentPenalty resourceComponentPenalty) {
		this.resourceComponentPenalty = resourceComponentPenalty;

		if (resourceComponentPenalty.getGreaterThan() != null) {
			greaterThanValue.setValue(resourceComponentPenalty.getGreaterThan().toString());
		}
		if (resourceComponentPenalty.getGreaterInclude() != null) {
			greaterIncludeValue.setValue(resourceComponentPenalty.getGreaterInclude());
		}

		if (resourceComponentPenalty.getLessThan() != null) {
			lessThanValue.setValue(resourceComponentPenalty.getLessThan().toString());
		}
		if (resourceComponentPenalty.getLessInclude() != null) {
			lessIncludeValue.setValue(resourceComponentPenalty.getLessInclude());
		}

		if (resourceComponentPenalty.getAdjustUnit() != null) {
			adjustUnitValue.setValue(resourceComponentPenalty.getAdjustUnit().toString());
		}

		if (resourceComponentPenalty.getAdjustFactorPrice() != null)
			adjustFactorPriceValue.setValue(resourceComponentPenalty.getAdjustFactorPrice().toString());

		if (resourceComponentPenalty.getAdjustFactorUnit() != null)
			adjustFactorUnitValue.setValue(resourceComponentPenalty.getAdjustFactorUnit());

	}

	// 判断输入项
	public boolean judge() {
		// 两者至少有一个不能为空
		if (greaterThanValue.getValue().equals("") && lessThanValue.getValue().equals("")) {
			NotificationUtil.error(StringConstants.GREATERTHAN_OR_LESSTHAN_CAN_NOT_BE_NULL_AT_LEAST);
			return false;
		}

		// 两者都不为空时，判断大小是否合逻辑(greaterthan是否大于LessThan)
		if (!greaterThanValue.getValue().equals("") && !lessThanValue.getValue().equals("")) {
			if (new BigDecimal(greaterThanValue.getValue()).compareTo(new BigDecimal(lessThanValue.getValue())) > 0) {
				NotificationUtil.error(StringConstants.GREATERTHAN_VALUE_CAN_NOT_BE_GIGGER_THAN_LESSTHAN_VALUE);
				return false;
			}
		}

		if (adjustUnitValue.getValue().equals("")) {
			NotificationUtil.error(StringConstants.ADJUST_UNIT_CAN_NOT_BE_NULL);
			return false;
		}

		if (adjustFactorPriceValue.getValue().equals("") || adjustFactorUnitValue.getValue() == null) {
			NotificationUtil.error(StringConstants.ADJUST_FACTOR_CAN_NOT_BE_NULL);
			return false;
		}

		return true;

	}

	public void saveAfter() {
		close();
	}

	public GridLayout buildGrid() {
		GridLayout grid = new GridLayout(2, 5);
		grid.setWidth("500px");
		grid.setSpacing(true);

		// 上限
		Label greaterThanLabel = new Label(StringConstants.GREATER_THAN);
		greaterThanLabel.addStyleName("erp-form-label");
		grid.addComponent(greaterThanLabel, 0, 0);

		HorizontalLayout greaterLayout = new HorizontalLayout();
		greaterLayout.setSpacing(true);
		grid.addComponent(greaterLayout, 1, 0);

		greaterThanValue = new TextField();
		greaterLayout.addComponent(greaterThanValue);
		greaterThanValue.addStyleName("erp-form-control");
		greaterThanValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The GreaterThan Value is a BigDecimal and has 1-3 decimal places."));

		greaterIncludeValue = new CheckBox();
		greaterIncludeValue.setCaption("Include");
		greaterIncludeValue.setValue(false);
		greaterLayout.addComponent(greaterIncludeValue);
		greaterLayout.setComponentAlignment(greaterIncludeValue, Alignment.MIDDLE_CENTER);

		// 下线
		Label lessThanlabel = new Label(StringConstants.LESS_THAN);
		lessThanlabel.addStyleName("erp-form-label");
		grid.addComponent(lessThanlabel, 0, 1);

		HorizontalLayout lessLayout = new HorizontalLayout();
		lessLayout.setSpacing(true);
		grid.addComponent(lessLayout, 1, 1);

		lessThanValue = new TextField();
		lessLayout.addComponent(lessThanValue);
		lessThanValue.addStyleName("erp-form-control");
		lessThanValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The LessThan Value is a BigDecimal and has 1-3 decimal places."));

		lessIncludeValue = new CheckBox();
		lessIncludeValue.setCaption("Include");
		lessLayout.addComponent(lessIncludeValue);
		lessIncludeValue.setValue(false);
		lessLayout.setComponentAlignment(lessIncludeValue, Alignment.MIDDLE_CENTER);

		// 调整单元
		Label adjustUnitLabel = new Label(StringConstants.ADJUST_UNIT);
		lessThanlabel.addStyleName("erp-form-label");
		grid.addComponent(adjustUnitLabel, 0, 2);

		HorizontalLayout adjustUnitLayout = new HorizontalLayout();
		adjustUnitLayout.setSpacing(true);
		grid.addComponent(adjustUnitLayout, 1, 2);

		adjustUnitValue = new TextField();
		adjustUnitValue.setRequired(true);
		adjustUnitLayout.addComponent(adjustUnitValue);
		adjustUnitValue.addStyleName("erp-form-control");
		adjustUnitValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The LessThan Value is a BigDecimal and has 1-3 decimal places."));

		Label percentageLabel = new Label("%");
		adjustUnitLayout.addComponent(percentageLabel);
		adjustUnitLayout.setComponentAlignment(percentageLabel, Alignment.MIDDLE_LEFT);

		// 调整因素
		Label adjustFactorLabel = new Label(StringConstants.ADJUST_FACTOR);
		adjustFactorLabel.addStyleName("erp-form-label");
		grid.addComponent(adjustFactorLabel, 0, 3);

		HorizontalLayout adjustFactorLayout = new HorizontalLayout();
		adjustFactorLayout.setSpacing(true);
		grid.addComponent(adjustFactorLayout, 1, 3);

		adjustFactorPriceValue = new TextField();
		adjustFactorPriceValue.setRequired(true);
		adjustFactorLayout.addComponent(adjustFactorPriceValue);
		adjustFactorPriceValue.addStyleName("erp-form-control");
		adjustFactorPriceValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The LessThan Value is a BigDecimal and has 1-3 decimal places."));

		ItemGroup unitValueGroup = new ItemGroup();
		unitValueGroup.setId(ItemConstants.GROUP_QUANTITY_TYPE);
		List<Item> unitValueList = itemService.findByItemGroup(unitValueGroup);
		BeanItemContainer<Item> unitContainer = new BeanItemContainer<>(Item.class);
		unitContainer.addAll(unitValueList);
		adjustFactorUnitValue = new ComboBox();
		adjustFactorUnitValue.setRequired(true);
		adjustFactorUnitValue.addStyleName("erp-form-control");
		adjustFactorUnitValue.setWidth("100px");
		adjustFactorUnitValue.setContainerDataSource(unitContainer);
		adjustFactorUnitValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		adjustFactorUnitValue.setItemCaptionPropertyId("name");
		adjustFactorUnitValue.setNullSelectionAllowed(false);
		adjustFactorUnitValue.setValue(ItemEnum.getInstance().QUANTITY_TYPE_WMT.getItem());
		adjustFactorLayout.addComponent(adjustFactorUnitValue);

		return grid;

	}

}
