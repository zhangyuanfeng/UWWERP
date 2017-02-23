package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.ItemService;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

public class ApprovePriceViewWindow  extends Window{
	
	private ApplicationContext context;
	
	private Label PriceDetailLayer;
	
	private OptionGroup costType;
	
	private ItemService itemService;
	
	
	public ApprovePriceViewWindow(@Autowired ApplicationContext context)  {  
		super(); // Set window caption			
		center();
		this.context = context;
		
		itemService = context.getBean(ItemService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		PriceDetailLayer = new Label("");
		mainLayout.addComponent(PriceDetailLayer);
		mainLayout.setComponentAlignment(PriceDetailLayer, Alignment.BOTTOM_CENTER);
		
		HorizontalLayout actionLayout = new HorizontalLayout();
		mainLayout.addComponent(actionLayout);
		
		
		OptionGroup costType = new OptionGroup();
		actionLayout.addComponent(costType);
		costType.addItem("Add a new cost");
		costType.addItem("Modify exist cost");
		costType.addStyleName("vertical");
		
		VerticalLayout newCost = new VerticalLayout();
		actionLayout.addComponent(newCost);
		
		ComboBox costTypeValue = new ComboBox();
		ItemGroup CommodityValueGroup = new ItemGroup();
		CommodityValueGroup.setId(ItemConstants.GROUP_COMODITY_COST_TYPE);
		List<Item> CommodityValueList = itemService.findByItemGroup(CommodityValueGroup);
		BeanItemContainer<Item> CommodityValueContainer = new BeanItemContainer<Item>(Item.class);
		CommodityValueContainer.addAll(CommodityValueList);
		costTypeValue.setContainerDataSource(CommodityValueContainer);
		costTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		costTypeValue.setItemCaptionPropertyId("name");
		costTypeValue.setNullSelectionAllowed(false);
		
		newCost.addComponent(costTypeValue);
		
		ComboBox costTypeValue2 = new ComboBox();
		costTypeValue2.setContainerDataSource(CommodityValueContainer);
		costTypeValue2.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		costTypeValue2.setItemCaptionPropertyId("name");
		costTypeValue2.setNullSelectionAllowed(false);
		
		newCost.addComponent(costTypeValue2);
		
		Button apply = new Button("Apply");
		apply.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(apply);
		mainLayout.setComponentAlignment(apply, Alignment.MIDDLE_CENTER);
		
		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}
}
