package com.bpt.ui.view.physical.Contract.loi;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.Loi;
import com.bpt.service.LoiService;
import com.bpt.util.ERPPanel;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
@Component
@UIScope
public class LoiView extends CustomComponent {

	@Autowired
	private LoiService loiService;
	@Autowired
	private ApplicationContext context;
	private BeanItemContainer<Loi> container;
	private Contract contract;
	private ERPPanel panel;
	private Button addLoi;

	public void initData(Contract contract) {
		this.contract = contract;
		refresh();
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvetn();
	}

	private void initEvetn() {
		addLoi.addClickListener(e -> {
			AddLoiWindow window = context.getBean(AddLoiWindow.class);
			window.setWidth("1600");
			Loi loi = new Loi();
			loi.setContract(contract);
			window.initData(loi);
			UI.getCurrent().addWindow(window);
		});
	}

	private void initUI() {
		setCaption("LOI");
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);

		// 自定义容器
		panel = new ERPPanel();
		mainLayout.addComponent(panel);
		panel.setHeader("Contract Reference");

		// 按钮
		addLoi = new Button(StringConstants.New_LOI);
		panel.addHeaderBtns(addLoi);
		addLoi.addStyleName("erp-btn erp-primary");

		Table table = buildTable();
		panel.addBodyContent(table);

	}

	private Table buildTable() {
		// 表格
		Table table = new Table();

		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");

		container = new BeanItemContainer<Loi>(Loi.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("id", StringConstants.Id);
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("agent", StringConstants.Agent);
		table.setColumnHeader("deliver", StringConstants.Import_Deliver);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("remark", StringConstants.Remark);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("contractRef", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Loi loi = (Loi) itemId;
				if (loi.getContract() != null) {
					return new Label(loi.getContract().getContractId());
				}
				return new Label();
			}
		});

		table.addGeneratedColumn("agent", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Loi loi = (Loi) itemId;
				if (loi.getAgent() != null) {
					return new Label(loi.getAgent().getCompanyCode());
				}
				return new Label();
			}
		});
		table.addGeneratedColumn("deliver", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Loi loi = (Loi) itemId;
				if (loi.getDeliver() != null) {
					return new Label(loi.getDeliver().getCompanyCode());
				}
				return new Label();
			}
		});
		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Loi loi = (Loi) itemId;
				if (loi.getStatus() != null) {
					return new Label(loi.getStatus().getName());
				}
				return new Label();
			}
		});
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Loi loi = (Loi) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button("Edit");
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {
					AddLoiWindow window = context.getBean(AddLoiWindow.class);
					window.setWidth("1600");
					window.initData(loi);
					UI.getCurrent().addWindow(window);
				});

				Button BrowseBtn = new Button("Browse");
				BrowseBtn.setStyleName("link");
				BrowseBtn.addClickListener(e -> {
					BrowseLoiWindow window = context.getBean(BrowseLoiWindow.class);
					window.initData(loi);
					UI.getCurrent().addWindow(window);
				});
				operationLayout.addComponents(editButton, BrowseBtn);
				return operationLayout;
			}
		});

		table.setVisibleColumns("id", "contractRef", "agent", "deliver", "status", "remark", "action");
		return table;
	}

	public void refresh() {
		panel.setHeader("Contract Reference: " + contract.getContractId());
		container.removeAllItems();
		container.addAll(loiService.findByContract(this.contract));
	}

}
