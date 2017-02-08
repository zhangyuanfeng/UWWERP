package com.bpt.ui.view.manage.commodity.typical.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceIndex;
import com.bpt.ui.view.manage.commodity.CommodityManageView;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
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

	private Button submit;

	public CreateTypicalValueWindowImpl(@Autowired ApplicationContext context) {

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
				Notification.show(invalidValueException.getMessage());
				commodityComboBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		priceComponentComboBox.addValueChangeListener(e -> {
			try {
				priceComponentComboBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				priceComponentComboBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		standardValue.addValueChangeListener(e -> {
			try {
				standardValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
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
			
			double value = NumberUtils.parseDouble(standardValue.getValue());
			if (value <= 0D) {
				showInfo(StringConstants.TYPICALVALUE_STANDARDVALUE_CANNOT_BE_NULL);
				return;
			}

			CommodityTypicalValue typicalValue = presenter.getTypicalValue();
			
			typicalValue.setCommodity((Commodity) commodityComboBox.getValue());
			typicalValue.setPriceComponent((PriceIndex) priceComponentComboBox.getValue());
			typicalValue.setStandardValue(Double.valueOf(value));
			
			if (presenter.findByTypicalValue(typicalValue) != null) {
				showInfo(StringConstants.TYPICALVALUE_ALREADY_EXISTS);
				return;
			}
			
			presenter.submit();
		});
	}

	private void initUI() {
		addStyleName("default-textfield");

		Panel panel = new Panel();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("220px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		
		VerticalLayout commodityLayout = new VerticalLayout();
		mainLayout.addComponent(commodityLayout);
		Label commodityLabel = new Label(StringConstants.TYPICALVALUE_COMMODITY);
		commodityLayout.addComponent(commodityLabel);
		commodityComboBox = new ComboBox();
		commodityComboBox.setRequired(true);
		commodityComboBox.setRequiredError(StringConstants.TYPICALVALUE_COMMODITY_CANNOT_BE_NULL);
		commodityContainer = new BeanItemContainer<Commodity>(Commodity.class);
		commodityComboBox.setContainerDataSource(commodityContainer);
		commodityComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		commodityComboBox.setItemCaptionPropertyId("name");
		commodityLayout.addComponent(commodityComboBox);
		
		VerticalLayout priceComponentLayout = new VerticalLayout();
		mainLayout.addComponent(priceComponentLayout);
		Label priceComponentLabel = new Label(StringConstants.TYPICALVALUE_PARAMETERCODE);
		priceComponentLayout.addComponent(priceComponentLabel);
		priceComponentComboBox = new ComboBox();
		priceComponentComboBox.setRequired(true);
		priceComponentComboBox.setRequiredError(StringConstants.TYPICALVALUE_PARAMETERCODE_CANNOT_BE_NULL);
		priceComponentContainer = new BeanItemContainer<PriceIndex>(PriceIndex.class);
		priceComponentComboBox.setContainerDataSource(priceComponentContainer);
		priceComponentComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceComponentComboBox.setItemCaptionPropertyId("componentCode");
		priceComponentLayout.addComponent(priceComponentComboBox);

		VerticalLayout standardValueLayout = new VerticalLayout();
		mainLayout.addComponent(standardValueLayout);
		Label descriptionLabel = new Label(StringConstants.TYPICALVALUE_STANDARDVALUE);
		standardValueLayout.addComponent(descriptionLabel);
		standardValue = new TextField(StringConstants.TYPICALVALUE_STANDARDVALUE);
		standardValue.setRequired(true);
		standardValue.setRequiredError(StringConstants.TYPICALVALUE_STANDARDVALUE_CANNOT_BE_NULL);
		standardValue.addValidator(new RegexpValidator("^\\d{1,2}(.\\d{0,3})?$","The Standard Value is a Double and has 1-3 decimal places."));
		standardValue.setImmediate(true);
		standardValueLayout.addComponent(standardValue);

		// 留白
		standardValueLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		submit = new Button(StringConstants.SUBMIT);
		submit.setWidth("100%");
		standardValueLayout.addComponent(submit);

		setCaption(StringConstants.ADD_TYPICALVALUE);
		setModal(true);
		center();
		setContent(panel);
	}

	@Override
	public void setTypicalValue(CommodityTypicalValue typicalValue) {
		if (typicalValue.getCommodity() != null)
			commodityComboBox.setValue(typicalValue.getCommodity());
		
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
