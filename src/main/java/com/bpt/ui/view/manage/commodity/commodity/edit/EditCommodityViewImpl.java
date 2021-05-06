package com.bpt.ui.view.manage.commodity.commodity.edit;

import java.util.List;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Country;
import com.bpt.entity.Item;
import com.bpt.entity.Port;
import com.bpt.ui.view.manage.commodity.commodity.edit.info.CommodityInfoView;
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
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EditCommodityViewImpl extends Window implements EditCommodityView {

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
	private TextField description;

	private ComboBox loadPortComboBox;
	private BeanItemContainer<Port> loadPortContainer;
	private ComboBox dischargePortComboBox;
	private BeanItemContainer<Port> dischargePortContainer;

	
	private Button submit;

	private GridLayout grid;

	private EditCommodityPresenter presenter;

	public EditCommodityViewImpl(ApplicationContext context) {
		initUI();
		initEvent();
		this.presenter = context.getBean(EditCommodityPresenter.class, this);
		presenter.initUI();
	}

	private void initUI() {
		setCaption(StringConstants.EDIT_COMMODITY);
		center();
		setModal(true);

		// 总布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("600");
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		// 替代panel并使垂直布局具有滚动条的效果，
		VerticalLayout infoPanel = buildInfo();
		mainLayout.addComponent(infoPanel);

		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

	}

	// 放置表格的布局
	public VerticalLayout buildInfo() {
		VerticalLayout replacePanelItem = new VerticalLayout();
		replacePanelItem.addStyleName("erp-scrollable-y"); // 垂直滚动条
		replacePanelItem.setWidth("100%");
		// 表格布局
		grid = buildGrid();
		replacePanelItem.addComponent(grid);

		return replacePanelItem;
	}

	// 表格
	public GridLayout buildGrid() {
		// 表格布局
		grid = new GridLayout(2, 7);
		grid.addStyleName("erp-form");
		grid.setWidth("100%");

		name = new TextField(StringConstants.COMMODITY_NAME);
		name.addStyleName("erp-form-control");
		name.setRequired(true);
		name.setRequiredError(StringConstants.COMMODITY_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Comodity Code must be 1-50 characters.", 1, 50, false));
		name.setImmediate(true);

		shortName = new TextField(StringConstants.COMMODITY_NAME_SHORT);
		shortName.addStyleName("erp-form-control");
		shortName.setRequired(true);
		shortName.setRequiredError(StringConstants.COMMODITY_NAME_CANNOT_BE_NULL);
		shortName.addValidator(
				new StringLengthValidator("The Comodity Short Name must be 1-5 characters.", 1, 5, false));
		shortName.setImmediate(true);

		cnName = new TextField(StringConstants.COMMODITY_NAME_CN);
		cnName.addStyleName("erp-form-control");
		cnName.addValidator(new StringLengthValidator("The Comodity Name CN must be 0-50 characters.", 0, 50, true));

		groupComboBox = new ComboBox(StringConstants.COMMODITY_GROUP);
		groupComboBox.addStyleName("erp-form-control");
		groupContainer = new BeanItemContainer<Item>(Item.class);
		groupComboBox.setContainerDataSource(groupContainer);
		groupComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		groupComboBox.setItemCaptionPropertyId("name");
		groupComboBox.setNullSelectionItemId("");

		grade = new TextField(StringConstants.COMMODITY_GRADE);
		grade.addStyleName("erp-form-control");
		grade.addValidator(new StringLengthValidator("The Comodity Grade must be 0-50 characters.", 0, 50, true));

		countryComboBox = new ComboBox(StringConstants.COMMODITY_COUNTRY);
		countryComboBox.addStyleName("erp-form-control");
		countryContainer = new BeanItemContainer<Country>(Country.class);
		countryComboBox.setContainerDataSource(countryContainer);
		countryComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		countryComboBox.setItemCaptionPropertyId("name");
		countryComboBox.setNullSelectionItemId("");

		manufactoryComboBox = new ComboBox(StringConstants.COMMODITY_MANUFACTORY);
		manufactoryComboBox.addStyleName("erp-form-control");
		manufactoryContainer = new BeanItemContainer<Company>(Company.class);
		manufactoryComboBox.setContainerDataSource(manufactoryContainer);
		manufactoryComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		manufactoryComboBox.setItemCaptionPropertyId("companyName");
		manufactoryComboBox.setNullSelectionAllowed(true);
		manufactoryComboBox.setNullSelectionItemId(null);

		description = new TextField(StringConstants.COMMODITY_DESC);
		description.addStyleName("erp-form-control");
		description.addValidator(
				new StringLengthValidator("The Comodity Description must be 0-255 characters.", 0, 255, true));
		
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
		grid.addComponent(description, 0, 5, 1, 5);
		grid.addComponent(loadPortComboBox, 0, 6);
		grid.addComponent(dischargePortComboBox, 1, 6);

		return grid;
	}

	@Override
	public void initCommodity(Commodity commodity) {
		if (commodity.getName() != null)
			name.setValue(commodity.getName());
		else
			name.clear();

		if (commodity.getGroup() != null)
			groupComboBox.setValue(commodity.getGroup());
		else
			groupComboBox.clear();

		if (!StringUtils.isTrimEmpty(commodity.getShortName()))
			shortName.setValue(commodity.getShortName());
		else
			shortName.clear();

		if (!StringUtils.isTrimEmpty(commodity.getCnName()))
			cnName.setValue(commodity.getCnName());
		else
			cnName.clear();

		if (commodity.getCountry() != null)
			countryComboBox.setValue(commodity.getCountry());
		else
			countryComboBox.clear();

		if (commodity.getManufactory() != null)
			manufactoryComboBox.setValue(commodity.getManufactory());
		else
			manufactoryComboBox.clear();

		if (!StringUtils.isTrimEmpty(commodity.getGrade()))
			grade.setValue(commodity.getGrade());
		else
			grade.clear();

		if (!StringUtils.isTrimEmpty(commodity.getDescription()))
			description.setValue(commodity.getDescription());
		else
			description.clear();
		
		if(commodity.getLoadPort()!=null)
			loadPortComboBox.setValue(commodity.getLoadPort());
		
		if(commodity.getDischargingPort()!=null)
			dischargePortComboBox.setValue(commodity.getDischargingPort());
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

		description.addValueChangeListener(e -> {
			try {
				description.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				description.setValidationVisible(true);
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
			commodity.setDescription(description.getValue());
			
			commodity.setLoadPort((Port) loadPortComboBox.getValue());
			commodity.setDischargingPort((Port) dischargePortComboBox.getValue());

			presenter.save();
			
			this.close();

		});

	}

	public void submitAfter() {
		close();
		// 更新详情界面
		CommodityInfoView view = (CommodityInfoView) UI.getCurrent().getNavigator().getCurrentView();
		view.getPresenter().updateCommodity();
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

	public void initPortComboxBox(List<Port> portList) {
		loadPortContainer.removeAllItems();
		loadPortContainer.addAll(portList);
		dischargePortContainer.removeAllItems();
		dischargePortContainer.addAll(portList);
	}
	
	@Override
	public void showInfo(String info) {
		NotificationUtil.show(info);
	}

	@Override
	public EditCommodityPresenter getPresenter() {
		return presenter;
	}

	// 提交前的判断
	public boolean submitBefore() {
		boolean flag = true;
		if (name.getValue().isEmpty()) {
			// name.setValue(StringConstants.COMMODITY_NAME_CANNOT_BE_NULL);
			name.addStyleName("crm-form-group error");
			flag = false;
//		} else {
//			Commodity party = presenter.getCommodity();
//			Commodity tmp = presenter.findByCommodity(name.getValue());
//			if (tmp != null && !tmp.getId().equals(party.getId())) {
//				showInfo(StringConstants.COMMODITY_NAME_ALREADY_EXISTS);
//				// name.setValue(StringConstants.COMMODITY_NAME_ALREADY_EXISTS);
//				flag = false;
//			}
		}

		if (shortName.getValue().isEmpty()) {
			// shortName.setValue(StringConstants.COMMODITY_NAME_SHORT_CANNOT_BE_NULL);
			shortName.addStyleName("crm-form-group error");
			flag = false;
		}

		return flag;
	}

	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}
