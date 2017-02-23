package com.bpt.ui.view.physical.intention;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.intention.detail.IntentionDetailAddView;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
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
import com.vaadin.ui.themes.ValoTheme;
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
	
	public IntentionView(@Autowired ApplicationContext context){
		
		contractService = context.getBean(ContractService.class);
		contractStatusService=context.getBean(ContractStatusService.class);
		
		initUI();
		initEvent();
		
	}
	
	public void initUI(){
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		//工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);
		
		//选项
		MenuBar menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

		//表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout,1f);
		
		//数据表
		Table table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1.0f);
		
		//添加
		addIntention = new Button("New Intention");
		addIntention.setIcon(FontAwesome.PLUS);
		addIntention.addStyleName("erp-btn erp-primary erp-pull-right");
		barlayout.addComponent(addIntention);

		setSizeFull();
		setCompositionRoot(mainLayout);

	}
	
	private Table buildTable() {

		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		
		container = new BeanItemContainer<Contract>(Contract.class);
		table.setContainerDataSource(container);

		// Allow selecting items from the table.
		table.setSelectable(true);

		table.setColumnHeader("contractRef", "Ref #");
		table.setColumnHeader("status", "Status");
		table.setColumnHeader("role", "Role");
		table.setColumnHeader("counterparty", "CounterParty");
		table.setColumnHeader("trader", "Trader");

		table.addGeneratedColumn("contractRef", new ColumnGenerator() { // or
																		// instead
																		// of
																		// "Action"
																		// you
																		// can
																		// add
																		// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract contract = (Contract) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button(contract.getContractId());

				editButton.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
					IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contract);
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
				return operationLayout;
			}
		});

		table.addGeneratedColumn("status", new ColumnGenerator() { // or instead
																	// of
																	// "Action"
																	// you can
																	// add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				if (elementData.getStatusId() != null) {
					return new Label(elementData.getStatusId().getStatusName());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("role", new ColumnGenerator() { // or instead
																	// of
																	// "Action"
																	// you can
																	// add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getRoleId().getName());
			}
		});

		table.addGeneratedColumn("counterparty", new ColumnGenerator() { // or
																			// instead
																			// of
																			// "Action"
																			// you
																			// can
																			// add
																			// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				if (elementData.getCounterpartyId() != null) {
					return new Label(elementData.getCounterpartyId().getCompanyCode());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("trader", new ColumnGenerator() { // or instead
																	// of
																	// "Action"
																	// you can
																	// add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				if (elementData.getTraderId() != null) {
					return new Label(elementData.getTraderId().getUserid());
				} else
					return new Label();
			}
		});

		table.setVisibleColumns("contractRef", "status", "role", "counterparty", "trader");

		container.addAll(contractService.findByStatusId("Offer"));
		return table;
	}

	
	public void initEvent(){
		addIntention.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(IntentionDetailAddView.INTENTION_ADD);
			IntentionDetailAddView view = (IntentionDetailAddView) UI.getCurrent().getNavigator().getCurrentView();
			view.buildInfo();
			view.buildBtn();				

		});

	}

	@Override
	public void enter(ViewChangeEvent event) {
		
	}

	
	public void refresh(){
		container.removeAllItems();
		container.addAll(contractService.findByStatusId("Offer"));
	}
	
	private MenuBar buildMenuBar() {

		status = new MenuBar();
		status.addStyleName("erp-menubar");
		List<ContractStatus> contractStatusList = contractStatusService.findStatusName("Intention");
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
		return "Intention Book";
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
