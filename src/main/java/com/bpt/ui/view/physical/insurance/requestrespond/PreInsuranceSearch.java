package com.bpt.ui.view.physical.insurance.requestrespond;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contractresource;
import com.bpt.entity.PreInsurance;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.ContractresourceService;
import com.bpt.service.PreInsuranceSearchService;
import com.bpt.service.PreInsuranceService;
import com.bpt.service.ShipService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.util.StringUtils;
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
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class PreInsuranceSearch extends CustomComponent {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private PreInsuranceService preInsuranceService;
	@Autowired
	private PreInsuranceSearchService preInsuranceSearchService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ShipService shipService;

	private Button searchBtn;
	
	private Button refreshBtn;

	private BeanItemContainer<PreInsuranceResponse> container;
	private PreInsuranceRequest preInsuranceRequest = new PreInsuranceRequest();

	private ErpPagedFilterTable<IndexedContainer> table;
	
	private MainMenu mainMenu;

	@PostConstruct
	private void init() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		preInsuranceRequest.setCurrentUserId(getCurrentUser().getId());
		initUI();
		initEvent();
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private void initEvent() {
		searchBtn.addClickListener(e -> {
			Window window = context.getBean(PreInsuranceRequestWindow.class, this);
			UI.getCurrent().addWindow(window);
		});
		
		refreshBtn.addClickListener(e->{
			updateData();
		});
	}

	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		HorizontalLayout btnLayout = new HorizontalLayout();
		mainLayout.addComponent(btnLayout);
		btnLayout.setWidth("100%");

		refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(refreshBtn);
		
		searchBtn = new Button(StringConstants.SRAHCR_BY_CONDITION);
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
		table = context.getBean(ErpPagedFilterTable.class, "245c1a6c-8971-11e7-8868-005056be5fdf");
		table.setSizeFull();
		table.setFilterBarVisible(true);

		table.setFilterDecorator(new PaymentDecorator());

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PreInsuranceResponse response = (PreInsuranceResponse) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();

				if (StringUtils.isTrimEmpty(response.getPreInsuranced())) {
					// 按钮
					ConfirmButton confirmButton = new ConfirmButton(StringConstants.Confirm,
							StringConstants.CONFIRM_PREINSURANCE);
					confirmButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(confirmButton);

					confirmButton.addClickListener(e -> {
						ConfirmOperation(response);
					});
				}

				return operationLayout;
			}
		});
		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("resourceRef");
		table.setFilterGenerator(erpFilterGenerator);

		container = new BeanItemContainer<>(PreInsuranceResponse.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("vesselName", StringConstants.NAMEA_OF_VESSEL);
		table.setColumnHeader("incoterms", StringConstants.TRADE_TERMS);
		table.setColumnHeader("sellTerms", StringConstants.Sell_Terms);
		table.setColumnHeader("insuranceCover", StringConstants.Insurance_Cover);
		table.setColumnHeader("insuredAmount", StringConstants.Insurance_Amount);
		table.setColumnHeader("preInsuranced", StringConstants.Pre_Insuranced);
		table.setColumnHeader("createDate", StringConstants.Creat_Date);
		table.setColumnHeader("action", StringConstants.ACTION);

		// 控制排序，与字段
		table.setVisibleColumns("resourceRef", "vesselName","incoterms","sellTerms",  "insuranceCover", "insuredAmount", "preInsuranced",
				"createDate", "action");
		
		return table;
	}

	private void ConfirmOperation(PreInsuranceResponse response) {
		Contractresource resource = contractresourceService.findByResourceRef(response.getResourceRef());
		Ship ship = shipService.findByName(response.getVesselName());
		if(resource!=null && ship!=null ){
			List<PreInsurance> preInsuranceList = preInsuranceService.findByContractAndVessel(resource.getContract(), ship);
			
			for(PreInsurance preInsurance:preInsuranceList){
				preInsurance.setPreInsuranced("Yes");
				preInsuranceService.save(preInsurance);
			}
		}
		updateData();
	}

	public void updateData() {
		preInsuranceRequest.setCompanyTeamId(mainMenu.getCompanyTeamId());
		List<PreInsuranceResponse> responses = preInsuranceSearchService.queryPreInsurance(preInsuranceRequest);
		
		container.removeAllItems();
		container.addAll(responses);
	}

	public PreInsuranceRequest getPreInsuranceRequest() {
		return preInsuranceRequest;
	}
}