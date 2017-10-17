package com.bpt.ui.view.physical.Contract.postcontract;

import java.text.SimpleDateFormat;
import java.util.Date;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.ContractresourceService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectCommodityWindow extends Window{
	
	private Label Commodity;

	private Label Barnd;;

	private Table table;
	
	private TextField textField;

	private BeanItemContainer<Contractresource> container;

	
	@Autowired
	private ContractresourceService contractresourceService;
	
	@PostConstruct
	public void init(){
		initUI();

	}

	public void initUI(){
			center();

			Panel panel = new Panel();
			VerticalLayout mainLayout = new VerticalLayout();
			mainLayout.setSpacing(true);
			mainLayout.setMargin(true);

			Commodity = new Label(StringConstants.COMMODITY);
			mainLayout.addComponent(Commodity);
			Barnd = new Label("Brand:");
			mainLayout.addComponent(Barnd);

			table = new Table();
			table.addStyleName("erp-table erp-table-striped");
			container = new BeanItemContainer<Contractresource>(Contractresource.class);
			table.setContainerDataSource(container);

			table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
			table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
			table.setColumnHeader("loadPeriod", StringConstants.Laycan_Period);
			table.setColumnHeader("unloadDate", StringConstants.Latest_Arrival_Date);
			table.setColumnHeader("quantity", StringConstants.Qty);
			table.setColumnHeader("balQty", StringConstants.BAL_Qty);
			table.setColumnHeader("action", StringConstants.ACTION);

			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

			table.addGeneratedColumn("counterParty", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					Contractresource elementData = (Contractresource) itemId;
					if (elementData.getContract().getCounterpartyId() != null) {
						return new Label(elementData.getContract().getCounterpartyId().getCompanyCode());
					} else
						return new Label();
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
					   	getTextField().setValue(elementData.getResourceRef());						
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

			mainLayout.addComponent(table);

			panel.setContent(mainLayout);
			setContent(panel);
			setModal(true);
	}
	
	public  TextField setTextField(TextField textField){
		return this.textField=textField;
		
	}
	
	public TextField getTextField(){
		return textField;
		
	}
	
	public void inint(Commodity commodity) {
		Item Role = new Item();
		Role.setId(ItemConstants.ITEM_BUYER);
		container.addAll(contractresourceService.findActiveCounterPartyResource(Role, commodity,getCurrentUser()));
		Commodity.setValue("Commodity: " + commodity.getGroup().getName());
		Barnd.setValue("Brand: " + commodity.getName());
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
	public void initEvent(){
		
	}
}
