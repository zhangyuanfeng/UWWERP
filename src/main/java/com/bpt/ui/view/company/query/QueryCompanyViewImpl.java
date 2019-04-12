package com.bpt.ui.view.company.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.UserMemeberService;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.company.CompanyTypeView;
import com.bpt.ui.view.company.create.AfterInsertCompany;
import com.bpt.ui.view.company.create.CreateCompanyWindowImpl;
import com.bpt.ui.view.company.edit.info.CompanyInfoView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.google.gwt.event.dom.client.LoadHandler;
import com.vaadin.navigator.Navigator;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.themes.ValoTheme;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.FieldEvents.TextChangeEvent;
import com.vaadin.v7.event.FieldEvents.TextChangeListener;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = QueryCompanyViewImpl.COMPANY_VIEW)
public class QueryCompanyViewImpl extends CustomComponent implements BaseView, QueryCompanyView {

	public final static String COMPANY_VIEW = "companyView";

	private GridLayout partyListLayout;

	private QueryCompanyViewPresenterImpl presenter;
	private ApplicationContext context;
	Button currentPage;
	private Button search;
	private Button plus;
	private TextField searchtext;

	private Pageable pageable;
	private Page<Company> page;
	private Panel panel;
	
	// 2017-02-20 BE-46
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private BeanItemContainer<Company> container;
	
	private TableExport tableExport;
	
	@Autowired
	private CompanyTeamService companyTeamService;
	
	@Autowired
	private UserMemeberService  userMemberService;

	public QueryCompanyViewImpl(@Autowired ApplicationContext context) {
		this.context = context;
		presenter = context.getBean(QueryCompanyViewPresenterImpl.class, this);

		initUI();
		initEvent();
	}

	public void initUI(){
		// 主布局
		// 内容展示
		VerticalLayout bodyLayout = buildInfo();
		bodyLayout.addStyleName("erp-box-block");
		
		setSizeFull();
		setCompositionRoot(bodyLayout);
		
		setSizeFull();
		setCompositionRoot(bodyLayout);
	}

	public VerticalLayout buildInfo(){
		VerticalLayout bodyLayout=new VerticalLayout();
		bodyLayout.setSizeFull();
		
		// 查询布局
		CssLayout headerLayout = buildOptionLayout();
		bodyLayout.addComponent(headerLayout);

		bodyLayout.addComponent(buildTable());
		bodyLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		bodyLayout.setExpandRatio(pagedFilterTable, 1.0f);
		bodyLayout.addComponent(buildActionLayout());
		
		return bodyLayout;		
	}

