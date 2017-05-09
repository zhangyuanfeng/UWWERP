package com.bpt.ui.view.physical.Contract.MainDetail;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.PriceIndex;
import com.bpt.service.ItemService;
import com.bpt.service.PriceIndexService;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class EditPriceFormulaWindow extends Window  {
	public final static String ADD_TradePrice_VIEW = "addTradePrice";
	
	private PriceIndexService priceComponentService;
	
	private ItemService itemService;
	
	private Label priceExpressionLabel;
	
	private TextField newExpression;
	
	private TextField searchText;
	private TabSheet tabSheet;
	private GridLayout grid;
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
		priceComponentService = context.getBean(PriceIndexService.class);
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
		
		VerticalLayout elementLayout = new VerticalLayout();
		mainLayout.addComponent(elementLayout);
		
		HorizontalLayout optionLayout = new HorizontalLayout();
		elementLayout.addComponent(optionLayout);
		
		searchText = new TextField();
		optionLayout.addComponent(searchText);
		searchText.addStyleName("erp-form-control");
		
		searchText.addValueChangeListener(e -> search());
		
		Button searchBtn = new Button(FontAwesome.SEARCH);
		optionLayout.addComponent(searchBtn);
		searchBtn.addStyleName("erp-input-addon");
		
		tabSheet = new TabSheet();
		elementLayout.addComponent(tabSheet);
		addStyleName("erp-tabs2");
		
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
	
	public void search() {
		List<PriceIndex> priceIndexList = 
				priceComponentService.findByComponentCodeExcludePhysics(searchText.getValue());
		buildTabSheet(priceIndexList);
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
		
		List<PriceIndex> priceIndexList = priceComponentService.findAllExcludePhysics();
		buildTabSheet(priceIndexList);
	}

	private void buildTabSheet(List<PriceIndex> priceIndexList) {
		tabSheet.removeAllComponents();
		
		if (ObjectUtils.isEmpty(priceIndexList)) {
			return ;
		}
		
		List<String> cList = new ArrayList<String>();
		Map<String, List<String>> map = new HashMap<String, List<String>>();
		for (PriceIndex element : priceIndexList) {
			String code = StringUtils.ObjectToString(element.getComponentCode());
			String c = code.substring(0, 1).toUpperCase();
			
			List<String> list = null;
			if (map.containsKey(c)) {
				list = map.get(c);
			}
			else {
				list = new ArrayList<String>();
				
				cList.add(c);
				map.put(c, list);
			}
			
			list.add(code);
		}
		
		if (ObjectUtils.isEmpty(cList)) {
			return ;
		}
		
		for (String c : cList) {
			List<String> list = map.get(c);
			if (ObjectUtils.isEmpty(list)) {
				continue ;
			}
			
			VerticalLayout layout = new VerticalLayout();
			layout.setHeight("100px");
			layout.addStyleName("erp-scrollable-y");
			layout.setCaption(c);
			
			GridLayout grid = new GridLayout(5, 1);
			layout.addComponent(grid);
			
			grid.setWidth("100%");
			grid.setSpacing(true);
			
			for (String code : list) {
				Button addElement = new Button(code);
				grid.addComponent(addElement);
				addElement.setStyleName("link");
				
				addElement.addClickListener(e -> {
					expressionAdd(code);	
				});
			}
			
			tabSheet.addTab(layout);
		}
	}
}
