package com.bpt.ui.view.physical.insurance.requestrespond;

import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.Contractresource;
import com.bpt.entity.Insurance;
import com.bpt.service.ContractresourceService;
import com.bpt.service.InsuranceService;
import com.bpt.ui.view.physical.insurance.AddInsuranceMainWindow;
import com.bpt.ui.view.physical.insurance.EditInsuranceMainWindow;
import com.bpt.ui.view.report.OperationFilterDecorator;
import com.bpt.ui.view.report.OperationFilterGenerator;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class InsuranceSearch extends CustomComponent {

	@Autowired
	private InsurqnceRequest insurqnceRequest;
	private InsuranceRespond insuranceRespond;
	
	private BeanItemContainer<InsuranceRespond> insuranceRespondContainer;
	
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private InsuranceService insuranceService;
	
//	private Button addBtn;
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
		
		HorizontalLayout btnLayout = new HorizontalLayout();
		mainLayout.addComponent(btnLayout);
		btnLayout.setWidth("100%");
		btnLayout.addStyleName("erp-pull-right");
		
		CssLayout cppLayout = new CssLayout();
		btnLayout.addComponent(cppLayout);
		cppLayout.addStyleName("erp-form-group erp-mb-0");
		cppLayout.addStyleName("erp-pull-right");
		
		searchBtn=new Button(StringConstants.SRAHCR_BY_CONDITION);
		searchBtn.addStyleName("erp-btn erp-primary");
		cppLayout.addComponent(searchBtn);
//		addBtn=new Button(StringConstants.ADD_INSURANCE);
//		addBtn.addStyleName("erp-btn erp-primary");
//		cppLayout.addComponent(addBtn);
		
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

		filterTable.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		filterTable.setColumnHeader("preInsurance", StringConstants.PreInsurance);
		filterTable.setColumnHeader("insuranceOver", StringConstants.Insurance_Coverage);
		filterTable.setColumnHeader("userName", StringConstants.OPERATION_USER);
		filterTable.setColumnHeader("shipName", StringConstants.NAMEA_OF_VESSEL);
		filterTable.setColumnHeader("traderTerms", StringConstants.Trader_Terms);
		filterTable.setColumnHeader("counteryParty", StringConstants.COUNTER_PARTY);
		filterTable.setColumnHeader("issueDate", StringConstants.ISSUE_DATE);
		filterTable.setColumnHeader("insuranceRef", StringConstants.INSURANCE_REF);
		filterTable.setColumnHeader("insuranceRatio",StringConstants.InsuranceRatio );
		filterTable.setColumnHeader("insuranceFee", StringConstants.Insurance_Fee);		
		filterTable.setColumnHeader("amount", StringConstants.Insurance_Amount);
		filterTable.setColumnHeader("payDate", StringConstants.Payment_Date);
		filterTable.setColumnHeader("compensateRecord", StringConstants.compensateRecord);
		filterTable.setColumnHeader("action", StringConstants.ACTION);
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		filterTable.addGeneratedColumn("issueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				InsuranceRespond insuranceRespond=(InsuranceRespond) itemId;
				if (insuranceRespond.getIssueDate() != null) {
					return new Label(sdf.format(insuranceRespond.getIssueDate()));
				} else {
					return new Label();
				}
			}
		});
		
		filterTable.addGeneratedColumn("payDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				InsuranceRespond insuranceRespond=(InsuranceRespond) itemId;
				if (insuranceRespond.getPayDate() != null) {
					return new Label(sdf.format(insuranceRespond.getPayDate()));
				} else {
					return new Label();
				}
			}
		});
		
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
		
//		addBtn.addClickListener(e->{
//			AddInsuranceMainWindow window=context.getBean(AddInsuranceMainWindow.class);
//			UI.getCurrent().addWindow(window);
//		});
	}
	
	public void search(InsuranceRespond  insuranceRespond){
		insuranceRespondContainer.removeAllItems();
		insuranceRespondContainer.addAll(insurqnceRequest.queryInsurance(insuranceRespond));
	}

	public void refresh(){
		insuranceRespondContainer.removeAllItems();
		insuranceRespondContainer.addAll(insurqnceRequest.queryInsurance(null));	
	}
}