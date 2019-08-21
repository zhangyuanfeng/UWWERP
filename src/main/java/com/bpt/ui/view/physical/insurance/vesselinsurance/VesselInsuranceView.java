package com.bpt.ui.view.physical.insurance.vesselinsurance;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contractresource;
import com.bpt.entity.User;
import com.bpt.service.ContractresourceService;
import com.bpt.service.InsuranceService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Invoice.search.InvoiceResponse;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class VesselInsuranceView extends CustomComponent {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private InsuranceService insuranceService;
	@Autowired
	private ContractresourceService contractresourceService;

	private VesselInsuranceRequest request = new VesselInsuranceRequest();
	private BeanItemContainer<VesselInsuranceResponse> vesselInsuranceContainer;
	private Button searchBtn;
	
	private Button refreshBtn;
	
	private MainMenu mainMenu;

	@PostConstruct
	public void init() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		request.setCurrentUserId(getCurrentUser().getId());
		initUI();
		initEvent();
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private void initUI() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		HorizontalLayout btnLayout = new HorizontalLayout();
		mainLayout.addComponent(btnLayout);
		btnLayout.setWidth("100%");
		btnLayout.addStyleName("erp-pull-right");

		CssLayout cppLayout = new CssLayout();
		btnLayout.addComponent(cppLayout);
		cppLayout.addStyleName("erp-form-group erp-mb-0");
		cppLayout.addStyleName("erp-pull-right");

		refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.addStyleName("erp-btn erp-primary");
		cppLayout.addComponent(refreshBtn);
		
		searchBtn = new Button(StringConstants.SRAHCR_BY_CONDITION);
		searchBtn.addStyleName("erp-btn erp-primary");
		cppLayout.addComponent(searchBtn);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		ErpPagedFilterTable table = buildPagedFilterTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		contentLayout.setExpandRatio(table, 1.0f);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"b921a132-baba-11e7-8868-005056be5fdf");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("resourceRef", "insuranceRef", "insuranceStatus");
		filterTable.setFilterGenerator(erpFilterGenerator);

		vesselInsuranceContainer = new BeanItemContainer<>(VesselInsuranceResponse.class);
		filterTable.setContainerDataSource(vesselInsuranceContainer);

		filterTable.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		filterTable.setColumnHeader("vesselName", StringConstants.VESSEL_NAME);
		filterTable.setColumnHeader("vesselDate", StringConstants.VESSEL_DATE);
		filterTable.setColumnHeader("insuranceCover", StringConstants.Insurance_Cover);
		filterTable.setColumnHeader("insuranceAmount", StringConstants.Insurance_Amount);
		filterTable.setColumnHeader("insuranceRef", StringConstants.INSURANCE_REF);
		filterTable.setColumnHeader("insuranceStatus", StringConstants.Insurance_Status);
		filterTable.setColumnHeader("insuranceIssueDate", StringConstants.INSURANCE_ISSUE_DATE);

		filterTable.setVisibleColumns("resourceRef", "vesselName", "vesselDate", "insuranceCover", "insuranceAmount",
				"insuranceRef", "insuranceStatus", "insuranceIssueDate");

		filterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					VesselInsuranceResponse insuranceResponse = (VesselInsuranceResponse) event.getItemId();
					Contractresource contractresouce = contractresourceService.findByResourceRef(insuranceResponse.getResourceRef());
					if (contractresouce.getContract().getStatusId().getStatusName().startsWith("Offer")) {
						UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
						IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contractresouce.getContract());
					} else {
						UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
						ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contractresouce.getContract());
					}
				}

			}
		});
		
		return filterTable;
	}

	private void initEvent() {
		searchBtn.addClickListener(e -> {
			VesselInsuranceRequestWindow window = context.getBean(VesselInsuranceRequestWindow.class, request);
			window.addCloseListener(new CloseListener() {
				@Override
				public void windowClose(CloseEvent e) {
					refresh();
				}
			});
			UI.getCurrent().addWindow(window);
		});
		
		refreshBtn.addClickListener(e->{
			refresh();
		});
	}

	public void refresh() {
		vesselInsuranceContainer.removeAllItems();
		request.setCompanyTeamId(mainMenu.getCompanyTeamId());
		vesselInsuranceContainer.addAll(insuranceService.findByVesselInsuranceRequest(request));
	}

}
