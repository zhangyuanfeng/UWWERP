package com.bpt.ui.view.physical.confirmPreInsurance;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.service.PreInsuranceSearchService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.confirmPreInsurance.search.ConfirmPreInsuranceRequest;
import com.bpt.ui.view.physical.confirmPreInsurance.search.ConfirmPreInsuranceResponse;
import com.bpt.ui.view.physical.confirmPreInsurance.search.ConfirmPreInsuranceSearch;
import com.bpt.ui.view.physical.insurance.AddInsuranceMainWindow;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ConfirmPreInsuranceView.CONFIRMPREINSURANCE_VIEW)
public class ConfirmPreInsuranceView extends CustomComponent implements BaseView {

	public final static String CONFIRMPREINSURANCE_VIEW = "confirmPreInsuranceView";

	private ApplicationContext context;
	private BeanItemContainer<ConfirmPreInsuranceResponse> container;
	
	private Button searchBtn;
	
	private PreInsuranceSearchService preInsuranceSearchService;
	
	private ConfirmPreInsuranceRequest confirmPreInsuranceRequest = new ConfirmPreInsuranceRequest();

	public ConfirmPreInsuranceView(@Autowired ApplicationContext context) {
		this.context = context;
		
		preInsuranceSearchService = context.getBean(PreInsuranceSearchService.class);
		
		initUI();
		initEvent();
	}

	public void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		HorizontalLayout btnLayout = new HorizontalLayout();
		mainLayout.addComponent(btnLayout);
		btnLayout.setWidth("100%");
		
		searchBtn=new Button(StringConstants.SRAHCR_BY_CONDITION);
		searchBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		btnLayout.addComponents(searchBtn);

		// 表格
		PagedFilterTable<IndexedContainer> table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		PagedFilterTable<IndexedContainer> table = new PagedFilterTable<IndexedContainer>();
		table.setSizeFull();
		table.setFilterBarVisible(true);
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);
		table.setImmediate(true);
		table.setMultiSelect(true);

		table.setRowHeaderMode(RowHeaderMode.INDEX);
		table.setColumnReorderingAllowed(true);
		table.setColumnCollapsingAllowed(true);
		table.setFilterDecorator(new PaymentDecorator());

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				ConfirmPreInsuranceResponse response = (ConfirmPreInsuranceResponse) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();

				Button confirmButton = new Button(StringConstants.Buy_Insurance);
				confirmButton.addStyleName("link erp-txt-blue");
				operationLayout.addComponents(confirmButton);
				
				confirmButton.addClickListener(e -> {
					BuyInsuranceWindow window = context.getBean(BuyInsuranceWindow.class);
					window.initData(response);
					
					UI.getCurrent().addWindow(window);
				});
				
				return operationLayout;
			}
		});
		
		List<ConfirmPreInsuranceResponse> ConfirmPreInsuranceResponses = 
				preInsuranceSearchService.findConfirmPreInsuranceBySql(confirmPreInsuranceRequest);

		container = new BeanItemContainer<>(ConfirmPreInsuranceResponse.class);
		container.addAll(ConfirmPreInsuranceResponses);
		
		table.setContainerDataSource(container);

		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("vesselName", StringConstants.NAMEA_OF_VESSEL);
		table.setColumnHeader("sellContractRef", StringConstants.SALES_CONTRACT_REF);
		table.setColumnHeader("incoterms", StringConstants.TRADE_TERMS);
		table.setColumnHeader("insuredAmount", StringConstants.Insurance_Amount);
		table.setColumnHeader("action", StringConstants.ACTION);

		// 控制排序，与字段
		table.setVisibleColumns("resourceRef", "vesselName", "sellContractRef", "incoterms", "insuredAmount", "action");

		return table;
	}

	public void initEvent() {

		searchBtn.addClickListener(e -> {
			ConfirmPreInsuranceSearch Window = context.getBean(ConfirmPreInsuranceSearch.class);
			Window.setWidth("1000px");
			Window.initData(confirmPreInsuranceRequest);
			UI.getCurrent().addWindow(Window);
		});
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	public void refresh() {
		container.removeAllItems();
		container.addAll(preInsuranceSearchService.findConfirmPreInsuranceBySql(confirmPreInsuranceRequest));
	}
	
	public void search(ConfirmPreInsuranceRequest confirmPreInsuranceRequest) {
		container.removeAllItems();
		container.addAll(preInsuranceSearchService.findConfirmPreInsuranceBySql(confirmPreInsuranceRequest));
	}

	@Override
	public String getPathName() {
		return "Confirm Pre-Insurance Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return CONFIRMPREINSURANCE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}
}
