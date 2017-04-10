package com.bpt.ui.view.physical.Contract.amendcontract;

/*
 * 展示 old contract 类型的contract
 * 
 */

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.service.ContractService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@SpringView(name = AmendContractView.AMENDCONTRACT_VIEW)
public class AmendContractView extends CustomComponent implements BaseView{
	
	public final static String AMENDCONTRACT_VIEW = "amendContractView";
	private Button addBtn;

	
	private BeanItemContainer<Contract>  contractContrainer;
	
	@Autowired
	private ContractService  contractService;
	@Autowired
	private ApplicationContext context;
	
	@PostConstruct
	public void init(){
		initUI();
		initEvent();
	}

	public void initUI(){
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		HorizontalLayout btnLayout=new HorizontalLayout();
		btnLayout.setWidth("100%");
		addBtn=new Button(StringConstants.ADD_AMEND_CONTRACT);
		addBtn.addStyleName("erp-btn erp-primary ");
		btnLayout.addComponent(addBtn);
		btnLayout.setComponentAlignment(addBtn, Alignment.MIDDLE_RIGHT);
		mainLayout.addComponent(btnLayout);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);
		
		// 数据表
		VerticalLayout table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1.0f);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}
	
	private VerticalLayout buildTable() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);		
        Table table=new Table();   
        table.setWidth("100%");
        table.addStyleName("erp-table erp-table-striped");
     	ContractStatus contractStatus=new ContractStatus();
	    contractStatus.setId(ItemConstants.CONTRACT_STATUS_OLDDRAFT);
        List<Contract> contractList=contractService.findByStatusId(contractStatus);
		contractContrainer=new BeanItemContainer<Contract>(Contract.class);
		contractContrainer.addAll(contractList);
		table.setContainerDataSource(contractContrainer);
		table.setColumnHeader("contractId", "CTR No.");
		table.setColumnHeader("statusId", "Contract Status");
		table.setColumnHeader("roleId", "Contract Role");
		table.setColumnHeader("counterpartyId","Counter Party");
		table.setColumnHeader("currencyId","Currency");
		table.setColumnHeader("broker","Broker");
		table.setColumnHeader("operationUserId","Operation User");
		
		table.addGeneratedColumn("contractId", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contract=(Contract) itemId;
				Button button=new Button(contract.getContractId());
				button.addStyleName("link erp-txt-blue");				
				button.addClickListener(e->{
					UI.getCurrent().getNavigator().navigateTo(AmendContractDetailView.AMENDCONTRACTDETAIL_VIEW);
					AmendContractDetailView view =(AmendContractDetailView) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contract);
				});
				return button;
			}
		});
		
		table.addGeneratedColumn("statusId", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contract=(Contract) itemId;
				return new Label(contract.getStatusId().getStatusName());
			}
		});

		table.addGeneratedColumn("roleId", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contract=(Contract) itemId;
				return new Label(contract.getRoleId().getName());
			}
		});

		table.addGeneratedColumn("counterpartyId", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contract=(Contract) itemId;
				return new Label(contract.getCounterpartyId().getCompanyCode());
			}
		});

		table.addGeneratedColumn("currencyId", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contract=(Contract) itemId;
				if(contract.getCurrencyId()==null)
					return null;
				else
				   return new Label(contract.getCurrencyId().getName());
			}
		});
		
		table.addGeneratedColumn("operationUserId", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contract=(Contract) itemId;
				return new Label(contract.getOperationUserId().getUserid());
			}
		});
		
		table.addGeneratedColumn("broker", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contract=(Contract) itemId;
				if(contract.getBroker()==null)
					return null;
				else
				    return new Label(contract.getBroker().getCompanyCode());
			}
		});
		
		table.setVisibleColumns("contractId","statusId","roleId","counterpartyId","currencyId","broker","operationUserId");
		mainLayout.addComponent(table);	
		return mainLayout;
	}

	
	public void initEvent(){
		addBtn.addClickListener(e->{
			AddAmendContractWindow window=context.getBean(AddAmendContractWindow.class);
			UI.getCurrent().addWindow(window);
		});
	}
	
	public void refresh(){
		contractContrainer.removeAllItems();
    	ContractStatus contractStatus=new ContractStatus();
	    contractStatus.setId(ItemConstants.CONTRACT_STATUS_OLDDRAFT);
		contractContrainer.addAll(contractService.findByStatusId(contractStatus));

	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String getPathName() {
		return "Amend Contract Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return AMENDCONTRACT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

}
