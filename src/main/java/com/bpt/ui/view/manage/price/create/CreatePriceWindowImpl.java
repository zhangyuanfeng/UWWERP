package com.bpt.ui.view.manage.price.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;
import com.bpt.ui.view.manage.price.PriceManageView;
import com.bpt.ui.view.manage.price.priceFormula.PriceFormulaWindow;
import com.constant.StringConstants;
import com.bpt.util.NotificationUtil;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreatePriceWindowImpl  extends Window implements CreatePriceWindow{
	
	private ComboBox componentTypeBox;
	private BeanItemContainer<Item> componentTypeContainer;
	private TextField componentName;
	private TextField componentDetail;
	private Button submit;
	private Button add;
	private CreatePricePresenter presenter;
	private ApplicationContext context;
	
	public CreatePriceWindowImpl(@Autowired ApplicationContext context){
		this.context=context;
		initUI();
		initEvent();
		
		presenter=context.getBean(CreatePricePresenter.class,this);
		presenter.init();
	}
	
	private void initUI(){
		setCaption(StringConstants.Add_Price_Component_Detail);
		center();
		setModal(true);
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-form");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);
		
		//
		HorizontalLayout componentTypeLayout = new HorizontalLayout();
		componentTypeLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(componentTypeLayout);
		Label componentType=new Label(StringConstants.Component_Type);
		componentType.setWidth("130px");
		componentType.addStyleName("erp-form-label");
		componentTypeLayout.addComponent(componentType);
		componentTypeBox=new ComboBox();
		componentTypeBox.addStyleName("erp-form-control");
		componentTypeContainer=new BeanItemContainer<Item>(Item.class);
		componentTypeBox.setContainerDataSource(componentTypeContainer);
		componentTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		componentTypeBox.setItemCaptionPropertyId("name");
		componentTypeLayout.addComponent(componentTypeBox);
		
		//
		HorizontalLayout componentNameLayout = new HorizontalLayout();
		componentNameLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(componentNameLayout);
		Label componentNameLabel=new Label(StringConstants.COMPONENT_NAME);
		componentNameLabel.setWidth("130px");
		componentNameLabel.addStyleName("erp-form-label");
		componentNameLayout.addComponent(componentNameLabel);
		componentName =new TextField();
		componentName.addStyleName("erp-form-control");
		componentNameLayout.addComponent(componentName);
		
		//
		HorizontalLayout componentDetailLayout = new HorizontalLayout();
		componentDetailLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(componentDetailLayout);
		Label componentDetailLabel=new Label(StringConstants.COMPONENT_DETAIL);
		componentDetailLabel.setWidth("130px");
		componentDetailLabel.addStyleName("erp-form-label");
		componentDetailLayout.addComponent(componentDetailLabel);
		componentDetail =new TextField();
		componentDetail.addStyleName("erp-form-control");
//		componentDetailLayout.addComponent(componentDetail);
		componentDetail.setWidth("160px");
		componentDetail.setEnabled(false);
		add = new Button(FontAwesome.PLUS);
		add.addStyleName("erp-input-addon");
		//input-group
		CssLayout grouplayout = new CssLayout(componentDetail, add);
		grouplayout.setWidth("190px");
		grouplayout.addStyleName("erp-input-group");
		componentDetailLayout.addComponent(grouplayout);
		
		
		submit=new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		
		
	}
	
	private void initEvent(){
		submit.addClickListener(e->{
			
			if(componentTypeBox.getValue()==null){
				NotificationUtil.error("componentType cannot be null");
				return;
			}
			
			if(componentName.getValue().isEmpty()){
				NotificationUtil.error("componentName cannot be null");
				return;
			}
							
			PriceComponentDetail priceComponentDetail=presenter.getPriceComponentDetail();
			priceComponentDetail.setComponentDetail(componentDetail.getValue());
			priceComponentDetail.setComponentName(componentName.getValue());
			priceComponentDetail.setComponentType((Item) componentTypeBox.getValue());
			presenter.submit();
		});
		
		add.addClickListener(e->{
			PriceFormulaWindow window = context.getBean(PriceFormulaWindow.class);
			window.getExpression(componentDetail);
			UI.getCurrent().addWindow(window);

		});
	}


	@Override
	public void showError(String info) {
		NotificationUtil.error(info);
		
	}

	@Override
	public void submitAfter() {
		close();
		PriceManageView priceManageView=(PriceManageView) UI.getCurrent().getNavigator().getCurrentView();
		priceManageView.refresh();
	}


	@Override
	public void setPrice(PriceComponentDetail priceComponentDetail) {
		if(priceComponentDetail.getComponentType()!=null)
		componentTypeBox.setValue(priceComponentDetail.getComponentType());
		if(priceComponentDetail.getComponentName()!=null)
		componentName.setValue(priceComponentDetail.getComponentName());
		if(priceComponentDetail.getComponentDetail()!=null)
		componentDetail.setValue(priceComponentDetail.getComponentDetail());
	}

	@Override
	public void setPriceComponentTypeList(List<Item> ItemList) {
		componentTypeContainer.removeAllItems();
		componentTypeContainer.addAll(ItemList);
		
	}

}
