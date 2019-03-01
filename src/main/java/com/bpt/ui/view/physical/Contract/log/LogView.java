package com.bpt.ui.view.physical.Contract.log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;
import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LogService;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@UIScope
public class LogView extends CustomComponent {

	@Autowired
	private HistoryService historyService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private LCResourceService lCResourceService;
	@Autowired
	private ContractPaymentService contractPaymentService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private LogService logService;

	private Contract contract;
	private BeanItemContainer<HistoricProcessInstanceImpl> container;

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setCaption("Log");
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);

		Table table = buildProcessInstanceTable();
		table.setSizeFull();
		mainLayout.addComponent(table);

	}

	private Table buildProcessInstanceTable() {
		// 表格
		Table table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");

		table.setColumnHeader("processInstanceId", StringConstants.PROCESS_INSTANCE_ID);
		table.setColumnHeader("processKey", StringConstants.PROCESS_KEY);
		table.setColumnHeader("userName", StringConstants.User_Name);
		table.setColumnHeader("startTime", StringConstants.START_TIME);
		table.setColumnHeader("endTime", StringConstants.END_TIME);
		table.setColumnHeader("action", StringConstants.ACTION);

		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		table.addGeneratedColumn("processInstanceId", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				HistoricProcessInstanceImpl historicProcessInstance = (HistoricProcessInstanceImpl) itemId;
				return new Label(historicProcessInstance.getId());
			}
		});

		table.addGeneratedColumn("processKey", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				HistoricProcessInstanceImpl historicProcessInstance = (HistoricProcessInstanceImpl) itemId;
				return new Label(historicProcessInstance.getProcessDefinitionKey());
			}
		});
		table.addGeneratedColumn("startTime", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				HistoricProcessInstanceImpl historicProcessInstance = (HistoricProcessInstanceImpl) itemId;
				return new Label(format.format(historicProcessInstance.getStartTime()));
			}
		});
		table.addGeneratedColumn("endTime", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				HistoricProcessInstanceImpl historicProcessInstance = (HistoricProcessInstanceImpl) itemId;
				if (historicProcessInstance.getEndTime() != null)
					return new Label(format.format(historicProcessInstance.getEndTime()));
				return new Label();
			}
		});
		table.addGeneratedColumn("userName", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				HistoricProcessInstanceImpl historicProcessInstance = (HistoricProcessInstanceImpl) itemId;				
				return new Label(historicProcessInstance.getUserName());
			}
		});
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				HistoricProcessInstanceImpl historicProcessInstance = (HistoricProcessInstanceImpl) itemId;
				Button browserBtn = new Button(StringConstants.Browse);
				browserBtn.addStyleName("link erp-txt-blue");
				browserBtn.addClickListener((e) -> {
					Window window = context.getBean(LogWindow.class, historicProcessInstance.getId());
					UI.getCurrent().addWindow(window);

				});
				return browserBtn;
			}
		});

		container = new BeanItemContainer<>(HistoricProcessInstanceImpl.class);
		table.setContainerDataSource(container);

		table.setVisibleColumns("processInstanceId", "processKey", "userName", "startTime", "endTime", "action");

		return table;
	}

	public void initData(Contract contract) {
		this.contract = contract;
		serachProcessInstance();
	}

	@SuppressWarnings("deprecation")
	private void serachProcessInstance() {
		List<HistoricProcessInstanceImpl> historicProcessInstances = new ArrayList<>();

		// 意向
		historicProcessInstances.addAll(logService.findByProcessDefinitionKeyAndEnventTypeAndEventId("IntentionConfirm",
				"Contract", contract.getId().toString()));

		// 合同
		historicProcessInstances.addAll(logService.findByProcessDefinitionKeyAndEnventTypeAndEventId("ContractConfirm",
				"Contract", contract.getId().toString()));
		
		historicProcessInstances.addAll(logService.findByProcessDefinitionKeyAndEnventTypeAndEventId(
				"RGLContractConfirm", "Contract", contract.getId().toString()));

		/*// 信用证
		List<Letterofcredit> lcs = lCResourceService.findLCByContract(contract);
		for (Letterofcredit lc : lcs) {
			historicProcessInstances.addAll(logService.findByProcessDefinitionKeyAndEnventTypeAndEventId("LCConfirm",
					"LC", lc.getId().toString()));
		}

		// 发票
		List<ContractInvoice> contractInvoiceList = contractInvoiceService.findByContract(contract);
		for (ContractInvoice invoice : contractInvoiceList) {
			// 1.ExportInvoiceConfirm
			historicProcessInstances.addAll(logService.findByProcessDefinitionKeyAndEnventTypeAndEventId(
					"ExportInvoiceConfirm", "Invoice", invoice.getId().toString()));

			// 2.FinalInvoiceConfirm
			historicProcessInstances.addAll(logService.findByProcessDefinitionKeyAndEnventTypeAndEventId(
					"FinalInvoiceConfirm", "Invoice", invoice.getId().toString()));

			// 3.LCInvoiceConfirm
			historicProcessInstances.addAll(logService.findByProcessDefinitionKeyAndEnventTypeAndEventId(
					"LCInvoiceConfirm", "Invoice", invoice.getId().toString()));
		}

		// 付款
		List<ContractPayment> contractPaymentList = contractPaymentService.findByContract(contract);
		for (ContractPayment payment : contractPaymentList) {
			historicProcessInstances.addAll(logService.findByProcessDefinitionKeyAndEnventTypeAndEventId(
					"PaymentConfirm", "Payment", payment.getId().toString()));
		}*/
	
		container.removeAllItems();
		container.addAll(historicProcessInstances);
	}

}
