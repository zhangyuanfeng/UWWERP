package com.bpt.ui.view.physical.insurance;

import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.Contractresource;
import com.bpt.entity.Insurance;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.InsuranceService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.SearchContractWindow;
import com.bpt.ui.view.physical.insurance.requestrespond.InsuranceRespond;
import com.bpt.ui.view.physical.insurance.requestrespond.InsurqnceRequest;
import com.bpt.ui.view.physical.insurance.requestrespond.SearchInsuranceWindow;
import com.bpt.ui.view.report.OperationFilterDecorator;
import com.bpt.ui.view.report.OperationFilterGenerator;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;

@SuppressWarnings("serial")
@SpringView(name = InsuranceMainView.INSURANCEMAIN_VIEW)
public class InsuranceMainView extends CustomComponent implements BaseView{
	public final static String INSURANCEMAIN_VIEW = "insuranceMainView";
	
	@Autowired
	private InsurqnceRequest insurqnceRequest;
	private InsuranceRespond insuranceRespond;
	
	private BeanItemContainer<InsuranceRespond> insuranceRespondContainer;
	
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private InsuranceService insuranceService;
	
	private Button addBtn;
	private Button searchBtn;
	
	@Autowired
	private ApplicationContext context;
	
	@PostConstruct
	public void init(){
		insuranceRespond=new InsuranceRespond();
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
		addBtn=new Button(StringConstants.ADD_INSURANCE);
		addBtn.addStyleName("erp-btn erp-primary ");
		searchBtn=new Button(StringConstants.SRAHCR_BY_CONDITION);
		searchBtn.addStyleName("erp-btn erp-primary ");
		btnLayout.addComponents(searchBtn,addBtn);
		btnLayout.setComponentAlignment(searchBtn, Alignment.MIDDLE_LEFT);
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
		
		PagedFilterTable<IndexedContainer> pagedFilterTable = buildPagedFilterTable();
		mainLayout.addComponent(pagedFilterTable);
		
		return mainLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		PagedFilterTable<IndexedContainer> filterTable = new PagedFilterTable<IndexedContainer>();
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		filterTable.addStyleName("erp-table erp-table-striped");
 
		filterTable.setSelectable(true);
		filterTable.setImmediate(true);
		filterTable.setMultiSelect(true);
 
        filterTable.setRowHeaderMode(RowHeaderMode.INDEX);
        filterTable.setColumnReorderingAllowed(true);
        filterTable.setColumnCollapsingAllowed(true);
        filterTable.setFilterDecorator(new OperationFilterDecorator());
        filterTable.setFilterGenerator(new OperationFilterGenerator());
		List<InsuranceRespond> insuranceList = insurqnceRequest.queryInsurance(null);
		insuranceRespondContainer = new BeanItemContainer<InsuranceRespond>(InsuranceRespond.class);
		insuranceRespondContainer.addAll(insuranceList);
		filterTable.setContainerDataSource(insuranceRespondContainer);

		filterTable.setColumnHeader("resourceRef", "Resource Ref.");
		filterTable.setColumnHeader("preInsurance", "PreInsurance");
		filterTable.setColumnHeader("insuranceOver", "Insurance Coverage");
		filterTable.setColumnHeader("userName", "Operation User");
		filterTable.setColumnHeader("shipName", "Name of vessel");
		filterTable.setColumnHeader("traderTerms", "Trader Terms");
		filterTable.setColumnHeader("counteryParty", "Countery Party");
		filterTable.setColumnHeader("issueDate", "Issue Date");
		filterTable.setColumnHeader("insuranceRef", "Insurance Ref.");
		filterTable.setColumnHeader("insuranceRatio", "InsuranceRatio");
		filterTable.setColumnHeader("insuranceFee", "Insurance Fee");		
		filterTable.setColumnHeader("amount", "Insurance Amount");
		filterTable.setColumnHeader("payDate", "Payment Date");
		filterTable.setColumnHeader("compensateRecord", "compensateRecord");
		filterTable.setColumnHeader("action", "Action");
		
		filterTable.addGeneratedColumn("action", new ColumnGenerator() {
			
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				InsuranceRespond insuranceRespond=(InsuranceRespond) itemId;
				Contractresource contractresource=contractresourceService.findById(insuranceRespond.getResourceId());
				Insurance insurance=insuranceService.findById(insuranceRespond.getInsuranceId());
				HorizontalLayout editBtnLayout=new HorizontalLayout();
				Button editBtn=new Button(StringConstants.EDIT);
				editBtn.addStyleName("link erp-txt-blue");
				editBtnLayout.addComponent(editBtn);	
				editBtn.addClickListener(e->{
					EditInsuranceMainWindow window=context.getBean(EditInsuranceMainWindow.class);
					window.initEditData(insurance, contractresource.getContract());
					UI.getCurrent().addWindow(window);
				});
				return editBtnLayout;
			}
		});
		
		filterTable.setVisibleColumns("resourceRef", "preInsurance", "insuranceOver","userName", "shipName",
				"traderTerms", "counteryParty", "issueDate", "insuranceRef", "insuranceRatio","insuranceFee",
				"amount","payDate","compensateRecord","action");
		
		return filterTable;
	}
	
	public void initEvent(){
		searchBtn.addClickListener(e->{
			SearchInsuranceWindow window =context.getBean(SearchInsuranceWindow.class);
			window.initData(insuranceRespond);
			UI.getCurrent().addWindow(window);
		});
		
		addBtn.addClickListener(e->{
			AddInsuranceMainWindow window=context.getBean(AddInsuranceMainWindow.class);
			UI.getCurrent().addWindow(window);
		});
	}
	
	public void search(InsuranceRespond  insuranceRespond){
		insuranceRespondContainer.removeAllItems();
		insuranceRespondContainer.addAll(insurqnceRequest.queryInsurance(insuranceRespond));
	}

	public void refresh(){
		insuranceRespondContainer.removeAllItems();
		insuranceRespondContainer.addAll(insurqnceRequest.queryInsurance(null));	
	}


	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String getPathName() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return INSURANCEMAIN_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

}
