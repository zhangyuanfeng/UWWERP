package com.bpt.ui.view.physical.Contract.MainDetail;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.repository.ContractStatusRepository;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class EditCounterpartyResourceWindow extends Window {
	public final static String ADD_TradePrice_VIEW = "addTradePrice";

	private ContractresourceService contractresourceService;

	private ContractStatusService contractStatusService;
	
	private BLResourceMappingService blResourceMappingService;
	
	private Label Commodity;

	private Label Barnd;;

	private Table table;

	private BeanItemContainer<Contractresource> container;

	public EditCounterpartyResourceWindow(@Autowired ApplicationContext context) {
		super();
		center();
		setModal(true);
		setWidth("1300");
		setHeight("800");
		
		contractresourceService = context.getBean(ContractresourceService.class);	
		contractStatusService = context.getBean(ContractStatusService.class);
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();			
		setContent(mainLayout);
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		Commodity = new Label(StringConstants.COMMODITY);
		mainLayout.addComponent(Commodity);
		Barnd = new Label(StringConstants.Brand);
		mainLayout.addComponent(Barnd);

		table = new Table();
		table.setSizeFull();
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);
		table.addStyleName("erp-table erp-table-striped");
		container = new BeanItemContainer<Contractresource>(Contractresource.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("loadPeriod", StringConstants.Laycan_Period);
		table.setColumnHeader("unloadDate", StringConstants.Latest_Arrival_Date);
		table.setColumnHeader("quantity", StringConstants.Qty);
		table.setColumnHeader("balQty", StringConstants.BAL_Quantity);
		table.setColumnHeader("action", StringConstants.ACTION);

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		List<ContractStatus> activeStatusList = new ArrayList<>();
		activeStatusList.addAll(contractStatusService.findByActiveResourceFlag("1"));
		activeStatusList.addAll(contractStatusService.findByActiveResourceFlag("2"));

		table.addGeneratedColumn("counterParty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contractresource elementData = (Contractresource) itemId;
				if (elementData.getContract().getCounterpartyId() != null) {
					return new Label(elementData.getContract().getCounterpartyId().getCompanyName());
				} else
					return new Label();
			}
		});
		
		table.addGeneratedColumn("quantity", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contractresource elementData = (Contractresource) itemId;
				BigDecimal importBLQty =  blResourceMappingService.getLoadTotalQty(elementData);
				if(importBLQty==null||importBLQty.compareTo(new BigDecimal("0"))<=0){
					importBLQty = elementData.getQuantity();
				}
				
				return new Label(importBLQty.toString());

			}
		});
		
		table.addGeneratedColumn("balQty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contractresource elementData = (Contractresource) itemId;
				BigDecimal importBLQty =  blResourceMappingService.getLoadTotalQty(elementData);
				if(importBLQty==null||importBLQty.compareTo(new BigDecimal("0"))<=0){
					importBLQty = elementData.getQuantity();
				}
				
				List<Contractresource> exportresoucreList =  contractresourceService.findByCounterpartyActiveResourceId(elementData.getId(),activeStatusList);
				
				BigDecimal exportTotalQty =  new BigDecimal("0");
				for(Contractresource exportItem:exportresoucreList){
					BigDecimal exportQty =  blResourceMappingService.getLoadTotalQty(exportItem);
					if(exportQty==null||exportQty.compareTo(new BigDecimal("0"))<=0){
						exportTotalQty = exportTotalQty.add(exportItem.getQuantity());
					}else{
						exportTotalQty = exportTotalQty.add(exportQty);
					}	
				}
				
				return new Label(importBLQty.subtract(exportTotalQty).toString());

			}
		});

		table.addGeneratedColumn("loadPeriod", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contractresource elementData = (Contractresource) itemId;
				Date startload = elementData.getLaycanStartDate();
				Date endLoad = elementData.getLaycanEndDate();
				StringBuffer buffer = new StringBuffer();
				buffer.append(startload == null ? "" : sdf.format(startload));
				buffer.append(" - ");
				buffer.append(endLoad == null ? "" : sdf.format(endLoad));
				return new Label(buffer.toString());
			}
		});

		table.addGeneratedColumn("unloadDate", new ColumnGenerator() {
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contractresource elementData = (Contractresource) itemId;
				Date startunload = elementData.getLatestArrivalPeriodDate();
				return new Label(startunload == null ? null : sdf.format(startunload));
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contractresource elementData = (Contractresource) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button("Select");

				editButton.addClickListener(e -> {
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.getMainSheet().getAddShipPartyWindow().getCounterpartyResourceValue()
							.setValue(elementData.getResourceRef());
					close();
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
				return operationLayout;
			}
		});

		table.setPageLength(table.getItemIds().size());
		table.setVisibleColumns("resourceRef", "counterParty", "loadPeriod", "unloadDate", "quantity", "balQty",
				"action");

		
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
	public void inint(Commodity commodity) {
		Item Role = new Item();
		Role.setId(ItemConstants.ITEM_BUYER);
		container.addAll(contractresourceService.findActiveCounterPartyResource(Role, commodity,getCurrentUser()));
		Commodity.setValue("Commodity: " + commodity.getGroup().getName());
		Barnd.setValue("Brand: " + commodity.getName());
	}
}
