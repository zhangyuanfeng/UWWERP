package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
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
import com.bpt.entity.Ladingbill;
import com.bpt.entity.MarketElement;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ItemService;
import com.bpt.service.MarketElementService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.constant.SysConst;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.core.Parameters;
import fr.expression4j.factory.ExpressionFactory;
import fr.expression4j.factory.NumberFactory;

@SuppressWarnings("serial")
public class ViewPriceComponentQPWindow extends Window {
	
	private Button close;
	
	private Label value;
	
	private ApplicationContext context;
	
	private Table QPtable;
	
	private BeanItemContainer<ResourcePriceQp> QPcontainer;
	
	private Table QPValuetable;
	
	private BeanItemContainer<MarketElement> QPValuecontainer;
	
	private PriceIndexService priceComponentService;
	
	private ResourcePriceQPService resourcePriceQPService;
	
	private ExpressionCalculateService expressionCalculateService;
	
	private MarketElementService marketElementService;
	
	private ContractShipmentEventService contractShipmentEventService;
	
	private ItemService itemService;
	
	private BillLadingService billLadingService;
	
	public ViewPriceComponentQPWindow(@Autowired ApplicationContext context)  {  
		super(); // Set window caption			
		center();
		this.context = context;
		expressionCalculateService = context.getBean(ExpressionCalculateService.class);
		
		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);
		
		priceComponentService = context.getBean(PriceIndexService.class);
		
		marketElementService = context.getBean(MarketElementService.class);
		
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		
		itemService = context.getBean(ItemService.class);
		
