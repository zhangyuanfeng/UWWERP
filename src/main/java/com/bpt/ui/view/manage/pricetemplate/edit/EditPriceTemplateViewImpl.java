package com.bpt.ui.view.manage.pricetemplate.edit;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;
import com.bpt.entity.PriceTemplate;
import com.bpt.service.PriceComponentDetailService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.pricetemplate.PriceTemplateManageView;
import com.bpt.ui.view.manage.pricetemplate.create.CreatePriceFormulaWindowImpl;
import com.bpt.util.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditPriceTemplateViewImpl.EDITPRICETEMPLATE_VIEW)
public class EditPriceTemplateViewImpl extends CustomComponent implements BaseView,EditPriceTemplateView{
	
	public final static String EDITPRICETEMPLATE_VIEW = "editPriceTemplateView";
	
	private EditPriceTemplatePresenter presenter;
	private TextField templateName;
	private ComboBox priceTypeBox;
	private BeanItemContainer<Item> itemPriceTypeContainer;
	private ComboBox componentNameBox;
	private BeanItemContainer<PriceComponentDetail> priceComponentDetailContainer;
	private TextField componentDetail;
	private ComboBox uomTypeBox;
	private BeanItemContainer<Item> itemUomTypeContainer;
	private TextField precision;
	private Button commit;
	private Button delete;
	private Button back;
	private Button add;
	private ApplicationContext context;
	
    @Autowired
	private PriceComponentDetailService priceComponentDetailService;
	
	public EditPriceTemplateViewImpl(@Autowired ApplicationContext context){
		this.context=context;
		initUI();
		initEvent();
		
		presenter=context.getBean(EditPriceTemplatePresenter.class,this);
		priceComponentDetailService=context.getBean(PriceComponentDetailService.class,this);
	}
	
	public void initUI(){
		setSizeFull();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		setCompositionRoot(mainLayout);
		
		ERPPanel panel = new ERPPanel();
		panel.setWidth("500");
		panel.setHeader("Detail");
		mainLayout.addComponent(panel);

		// 返回
		back = new Button(StringConstants.BACK);
		back.addStyleName("erp-btn erp-secondary");
		panel.addHeaderBtns(back);
		// 删除
		delete = new Button(StringConstants.DELETE);
		delete.addStyleName("erp-btn erp-danger");
		panel.addHeaderBtns(delete);
		// 提交
		commit=new Button(StringConstants.SUBMIT);
		commit.addStyleName("erp-btn erp-dark");
		panel.addHeaderBtns(commit);
		
		//form
		VerticalLayout formLayout = new VerticalLayout();
		formLayout.addStyleName("erp-form");
		panel.addBodyContent(formLayout);
		
		//
		HorizontalLayout templateNameLayout = new HorizontalLayout();
		templateNameLayout.addStyleName("erp-form-group");
		formLayout.addComponent(templateNameLayout);
		Label templateNameLabel=new Label(StringConstants.TEMPLATE_NAME);
		templateNameLabel.setWidth("130px");
		templateNameLabel.addStyleName("erp-form-label");
		templateNameLayout.addComponent(templateNameLabel);
		templateName=new TextField();
		templateName.addStyleName("erp-form-label");
		templateNameLayout.addComponent(templateName);

		//
		HorizontalLayout priceTypeLayout = new HorizontalLayout();
		priceTypeLayout.addStyleName("erp-form-group");
		formLayout.addComponent(priceTypeLayout);
		Label priceTypeLabel=new Label(StringConstants.PRICE_TYPE);
		priceTypeLabel.setWidth("130px");
		priceTypeLabel.addStyleName("erp-form-label");
		priceTypeLayout.addComponent(priceTypeLabel);
		priceTypeBox=new ComboBox();
		priceTypeBox.addStyleName("erp-form-control");
		itemPriceTypeContainer=new BeanItemContainer<Item>(Item.class);
		priceTypeBox.setContainerDataSource(itemPriceTypeContainer);
		priceTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceTypeBox.setItemCaptionPropertyId("name");
		priceTypeLayout.addComponent(priceTypeBox);
		
		//
		HorizontalLayout componentNameLayout = new HorizontalLayout();
		componentNameLayout.addStyleName("erp-form-group");
		formLayout.addComponent(componentNameLayout);
		Label componentNameLabel=new Label(StringConstants.COMPONENT_NAME);
		componentNameLabel.setWidth("130px");
		componentNameLabel.addStyleName("erp-form-label");
		componentNameLayout.addComponent(componentNameLabel);
		componentNameBox=new ComboBox();
		componentNameBox.addStyleName("erp-form-control");
		priceComponentDetailContainer=new BeanItemContainer<PriceComponentDetail>(PriceComponentDetail.class);
		componentNameBox.setContainerDataSource(priceComponentDetailContainer);
		componentNameBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		componentNameBox.setItemCaptionPropertyId("componentName");
		componentNameLayout.addComponent(componentNameBox);
		
		//
		HorizontalLayout componentDetailLayout = new HorizontalLayout();
		componentDetailLayout.addStyleName("erp-form-group");
		formLayout.addComponent(componentDetailLayout);
		Label componentDetailLabel=new Label(StringConstants.COMPONENT_DETAIL);
		componentDetailLabel.setWidth("130px");
		componentDetailLabel.addStyleName("erp-form-label");
		componentDetailLayout.addComponent(componentDetailLabel);
		componentDetail=new TextField();
		componentDetail.addStyleName("erp-form-control");
		componentDetail.setEnabled(false);
		add = new Button(FontAwesome.PLUS);
		add.addStyleName("erp-input-addon");
		CssLayout grouplayout = new CssLayout(componentDetail, add);
		grouplayout.setWidth("240px");
		grouplayout.addStyleName("erp-input-group");
		componentDetailLayout.addComponent(grouplayout);
		
		//
		HorizontalLayout uomTypeLayout = new HorizontalLayout();
		uomTypeLayout.addStyleName("erp-form-group");
		formLayout.addComponent(uomTypeLayout);
		Label uomTypeLabel=new Label(StringConstants.UOM_TYPE);
		uomTypeLabel.setWidth("130px");
		uomTypeLabel.addStyleName("erp-form-label");
		uomTypeLayout.addComponent(uomTypeLabel);
		uomTypeBox=new ComboBox();
		uomTypeBox.addStyleName("erp-form-control");
		itemUomTypeContainer=new BeanItemContainer<Item>(Item.class);
		uomTypeBox.setContainerDataSource(itemUomTypeContainer);
		uomTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		uomTypeBox.setItemCaptionPropertyId("name");
		uomTypeLayout.addComponent(uomTypeBox);
		
		//
		HorizontalLayout precisionLayout = new HorizontalLayout();
		precisionLayout.addStyleName("erp-form-group");
		formLayout.addComponent(precisionLayout);
		Label precisionLabel=new Label(StringConstants.PRECISION);
		precisionLabel.setWidth("130px");
		precisionLabel.addStyleName("erp-form-label");
		precisionLayout.addComponent(precisionLabel);
		precision=new TextField();
		precision.addStyleName("erp-form-control");
		precisionLayout.addComponent(precision);

		

	}
	
