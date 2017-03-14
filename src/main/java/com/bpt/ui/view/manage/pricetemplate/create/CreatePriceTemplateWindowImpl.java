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
import com.bpt.ui.view.manage.pricetemplate.PriceTemplateManageView;
import com.bpt.util.NotificationUtil;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.themes.ValoTheme;
import com.vaadin.ui.Button;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreatePriceTemplateWindowImpl extends Window implements CreatePriceTemplateWindow{
	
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
	
	public CreatePriceTemplateWindowImpl(@Autowired ApplicationContext context){
		this.context=context;
		initUI();
		initEvent();
		
		presenter=context.getBean(CreatePriceTemplatePresenter.class,this);
		presenter.init();			
	}
	
	public void initUI(){
		addStyleName("default-textfield");

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		panel.setContent(mainLayout);
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
        setContent(panel);
		setCaption("Add Price Template");
		center();
		setModal(true);
		
		VerticalLayout dataTypeLayout = new VerticalLayout();
		mainLayout.addComponent(dataTypeLayout);

		Label templateNameLabel=new Label("Template Name");
		dataTypeLayout.addComponent(templateNameLabel);
		
		templateName=new TextField();
		dataTypeLayout.addComponent(templateName);
		
		Label priceTypeLabel=new Label("Price Type");
		dataTypeLayout.addComponent(priceTypeLabel);
		priceTypeBox=new ComboBox();
		itemPriceTypeContainer=new BeanItemContainer<Item>(Item.class);
		priceTypeBox.setContainerDataSource(itemPriceTypeContainer);
		priceTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceTypeBox.setItemCaptionPropertyId("name");
		dataTypeLayout.addComponent(priceTypeBox);
		
		Label componentNameLabel=new Label("Component Name");
		dataTypeLayout.addComponent(componentNameLabel);
		componentNameBox=new ComboBox();
		priceComponentDetailContainer=new BeanItemContainer<PriceComponentDetail>(PriceComponentDetail.class);
		componentNameBox.setContainerDataSource(priceComponentDetailContainer);
		componentNameBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		componentNameBox.setItemCaptionPropertyId("componentName");
		dataTypeLayout.addComponent(componentNameBox);
		
		Label componentDetailLabel=new Label("Component Detail");
		dataTypeLayout.addComponent(componentDetailLabel);
		componentDetail=new TextField();
		componentDetail.setEnabled(false);
		add = new Button(FontAwesome.PLUS);
		CssLayout grouplayout = new CssLayout(componentDetail, add);
		grouplayout.setStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		dataTypeLayout.addComponent(grouplayout);
		
		Label uomTypeLabel=new Label("Uom Type");
		dataTypeLayout.addComponent(uomTypeLabel);
		uomTypeBox=new ComboBox();
		itemUomTypeContainer=new BeanItemContainer<Item>(Item.class);
		uomTypeBox.setContainerDataSource(itemUomTypeContainer);
		uomTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		uomTypeBox.setItemCaptionPropertyId("name");
		dataTypeLayout.addComponent(uomTypeBox);
		
		Label precisionLabel=new Label("Precision");
		dataTypeLayout.addComponent(precisionLabel);
		precision=new TextField();
		dataTypeLayout.addComponent(precision);
		
		submit=new Button("submit");
		submit.addStyleName("erp-btn erp-dark");
		dataTypeLayout.addComponent(submit);
	}
	
	public void initEvent(){
		submit.addClickListener(e->{
			PriceTemplate priceTemplate=presenter.getPriceTemplate();
			priceTemplate.setTemplateName(templateName.getValue());
			priceTemplate.setPriceType((Item) priceTypeBox.getValue());
			if(componentNameBox.getValue()!=null){
			PriceComponentDetail priceComponentDetail=(com.bpt.entity.PriceComponentDetail) componentNameBox.getValue();
			priceTemplate.setComponentName(priceComponentDetail.getComponentName());
			}
			priceTemplate.setComponentDetail(componentDetail.getValue());
			priceTemplate.setUomType((Item) uomTypeBox.getValue());
			if(precision.getValue()!=null&&precision.getValue()!=""){
			  if(isNumeric(precision.getValue()))
			    priceTemplate.setAccuracy(new Integer(precision.getValue()));
			  else{
			    showError("please input a integer in precision");
			    return;
			    }			  
			}
			presenter.submit();
		});
		
		priceTypeBox.addValueChangeListener(new ValueChangeListener() {
			
			@Override
			public void valueChange(ValueChangeEvent event) {
				Item item=(com.bpt.entity.Item) event.getProperty().getValue();	
				presenter.initpriceComponentDetail(item);
				
			}
		});
		
		add.addClickListener(e->{
			CreatePriceFormulaWindowImpl window = context.getBean(CreatePriceFormulaWindowImpl.class);
			window.getExpression(componentDetail);
			UI.getCurrent().addWindow(window);

		});
	}
	
	@Override
	public void setPriceList(List<Item> itemList){
		itemPriceTypeContainer.removeAllItems();
		itemPriceTypeContainer.addAll(itemList);
	}
	
	@Override
	public void setUomTypeList(List<Item> itemList){
		itemUomTypeContainer.removeAllItems();
		itemUomTypeContainer.addAll(itemList);
	}
	
	@Override
	public void setPriceComponentDetailList(List<PriceComponentDetail> itemList){
		priceComponentDetailContainer.removeAllItems();
		priceComponentDetailContainer.addAll(itemList);
	}
	
	
	
	@Override
	public void setPriceTemplate(PriceTemplate priceTemplate){
		if(priceTemplate.getTemplateName()!=null)
		templateName.setValue(priceTemplate.getTemplateName());
		if(priceTemplate.getPriceType()!=null)
		priceTypeBox.setValue(priceTemplate.getPriceType());
		if(priceTemplate.getComponentName()!=null)
		componentNameBox.setValue(priceTemplate.getComponentName());
		if(priceTemplate.getComponentDetail()!=null)
		componentDetail.setValue(priceTemplate.getComponentDetail());
		if(priceTemplate.getUomType()!=null)
		uomTypeBox.setValue(priceTemplate.getUomType());
		if(priceTemplate.getAccuracy()!=null)
		precision.setValue(priceTemplate.getAccuracy().toString());
		
	}
	
	@Override
	public void showError(String info){
		 NotificationUtil.error(info);
	}
	
	public boolean isNumeric(String str){ 
		   Pattern pattern = Pattern.compile("[0-9]*"); 
		   Matcher isNum = pattern.matcher(str);
		   if( !isNum.matches() ){
		       return false; 
		   } 
		   return true; 
		}
	
	@Override
	public void submitAfter(){
		close();
		PriceTemplateManageView view=(PriceTemplateManageView) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}

    public void refreshPriceFormula(String formula){
    	componentDetail.setValue(formula);;
    }


}
