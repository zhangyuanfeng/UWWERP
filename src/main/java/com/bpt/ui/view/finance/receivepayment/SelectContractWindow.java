package com.bpt.ui.view.finance.receivepayment;

import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.service.LCResourceService;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.Table.ColumnGenerator;
import com.bpt.entity.LcResourceMapping;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectContractWindow extends Window {

	private TextField condictionText;
	private Button searchBtn;
	private Table table;
	private BeanItemContainer<Contract> contractContainer;
	@Autowired
	private LCResourceService lcResourceService;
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
		setWidth("760px");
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
		searchBtn.addStyleName("erp-btn erp-primary");
		horLayout.addComponents(condictionText, searchBtn);

		table = new Table();
		contractContainer = new BeanItemContainer<Contract>(Contract.class);
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("contractId", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("counterpartyId", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("contractTypeId", StringConstants.Contract_Type);
		table.setColumnHeader("currencyId", StringConstants.CURRENCY);
		table.setColumnHeader("operationUserId", StringConstants.OPERATION_USER);
		table.setColumnHeader("action", StringConstants.ACTION);
		table.setContainerDataSource(contractContainer);
		table.setPageLength(3);

		table.addGeneratedColumn("contractId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getContractId());

			}
		});
		table.addGeneratedColumn("counterpartyId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getCounterpartyId().getCompanyName());

			}
		});
		table.addGeneratedColumn("contractTypeId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getContractTypeId().getName());

			}
		});

		table.addGeneratedColumn("currencyId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getCurrencyId() == null ? "" : elementData.getCurrencyId().getName());
			}
		});

		table.addGeneratedColumn("operationUserId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getOperationUserId().getLastname()
						+ elementData.getOperationUserId().getFirstname());

			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract contract = (Contract) itemId;
				Button select = new Button("Select");
				select.addStyleName("link");
				select.addClickListener(e -> {
					selectContractAfter.selectAfter(contract);
					close();
				});
				return select;

			}
		});

		table.setWidth("90%");
		table.setVisibleColumns("contractId", "counterpartyId", "contractTypeId", "currencyId", "operationUserId",
				"action");
		mainLayout.addComponent(table);

		setContent(panel);

	}

	public void initEvent() {
		searchBtn.addClickListener(e -> {
			if(condictionText.getValue().equals("")){
				NotificationUtil.error("Please input a Lc. Ref");
				return;
			}
			
			contractContainer.removeAllItems();
			List<LcResourceMapping> lcResourceMappingList = lcResourceService.findByLc(condictionText.getValue());
			for (LcResourceMapping lcResourceMapping : lcResourceMappingList) {
				contractContainer.addItem(lcResourceMapping.getResource().getContract());
			}
		});

	}

}