		billLadingService = context.getBean(BillLadingService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		QPtable = new Table();
		QPtable.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(QPtable);
		
		QPcontainer = new BeanItemContainer<ResourcePriceQp>(ResourcePriceQp.class);
		QPtable.setContainerDataSource(QPcontainer);
		
		QPtable.setCaption(StringConstants.QP_Detail);
		
		QPtable.setColumnHeader("priceIndexName",StringConstants.Index_Name);
		QPtable.setColumnHeader("periodType",StringConstants.QP_Type);
		QPtable.setColumnHeader("referenceEvent",StringConstants.QP_Event);
		QPtable.setColumnHeader("referenceEventDate",StringConstants.Event_Date);
		QPtable.setColumnHeader("daysBefore",StringConstants.Before_Days);
		QPtable.setColumnHeader("daysAfter",StringConstants.After_Days);
		QPtable.setColumnHeader("dateStart", StringConstants.Start_Date);
		QPtable.setColumnHeader("dateEnd", StringConstants.End_Date);
		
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
				if(elementData.getReferenceEventId()!=null)
					return new Label(elementData.getReferenceEventId().getName());
				else return new Label();
			}
		});
		
		
		
		QPtable.addGeneratedColumn("referenceEventDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ResourcePriceQp elementData = (ResourcePriceQp) itemId;
				if(elementData.getReferenceEventId()!=null){
					if(getEventDate(elementData)!=null) {
						return new Label(getEventDate(elementData).toString());
					}else {
						return new Label();
					}
				}else{
					return new Label();
				}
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
		
		QPtable.addGeneratedColumn("dateStart", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ResourcePriceQp elementData = (ResourcePriceQp) itemId;
				if(elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_Month){
					Date eventDate = getEventDate(elementData);
	    	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	    	        gcLast.setTime(eventDate);
	    	        gcLast.add(Calendar.MONTH, 0);  
	    	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	    	        Date startDay = gcLast.getTime();
					return new Label(startDay.toString());
				}else if(elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus1){
					Date eventDate = getEventDate(elementData);
	    	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	    	        gcLast.setTime(eventDate);
	    	        gcLast.add(Calendar.MONTH, 1);  
	    	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	    	        Date startDay = gcLast.getTime();
					return new Label(startDay.toString());
				}else if(elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Period || elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period){
	    			Date eventDate = getEventDate(elementData);
	    	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	    	        gcLast.setTime(eventDate);
	    	        gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - elementData.getDayBefore());  
	    	        Date startDay = gcLast.getTime();
					return new Label(startDay.toString());
				}else if(elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Date_Range){
					if(elementData.getStartDay()!=null)
						return new Label(elementData.getStartDay().toString());
				}else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus2) {
					Date eventDate = getEventDate(elementData);
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 2);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					Date startDay = gcLast.getTime();
					return new Label(startDay.toString());
				} else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus3) {
					Date eventDate = getEventDate(elementData);
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 3);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					Date startDay = gcLast.getTime();
					return new Label(startDay.toString());
				} else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus4) {
					Date eventDate = getEventDate(elementData);
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 4);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					Date startDay = gcLast.getTime();
					return new Label(startDay.toString());
				}else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
					Date eventDate = getEventDate(elementData);
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - elementData.getDayBefore());
					Date startDay = gcLast.getTime();
					return new Label(startDay.toString());
				}else{
					return new Label();
				}
					
					
				return new Label();
				
			}
		});
		
		QPtable.addGeneratedColumn("dateEnd", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ResourcePriceQp elementData = (ResourcePriceQp) itemId;
				Date endDay = new Date();
				if(elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_Month){
					Date eventDate = getEventDate(elementData);
	    	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	    	        gcLast.setTime(eventDate);
	    	        gcLast.add(Calendar.MONTH, 1);  
	    	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	    	        gcLast.add(Calendar.DAY_OF_MONTH, -1);
	    	        endDay = gcLast.getTime();
					return new Label(endDay.toString());
				}else if(elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus1){
					Date eventDate = getEventDate(elementData);
	    	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	    	        gcLast.setTime(eventDate);
	    	        gcLast.add(Calendar.MONTH, 2);  
	    	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	    	        gcLast.add(Calendar.DAY_OF_MONTH, -1);
	    	        endDay = gcLast.getTime();
					return new Label(endDay.toString());
				}else if(elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Period || elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period){
	    			Date eventDate = getEventDate(elementData);
	    	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	    	        gcLast.setTime(eventDate);
	    	        gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + elementData.getDayAfter());  
	    	        endDay = gcLast.getTime();
					return new Label(endDay.toString());
				}else if(elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Date_Range){
					if(elementData.getStartDay()!=null)
						return new Label(elementData.getEndDay().toString());
				}else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus2) {
					Date eventDate = getEventDate(elementData);
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 3);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					Date startDay = gcLast.getTime();
					return new Label(startDay.toString());
				} else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus3) {
					Date eventDate = getEventDate(elementData);
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 4);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					Date startDay = gcLast.getTime();
					return new Label(startDay.toString());
				} else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus4) {
					Date eventDate = getEventDate(elementData);
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 5);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					Date startDay = gcLast.getTime();
					return new Label(startDay.toString());
				}else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
					Date eventDate = getEventDate(elementData);
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - elementData.getDayBefore());
					Date startDay = gcLast.getTime();
					return new Label(startDay.toString());
				}else{
					return new Label();
				}
					
				return new Label();
				
			}
		});
		
		QPtable.addGeneratedColumn("daysAfter", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ResourcePriceQp elementData = (ResourcePriceQp) itemId;
				if(elementData.getDayAfter()!=null){
					return new Label(elementData.getDayAfter().toString());
				}else{
					return new Label();
				}
			}
		});
		
		QPtable.setVisibleColumns("priceIndexName","periodType", "referenceEvent","referenceEventDate","daysBefore","daysAfter","dateStart","dateEnd");
		QPtable.setPageLength(QPtable.getItemIds().size());
		
		QPValuetable = new Table();
		QPValuetable.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(QPValuetable);	
		
		QPValuecontainer = new BeanItemContainer<MarketElement>(MarketElement.class);
		QPValuetable.setContainerDataSource(QPValuecontainer);
		
		QPValuetable.setCaption(StringConstants.Index_Value);
		
		QPValuetable.setColumnHeader("date","date");
		QPValuetable.setColumnHeader("value","value");
		

		QPValuetable.addGeneratedColumn("value", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				MarketElement element = (MarketElement) itemId;
				
				if(element.getElement().getPrecision()!=null)
					return element.getValue().setScale(element.getElement().getPrecision(),BigDecimal.ROUND_HALF_UP);
				else
					return element.getValue();
			}
		});
		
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
		Date startDay = new Date(); ;
		Date endDay = new Date();;
		ResourcePriceQp resourcePriceQp = resourcePriceQPService.findByContractResourcePriceAndPriceIndexName(contractResourcePrice, indexName);
	
		QPValuecontainer.removeAllItems();
		QPcontainer.removeAllItems();
		
		QPcontainer.addBean(resourcePriceQp);
		
		BigDecimal dataValue = new BigDecimal("0");

		if(resourcePriceQp.getPeriodTypeId()==null){
			return;
		}
		
		if(resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_Month){
			Date eventDate = getEventDate(resourcePriceQp);
			if(eventDate == null){
				return;
			}
	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	        gcLast.setTime(eventDate);
	        gcLast.add(Calendar.MONTH, 0);  
	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	        startDay = gcLast.getTime();
	        gcLast.add(Calendar.MONTH, 1);  
	        gcLast.add(Calendar.DATE, -1);  
	        endDay = gcLast.getTime();
	        QPValuecontainer.addAll(marketElementService.findListByElementAndPeriod(priceIndex, startDay, endDay));
	        dataValue = marketElementService.findByElementAndPeriod(priceIndex, startDay, endDay);
		}else if(resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus1){
			Date eventDate = getEventDate(resourcePriceQp);
			if(eventDate == null){
				return;
			}
	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	        gcLast.setTime(eventDate);
	        gcLast.add(Calendar.MONTH, 1);  
	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	        startDay = gcLast.getTime();
	        gcLast.add(Calendar.MONTH, 1);  
	        gcLast.add(Calendar.DATE, -1);  
	        endDay = gcLast.getTime();
	        QPValuecontainer.addAll(marketElementService.findListByElementAndPeriod(priceIndex, startDay, endDay));
	        dataValue = marketElementService.findByElementAndPeriod(priceIndex, startDay, endDay);
		}else if(resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus2){
			Date eventDate = getEventDate(resourcePriceQp);
			if(eventDate == null){
				return;
			}
	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	        gcLast.setTime(eventDate);
	        gcLast.add(Calendar.MONTH, 2);  
	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	        startDay = gcLast.getTime();
	        gcLast.add(Calendar.MONTH, 1);  
	        gcLast.add(Calendar.DATE, -1);  
	        endDay = gcLast.getTime();
	        QPValuecontainer.addAll(marketElementService.findListByElementAndPeriod(priceIndex, startDay, endDay));
	        dataValue = marketElementService.findByElementAndPeriod(priceIndex, startDay, endDay);
		}else if(resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus3){
			Date eventDate = getEventDate(resourcePriceQp);
			if(eventDate == null){
				return;
			}
	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	        gcLast.setTime(eventDate);
	        gcLast.add(Calendar.MONTH, 3);  
	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	        startDay = gcLast.getTime();
	        gcLast.add(Calendar.MONTH, 1);  
	        gcLast.add(Calendar.DATE, -1);  
	        endDay = gcLast.getTime();
	        QPValuecontainer.addAll(marketElementService.findListByElementAndPeriod(priceIndex, startDay, endDay));
	        dataValue = marketElementService.findByElementAndPeriod(priceIndex, startDay, endDay);
		}else if(resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus4){
			Date eventDate = getEventDate(resourcePriceQp);
			if(eventDate == null){
				return;
			}
	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	        gcLast.setTime(eventDate);
	        gcLast.add(Calendar.MONTH, 4);  
	        gcLast.set(Calendar.DAY_OF_MONTH, 1);
	        startDay = gcLast.getTime();
	        gcLast.add(Calendar.MONTH, 1);  
	        gcLast.add(Calendar.DATE, -1);  
	        endDay = gcLast.getTime();
	        QPValuecontainer.addAll(marketElementService.findListByElementAndPeriod(priceIndex, startDay, endDay));
	        dataValue = marketElementService.findByElementAndPeriod(priceIndex, startDay, endDay);
		}else if(resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Period || resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period){
			Date eventDate = getEventDate(resourcePriceQp);
			if(eventDate == null){
				return;
			}
	        GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
	        gcLast.setTime(eventDate);
	        gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore());  
	        startDay = gcLast.getTime();
	        gcLast.setTime(eventDate);
	        gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + resourcePriceQp.getDayAfter());  
	        endDay = gcLast.getTime();
	        List<MarketElement> elementList = marketElementService.findListByElementAndPeriod(priceIndex, startDay, endDay);
	        if(resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period){
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	        	elementList.remove(marketElementService.findByDateAndAlement(sdf.format(eventDate),priceIndex));
	        }
	        QPValuecontainer.addAll(elementList);
	        
			BigDecimal sum = new BigDecimal("0");
			for (MarketElement b : elementList) {
				if(b.getValue()!=null)
					sum = sum.add(b.getValue());
			}
			dataValue = sum.divide(new BigDecimal(elementList.size()), SysConst.DEFAULT_SCALE, RoundingMode.HALF_UP);
			
		}else if(resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Date_Range){
			if(resourcePriceQp.getStartDay()!=null)
				startDay = resourcePriceQp.getStartDay() ;
			if(resourcePriceQp.getEndDay()!=null)
				endDay = resourcePriceQp.getEndDay() ;
			 QPValuecontainer.addAll(marketElementService.findListByElementAndPeriod(priceIndex, startDay, endDay));
		     dataValue = marketElementService.findByElementAndPeriod(priceIndex, startDay, endDay);
		}else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Index||resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Index) {
			Date eventDate = getEventDate(resourcePriceQp);
			if(eventDate == null){
				return;
			}
			GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
			gcLast.setTime(eventDate);
			gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + 1);
			
			List<MarketElement> elementLists = new Vector();
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			elementLists.addAll(marketElementService.findByElementAndBeforeIndex(priceIndex.getId(), sdf.format(eventDate), resourcePriceQp.getDayBefore()));
			elementLists.addAll(marketElementService.findByElementAndAfterIndex(priceIndex.getId(), sdf.format(gcLast.getTime()), resourcePriceQp.getDayAfter()));
			if(resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Index){
				elementLists.add(marketElementService.findByDateAndAlement(sdf.format(eventDate),priceIndex));
			}
			QPValuecontainer.addAll(elementLists);		
			
			BigDecimal sum = new BigDecimal("0");
			for (MarketElement b : elementLists) {
				if(b.getValue()!=null)
					sum = sum.add(b.getValue());
			}
			dataValue = sum.divide(new BigDecimal(elementLists.size()), SysConst.DEFAULT_SCALE, RoundingMode.HALF_UP);
			
		}else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
			Date eventDate = resourcePriceQp.getContractResourcePrice().getContractResource().getLaycanStartDate();
			if(eventDate == null){
				return;
			}
			GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
			gcLast.setTime(eventDate);
			gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore() + 1);

			List<MarketElement> elementLists = new Vector();
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			elementLists.addAll(marketElementService.findByElementAndBeforeIndex(priceIndex.getId(),
					sdf.format(gcLast.getTime()), 1));			
			QPValuecontainer.addAll(elementLists);
			
			BigDecimal sum = new BigDecimal("0");
			for (MarketElement b : elementLists) {
				if(b.getValue()!=null)
					sum = sum.add(b.getValue());
			}
			dataValue = sum.divide(new BigDecimal(elementLists.size()), SysConst.DEFAULT_SCALE, RoundingMode.HALF_UP);
		}
		
		QPtable.setPageLength(QPtable.getItemIds().size());
		QPValuetable.setPageLength(QPValuetable.getItemIds().size());
		value.setValue("Index Avg Value: "+ dataValue );
	}
	
	private Date getEventDate(ResourcePriceQp elementData){
		List<ContractShipmentEvent>  contractShipmentEvent = new Vector();
		Date LabelValue = new Date();
		
		if(elementData.getReferenceEventId()!=null) {
			
			if(elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Settlement_date) {
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndEventId(elementData.getContractResourcePrice().getContractResource(), 
						itemService.findById(ItemConstants.ITEM_Settlement_event_date));
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				}else{
					LabelValue = null;
				}
			}
			
			if(elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Load_Port_Nor_date){
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
							elementData.getContractResourcePrice().getContractResource(), itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
				if(contractShipmentEvent.size()>0){
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				}else{
					contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
							elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(), itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
					if(contractShipmentEvent.size()>0){	
						LabelValue = contractShipmentEvent.get(0).getEventTime();
					}else{
						LabelValue = null;
					}
				}
			}
			
			if(elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Discharge_Port_Nor_date){
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource(), itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
				if(contractShipmentEvent.size()>0){
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				}else{
					contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(), itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
					if(contractShipmentEvent.size()>0){	
						LabelValue = contractShipmentEvent.get(0).getEventTime();
					}else{
						LabelValue = null;
					}
				}
			}
			if(elementData.getReferenceEventId().getId() == ItemConstants.ITEM_BL_date){
				List<Ladingbill> bl = billLadingService.findByResource(elementData.getContractResourcePrice().getContractResource());
				if(bl.size() > 0){
					LabelValue = bl.get(0).getIssueDate();
				}
			}
		}
		
		if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
			LabelValue = elementData.getContractResourcePrice().getContractResource().getLaycanStartDate();
		}
		
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(LabelValue);
		// 时
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		// 分
		calendar.set(Calendar.MINUTE, 0);
		// 秒
		calendar.set(Calendar.SECOND, 0);
		// 毫秒
		calendar.set(Calendar.MILLISECOND, 0);
		
		LabelValue = calendar.getTime();
		
		return LabelValue;
	}
}
