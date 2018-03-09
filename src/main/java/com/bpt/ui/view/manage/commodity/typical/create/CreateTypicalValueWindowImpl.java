package com.bpt.ui.view.manage.commodity.typical.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceIndex;
import com.bpt.service.CommodityService;
import com.bpt.ui.view.manage.commodity.CommodityManageView;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreateTypicalValueWindowImpl extends Window implements CreateTypicalValueWindow {
	
	private CreateTypicalValuePresenter presenter;

	private ComboBox commodityComboBox;
	private BeanItemContainer<Commodity> commodityContainer;
	private ComboBox priceComponentComboBox;
	private BeanItemContainer<PriceIndex> priceComponentContainer;
	private TextField standardValue;
	@Autowired
	private CommodityService commodityService;
	private Button submit;

	public CreateTypicalValueWindowImpl(@Autowired ApplicationContext context) {
		commodityService = context.getBean(CommodityService.class);
		initUI();
		initEvent();

		presenter = context.getBean(CreateTypicalValuePresenter.class, this);
		presenter.init();
	}

	private void initEvent() {
		commodityComboBox.addValueChangeListener(e -> {
			try {
				commodityComboBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				commodityComboBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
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
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (commodityComboBox.getValue() == null) {
				showInfo(StringConstants.TYPICALVALUE_COMMODITY_CANNOT_BE_NULL);
				return;
			}
			
			if (priceComponentComboBox.getValue() == null) {
				showInfo(StringConstants.TYPICALVALUE_PARAMETERCODE_CANNOT_BE_NULL);
				return;
			}
			

			CommodityTypicalValue typicalValue = presenter.getTypicalValue();
			
			typicalValue.setCommodityId(((Commodity) commodityComboBox.getValue()).getId());
			typicalValue.setPriceComponent((PriceIndex) priceComponentComboBox.getValue());
			typicalValue.setStandardValue(standardValue.getValue());
			
			if (presenter.findByTypicalValue(typicalValue) != null) {
				showInfo(StringConstants.TYPICALVALUE_ALREADY_EXISTS);
				return;
			}
			
			presenter.submit();
		});
	}

	private void initUI() {
		setCaption(StringConstants.ADD_TYPICALVALUE);
		setModal(true);
		center();
		
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-form");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);
		
		HorizontalLayout commodityLayout = new HorizontalLayout();
		commodityLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(commodityLayout);
		Label commodityLabel = new Label(StringConstants.TYPICALVALUE_COMMODITY);
		commodityLabel.setWidth("130px");
		commodityLabel.addStyleName("erp-form-label");
		commodityLayout.addComponent(commodityLabel);
		commodityComboBox = new ComboBox();
		commodityComboBox.addStyleName("erp-form-control");
		commodityComboBox.setRequired(true);
		commodityComboBox.setRequiredError(StringConstants.TYPICALVALUE_COMMODITY_CANNOT_BE_NULL);
		commodityContainer = new BeanItemContainer<Commodity>(Commodity.class);
		commodityComboBox.setContainerDataSource(commodityContainer);
		commodityComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		commodityComboBox.setItemCaptionPropertyId("name");
		commodityLayout.addComponent(commodityComboBox);
		
		HorizontalLayout priceComponentLayout = new HorizontalLayout();
		priceComponentLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(priceComponentLayout);
		Label priceComponentLabel = new Label(StringConstants.TYPICALVALUE_PARAMETERCODE);
		priceComponentLabel.setWidth("130px");
		priceComponentLabel.addStyleName("erp-form-label");
		priceComponentLayout.addComponent(priceComponentLabel);
		priceComponentComboBox = new ComboBox();
		priceComponentComboBox.addStyleName("erp-form-control");
		priceComponentComboBox.setRequired(true);
		priceComponentComboBox.setRequiredError(StringConstants.TYPICALVALUE_PARAMETERCODE_CANNOT_BE_NULL);
		priceComponentContainer = new BeanItemContainer<PriceIndex>(PriceIndex.class);
		priceComponentComboBox.setContainerDataSource(priceComponentContainer);
		priceComponentComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceComponentComboBox.setItemCaptionPropertyId("componentCode");
		priceComponentLayout.addComponent(priceComponentComboBox);

		HorizontalLayout standardValueLayout = new HorizontalLayout();
		standardValueLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(standardValueLayout);
		Label descriptionLabel = new Label(StringConstants.TYPICALVALUE_STANDARDVALUE);
		descriptionLabel.setWidth("130px");
		descriptionLabel.addStyleName("erp-form-label");
		standardValueLayout.addComponent(descriptionLabel);
		standardValue = new TextField();
		standardValue.addStyleName("erp-form-control");
		standardValue.setRequired(true);
		standardValue.setRequiredError(StringConstants.TYPICALVALUE_STANDARDVALUE_CANNOT_BE_NULL);
		standardValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$","The Standard Value is a BigDecimal and has 1-3 decimal places."));
		standardValue.setImmediate(true);
		standardValueLayout.addComponent(standardValue);

		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		
	}

	@Override
	public void setTypicalValue(CommodityTypicalValue typicalValue) {
		if (typicalValue.getCommodityId() != null)
			commodityComboBox.setValue(commodityService.findById(typicalValue.getCommodityId()));
		
		if (typicalValue.getPriceComponent() != null)
			priceComponentComboBox.setValue(typicalValue.getPriceComponent());
		
		if (typicalValue.getStandardValue() != null)
			standardValue.setValue(typicalValue.getStandardValue().toString());
	}

	@Override
	public void submitAfter() {
		close();
		CommodityManageView view = (CommodityManageView) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}

	@Override
	public void initCommodity(List<Commodity> commodityList) {
		commodityContainer.removeAllItems();
		commodityContainer.addAll(commodityList);
	}
	

	@Override
	public void showInfo(String info) {
		Notification.show(info);
	}

	@Override
	public void initPriceComponent(List<PriceIndex> priceComponentList) {
		priceComponentContainer.removeAllItems();
		priceComponentContainer.addAll(priceComponentList);
	}

	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}