	// 查询布局
	private CssLayout buildOptionLayout() {
		CssLayout headerLayout = new CssLayout();
		headerLayout.addStyleName("erp-pb-10 erp-clearfix");
		headerLayout.setWidth("100%");

		// 搜索框
		searchtext = new TextField();
		searchtext.setWidth("100%");
		searchtext.setInputPrompt("Please enter search criteria.");
		searchtext.addStyleName("erp-form-control");

		// 搜索按钮
		search = new Button(FontAwesome.SEARCH);
		search.addStyleName("erp-input-addon");
		
		// 查询布局
		CssLayout group = new CssLayout(searchtext,search);		
		group.setWidth("500px");
		group.addStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		//添加输入框组样式类
		group.addStyleName("erp-input-group erp-pull-left");
		headerLayout.addComponent(group);
		//headerLayout.setComponentAlignment(group, Alignment.MIDDLE_LEFT);

		// 添加按钮
		plus = new Button(StringConstants.ADD_COMPANY);
		plus.setIcon(FontAwesome.PLUS);
		plus.addStyleName("erp-btn erp-primary erp-pull-right");
		headerLayout.addComponent(plus);
		//operationLayout.setComponentAlignment(plus, Alignment.MIDDLE_RIGHT);


		return headerLayout;
	}
	//内容布局
	public Panel buildLoadPanel(){
		panel = new Panel();
		panel.setStyleName("erp-scrollpanel erp-noborder");
		panel.setSizeFull();

		// 内容布局
		partyListLayout = new GridLayout(3, 1);
		partyListLayout.setWidth("100%");
		partyListLayout.setSpacing(false);
		partyListLayout.setPrimaryStyleName("erp-gridLayout");
		panel.setContent(partyListLayout);

		return panel;		
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildTable() {

		pagedFilterTable = context.getBean(ErpPagedFilterTable.class,"b42904f3-8415-11e7-8868-005056be5fdf");
		pagedFilterTable.setSizeFull();
		pagedFilterTable.addStyleName("erp-table erp-table-striped erp-table-hover");
		pagedFilterTable.setFilterBarVisible(true);

		
		container = new BeanItemContainer<Company>(Company.class);
		pagedFilterTable.setContainerDataSource(container);
		
        // 加入基础字段的列标题
		pagedFilterTable.setColumnHeader("companyName", "Name");
		pagedFilterTable.setColumnHeader("companyCode", "Code");
		pagedFilterTable.setColumnHeader("companyType", "Type");
		pagedFilterTable.setColumnHeader("companyStatus", "Status");
		pagedFilterTable.setColumnHeader("companyNameCn", "Name Cn");
		pagedFilterTable.setColumnHeader("companyAddress", "Address");
		pagedFilterTable.setColumnHeader("companyPhone", "Phone");
		pagedFilterTable.setColumnHeader("companyFax", "Fax");
		pagedFilterTable.setColumnHeader("companyEmail", "Email");
		pagedFilterTable.setColumnHeader("supplierCode", StringConstants.Supplier_Code);
		pagedFilterTable.setColumnHeader("customerCode", StringConstants.Customer_Code);
		pagedFilterTable.setColumnHeader("Action", "Action");
		
		pagedFilterTable.addGeneratedColumn("companyType", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Company elementData = (Company) itemId;
		    	return new Label(elementData.getCompanyType().getName());
		    }
		});

		
		pagedFilterTable.addGeneratedColumn("companyStatus", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Company elementData = (Company) itemId;
		    	if(elementData.getCompanyStatus()!=null)
		    	    return new Label(elementData.getCompanyStatus().getName());
		    	else
		    		return new Label("");
		    }
		});

		pagedFilterTable.addGeneratedColumn("supplierCode", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Company elementData = (Company) itemId;
				if (elementData.getSupplierCode() != null)
					return new Label(elementData.getSupplierCode());
				else
					return new Label("");
			}
		});

		
		pagedFilterTable.addGeneratedColumn("customerCode", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Company elementData = (Company) itemId;
		    	if(elementData.getCustomerCode() != null)
		    	    return new Label(elementData.getCustomerCode());
		    	else
		    		return new Label("");
		    }
		});
		
		pagedFilterTable.addGeneratedColumn("Action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Company elementData = (Company) itemId;
		    	
		    	HorizontalLayout operationLayout = new HorizontalLayout();
		    	
				Button editButton = new Button("Edit");
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {	
					Navigator navigator = UI.getCurrent().getNavigator();
					navigator.navigateTo(CompanyInfoView.COMPANY_INFO_VIEW);
					CompanyInfoView companyInfoView = (CompanyInfoView) navigator.getCurrentView();
					companyInfoView.getPresenter().findOne(elementData.getId());	
				});				
				
				operationLayout.addComponents(editButton);
				
				return operationLayout;
		    }
		});


		pagedFilterTable.setVisibleColumns("companyName", "companyCode", "companyType", "companyStatus", "companyNameCn",
				"companyAddress", "companyPhone", "companyFax", "companyEmail", "supplierCode", "customerCode",
				"Action");

		return pagedFilterTable;
	}
	
	public void showCompanyList(List<Company> list) {
		container.removeAllItems();
		container.addAll(list);
	}

	public void showCompanyList(Page<Company> list) {
		partyListLayout.removeAllComponents();	
//		panel.init();
		
		page = list;
		for (Company entity : list.getContent()) {
			showPartyInfo(entity);
		}
	}

	public void showPartyInfo(Company entity) {
		CompanyCard pc = new CompanyCard(entity);
		partyListLayout.addComponent(pc);
	}

	/**
	 * 初始化事件
	 */
	private void initEvent() {
			// 搜索
		search.addClickListener(e -> {		
			search();
		});

		searchtext.addTextChangeListener(new TextChangeListener() {
			@Override
			public void textChange(TextChangeEvent event) {
				String str = event.getText();
				presenter.search(str);;
			}
		});

		// 添加
		plus.addClickListener(e -> {
			CreateCompanyWindowImpl window = (CreateCompanyWindowImpl) context.getBean(CreateCompanyWindowImpl.class);
			window.initCompanyType(presenter.getCompanyType().getId());
			window.addAfterInsertCompany(new AfterInsertCompany() {

				@Override
				public void afterInsert(Company company) {
					QueryCompanyViewImpl companyView = (QueryCompanyViewImpl) UI.getCurrent().getNavigator()
							.getCurrentView();
					companyView.search();
				}
			});
			UI.getCurrent().addWindow(window);
		});

	}
	
	private boolean dataAudit(){
		User user = getCurrentUser() ;
		CompanyTeam shipteam = companyTeamService.findByTeamName("PSU风控部");
		UserMemeber editMember = userMemberService.findByUserAndTeam(user, shipteam);
		if(editMember!=null){
			return true;
		}
		return false;
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void search() {
		presenter.search(searchtext.getValue());
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	public QueryCompanyViewPresenterImpl getPresenter() {
		return presenter;
	}

	public void setPresenter(QueryCompanyViewPresenterImpl presenter) {
		this.presenter = presenter;
	}

	public void delete(Integer partyId) {
		presenter.delete(partyId);
	}

	public Pageable getPageable() {
		return pageable;
	}

	public void buttonSearch(){
		partyListLayout.removeAllComponents();	

		pageable = new PageRequest(0, 12);

		presenter.search(searchtext.getValue());
		search();
	}

	@Override
	public void initCompanyType(Integer companyTypeId) {
		presenter.initCompanyType(companyTypeId);;
		
		Item companyType = presenter.getCompanyType();
		
//		currentPage.setCaption(companyType.getName() + " " + DisplayConstants.company);
	
		plus.setCaption("Add " + companyType.getName() + " Company");
		
		
		if(companyType.getName().equalsIgnoreCase("Commercial Trader")&&!dataAudit()) {
			plus.setVisible(false);
		}else {
			plus.setVisible(true);
		}
		
//		partyListLayout.removeAllComponents();
		
		container.removeAllItems();
		
		if (companyTypeId == ItemConstants.ITEM_TRADER) {
			pagedFilterTable.setVisibleColumns("companyName", "companyCode", "companyType", "companyStatus", "companyNameCn",
					"companyAddress", "companyPhone", "companyFax", "companyEmail", "supplierCode", "customerCode",
					"Action");
		} else {
			pagedFilterTable.setVisibleColumns("companyName", "companyCode", "companyType", "companyStatus", "companyNameCn",
					"companyAddress", "companyPhone", "companyFax", "companyEmail", "Action");
		}
	}
	
	/**
	 * 导出按钮
	 * 
	 * @return
	 */
	private HorizontalLayout buildActionLayout() {
		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-mb-15");
		ActionLayout.setWidth("100%");

		Button export = new Button(StringConstants.Export);
		ActionLayout.addComponent(export);
		ActionLayout.setComponentAlignment(export, Alignment.MIDDLE_RIGHT);
		export.addStyleName("erp-btn erp-primary erp-mr-5");

		tableExport = context.getBean(TableExport.class);
		tableExport.initData("Company Report", pagedFilterTable);

		CustFileDownloader xlsxDownloader = new CustFileDownloader(
				new StreamResource(tableExport, "Company_Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Company Report", pagedFilterTable);

			CustFileDownloader downloader = new CustFileDownloader(
					new StreamResource(tableExport, "Company_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@Override
	public String getPathName() {
		return "Companys";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.USER;
	}

	@Override
	public String getViewName() {
		return COMPANY_VIEW;
	}

	@Override
	public String getParentViewName() {
		return CompanyTypeView.COMPANYTYPE_VIEW;
	}
}
