package com.bpt.ui.view.physical.Contract.Parameter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourceComponentPenalty;
import com.bpt.service.ItemService;
import com.bpt.service.ResourceComponentPenaltyService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddResourceComponentPenaltyWindow extends Window {

	private TextField greaterThanValue;
	private TextField lessThanValue;
	private TextField adjustFactorPriceValue;
	private TextField adjustUnitValue;
	private TextField detailValue;
	private CheckBox greaterIncludeValue;
	private CheckBox lessIncludeValue;
	private ComboBox adjustFactorUnitValue;
	private Button saveBtn;

	private ResourceComponent resourceComponent;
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

		saveBtn.addClickListener(e -> {
			// 判断必输
			if (!judge()) {
				return;
			}

			// 新增
			if (resourceComponentPenalty == null) {
				ResourceComponentPenalty resourceComponentPenaltyy = new ResourceComponentPenalty();

				resourceComponentPenaltyy.setResourceComponent(resourceComponent);

				if (!greaterThanValue.getValue().equals("")) {
					resourceComponentPenaltyy.setGreaterThan(new BigDecimal(greaterThanValue.getValue()));
				}
				if (!lessThanValue.getValue().equals("")) {
					resourceComponentPenaltyy.setLessThan(new BigDecimal(lessThanValue.getValue()));
				}
				resourceComponentPenaltyy.setDetail(detailValue.getValue());
				resourceComponentPenaltyService.save(resourceComponentPenaltyy);
			} else {// 编辑
				if (!greaterThanValue.getValue().equals("")) {
					resourceComponentPenalty.setGreaterThan(new BigDecimal(greaterThanValue.getValue()));
				} else {
					resourceComponentPenalty.setGreaterThan(null);
				}
				if (!lessThanValue.getValue().equals("")) {
					resourceComponentPenalty.setLessThan(new BigDecimal(lessThanValue.getValue()));
				} else {
					resourceComponentPenalty.setLessThan(null);
				}
				resourceComponentPenalty.setDetail(detailValue.getValue());
				resourceComponentPenaltyService.save(resourceComponentPenalty);
			}
			saveAfter();
		});
	}

	public void initData(ResourceComponent resourceComponent, ResourceComponentPenalty resourceComponentPenalty) {
		this.resourceComponent = resourceComponent;
		this.resourceComponentPenalty = resourceComponentPenalty;

		DecimalFormat decimalFormat = new DecimalFormat("##,###,###,##0.00");

		// 判断是否为空，空为新增，不空为编辑,需带出数值
		if (resourceComponentPenalty != null) {

			if (resourceComponentPenalty.getGreaterThan() != null) {
				greaterThanValue.setValue(decimalFormat.format(resourceComponentPenalty.getGreaterThan()));
			}
			if (resourceComponentPenalty.getLessThan() != null) {
				lessThanValue.setValue(decimalFormat.format(resourceComponentPenalty.getLessThan()));
			}
			detailValue.setValue(resourceComponentPenalty.getDetail());
		}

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

		if (detailValue.getValue().equals("")) {
			NotificationUtil.error(StringConstants.DETAIL_CAN_NOT_BE_NULL);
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
		lessLayout.addComponent(lessIncludeValue);
		lessIncludeValue.setValue(false);
		lessLayout.setComponentAlignment(lessIncludeValue, Alignment.MIDDLE_CENTER);

		// 调整单元
		Label adjustUnitLabel = new Label(StringConstants.ADJUST_UNIT);
		lessThanlabel.addStyleName("erp-form-label");
		grid.addComponent(adjustUnitLabel, 0, 2);

		adjustUnitValue = new TextField();
		adjustUnitValue.addStyleName("erp-form-control");
		adjustUnitValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The LessThan Value is a BigDecimal and has 1-3 decimal places."));
		grid.addComponent(adjustUnitValue, 1, 2);

		// 调整因素
		Label adjustFactorLabel = new Label(StringConstants.ADJUST_FACTOR);
		adjustFactorLabel.addStyleName("erp-form-label");
		grid.addComponent(adjustFactorLabel, 0, 3);

		HorizontalLayout adjustFactorLayout = new HorizontalLayout();
		adjustFactorLayout.setSpacing(true);
		grid.addComponent(adjustFactorLayout, 1, 3);

		adjustFactorPriceValue = new TextField();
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
		adjustFactorUnitValue.addStyleName("erp-form-control");
		adjustFactorUnitValue.setWidth("100px");
		adjustFactorUnitValue.setContainerDataSource(unitContainer);
		adjustFactorUnitValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		adjustFactorUnitValue.setItemCaptionPropertyId("name");
		adjustFactorUnitValue.setNullSelectionAllowed(false);
		adjustFactorLayout.addComponent(adjustFactorUnitValue);

		// 描述
		Label detailLabel = new Label(StringConstants.DETAIL);
		detailLabel.addStyleName("erp-form-label");
		detailValue = new TextField();
		detailValue.addStyleName("erp-form-control");
		detailValue.setRequired(true);
		detailValue.setRequiredError(StringConstants.DETAIL_CAN_NOT_BE_NULL);
		detailValue.addValidator(new StringLengthValidator("The Detail must be 1-50 characters.", 1, 20, false));
		detailValue.setImmediate(true);
		grid.addComponent(detailLabel, 0, 4);
		grid.addComponent(detailValue, 1, 4, 2, 4);
		return grid;

	}

}
