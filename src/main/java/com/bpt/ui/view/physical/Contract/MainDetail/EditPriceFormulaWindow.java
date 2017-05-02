package com.bpt.ui.view.physical.Contract.MainDetail;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.PriceIndex;
import com.bpt.repository.PriceIndexRepository;
import com.bpt.service.ItemService;
import com.bpt.service.PriceComponentService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.DateField;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
public class EditPriceFormulaWindow extends Window  {
	public final static String ADD_TradePrice_VIEW = "addTradePrice";
	
	private PriceComponentService priceComponentService;
	
	private ItemService itemService;
	
	private Label priceExpressionLabel;
	
	private TextField newExpression;
	
	// 提交
	private Button submitButton;
	
	// 返回
	private Button back;
	
	private ApplicationContext context;
	
	private TextField PriceFormula;

	public EditPriceFormulaWindow(@Autowired ApplicationContext context,TextField PriceFormula) {
		super(); // Set window caption			
		center();
		
		this.PriceFormula = PriceFormula;
		this.context = context;
		priceComponentService = context.getBean(PriceComponentService.class);
		itemService =  context.getBean(ItemService.class);

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		
		priceExpressionLabel = new Label(StringConstants.Price_Formula);
		mainLayout.addComponent(priceExpressionLabel);
		
		newExpression = new TextField();
		newExpression.setWidth("60%");
		mainLayout.addComponent(newExpression);
		
        HorizontalLayout numLayout = new HorizontalLayout();
		
		mainLayout.addComponent(numLayout);
		
		for(int i=0;i<=9;i++){
			String  txt = new Integer(i).toString();
			Button num = new Button(txt);
			num.setWidth("10");
			num.addClickListener(e -> {
				expressionAdd(txt);	
			});
			numLayout.addComponent(num);
		}
		
		Button num = new Button(".");
		num.setWidth("10");
		num.addClickListener(e -> {
			expressionAdd(".");	
		});
		numLayout.addComponent(num);
		
		HorizontalLayout calLayout = new HorizontalLayout();
		
		mainLayout.addComponent(calLayout);
		
		Button add = new Button("+");
		add.setWidth("10");
		add.addClickListener(e -> {
			expressionAdd("+");	
		});
		calLayout.addComponent(add);
		
		Button minus = new Button("-");
		minus.setWidth("10");
		minus.addClickListener(e -> {
			expressionAdd("-");	
		});
		calLayout.addComponent(minus);
		
		Button time = new Button("*");
		time.setWidth("10");
		time.addClickListener(e -> {
			expressionAdd("*");	
		});
		calLayout.addComponent(time);
		
		Button div = new Button("/");
		div.setWidth("10");
		div.addClickListener(e -> {
			expressionAdd("/");	
		});
		calLayout.addComponent(div);
		
		Button left = new Button("(");
		left.setWidth("10");
		left.addClickListener(e -> {
			expressionAdd("(");	
		});
		calLayout.addComponent(left);
		
		Button right = new Button(")");
		right.setWidth("10");
		right.addClickListener(e -> {
			expressionAdd(")");	
		});
		calLayout.addComponent(right);
		
		Button round = new Button(StringConstants.Round);
		round.setWidth("10%");;
		round.addClickListener(e -> {
			expressionAdd("Round");	
		});
		calLayout.addComponent(round);
		
		Button max = new Button("Max");
		max.setWidth("10%");;
		max.addClickListener(e -> {
			expressionAdd("Max");	
		});
		calLayout.addComponent(max);
		
		Button comm = new Button(",");
		comm.addClickListener(e -> {
			expressionAdd(",");	
		});
		calLayout.addComponent(comm);
		
		HorizontalLayout elementLayout = new HorizontalLayout();
		
		mainLayout.addComponent(elementLayout);
		
		ComboBox elementNameBox = new ComboBox();
		elementLayout.addComponent(elementNameBox);

		BeanItemContainer<PriceIndex> elementName = new BeanItemContainer<PriceIndex>(PriceIndex.class);
		elementName.addAll(priceComponentService.findAll());
		elementNameBox.setContainerDataSource(elementName);
		elementNameBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		elementNameBox.setItemCaptionPropertyId("componentCode");
	
		
		Button addElement = new Button(StringConstants.ADD);
		elementLayout.addComponent(addElement);
		

		addElement.addClickListener(e -> {
			if (elementNameBox.getValue() != null)
				expressionAdd(((PriceIndex)elementNameBox.getValue()).getComponentCode());	
		});
				
		// 提交
		submitButton = new Button(StringConstants.SUBMIT);
		submitButton.addStyleName("erp-btn erp-dark");
		//submitButton.setWidth("100px");
		
		mainLayout.addComponents(submitButton);
		mainLayout.setComponentAlignment(submitButton, Alignment.MIDDLE_CENTER);
		
		submitButton.addClickListener(e -> {		
			submitButton.setEnabled(false);
			PriceFormula.setValue(newExpression.getValue());
			close();
		});
		
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}
	

	private void expressionAdd(String element){
		
		int i = newExpression.getCursorPosition();
		if(i >= 0){
			newExpression.setValue(newExpression.getValue().substring(0, newExpression.getCursorPosition())+element+
				newExpression.getValue().substring(newExpression.getCursorPosition(), newExpression.getValue().length()));
			newExpression.setCursorPosition(i+element.length());
		}else{
			newExpression.setValue(newExpression.getValue() + element);
			newExpression.setCursorPosition(newExpression.getValue().length());
		}
	}
	
	public void initValue(String formula){
		newExpression.setValue(formula);
	}

}
