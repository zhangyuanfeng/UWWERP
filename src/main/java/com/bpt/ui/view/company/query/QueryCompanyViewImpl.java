package com.bpt.ui.view.company.query;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vaadin.addon.loadpanel.LoadHandler;
import org.vaadin.addon.loadpanel.LoadPanel;
import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.company.CompanyTypeView;
import com.bpt.ui.view.company.create.AfterInsertCompany;
import com.bpt.ui.view.company.create.CreateCompanyWindowImpl;
import com.bpt.ui.view.company.edit.info.CompanyInfoView;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.event.FieldEvents.TextChangeEvent;
import com.vaadin.event.FieldEvents.TextChangeListener;
import com.vaadin.navigator.Navigator;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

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
	private LoadPanel panel;

	// 2017-02-20 BE-46
	private Table table;
	private BeanItemContainer<Company> container;

	public QueryCompanyViewImpl(@Autowired ApplicationContext context) {
		this.context = context;
		presenter = context.getBean(QueryCompanyViewPresenterImpl.class, this);

		initUI();
		initEvent();
	}

	public void initUI() {
		// 主布局
		// 内容展示
		VerticalLayout bodyLayout = buildInfo();
		bodyLayout.addStyleName("erp-box-block");

		setSizeFull();
		setCompositionRoot(bodyLayout);

		/*
		 * // 导航 HorizontalLayout navigationLayout = new HorizontalLayout();
		 * navigationLayout.setWidth("400px");
		 * mainLayout.addComponent(navigationLayout);
		 * 
		 * currentPage = new Button(DisplayConstants.company);
		 * navigationLayout.addComponent(currentPage);
		 * 
		 * VerticalLayout bodyLayout = buildInfo();
		 * bodyLayout.addStyleName("erp-box-block");
		 * mainLayout.addComponent(bodyLayout);
		 * mainLayout.setExpandRatio(bodyLayout, 15 * 1.0f);
		 * 
		 */
		setSizeFull();
		setCompositionRoot(bodyLayout);
	}

	public VerticalLayout buildInfo() {
		VerticalLayout bodyLayout = new VerticalLayout();
		bodyLayout.setSizeFull();

		// 查询布局
		CssLayout headerLayout = buildOptionLayout();
		bodyLayout.addComponent(headerLayout);

		/*
		 * 2017-02-20 BE-46 //内容布局 panel = buildLoadPanel();
		 * bodyLayout.addComponent(panel); bodyLayout.setExpandRatio(panel,
		 * 1.0f);
		 */
		Table table = buildTable();
		table.setSizeFull();
		bodyLayout.addComponent(table);
		bodyLayout.setExpandRatio(table, 1.0f);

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
		CssLayout group = new CssLayout(searchtext, search);
		group.setWidth("500px");
		group.addStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		// 添加输入框组样式类
		group.addStyleName("erp-input-group erp-pull-left");
		headerLayout.addComponent(group);
		// headerLayout.setComponentAlignment(group, Alignment.MIDDLE_LEFT);

		// 添加按钮
		plus = new Button(StringConstants.ADD_COMPANY);
		plus.setIcon(FontAwesome.PLUS);
		plus.addStyleName("erp-btn erp-primary erp-pull-right");
		headerLayout.addComponent(plus);
		// operationLayout.setComponentAlignment(plus, Alignment.MIDDLE_RIGHT);

		return headerLayout;
	}

	// 内容布局
	public LoadPanel buildLoadPanel() {
		panel = new LoadPanel();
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

	private Table buildTable() {

		table = new Table();
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped erp-table-hover");
		table.setPageLength(10);

		container = new BeanItemContainer<Company>(Company.class);
		table.setContainerDataSource(container);

		// 加入基础字段的列标题
		table.setColumnHeader("companyName", "Name");
		table.setColumnHeader("companyCode", "Code");
		table.setColumnHeader("companyType", "Type");
		table.setColumnHeader("companyStatus", "Status");
		table.setColumnHeader("companyNameCn", "Name Cn");
		table.setColumnHeader("companyAddress", "Address");
		table.setColumnHeader("companyPhone", "Phone");
		table.setColumnHeader("companyFax", "Fax");
		table.setColumnHeader("companyEmail", "Email");
		table.setColumnHeader("supplierCode", StringConstants.Supplier_Code);
		table.setColumnHeader("cutomerCode", StringConstants.Cutomer_Code);
		table.setColumnHeader("Action", "Action");

		table.addGeneratedColumn("companyType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Company elementData = (Company) itemId;
				return new Label(elementData.getCompanyType().getName());
			}
		});
