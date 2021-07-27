package com.bpt.ui.view.manage.commodity.commodity.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Country;
import com.bpt.entity.Item;
import com.bpt.entity.Port;
import com.bpt.ui.view.manage.commodity.CommodityManageView;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Notification;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreateCommodityWindowImpl extends Window implements CreateCommodityWindow {
	private CreateCommodityPresenter presenter;

	private ComboBox groupComboBox;
	private BeanItemContainer<Item> groupContainer;
	private TextField name;
	private TextField shortName;
	private TextField cnName;
	private ComboBox countryComboBox;
	private BeanItemContainer<Country> countryContainer;
	private ComboBox manufactoryComboBox;
	private BeanItemContainer<Company> manufactoryContainer;
	private TextField grade;
	private ComboBox descComboBox;
	private BeanItemContainer<String> descContainer;
	private TextField description;
	
	private ComboBox loadPortComboBox;
	private BeanItemContainer<Port> loadPortContainer;
	private ComboBox dischargePortComboBox;
	private BeanItemContainer<Port> dischargePortContainer;

	private Button submit;

	private GridLayout grid;

	public CreateCommodityWindowImpl(@Autowired ApplicationContext context) {

		initUI();
		initEvent();

		presenter = context.getBean(CreateCommodityPresenter.class, this);
		presenter.init();
	}

	private void initEvent() {
		name.addValueChangeListener(e -> {
			try {
				name.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				name.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		shortName.addValueChangeListener(e -> {
			try {
				shortName.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				shortName.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		cnName.addValueChangeListener(e -> {
			try {
				cnName.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				cnName.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		grade.addValueChangeListener(e -> {
			try {
				grade.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				grade.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		descComboBox.addValueChangeListener(e -> {
			try {
				descComboBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				descComboBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		submit.addClickListener(e -> {
			submit.setEnabled(false);

			if (!submitBefore()) {
				return;
			}

			Commodity commodity = presenter.getCommodity();
			commodity.setName(name.getValue());
			commodity.setShortName(shortName.getValue());
			commodity.setCnName(cnName.getValue());
			commodity.setGroup((Item) groupComboBox.getValue());
			commodity.setCountry((Country) countryComboBox.getValue());
			commodity.setManufactory((Company) manufactoryComboBox.getValue());
			commodity.setGrade(grade.getValue());
			commodity.setDescription((String) descComboBox.getValue());
			
			commodity.setLoadPort((Port) loadPortComboBox.getValue());
			commodity.setDischargingPort((Port) dischargePortComboBox.getValue());

			presenter.submit();
			
			this.close();
		});

	}

	// 提交前的判断
	public boolean submitBefore() {
		boolean flag = true;
		if (name.getValue().isEmpty()) {
			// name.setValue(StringConstants.COMMODITY_NAME_CANNOT_BE_NULL);
			name.addStyleName("crm-form-group error");
			flag = false;
		} else {
			Commodity tmp = presenter.findByCommodity(name.getValue());
			if (tmp != null) {
				showInfo(StringConstants.COMMODITY_NAME_ALREADY_EXISTS);
				// name.setValue(StringConstants.COMMODITY_NAME_ALREADY_EXISTS);
				flag = false;
			}
		}

		if (shortName.getValue().isEmpty()) {
			// shortName.setValue(StringConstants.COMMODITY_NAME_SHORT_CANNOT_BE_NULL);
			shortName.addStyleName("crm-form-group error");
			flag = false;
		}

		return flag;
	}

	private void initUI() {
		setCaption(StringConstants.ADD_COMMODITY);
		center();
		setModal(true);

		// 总布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		// 替代panel并使垂直布局具有滚动条的效果，
		VerticalLayout replacePanel = buildPanel();
		mainLayout.addComponent(replacePanel);

		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	// 放置一个垂直布局，代替Panel，使具有滚动条的效果
	public VerticalLayout buildPanel() {
		VerticalLayout replacePanel = new VerticalLayout();
		replacePanel.setWidth("400px");
		replacePanel.addStyleName("vertical-layout-scroll-hight");
		// 用于放置GridLayout的布局
		VerticalLayout replacePanelItem = buildInfo();
		replacePanel.addComponent(replacePanelItem);

		return replacePanel;
	}

	// 放置表格的布局
	public VerticalLayout buildInfo() {
		VerticalLayout replacePanelItem = new VerticalLayout();
		replacePanelItem.setWidth("100%");
		// 表格布局
		grid = buildGrid();
		replacePanelItem.addComponent(grid);

		return replacePanelItem;
	}

	public GridLayout buildGrid() {
		// 表格布局
		grid = new GridLayout(2, 7);
		grid.addStyleName("erp-form");
		grid.setSpacing(true);
		grid.setWidth("100%");

		name = new TextField(StringConstants.COMMODITY_NAME);
		name.setRequired(true);
		name.setRequiredError(StringConstants.COMMODITY_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Comodity Code must be 1-50 characters.", 1, 50, false));
		name.setImmediate(true);

		shortName = new TextField(StringConstants.COMMODITY_NAME_SHORT);
		shortName.setRequired(true);
		shortName.setRequiredError(StringConstants.COMMODITY_NAME_CANNOT_BE_NULL);
		shortName.addValidator(
				new StringLengthValidator("The Comodity Short Name must be 1-5 characters.", 1, 5, false));
		shortName.setImmediate(true);

		cnName = new TextField(StringConstants.COMMODITY_NAME_CN);
		cnName.addValidator(new StringLengthValidator("The Comodity Name CN must be 0-50 characters.", 0, 50, true));

		groupComboBox = new ComboBox(StringConstants.COMMODITY_GROUP);
		groupContainer = new BeanItemContainer<Item>(Item.class);
		groupComboBox.setContainerDataSource(groupContainer);
		groupComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		groupComboBox.setItemCaptionPropertyId("name");
		groupComboBox.setNullSelectionItemId("");
		groupComboBox.setRequired(true);
		groupComboBox.setRequiredError("The Commodity Group cannot be null");

		grade = new TextField(StringConstants.COMMODITY_GRADE);
		grade.addValidator(new StringLengthValidator("The Comodity Grade must be 0-50 characters.", 0, 50, true));

		countryComboBox = new ComboBox(StringConstants.COMMODITY_COUNTRY);
		countryContainer = new BeanItemContainer<Country>(Country.class);
		countryComboBox.setContainerDataSource(countryContainer);
		countryComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		countryComboBox.setItemCaptionPropertyId("name");
		countryComboBox.setNullSelectionItemId("");
		countryComboBox.setRequired(true);
		countryComboBox.setRequiredError("The Commodity Country cannot be null");

		manufactoryComboBox = new ComboBox(StringConstants.COMMODITY_MANUFACTORY);
		manufactoryContainer = new BeanItemContainer<Company>(Company.class);
		manufactoryComboBox.setContainerDataSource(manufactoryContainer);
		manufactoryComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		manufactoryComboBox.setItemCaptionPropertyId("companyName");
		manufactoryComboBox.setNullSelectionAllowed(true);
		manufactoryComboBox.setNullSelectionItemId(null);


		descComboBox = new ComboBox(StringConstants.COMMODITY_DESC);
		descContainer = new BeanItemContainer<String>(String.class);
		descComboBox.setContainerDataSource(descContainer);
		descComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		descComboBox.setNullSelectionItemId("");
		descComboBox.setRequired(true);
		descComboBox.setRequiredError("资源类别不能为空");
			
		loadPortComboBox = new ComboBox(StringConstants.Load_Port);
		loadPortContainer = new BeanItemContainer<Port>(Port.class);
		loadPortComboBox.setContainerDataSource(loadPortContainer);
		loadPortComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		loadPortComboBox.setItemCaptionPropertyId("name");
		loadPortComboBox.setNullSelectionItemId("");
		
		dischargePortComboBox = new ComboBox(StringConstants.Dischange_Port);
		dischargePortContainer = new BeanItemContainer<Port>(Port.class);
		dischargePortComboBox.setContainerDataSource(dischargePortContainer);
		dischargePortComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		dischargePortComboBox.setItemCaptionPropertyId("name");
		dischargePortComboBox.setNullSelectionItemId("");

		grid.addComponent(name, 0, 0, 1, 0);
		grid.addComponent(shortName, 0, 1);
		grid.addComponent(cnName, 1, 1);
		grid.addComponent(groupComboBox, 0, 2, 1, 2);
		grid.addComponent(grade, 0, 3, 1, 3);
		grid.addComponent(countryComboBox, 0, 4);
		grid.addComponent(manufactoryComboBox, 1, 4);
		grid.addComponent(descComboBox, 0, 5, 1, 5);
		grid.addComponent(loadPortComboBox, 0, 6);
		grid.addComponent(dischargePortComboBox, 1, 6);

		return grid;
	}

	public void initGroupComboBox(List<Item> groupList) {
		groupContainer.removeAllItems();
		groupContainer.addAll(groupList);
	}

	public void initCountryComboBox(List<Country> countryList) {
		countryContainer.removeAllItems();
		countryContainer.addAll(countryList);
	}

	public void initManufactoryComboBox(List<Company> manufactoryList) {
		manufactoryContainer.removeAllItems();
		manufactoryContainer.addAll(manufactoryList);
	}
	
	public void initDescComboBox(List<String> descList) {
		descContainer.removeAllItems();
		descContainer.addAll(descList);
	}

	@Override
	public void setCommodity(Commodity commodity) {
		if (commodity.getName() != null)
			name.setValue(commodity.getName());

		if (commodity.getGroup() != null)
			groupComboBox.setValue(commodity.getGroup());

		if (!StringUtils.isTrimEmpty(commodity.getShortName()))
			shortName.setValue(commodity.getShortName());

		if (!StringUtils.isTrimEmpty(commodity.getCnName()))
			cnName.setValue(commodity.getCnName());

		if (commodity.getCountry() != null)
			countryComboBox.setValue(commodity.getCountry());

		if (commodity.getManufactory() != null)
			manufactoryComboBox.setValue(commodity.getManufactory());

		if (!StringUtils.isTrimEmpty(commodity.getGrade()))
			grade.setValue(commodity.getGrade());

		if (!StringUtils.isTrimEmpty(commodity.getDescription()))
			descComboBox.setValue(commodity.getDescription());
		
		if(commodity.getLoadPort()!=null)
			loadPortComboBox.setValue(commodity.getLoadPort());
		
		if(commodity.getDischargingPort()!=null)
			dischargePortComboBox.setValue(commodity.getDischargingPort());
	}

	@Override
	public void submitAfter() {
		close();
		CommodityManageView view = (CommodityManageView) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}

	@Override
	public void showInfo(String info) {
		NotificationUtil.show(info);
	}

	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}

	@Override
	public void initPortComboxBox(List<Port> portList) {
		loadPortContainer.removeAllItems();
		loadPortContainer.addAll(portList);
		dischargePortContainer.removeAllItems();
		dischargePortContainer.addAll(portList);
	}
}
