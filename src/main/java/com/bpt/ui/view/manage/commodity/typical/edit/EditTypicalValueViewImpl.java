package com.bpt.ui.view.manage.commodity.typical.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceIndex;
import com.bpt.service.CommodityService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.commodity.CommodityManageView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditTypicalValueViewImpl.EDIT_TYPICALVALUE_VIEW)
public class EditTypicalValueViewImpl extends CustomComponent implements BaseView, EditTypicalValueView {
	public final static String EDIT_TYPICALVALUE_VIEW = "editTypicalValueView";

	private EditTypicalValuePresenter presenter;
	@Autowired
	private CommodityService commodityService;
	private ComboBox commodityComboBox;
	private BeanItemContainer<Commodity> commodityContainer;
	private ComboBox priceComponentComboBox;
	private BeanItemContainer<PriceIndex> priceComponentContainer;
	private TextField standardValue;

	private Button submit;
	private Button delete;
	private Button back;

	public EditTypicalValueViewImpl(@Autowired ApplicationContext context) {
		commodityService = context.getBean(CommodityService.class);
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

		setSizeFull();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		
		
		ERPPanel panel = new ERPPanel();
		panel.setWidth("500");
		panel.setHeader("Detail");
		setCompositionRoot(panel);
		
		
		back = new Button(StringConstants.BACK);
		back.addStyleName("erp-btn erp-secondary");
		panel.addHeaderComponents(back);
		
		delete = new Button(StringConstants.DELETE);
		delete.addStyleName("erp-btn erp-danger");
		panel.addHeaderComponents(delete);
		
		submit = new Button(StringConstants.SUBMIT);
		delete.addStyleName("erp-btn erp-dark");
		panel.addHeaderComponents(submit);


		VerticalLayout formLayout = new VerticalLayout();
		formLayout.addStyleName("epr-form");
		panel.addBodyContent(mainLayout);

		VerticalLayout commodityLayout = new VerticalLayout();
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
		
		VerticalLayout priceComponentLayout = new VerticalLayout();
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

		VerticalLayout standardValueLayout = new VerticalLayout();
		standardValueLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(standardValueLayout);
		Label descriptionLabel = new Label(StringConstants.TYPICALVALUE_STANDARDVALUE);
		descriptionLabel.setWidth("130px");
		descriptionLabel.addStyleName("erp-form-label");
		standardValueLayout.addComponent(descriptionLabel);
		standardValue = new TextField(StringConstants.TYPICALVALUE_STANDARDVALUE);
		standardValue.addStyleName("erp-form-control");
		standardValue.setRequired(true);
		standardValue.setRequiredError(StringConstants.TYPICALVALUE_STANDARDVALUE_CANNOT_BE_NULL);
		standardValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$","The Standard Value is a BigDecimal and has 1-3 decimal places."));
		standardValue.setImmediate(true);
		standardValueLayout.addComponent(standardValue);
		
	}

	@Override
	public void init(Integer id) {
		presenter.init(id);
	}
	
	@Override
	public void setTypicalValue(CommodityTypicalValue typicalValue) {
		if (typicalValue.getCommodityId() != null)
			commodityComboBox.setValue(commodityService.findById(typicalValue.getCommodityId()));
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
		NotificationUtil.show(info);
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
		return StringConstants.Typical_Value_details;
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
