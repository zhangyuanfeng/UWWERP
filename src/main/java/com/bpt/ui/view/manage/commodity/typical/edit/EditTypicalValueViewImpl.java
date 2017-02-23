package com.bpt.ui.view.manage.commodity.typical.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceIndex;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.commodity.CommodityManageView;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditTypicalValueViewImpl.EDIT_TYPICALVALUE_VIEW)
public class EditTypicalValueViewImpl extends CustomComponent implements BaseView, EditTypicalValueView {
	public final static String EDIT_TYPICALVALUE_VIEW = "editTypicalValueView";

	private EditTypicalValuePresenter presenter;

	private ComboBox commodityComboBox;
	private BeanItemContainer<Commodity> commodityContainer;
	private ComboBox priceComponentComboBox;
	private BeanItemContainer<PriceIndex> priceComponentContainer;
	private TextField standardValue;

	private Button submit;
	private Button delete;
	private Button back;

	public EditTypicalValueViewImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(EditTypicalValuePresenter.class, this);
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
			
			CommodityTypicalValue typicalValue = presenter.getTypicalValue();
			
			typicalValue.setCommodity((Commodity) commodityComboBox.getValue());
			typicalValue.setPriceComponent((PriceIndex) priceComponentComboBox.getValue());
			typicalValue.setStandardValue(standardValue.getValue());

			CommodityTypicalValue temp = presenter.findByTypicalValue(typicalValue);
			
			if (temp != null && temp.getId() != typicalValue.getId()) {
				showInfo(StringConstants.TYPICALVALUE_ALREADY_EXISTS);
				return;
			}
			
			presenter.submit();
		});

		delete.addClickListener(e -> {
			presenter.delete();
		});

		back.addClickListener(e -> {
			goBack();
		});
	}

	private void initUI() {
		addStyleName("default-textfield");

		Panel panel = new Panel();
		panel.setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		HorizontalLayout operation = new HorizontalLayout();
		mainLayout.addComponent(operation);
		operation.setWidth("400px");

		back = new Button(StringConstants.BACK);
		operation.addComponent(back);
		operation.setComponentAlignment(back, Alignment.MIDDLE_LEFT);
		delete = new Button(StringConstants.DELETE);
		operation.addComponent(delete);
		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);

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
		submit.setWidth("400px");
		standardValueLayout.addComponent(submit);

		setSizeFull();
		setCompositionRoot(panel);
	}

	@Override
	public void init(Integer id) {
		presenter.init(id);
	}
	
	@Override
	public void setTypicalValue(CommodityTypicalValue typicalValue) {
		if (typicalValue.getCommodity() != null)
			commodityComboBox.setValue(typicalValue.getCommodity());
		else
			commodityComboBox.clear();
		
		if (typicalValue.getPriceComponent() != null)
			priceComponentComboBox.setValue(typicalValue.getPriceComponent());
		else
			priceComponentComboBox.clear();
		
		if (typicalValue.getStandardValue() != null)
			standardValue.setValue(typicalValue.getStandardValue().toString());
		else
			standardValue.clear();
	}

	@Override
	public void showInfo(String info) {
		Notification.show(info);
	}

	@Override
	public void goBack() {
		UI.getCurrent().getNavigator().navigateTo(CommodityManageView.COMMODITY_MANAGE_VIEW);
		CommodityManageView view = (CommodityManageView) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}

	@Override
	public void initCommodity(List<Commodity> commodityList) {
		commodityContainer.removeAllItems();
		commodityContainer.addAll(commodityList);
	}
	
	@Override
	public void initPriceComponent(List<PriceIndex> priceComponentList) {
		priceComponentContainer.removeAllItems();
		priceComponentContainer.addAll(priceComponentList);
	}

	@Override
	public EditTypicalValuePresenter getPresenter() {
		return presenter;
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}

	@Override
	public String getPathName() {
		return "Typical Value details";
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return EDIT_TYPICALVALUE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return CommodityManageView.COMMODITY_MANAGE_VIEW;
	}
}
