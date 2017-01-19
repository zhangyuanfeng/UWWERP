package com.bpt.ui.view.manage.commodity.commodity.edit.typical;

import java.util.List;

import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceComponent;
import com.bpt.ui.component.CustomComboBox;
import com.bpt.ui.view.manage.commodity.commodity.edit.info.CommodityInfoView;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class SaveOrUpdateTypicalValueWindow extends Window {

	private SaveTypicalValuePresenter presenter;

	private CustomComboBox priceComponentComboBox;
	private BeanItemContainer<PriceComponent> priceComponentContainer;
	private TextField standardValue;
	
	private Button submit;

	public SaveOrUpdateTypicalValueWindow() {
		initUI();
		initEvent();
	}

	public void initUI(){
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
		//表格
		GridLayout gridLayout = buildGrid();
		// 提交按钮
		submit = new Button(StringConstants.SUBMIT);
		submit.setWidth("100px");
		submit.addStyleName("crm-btn crm-primary");
		mianLayout.addComponents(gridLayout, submit);
		mianLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}
	
	public GridLayout buildGrid(){
		// 用于放置字段的表单布局
		GridLayout gridLayout = new GridLayout(1, 2);
		gridLayout.setWidth("100%");

		priceComponentComboBox = new CustomComboBox(StringConstants.TYPICALVALUE_PARAMETERCODE);
		priceComponentContainer= new BeanItemContainer<PriceComponent>(PriceComponent.class);
		priceComponentComboBox.getField().setContainerDataSource(priceComponentContainer);
		priceComponentComboBox.getField().setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceComponentComboBox.getField().setItemCaptionPropertyId("componentCode");
		priceComponentComboBox.getField().setNullSelectionItemId("");
		
		standardValue = new TextField(StringConstants.TYPICALVALUE_STANDARDVALUE);
		
		gridLayout.addComponent(priceComponentComboBox);
		gridLayout.addComponent(standardValue);

		return gridLayout;		
	}
	
	
	public SaveTypicalValuePresenter getPresenter() {
		return presenter;
	}

	public void setPresenter(SaveTypicalValuePresenter presenter) {
		this.presenter = presenter;
	}

	public void initEvent() {
		// 提交
		submit.addClickListener(e -> {
			
			if (priceComponentComboBox.getField().getValue() == null) {
				showError(StringConstants.TYPICALVALUE_PARAMETERCODE_CANNOT_BE_NULL);
				return;
			}
			
			double value = NumberUtils.parseDouble(standardValue.getValue());
			if (value <= 0D ) {
				showError(StringConstants.TYPICALVALUE_STANDARDVALUE_CANNOT_BE_NULL);
				return;
			}
			
			CommodityTypicalValue typicalValue = presenter.getCommodityTypicalValue();
			
			typicalValue.setPriceComponent((PriceComponent) priceComponentComboBox.getField().getValue());
			typicalValue.setStandardValue(Double.valueOf(value));
			
			presenter.submit(typicalValue);	
			
			});
	}

	public void updatePriceComponentList(List<PriceComponent> priceComponentList) {
		priceComponentContainer.removeAllItems();
		priceComponentContainer.addAll(priceComponentList);
	}

	public void setPriceComponent(PriceComponent priceComponent) {
		priceComponentComboBox.getField().setValue(priceComponent);
	}
	
	public void setStandardValue(String value) {
		standardValue.setValue(value);
	}

	public void showError(String info){
		Notification.show(info);
	}
	
	public void submitAfter(){
		close();
		CommodityInfoView commodityInfoView = (CommodityInfoView) UI.getCurrent().getNavigator().getCurrentView();
		commodityInfoView.getPresenter().updateTypicalValueList();
	}
}
