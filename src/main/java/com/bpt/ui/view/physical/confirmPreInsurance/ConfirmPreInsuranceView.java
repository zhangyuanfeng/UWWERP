package com.bpt.ui.view.physical.confirmPreInsurance;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contractresource;
import com.bpt.entity.User;
import com.bpt.service.ContractresourceService;
import com.bpt.service.PreInsuranceSearchService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.confirmPreInsurance.search.ConfirmPreInsuranceRequest;
import com.bpt.ui.view.physical.confirmPreInsurance.search.ConfirmPreInsuranceResponse;
import com.bpt.ui.view.physical.confirmPreInsurance.search.ConfirmPreInsuranceSearch;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ConfirmPreInsuranceView extends CustomComponent {

	private BeanItemContainer<ConfirmPreInsuranceResponse> container;
	
	private Button searchBtn;
	
	private Button refreshBtn;
	
	@Autowired
	private ApplicationContext context;
	@Autowired
	private PreInsuranceSearchService preInsuranceSearchService;
	@Autowired
	private ContractresourceService contractResourceService;
	
	private MainMenu mainMenu;
	
	private ConfirmPreInsuranceRequest confirmPreInsuranceRequest = new ConfirmPreInsuranceRequest();
	
	@PostConstruct
	private void init() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		confirmPreInsuranceRequest.setCurrentUserId(getCurrentUser().getId());
		initUI();
		initEvent();
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void initUI() {
		setSizeFull();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setCompositionRoot(mainLayout);
		
		HorizontalLayout btnLayout = new HorizontalLayout();
		mainLayout.addComponent(btnLayout);
		btnLayout.setWidth("100%");
		
		refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(refreshBtn);
		
		searchBtn=new Button(StringConstants.SRAHCR_BY_CONDITION);
		searchBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		btnLayout.addComponents(searchBtn);

		// 表格
		ErpPagedFilterTable<IndexedContainer> table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> table = context.getBean(ErpPagedFilterTable.class,"e72645b2-896d-11e7-8868-005056be5fdf");
		table.setSizeFull();
		table.setFilterBarVisible(true);
		
		table.setFilterDecorator(new PaymentDecorator());

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ConfirmPreInsuranceResponse response = (ConfirmPreInsuranceResponse) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();

				Button confirmButton = new Button(StringConstants.Buy_Insurance);
				confirmButton.addStyleName("link erp-txt-blue");
				operationLayout.addComponents(confirmButton);
				
				Contractresource resource = contractResourceService.findByResourceRef(response.getResourceRef());
				
				if(resource.getIncoterms().getId().intValue() == ItemEnum.getInstance().INCORTERM_TYPE_CIF.getId()) {
					confirmButton.setVisible(false);
				}
				
				confirmButton.addClickListener(e -> {
					BuyInsuranceWindow window = context.getBean(BuyInsuranceWindow.class);
					window.initData(response);
					
					window.addCloseListener(e2->{
						refresh();
					});
					
					UI.getCurrent().addWindow(window);
				});
				
				return operationLayout;
			}
		});
		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("resourceRef", "sellContractRef");
		table.setFilterGenerator(erpFilterGenerator);
		
		container = new BeanItemContainer<>(ConfirmPreInsuranceResponse.class);			
		table.setContainerDataSource(container);

		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("vesselName", StringConstants.NAMEA_OF_VESSEL);
		table.setColumnHeader("sellContractRef", StringConstants.SALES_CONTRACT_REF);
		table.setColumnHeader("incoterms", StringConstants.TRADE_TERMS);
		table.setColumnHeader("sellTerms", StringConstants.Sell_Terms);
		table.setColumnHeader("insuredAmount", StringConstants.Insurance_Amount);
		table.setColumnHeader("action", StringConstants.ACTION);

		// 控制排序，与字段
		table.setVisibleColumns("resourceRef", "vesselName", "sellContractRef", "incoterms", "sellTerms", "insuredAmount", "action");

		return table;
	}

	public void initEvent() {

		searchBtn.addClickListener(e -> {
			ConfirmPreInsuranceSearch Window = context.getBean(ConfirmPreInsuranceSearch.class);
			Window.setWidth("1000px");
			Window.initData(confirmPreInsuranceRequest);
			UI.getCurrent().addWindow(Window);
		});
		
		refreshBtn.addClickListener(e->{
			refresh();
		});
	}

	public void refresh() {
		container.removeAllItems();
		confirmPreInsuranceRequest.setCompanyTeamId(mainMenu.getCompanyTeamId());
		container.addAll(preInsuranceSearchService.findConfirmPreInsuranceBySql(confirmPreInsuranceRequest));
	}
	

}
