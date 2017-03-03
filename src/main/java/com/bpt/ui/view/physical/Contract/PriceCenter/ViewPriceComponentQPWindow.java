package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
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
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.MarketElement;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.MarketElementService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.Table.ColumnGenerator;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.core.Parameters;
import fr.expression4j.factory.ExpressionFactory;

@SuppressWarnings("serial")
public class ViewPriceComponentQPWindow extends Window {
	
	private Button close;
	
	private Label value;
	
	private ApplicationContext context;
	
	private Table QPtable;
	
	private BeanItemContainer<ResourcePriceQp> QPcontainer;
	
	private Table QPValuetable;
	
	private BeanItemContainer<MarketElement> QPValuecontainer;
	
	private PriceComponentService priceComponentService;
	
	private ResourcePriceQPService resourcePriceQPService;
	
	private ExpressionCalculateService expressionCalculateService;
	
	private MarketElementService marketElementService;
	
	public ViewPriceComponentQPWindow(@Autowired ApplicationContext context)  {  
		super(); // Set window caption			
		center();
		this.context = context;
		expressionCalculateService = context.getBean(ExpressionCalculateService.class);
		
		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);
		
		priceComponentService = context.getBean(PriceComponentService.class);
		
		marketElementService = context.getBean(MarketElementService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		QPtable = new Table();
		QPtable.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(QPtable);
		
		QPcontainer = new BeanItemContainer<ResourcePriceQp>(ResourcePriceQp.class);
		QPtable.setContainerDataSource(QPcontainer);
		
		QPtable.setCaption("QP Detail");
		
		QPtable.setColumnHeader("priceIndexName","Index Name");
		QPtable.setColumnHeader("periodType","QP Type");
		QPtable.setColumnHeader("referenceEvent","QP Event");
		QPtable.setColumnHeader("referenceEventDate","Event Date");
		QPtable.setColumnHeader("daysBefore","Before Days");
		QPtable.setColumnHeader("daysAfter","After Days");
		
		QPtable.addGeneratedColumn("periodType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ResourcePriceQp elementData = (ResourcePriceQp) itemId;
				return new Label(elementData.getPeriodTypeId().getName());
			}
		});
		
		QPtable.addGeneratedColumn("referenceEvent", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ResourcePriceQp elementData = (ResourcePriceQp) itemId;
				return new Label(elementData.getReferenceEventId().getEventName());
			}
		});
		
		QPtable.addGeneratedColumn("referenceEventDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ResourcePriceQp elementData = (ResourcePriceQp) itemId;
				return new Label(elementData.getReferenceEventId().getEventTime().toString());
			}
		});
		
		QPtable.addGeneratedColumn("daysBefore", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ResourcePriceQp elementData = (ResourcePriceQp) itemId;
				if(elementData.getDayBefore()!=null){
					return new Label(elementData.getDayBefore().toString());
				}else{
					return new Label();
				}
			}
		});
		
		QPtable.addGeneratedColumn("daysAfter", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ResourcePriceQp elementData = (ResourcePriceQp) itemId;
				if(elementData.getDayBefore()!=null){
					return new Label(elementData.getDayAfter().toString());
				}else{
					return new Label();
				}
			}
		});
		
		QPtable.setVisibleColumns("priceIndexName","periodType", "referenceEvent","referenceEventDate","daysBefore","daysAfter");
		QPtable.setPageLength(QPtable.getItemIds().size());
		
		QPValuetable = new Table();
		QPValuetable.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(QPValuetable);	
		
		QPValuecontainer = new BeanItemContainer<MarketElement>(MarketElement.class);
		QPValuetable.setContainerDataSource(QPValuecontainer);
		
		QPValuetable.setCaption("Index Value");
		
		QPValuetable.setColumnHeader("date","date");
		QPValuetable.setColumnHeader("value","value");
		
		QPValuetable.setVisibleColumns("date","value");
		QPValuetable.setPageLength(QPValuetable.getItemIds().size());
		
		value = new Label("Index Avg Value:");
		mainLayout.addComponent(value);	
		
		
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


	public void initData(ContractResourcePrice contractResourcePrice,String indexName,String Value){
		PriceIndex priceIndex = priceComponentService.findByComponentCode(indexName);
		Date startDay;
		Date endDay;
		ResourcePriceQp resourcePriceQp = resourcePriceQPService.findByContractResourcePriceAndPriceIndexName(contractResourcePrice, indexName);
		ContractShipmentEvent event = resourcePriceQp.getReferenceEventId();
		
		QPValuecontainer.removeAllItems();
		QPcontainer.removeAllItems();
		
		QPcontainer.addBean(resourcePriceQp);
		
		if(resourcePriceQp.getPeriodTypeId().getName().equals("Event Month")){
			Date eventDate = event.getEventTime();
	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	        gcLast.setTime(eventDate);
	        gcLast.add(Calendar.MONTH, 0);  
	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	        startDay = gcLast.getTime();
	        gcLast.add(Calendar.MONTH, 1);  
	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	        endDay = gcLast.getTime();
	        QPValuecontainer.addAll(marketElementService.findListByElementAndPeriod(priceIndex, startDay, endDay));
		}else if(resourcePriceQp.getPeriodTypeId().getName().equals("Event Month +1")){
			Date eventDate = event.getEventTime();
	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	        gcLast.setTime(eventDate);
	        gcLast.add(Calendar.MONTH, 1);  
	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	        startDay = gcLast.getTime();
	        gcLast.add(Calendar.MONTH, 2);  
	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	        endDay = gcLast.getTime();
	        QPValuecontainer.addAll(marketElementService.findListByElementAndPeriod(priceIndex, startDay, endDay));
		}else if(resourcePriceQp.getPeriodTypeId().getName().equals("Continue Period")){
			Date eventDate = event.getEventTime();
	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	        gcLast.setTime(eventDate);
	        gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore());  
	        startDay = gcLast.getTime();
	        gcLast.setTime(eventDate);
	        gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + resourcePriceQp.getDayAfter()+1);  
	        endDay = gcLast.getTime();
	        QPValuecontainer.addAll(marketElementService.findListByElementAndPeriod(priceIndex, startDay, endDay));
		}else if(resourcePriceQp.getPeriodTypeId().getName().equals("Uncontinue Period")){
			Date eventDate = event.getEventTime();
	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	        
	        gcLast.setTime(eventDate);
	        gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore());  
	        startDay = gcLast.getTime();
	        gcLast.setTime(eventDate);
	        gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE));  
	        endDay = gcLast.getTime();
	        QPValuecontainer.addAll(marketElementService.findListByElementAndPeriod(priceIndex, startDay, endDay));

	        
	        gcLast.setTime(eventDate);
	        gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) +1);  
	        startDay = gcLast.getTime();
	        gcLast.setTime(eventDate);
	        gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + resourcePriceQp.getDayAfter()+1);  
	        endDay = gcLast.getTime();
	        QPValuecontainer.addAll(marketElementService.findListByElementAndPeriod(priceIndex, startDay, endDay));
	        

		}
		QPtable.setPageLength(QPtable.getItemIds().size());
		QPValuetable.setPageLength(QPValuetable.getItemIds().size());
		value.setValue("Index Avg Value: "+Value);
	}
	
}
