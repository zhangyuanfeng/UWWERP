package com.bpt.ui.view.manage.pricetemplate.create;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;
import com.bpt.entity.PriceTemplate;
import com.bpt.service.PriceComponentDetailService;
import com.bpt.ui.view.manage.pricetemplate.PriceTemplateManageView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.Property.ValueChangeEvent;
import com.vaadin.v7.data.Property.ValueChangeListener;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreatePriceTemplateWindowImpl extends Window implements CreatePriceTemplateWindow {

	private CreatePriceTemplatePresenter presenter;
	private TextField templateName;
	private ComboBox priceTypeBox;
	private BeanItemContainer<Item> itemPriceTypeContainer;
	private ComboBox componentNameBox;
	private BeanItemContainer<PriceComponentDetail> priceComponentDetailContainer;
	private TextField componentDetail;
	private ComboBox uomTypeBox;
	private BeanItemContainer<Item> itemUomTypeContainer;
	private TextField precision;
	private Button submit;
	private Button add;
	private ApplicationContext context;
	@Autowired
	private PriceComponentDetailService priceComponentDetailService;

	public CreatePriceTemplateWindowImpl(@Autowired ApplicationContext context) {
		this.context = context;
		initUI();
		initEvent();

		presenter = context.getBean(CreatePriceTemplatePresenter.class, this);
		presenter.init();
	}

	public void initUI() {

		setCaption(StringConstants.ADD_PRICE_TEMPLATE);
		center();
		setModal(true);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-form");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		//
		HorizontalLayout templateNameLayout = new HorizontalLayout();
		templateNameLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(templateNameLayout);
		Label templateNameLabel = new Label(StringConstants.TEMPLATE_NAME);
		templateNameLabel.setWidth("130px");
		templateNameLabel.addStyleName("erp-form-label");
		templateNameLayout.addComponent(templateNameLabel);
		templateName = new TextField();
		templateName.addStyleName("erp-form-control");
		templateNameLayout.addComponent(templateName);

		//
		HorizontalLayout priceTypeLayout = new HorizontalLayout();
		templateNameLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(priceTypeLayout);
		Label priceTypeLabel = new Label(StringConstants.PRICE_TYPE);
		priceTypeLabel.setWidth("130px");
		priceTypeLabel.addStyleName("erp-form-label");
		priceTypeLayout.addComponent(priceTypeLabel);
		priceTypeBox = new ComboBox();
		priceTypeBox.addStyleName("erp-form-control");
		itemPriceTypeContainer = new BeanItemContainer<Item>(Item.class);
		priceTypeBox.setContainerDataSource(itemPriceTypeContainer);
		priceTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceTypeBox.setItemCaptionPropertyId("name");
		priceTypeLayout.addComponent(priceTypeBox);

		//
		HorizontalLayout componentNameLayout = new HorizontalLayout();
		componentNameLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(componentNameLayout);
		Label componentNameLabel = new Label(StringConstants.COMPONENT_NAME);
		componentNameLabel.setWidth("130px");
		componentNameLabel.addStyleName("erp-form-label");
		componentNameLayout.addComponent(componentNameLabel);
		componentNameBox = new ComboBox();
		componentNameBox.addStyleName("erp-form-control");
		priceComponentDetailContainer = new BeanItemContainer<PriceComponentDetail>(PriceComponentDetail.class);
		componentNameBox.setContainerDataSource(priceComponentDetailContainer);
		componentNameBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		componentNameBox.setItemCaptionPropertyId("componentName");
		componentNameLayout.addComponent(componentNameBox);

		//
		HorizontalLayout componentDetailLayout = new HorizontalLayout();
		componentDetailLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(componentDetailLayout);
		Label componentDetailLabel = new Label(StringConstants.COMPONENT_DETAIL);
		componentDetailLabel.setWidth("130px");
		componentDetailLabel.addStyleName("erp-form-label");
		componentDetailLayout.addComponent(componentDetailLabel);

		componentDetail = new TextField();
		componentDetail.addStyleName("erp-form-control");
		componentDetail.setWidth("160px");
		componentDetail.setEnabled(false);
		add = new Button(FontAwesome.PLUS);
		add.addStyleName("erp-input-addon");
		// input-group
		CssLayout grouplayout = new CssLayout(componentDetail, add);
		grouplayout.setWidth("190px");
		grouplayout.addStyleName("erp-input-group");
		componentDetailLayout.addComponent(grouplayout);

		//
		HorizontalLayout uomTypeLayout = new HorizontalLayout();
		uomTypeLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(uomTypeLayout);
		Label uomTypeLabel = new Label(StringConstants.UOM_TYPE);
		uomTypeLabel.setWidth("130px");
		uomTypeLabel.addStyleName("erp-form-label");
		uomTypeLayout.addComponent(uomTypeLabel);
		uomTypeBox = new ComboBox();
		uomTypeBox.addStyleName("erp-form-control");
		itemUomTypeContainer = new BeanItemContainer<Item>(Item.class);
		uomTypeBox.setContainerDataSource(itemUomTypeContainer);
		uomTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		uomTypeBox.setItemCaptionPropertyId("name");
		uomTypeLayout.addComponent(uomTypeBox);

		//
		HorizontalLayout precisionLayout = new HorizontalLayout();
		precisionLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(precisionLayout);
		Label precisionLabel = new Label(StringConstants.PRECISION);
		precisionLabel.setWidth("130px");
		precisionLabel.addStyleName("erp-form-label");
		precisionLayout.addComponent(precisionLabel);
		precision = new TextField();
		precision.addStyleName("erp-form-control");
		precisionLayout.addComponent(precision);

		//
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	public void initEvent() {
		submit.addClickListener(e -> {
			PriceTemplate priceTemplate = presenter.getPriceTemplate();
			priceTemplate.setTemplateName(templateName.getValue());
			priceTemplate.setPriceType((Item) priceTypeBox.getValue());
			if (componentNameBox.getValue() != null) {
				PriceComponentDetail priceComponentDetail = (com.bpt.entity.PriceComponentDetail) componentNameBox
						.getValue();
				priceTemplate.setComponentName(priceComponentDetail.getComponentName());
			}
			priceTemplate.setComponentDetail(componentDetail.getValue());
			priceTemplate.setUomType((Item) uomTypeBox.getValue());
			if (precision.getValue() != null && precision.getValue() != "") {
				if (isNumeric(precision.getValue()))
					priceTemplate.setAccuracy(new Integer(precision.getValue()));
				else {
					showError("please input a integer in precision");
					return;
				}
			}
			presenter.submit();
		});

		priceTypeBox.addValueChangeListener(new ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				Item item = (com.bpt.entity.Item) event.getProperty().getValue();
				presenter.initpriceComponentDetail(item);

			}
		});
		
		componentNameBox.addValueChangeListener(new ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {

				PriceComponentDetail pcd = (PriceComponentDetail) event.getProperty().getValue();
				Item it = (Item)priceTypeBox.getValue();
				pcd = priceComponentDetailService.findByComponentNameAndType(pcd.getComponentName(), it);
				if(pcd.getComponentDetail()!=null){
					componentDetail.setValue(pcd.getComponentDetail());
				}else{
					componentDetail.setValue("");
				}
				
			}
		});

		add.addClickListener(e -> {
			CreatePriceFormulaWindowImpl window = context.getBean(CreatePriceFormulaWindowImpl.class);
			window.getExpression(componentDetail);
			UI.getCurrent().addWindow(window);

		});
	}

	@Override
	public void setPriceList(List<Item> itemList) {
		itemPriceTypeContainer.removeAllItems();
		itemPriceTypeContainer.addAll(itemList);
	}

	@Override
	public void setUomTypeList(List<Item> itemList) {
		itemUomTypeContainer.removeAllItems();
		itemUomTypeContainer.addAll(itemList);
	}

	@Override
	public void setPriceComponentDetailList(List<PriceComponentDetail> itemList) {
		priceComponentDetailContainer.removeAllItems();
		priceComponentDetailContainer.addAll(itemList);
	}

	@Override
	public void setPriceTemplate(PriceTemplate priceTemplate) {
		if (priceTemplate.getTemplateName() != null)
			templateName.setValue(priceTemplate.getTemplateName());
		if (priceTemplate.getPriceType() != null)
			priceTypeBox.setValue(priceTemplate.getPriceType());
		if (priceTemplate.getComponentName() != null)
			componentNameBox.setValue(priceTemplate.getComponentName());
		if (priceTemplate.getComponentDetail() != null)
			componentDetail.setValue(priceTemplate.getComponentDetail());
		if (priceTemplate.getUomType() != null)
			uomTypeBox.setValue(priceTemplate.getUomType());
		if (priceTemplate.getAccuracy() != null)
			precision.setValue(priceTemplate.getAccuracy().toString());

	}

	@Override
	public void showError(String info) {
		NotificationUtil.error(info);
	}

	public boolean isNumeric(String str) {
		Pattern pattern = Pattern.compile("[0-9]*");
		Matcher isNum = pattern.matcher(str);
		if (!isNum.matches()) {
			return false;
		}
		return true;
	}

	@Override
	public void submitAfter() {
		close();
		PriceTemplateManageView view = (PriceTemplateManageView) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}

	public void refreshPriceFormula(String formula) {
		componentDetail.setValue(formula);
	}

}
