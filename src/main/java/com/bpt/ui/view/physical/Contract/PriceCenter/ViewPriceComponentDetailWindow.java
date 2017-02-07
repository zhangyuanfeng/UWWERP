package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.util.Iterator;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.PriceIndex;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.PriceComponentService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.core.Parameters;
import fr.expression4j.factory.ExpressionFactory;

@SuppressWarnings("serial")
public class ViewPriceComponentDetailWindow extends Window {
	
	private Button close;
	
	private ContractCostService contractCostService;
	
	private ApplicationContext context;
	
	private Table table;
	
	private PriceComponentService priceComponentService;
	
	private ExpressionCalculateService expressionCalculateService;
	
	public ViewPriceComponentDetailWindow(@Autowired ApplicationContext context)  {  
		super(); // Set window caption			
		center();
		this.context = context;
		expressionCalculateService = context.getBean(ExpressionCalculateService.class);
		
		priceComponentService = context.getBean(PriceComponentService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		table = new Table();
		mainLayout.addComponent(table);	
		
		close = new Button("Close");
		close.addClickListener(e->{
			close();	
		});
		
		mainLayout.addComponent(close);
		mainLayout.setComponentAlignment(close, Alignment.MIDDLE_CENTER);
		
		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}


	public void initData(ContractResourcePrice contractResourcePrice,String ParameterPeriod){
		int j = 1;
			
		table.setColumnHeader("IndexName","Index Name");
		table.setColumnHeader("IndexType","Index Type");
		table.setColumnHeader("IndexValue","Index Value");
		table.setColumnHeader("Detail","Detail");
		
		table.addContainerProperty("IndexName", Label.class, null);
		table.addContainerProperty("IndexType", Label.class,  null);
		table.addContainerProperty("IndexValue",Label.class,  null);
		table.addContainerProperty("Detail", Button.class, null);
		
		table.setVisibleColumns("IndexName","IndexType","IndexValue","Detail");
		
		String userexpression = contractResourcePrice.getComponentDetail();
		
		StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/"); 
		
		Vector elements = new Vector();
		while( st.hasMoreElements() ){
		    String element = st.nextToken().trim();
		    if(!element.equals("Round")){
		    	Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?"); 		    	
		    	if(!pattern.matcher(element).matches()){
		    		elements.addElement(element);
		    	}
		    }
		}

		for(int i = 0;i<elements.size();i++){
			String element = (String) elements.get(i);
			PriceIndex priceIndex = priceComponentService.findByComponentCode(element);
			
			Label IndexNameLabel = new Label(priceIndex.getComponentCode());
			Label IndexTypeLabel = new Label(priceIndex.getComponentType().getName());
			
			MathematicalElement value = expressionCalculateService.getValue(contractResourcePrice,ParameterPeriod,elements.get(i).toString());
		
			Label IndexValueLabel = new Label(new Double(value.getRealValue()).toString());
			
			Button detail = new Button("Detail");
			
			Object[] linesTypical = new Object[4] ;
			linesTypical[0] = IndexNameLabel;
			linesTypical[1] = IndexTypeLabel;
			linesTypical[2] = IndexValueLabel;
			linesTypical[3] = detail;
			
			detail.addClickListener(e->{
				ViewPriceComponentQPWindow viewPriceComponentQPWindow = new ViewPriceComponentQPWindow(context);
				viewPriceComponentQPWindow.setWidth("700");
				viewPriceComponentQPWindow.initData(contractResourcePrice,priceIndex.getComponentCode(),new Double(value.getRealValue()).toString());
				UI.getCurrent().addWindow(viewPriceComponentQPWindow);
			});
			
			
    		table.addItem(linesTypical , new Integer(j));
    		j++;
		}
		table.setPageLength(table.getItemIds().size());
	}
	
}
