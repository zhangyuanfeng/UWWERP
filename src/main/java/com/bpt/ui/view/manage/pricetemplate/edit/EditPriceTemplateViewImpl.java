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
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.pricetemplate.PriceTemplateManageView;
import com.bpt.ui.view.manage.pricetemplate.create.CreatePriceFormulaWindowImpl;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.themes.ValoTheme;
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
		addStyleName("default-textfield");
		
		Panel panel = new Panel();
		panel.setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		HorizontalLayout operation = new HorizontalLayout();
		mainLayout.addComponent(operation);
		operation.setWidth("220px");

		back = new Button(StringConstants.BACK);
		operation.addComponent(back);
		operation.setComponentAlignment(back, Alignment.MIDDLE_LEFT);
		delete = new Button(StringConstants.DELETE);
		operation.addComponent(delete);
		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);

		Label templateNameLabel=new Label("Template Name");
		mainLayout.addComponent(templateNameLabel);
		
		templateName=new TextField();
		mainLayout.addComponent(templateName);

		Label priceTypeLabel=new Label("Price Type");
		mainLayout.addComponent(priceTypeLabel);
		priceTypeBox=new ComboBox();
		itemPriceTypeContainer=new BeanItemContainer<Item>(Item.class);
		priceTypeBox.setContainerDataSource(itemPriceTypeContainer);
		priceTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceTypeBox.setItemCaptionPropertyId("name");
		mainLayout.addComponent(priceTypeBox);
		
		Label componentNameLabel=new Label("Component Name");
		mainLayout.addComponent(componentNameLabel);
		componentNameBox=new ComboBox();
		priceComponentDetailContainer=new BeanItemContainer<PriceComponentDetail>(PriceComponentDetail.class);
		componentNameBox.setContainerDataSource(priceComponentDetailContainer);
		componentNameBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		componentNameBox.setItemCaptionPropertyId("componentName");
		mainLayout.addComponent(componentNameBox);
		
		Label componentDetailLabel=new Label("Component Detail");
		mainLayout.addComponent(componentDetailLabel);
		componentDetail=new TextField();
		componentDetail.setEnabled(false);
		add = new Button(FontAwesome.PLUS);
		CssLayout grouplayout = new CssLayout(componentDetail, add);
		grouplayout.setStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		mainLayout.addComponent(grouplayout);
		
		Label uomTypeLabel=new Label("Uom Type");
		mainLayout.addComponent(uomTypeLabel);
		uomTypeBox=new ComboBox();
		itemUomTypeContainer=new BeanItemContainer<Item>(Item.class);
		uomTypeBox.setContainerDataSource(itemUomTypeContainer);
		uomTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		uomTypeBox.setItemCaptionPropertyId("name");
		mainLayout.addComponent(uomTypeBox);
		
		Label precisionLabel=new Label("Precision");
		mainLayout.addComponent(precisionLabel);
		precision=new TextField();
		mainLayout.addComponent(precision);

		commit=new Button("commit");
		mainLayout.addComponent(commit);
		
		setSizeFull();
		setCompositionRoot(panel);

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
			presenter.delete();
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
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
		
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
