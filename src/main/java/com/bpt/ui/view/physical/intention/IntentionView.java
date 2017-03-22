package com.bpt.ui.view.physical.intention;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.intention.detail.IntentionDetailAddView;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.Table;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = IntentionView.INTENTION_VIEW)
public class IntentionView extends CustomComponent implements BaseView {

	public final static String INTENTION_VIEW = "IntentionView";

	private BeanItemContainer<Contract> container;
	private ContractService contractService;
	private Button addIntention;
	private MenuBar status;
	private ContractStatusService contractStatusService;

	public IntentionView(@Autowired ApplicationContext context) {

		contractService = context.getBean(ContractService.class);
		contractStatusService = context.getBean(ContractStatusService.class);

		initUI();
		initEvent();

	}

	public void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 选项
		MenuBar menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		Table table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1.0f);

		// 添加
		addIntention = new Button("New Offer");
		addIntention.setIcon(FontAwesome.PLUS);
		addIntention.addStyleName("erp-btn erp-primary erp-pull-right");
		barlayout.addComponent(addIntention);

		setSizeFull();
		setCompositionRoot(mainLayout);

	}

	private Table buildTable() {
		container = new BeanItemContainer<Contract>(Contract.class);

		Table table = new Table();
		table.setSelectable(true);
		table.setContainerDataSource(container);
		table.addStyleName("erp-table erp-table-striped");

		table.setColumnHeader("contractRef", "Ref #");
		table.setColumnHeader("status", "Status");
		table.setColumnHeader("role", "Buy/Sell");
		table.setColumnHeader("counterparty", "CounterParty");
		table.setColumnHeader("trader", "Trader");
		table.setColumnHeader("operatorUser", "OperatorUser");

		table.addGeneratedColumn("contractRef", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract contract = (Contract) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button(contract.getContractId());
				editButton.addStyleName("link erp-txt-blue");
				editButton.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
					IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contract);
				});
				operationLayout.addComponents(editButton);
				return operationLayout;
			}
		});

		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				if (elementData.getStatusId() != null)
					return new Label(elementData.getStatusId().getStatusName());
				return null;
			}
		});

		table.addGeneratedColumn("role", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				String roleName = "";
				if(elementData.getRoleId().getName().equals("Buyer")){
					roleName="Buy";
				}else if(elementData.getRoleId().getName().equals("Seller")){
					roleName="Sell";
				}
				return new Label(roleName);
			}
		});

		table.addGeneratedColumn("counterparty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				if (elementData.getCounterpartyId() != null)
					return new Label(elementData.getCounterpartyId().getCompanyCode());
				return null;
			}
		});

		table.addGeneratedColumn("trader", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				if (elementData.getTraderId() != null)
					return new Label(elementData.getTraderId().getUserid());
				return null;
			}
		});
		table.addGeneratedColumn("operatorUser", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				User user = elementData.getOperationUserId();
				if (user != null)
					return new Label(user.getLastname() + user.getFirstname());
				return null;
			}
		});
		table.setVisibleColumns("contractRef", "status", "role", "counterparty", "trader", "operatorUser");

		container.addAll(contractService.findByStatusId("Offer"));
		return table;
	}

	public void initEvent() {
		addIntention.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(IntentionDetailAddView.INTENTION_ADD);
		});

	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	public void refresh() {
		container.removeAllItems();
		container.addAll(contractService.findByStatusId("Offer"));
	}

	private MenuBar buildMenuBar() {

		status = new MenuBar();
		status.addStyleName("erp-menubar");
		List<ContractStatus> contractStatusList = contractStatusService.findStatusName("Offer");
		for (ContractStatus contractStatus : contractStatusList) {
			status.addItem(contractStatus.getStatusName(), new SearchCommand(contractStatus)).setCheckable(true);

		}
		return status;

	}

	class SearchCommand implements Command {

		private ContractStatus contractStatus;

		public SearchCommand(ContractStatus contractStatus) {
			this.contractStatus = contractStatus;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {

			for (MenuItem item : status.getItems()) {
				item.setChecked(false);
			}
			selectedItem.setChecked(true);
			container.removeAllItems();
			container.addAll(contractService.findByStatusId(contractStatus));
		}

	}

	@Override
	public String getPathName() {
		return "Offer Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return INTENTION_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

}
