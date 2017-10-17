package com.bpt.ui.view.finance.receivepayment;

import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.LCResourceService;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.User;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectContractWindow extends Window {

	private TextField condictionText;
	private Button searchBtn;
	private TextField condictionResourceText;
	private Button searchResourceBtn;
	private Table table;
	private BeanItemContainer<LcResourceMapping> contractContainer;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	private SelectContractAfter selectContractAfter;

	public SelectContractWindow(SelectContractAfter selectContractAfter) {
		this.selectContractAfter = selectContractAfter;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	public void initUI() {
		setWidth("1500px");
		center();
		setModal(true);
		setCaption(StringConstants.Select_contract);
		Panel panel = new Panel();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		HorizontalLayout horLayout = new HorizontalLayout();
		horLayout.setSpacing(true);
		mainLayout.addComponent(horLayout);

		condictionText = new TextField();
		condictionText.addStyleName("erp-form-control");
		searchBtn = new Button(StringConstants.Search);
		searchBtn.setCaption("By L/C No");
		searchBtn.addStyleName("erp-btn erp-primary");
		horLayout.addComponents(condictionText, searchBtn);
		
		condictionResourceText = new TextField();
		condictionResourceText.addStyleName("erp-form-control");
		searchResourceBtn = new Button(StringConstants.Search);
		searchResourceBtn.setCaption("By Resource No");
		searchResourceBtn.addStyleName("erp-btn erp-primary");
		horLayout.addComponents(condictionResourceText, searchResourceBtn);

		table = new Table();
		contractContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("contractId", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("resourceId", StringConstants.RESOURCE_REF);
		table.setColumnHeader("vessel", StringConstants.Vessel);
		table.setColumnHeader("counterpartyId", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("lc", StringConstants.LC_No);
		table.setColumnHeader("operationUserId", StringConstants.OPERATION_USER);
		table.setColumnHeader("action", StringConstants.ACTION);
		table.setContainerDataSource(contractContainer);
		table.setPageLength(3);

		table.addGeneratedColumn("contractId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(elementData.getResource().getContract().getContractId());

			}
		});
		
		table.addGeneratedColumn("resourceId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				if(elementData.getResource().getCounterpartyResource() != null)
					return new Label(elementData.getResource().getCounterpartyResource().getResourceRef());
				else
					return new Label("");
			}
		});
		
		table.addGeneratedColumn("vessel", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				Item shipEvent = new Item();
				shipEvent.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
				List<ContractShipmentEvent> eventList = contractShipmentEventService.findByContractresourceAndEventId(elementData.getResource().getCounterpartyResource(), shipEvent);
				if(eventList.size() > 0 && eventList.get(0).getVessel()!=null){
					return new Label(eventList.get(0).getVessel().getName());
				}else{
					return new Label("");
				}

			}
		});

		table.addGeneratedColumn("lc", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(elementData.getLetterofcredit().getLcReference());
			}
		});

		table.addGeneratedColumn("counterpartyId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				Company counterparty = elementData.getResource().getContract().getCounterpartyId();
				return new Label(counterparty.getCompanyCode());

			}
		});

		table.addGeneratedColumn("operationUserId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				User operator = elementData.getResource().getContract().getOperationUserId();
				return new Label(operator.getLastname() + " "+ operator.getFirstname());

			}
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				Button select = new Button("Select");
				select.addStyleName("link");
				select.addClickListener(e -> {
					selectContractAfter.selectAfter(elementData);
					close();
				});
				return select;

			}
		});

		table.setWidth("90%");
		table.setVisibleColumns("contractId","resourceId", "counterpartyId", "vessel", "lc", "operationUserId",
				"action");
		mainLayout.addComponent(table);

		setContent(panel);

	}

	public void initEvent() {
		searchBtn.addClickListener(e -> {
			if(condictionText.getValue().equals("")){
				NotificationUtil.error("Please input a Lc. No");
				return;
			}
			
			contractContainer.removeAllItems();
			List<LcResourceMapping> lcResourceMappingList = lcResourceService.findByExportLc(condictionText.getValue());
			contractContainer.addAll(lcResourceMappingList);
		});
		
		searchResourceBtn.addClickListener(e -> {
			if(condictionResourceText.getValue().equals("")){
				NotificationUtil.error("Please input a Resource No");
				return;
			}
			
			contractContainer.removeAllItems();
			List<LcResourceMapping> lcResourceMappingList = lcResourceService.findByResource(condictionResourceText.getValue());
			contractContainer.addAll(lcResourceMappingList);
		});

	}

}
