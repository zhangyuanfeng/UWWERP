package com.bpt.ui.view.manage.price.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.price.PriceManageView;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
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
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditPriceViewImpl.EDITPRICE_VIEW)
public class EditPriceViewImpl extends CustomComponent implements BaseView , EditPriceView{
	
	public final static String EDITPRICE_VIEW = "editPriceView";
	private Button delete;
	private Button back;
	private ComboBox componentTypeBox;
	private BeanItemContainer<Item> componentTypeContainer;
	private TextField componentName;
	private TextField componentDetail;
	private Button submit;
	private EditPricePresenter presenter;
	
	public EditPriceViewImpl(@Autowired ApplicationContext context){
		initUI();
		initEvent();
		presenter=context.getBean(EditPricePresenter.class,this);			
	}
	
	private void initUI(){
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
		
		Label componentType=new Label("Component Type");
		mainLayout.addComponent(componentType);
		componentTypeBox=new ComboBox();
		componentTypeContainer=new BeanItemContainer<Item>(Item.class);
		componentTypeBox.setContainerDataSource(componentTypeContainer);
		componentTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		componentTypeBox.setItemCaptionPropertyId("name");
		mainLayout.addComponent(componentTypeBox);

		Label componentNameLabel=new Label("Component Name");
		componentName =new TextField();
		mainLayout.addComponent(componentNameLabel);
		mainLayout.addComponent(componentName);

		Label componentDetailLabel=new Label("Component Detail");
		mainLayout.addComponent(componentDetailLabel);
		componentDetail =new TextField();
		mainLayout.addComponent(componentDetail);
		
		mainLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));
		
		submit=new Button("submit");
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);

		setSizeFull();
		setCompositionRoot(panel);

	}
	
	private void initEvent(){
		// 返回
		back.addClickListener(e -> {
			back();
		});

		submit.addClickListener(e->{
			if(componentTypeBox.getValue()==null){
				Notification.show("componentType cannot be null");
				return;
			}
			
			if(componentName.getValue().isEmpty()){
				Notification.show("componentName cannot be null");
				return;
			}
			
			PriceComponentDetail priceComponentDetail=presenter.getPriceComponentDetail();
			priceComponentDetail.setComponentType((Item) componentTypeBox.getValue());
			priceComponentDetail.setComponentName(componentName.getValue());
			priceComponentDetail.setComponentDetail(componentDetail.getValue());
			presenter.submit();
		});
		
		// 删除
		delete.addClickListener(e -> {
			presenter.delete();
		});

	}

	@Override
	public void showError(String info) {
		Notification.show(info);
		
	}

	@Override
	public void init(Integer id) {
		presenter.init(id);
		
	}

	@Override
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(PriceManageView.PRICE_MANAGE_VIEW);
		PriceManageView priceManageView =(PriceManageView) UI.getCurrent().getNavigator().getCurrentView();
		priceManageView.refresh();
	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setPriceComponentDetail(PriceComponentDetail priceComponentDetail) {
		if(priceComponentDetail.getComponentType()!=null)
		componentTypeBox.setValue(priceComponentDetail.getComponentType());
		if(priceComponentDetail.getComponentName()!=null)
		componentName.setValue(priceComponentDetail.getComponentName());
		if(priceComponentDetail.getComponentDetail()!=null)
		componentDetail.setValue(priceComponentDetail.getComponentDetail());

		
	}

	@Override
	public void setItemList(List<Item> ItemList) {
		componentTypeContainer.removeAllItems();
		componentTypeContainer.addAll(ItemList);

		
	}

	@Override
	public String getPathName() {
		return "Price details";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.MONEY;
	}

	@Override
	public String getViewName() {
		return EDITPRICE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PriceManageView.PRICE_MANAGE_VIEW;
	}


}
