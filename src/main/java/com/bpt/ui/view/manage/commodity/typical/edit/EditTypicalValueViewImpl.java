package com.bpt.ui.view.manage.commodity.typical.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceComponent;
import com.bpt.ui.view.manage.commodity.CommodityManageView;
import com.bpt.util.NumberUtils;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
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
public abstract class EditTypicalValueViewImpl extends CustomComponent implements View, EditTypicalValueView {
	public final static String EDIT_TYPICALVALUE_VIEW = "editTypicalValueViewImpl";

	private EditTypicalValuePresenter presenter;

	private ComboBox commodityComboBox;
	private BeanItemContainer<Commodity> commodityContainer;
	private ComboBox priceComponentComboBox;
	private BeanItemContainer<PriceComponent> priceComponentContainer;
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
		submit.addClickListener(e -> {
			if (commodityComboBox.getValue() == null) {
				showInfo("数据类型不能为空");
				return;
			}
			
			if (priceComponentComboBox.getValue() == null) {
				showInfo("名称不能为空");
				return;
			}
			
			double value = NumberUtils.parseDouble(standardValue.getValue());
			if (value == 0D) {
				showInfo("名称不能为空");
				return;
			}

			CommodityTypicalValue typicalValue = presenter.getTypicalValue();
			
			typicalValue.setCommodity((Commodity) commodityComboBox.getValue());
			typicalValue.setPriceComponent((PriceComponent) priceComponentComboBox.getValue());
			typicalValue.setStandardValue(Double.valueOf(value));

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

		back = new Button("返回");
		operation.addComponent(back);
		operation.setComponentAlignment(back, Alignment.MIDDLE_LEFT);
		delete = new Button("删除");
		operation.addComponent(delete);
		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);

		VerticalLayout commodityLayout = new VerticalLayout();
		mainLayout.addComponent(commodityLayout);
		Label commodityLabel = new Label("数据类型");
		commodityLayout.addComponent(commodityLabel);
		commodityComboBox = new ComboBox();
		commodityContainer = new BeanItemContainer<Commodity>(Commodity.class);
		commodityComboBox.setContainerDataSource(commodityContainer);
		commodityComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		commodityComboBox.setItemCaptionPropertyId("name");
		commodityLayout.addComponent(commodityComboBox);
		
		VerticalLayout priceComponentLayout = new VerticalLayout();
		mainLayout.addComponent(priceComponentLayout);
		Label priceComponentLabel = new Label("数据类型");
		priceComponentLayout.addComponent(priceComponentLabel);
		commodityComboBox = new ComboBox();
		priceComponentContainer = new BeanItemContainer<PriceComponent>(PriceComponent.class);
		commodityComboBox.setContainerDataSource(commodityContainer);
		commodityComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		commodityComboBox.setItemCaptionPropertyId("name");
		priceComponentLayout.addComponent(commodityComboBox);

		VerticalLayout standardValueLayout = new VerticalLayout();
		mainLayout.addComponent(standardValueLayout);
		Label descriptionLabel = new Label("描述");
		standardValueLayout.addComponent(descriptionLabel);
		standardValue = new TextField();
		standardValueLayout.addComponent(standardValue);
		
		// 留白
		standardValueLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		submit = new Button("提交");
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
	public void initPriceComponent(List<PriceComponent> priceComponentList) {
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

}