	public void initEvent(){
		commit.addClickListener(e->{
			PriceTemplate priceTemplate=presenter.getPriceTemplate();
			priceTemplate.setTemplateName(templateName.getValue());
			priceTemplate.setPriceType((Item) priceTypeBox.getValue());
			if(componentNameBox.getValue()!=null){
			PriceComponentDetail priceComponentDetail=(com.bpt.entity.PriceComponentDetail) componentNameBox.getValue();
			priceTemplate.setComponentName(priceComponentDetail.getComponentName());
			}
			priceTemplate.setComponentDetail(componentDetail.getValue());
			priceTemplate.setUomType((Item) uomTypeBox.getValue());
			if(precision.getValue()!=null&&!precision.getValue().equals("")){
			  if(isNumeric(precision.getValue()))
			    priceTemplate.setAccuracy(new Integer(precision.getValue()));
			  else{
			    NotificationUtil.error("please input a integer in precision");
			    return;
			    }			  
			}
			presenter.commit();

		});
		
		back.addClickListener(e->back());
		
		delete.addClickListener(e->{
			UI.getCurrent().addWindow(buildDeletePriceTemplateMessageBox());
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
	public MessageBox buildDeletePriceTemplateMessageBox(){
		// Price删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e ->{
			box.close();
			// 删除
			presenter.delete();
		});
		box.setNoBtnEvent(e->{box.close();});
		return box;
	}
	@Override
	public void enter(ViewChangeEvent event) {
		
	}
	
	@Override
	public void initId(Integer id){
		presenter.init(id);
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
		if(priceTemplate.getComponentName()!=null){
		  componentNameBox.setValue(priceComponentDetailService.
				  findByComponentNameAndType(priceTemplate.getComponentName(),priceTemplate.getPriceType()));
		}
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
    public void back(){
		NotificationUtil.success("Success!");
    	UI.getCurrent().getNavigator().navigateTo(PriceTemplateManageView.PRICETEMPLATE_MANAGE_VIEW);
    	PriceTemplateManageView view=(PriceTemplateManageView) UI.getCurrent().getNavigator().getCurrentView();
    	view.refresh();    	
    }

	@Override
	public String getPathName() {
		return "Price Template details";
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return EDITPRICETEMPLATE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PriceTemplateManageView.PRICETEMPLATE_MANAGE_VIEW;
	}

}
