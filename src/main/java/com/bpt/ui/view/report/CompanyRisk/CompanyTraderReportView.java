package com.bpt.ui.view.report.CompanyRisk;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Company;
import com.bpt.entity.Contractresource;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.company.edit.info.CompanyInfoView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.report.Inventory.InventoryFilterGenerator;
import com.bpt.ui.view.report.Resource.ResourceFilterGenerator;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.DateUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.navigator.Navigator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.Item;
import com.vaadin.v7.data.Property.ReadOnlyException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = CompanyTraderReportView.CompanyTraderReportView)
public class CompanyTraderReportView extends CustomComponent implements BaseView {

	private static final long serialVersionUID = 1L;
	public final static String CompanyTraderReportView = "CompanyTraderReportView";
	
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private CompanyService companyService;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private TableExport tableExport;

	private BeanItemContainer<Company> container;
	
	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;
	
	@PostConstruct
	public void OperationView() {

		// setLocale(new Locale("ENGLISH"));
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();
	
		
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());

		setSizeFull();
		setCompositionRoot(mainLayout);
		
		int gourpid = ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId();
		
		container.addAll(companyService.findActiveByCompanyTypeId(gourpid));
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
		tableExport.initData("Company Trader Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "CompanyTrader_Report.xlsx"));
		xlsxDownloader.extend(export);
		
		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();
			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Company Trader Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "CompanyTrader_Report.xlsx"));
			downloader.extend(exportBT);
		});
		

		return ActionLayout;
	}
	

	@SuppressWarnings({ "serial", "unchecked" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"ef55934d-4178-11e7-8868-115056be5fdf");

		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		
		container = new BeanItemContainer<>(Company.class);;
		filterTable.setContainerDataSource(container);
		
		filterTable.setColumnHeader("companyName", "公司英文名");
		filterTable.setColumnHeader("companyNameCn", "公司中文名");
		filterTable.setColumnHeader("registeredCapital", StringConstants.Registered_Capital);
		filterTable.setColumnHeader("registeredPlace", StringConstants.Registered_Place);
		filterTable.setColumnHeader("startDate", StringConstants.DC_Start_Date);
		filterTable.setColumnHeader("expiredDate", StringConstants.DC_Expired_Date);
		filterTable.setColumnHeader("expired", StringConstants.Expired);
		
		filterTable.addGeneratedColumn("expiredDate", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Company item = (Company) itemId;
				Date date = item.getExpiredDate();
				if (date == null) {
					return null;
				}

				StringBuffer buffer = new StringBuffer();
			
				if (date.before(new Date())) {
					buffer.append("<font style=\"color:red;\">");
					buffer.append(DateUtil.getDateString(date));
					buffer.append("</font>");
				} else {
					buffer.append(DateUtil.getDateString(date));
				}

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		filterTable.addGeneratedColumn("expired", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Company item = (Company) itemId;
				Date date = item.getExpiredDate();
				if (date == null) {
					return "";
				}

	
				if (date.before(new Date())) {
					return StringConstants.Expired;
				} else {
					return "";
				}
			}
		});


		filterTable.addItemClickListener(new ItemClickListener() {
			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					Company item = (Company) event.getItemId();
					Navigator navigator = UI.getCurrent().getNavigator();
					navigator.navigateTo(CompanyInfoView.COMPANY_INFO_VIEW);
					CompanyInfoView companyInfoView = (CompanyInfoView) navigator.getCurrentView();
					companyInfoView.getPresenter().findOne(item.getId());	
				}

			}
		});
		
		filterTable.setVisibleColumns("companyName", "companyNameCn", "registeredCapital", "registeredPlace", "startDate","expiredDate","expired");
		
		return filterTable;
	}
	
	@Override
	public String getPathName() {
		// TODO Auto-generated method stub
		return "Comapny Trader Report";
	}
	@Override
	public FontAwesome getPathIcon() {
		// TODO Auto-generated method stub
		return FontAwesome.FILE_WORD_O;
	}
	@Override
	public String getViewName() {
		// TODO Auto-generated method stub
		return CompanyTraderReportView;
	}
	@Override
	public String getParentViewName() {
		// TODO Auto-generated method stub
		return DerivativeView.DERIVATIVE_VIEW;
	}
	
}