<<<<<<< HEAD
		
		table.addGeneratedColumn("companyStatus", new ColumnGenerator()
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
		
		table.addGeneratedColumn("supplierCode", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Company elementData = (Company) itemId;
		    	if(elementData.getSupplierCode() != null)
		    	    return new Label(elementData.getSupplierCode());
		    	else
		    		return new Label("");
		    }
		});
		
		table.addGeneratedColumn("cutomerCode", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Company elementData = (Company) itemId;
		    	if(elementData.getCutomerCode() != null)
		    	    return new Label(elementData.getCutomerCode());
		    	else
		    		return new Label("");
		    }
=======

		table.addGeneratedColumn("companyStatus", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Company elementData = (Company) itemId;
				if (elementData.getCompanyStatus() != null)
					return new Label(elementData.getCompanyStatus().getName());
				else
					return new Label("");
			}
>>>>>>> refs/remotes/origin/BE-830
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() { // or instead
																	// of
																	// "Action"
																	// you can
																	// add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Company elementData = (Company) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();

				Button editButton = new Button("Edit");
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {
					/*
					 * 2017-02-20 BE-46
					 * UI.getCurrent().getNavigator().navigateTo(
					 * EditItemByGroupViewImpl.EDITITEMBYGROUP_VIEW);
					 * EditItemByGroupView editView = (EditItemByGroupView)
					 * UI.getCurrent().getNavigator() .getCurrentView();
					 * editView.init(elementData.getId());
					 */
					Navigator navigator = UI.getCurrent().getNavigator();
					navigator.navigateTo(CompanyInfoView.COMPANY_INFO_VIEW);
					CompanyInfoView companyInfoView = (CompanyInfoView) navigator.getCurrentView();
					companyInfoView.getPresenter().findOne(elementData.getId());
				});

				operationLayout.addComponents(editButton);

				return operationLayout;
			}
		});
<<<<<<< HEAD
		
		table.setVisibleColumns("companyName", "companyCode", "companyType", "companyStatus", "companyNameCn", "companyAddress", "companyPhone", "companyFax", "companyEmail","supplierCode","cutomerCode","Action");
		
=======

		table.setVisibleColumns("companyName", "companyCode", "companyType", "companyStatus", "companyNameCn",
				"companyAddress", "companyPhone", "companyFax", "companyEmail", "Action");

>>>>>>> refs/remotes/origin/BE-830
		return table;
	}

	public void showCompanyList(List<Company> list) {
		container.removeAllItems();
		container.addAll(list);
	}

	public void showCompanyList(Page<Company> list) {
		partyListLayout.removeAllComponents();
		panel.init();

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
			/*
			 * 2017-02-20 BE-46 buttonSearch();
			 */
			search();
		});

		searchtext.addTextChangeListener(new TextChangeListener() {

			/*
			 * 2017-02-20 BE-46
			 * 
			 * @Override public void textChange(TextChangeEvent event) {
			 * 
			 * partyListLayout.removeAllComponents(); panel.init();
			 * 
			 * pageable = new PageRequest(0, 12); String str = event.getText();
			 * presenter.search(str);
			 * 
			 * panel.setLoadHandler(new LoadHandler() {
			 * 
			 * @Override public void load() { String str = event.getText();
			 * presenter.search(str); }
			 * 
			 * @Override public boolean hasMore() { if (page.hasNext()) {
			 * pageable = page.nextPageable(); return true; } return false; }
			 * 
			 * });
			 * 
			 * }
			 */
			@Override
			public void textChange(TextChangeEvent event) {
				String str = event.getText();
				presenter.search(str);
				;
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

	public void buttonSearch() {
		partyListLayout.removeAllComponents();
		panel.init();

		pageable = new PageRequest(0, 12);

		presenter.search(searchtext.getValue());

		panel.setLoadHandler(new LoadHandler() {

			@Override
			public void load() {
				search();
			}

			@Override
			public boolean hasMore() {
				if (page.hasNext()) {
					pageable = page.nextPageable();
					return true;
				}
				return false;
			}

		});
	}

	@Override
	public void initCompanyType(Integer companyTypeId) {
		presenter.initCompanyType(companyTypeId);
		;

		Item companyType = presenter.getCompanyType();

		// currentPage.setCaption(companyType.getName() + " " +
		// DisplayConstants.company);

		plus.setCaption("Add " + companyType.getName() + " Company");

		// partyListLayout.removeAllComponents();

		container.removeAllItems();
		if(companyTypeId == ItemConstants.ITEM_TRADER){
			table.setVisibleColumns("companyName", "companyCode", "companyType", "companyStatus", "companyNameCn", "companyAddress", "companyPhone", "companyFax", "companyEmail","supplierCode","cutomerCode","Action");
		}else{
			table.setVisibleColumns("companyName", "companyCode", "companyType", "companyStatus", "companyNameCn", "companyAddress", "companyPhone", "companyFax", "companyEmail","Action");
		}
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
