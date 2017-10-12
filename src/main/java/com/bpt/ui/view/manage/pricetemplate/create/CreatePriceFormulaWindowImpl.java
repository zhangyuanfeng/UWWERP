package com.bpt.ui.view.manage.pricetemplate.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.PriceIndex;
import com.bpt.service.PriceIndexService;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreatePriceFormulaWindowImpl extends Window {
	
	private TextField newExpression;
	private PriceIndexService priceComponentService;

	private Label priceExpressionLabel;
	// 提交
	private Button submitButton;
	private TextField textField;
	
	public CreatePriceFormulaWindowImpl(@Autowired ApplicationContext context){
		super(); // Set window caption			
		center();
		
		priceComponentService = context.getBean(PriceIndexService.class);

		initUI();
		initEvent();
		
	}
	

	
	public void initUI(){

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-form");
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
		addElement.addStyleName("erp-txt-blue");
		elementLayout.addComponent(addElement);
		addElement.addClickListener(e -> {
			expressionAdd(((PriceIndex)elementNameBox.getValue()).getComponentCode());	
		});
		
		
		// 提交
		submitButton = new Button(StringConstants.SUBMIT);
		submitButton.addStyleName("erp-btn erp-dark");
		//submitButton.setWidth("100px");
		
		mainLayout.addComponents(submitButton);
		mainLayout.setComponentAlignment(submitButton, Alignment.MIDDLE_CENTER);
		
		setContent(mainLayout);
		setModal(true);


	}

	public void initEvent(){
		submitButton.addClickListener(e -> {
			submitButton.setEnabled(false);	
			textField.setValue(newExpression.getValue().replaceAll("\\s*", ""));			
			close();					
		});

	}
	
	public TextField getExpression(TextField textField){
		newExpression.setValue(textField.getValue());
		return this.textField = textField;
		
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


}
