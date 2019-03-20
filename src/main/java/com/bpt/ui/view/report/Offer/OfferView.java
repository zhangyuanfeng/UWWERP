package com.bpt.ui.view.report.Offer;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
//import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = OfferView.OFFER_VIEW)
public class OfferView extends CustomComponent implements BaseView {
	public final static String OFFER_VIEW = "OfferView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private ErpIndexedContainer container;
	/**
	 * 列名
	 */
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();

	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;


	private TableExport tableExport;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.Offer_Report_Query);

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
	}

	/**
	 * 查询和处理数据
	 */
	private void ProcessingData(String fileName) {
		// 获取所需数据
		
		String sql = reportService.getSQL(fileName);
		
		sql += " where ( c.trader_id = '" + getCurrentUser().getId() + "' OR "
				+ getCurrentUser().getId() + " in (select um.user_id from user_memeber um WHERE "
				+ " um.team_id = 1 or um.team_id = 3 or um.team_id = c.profit_center_id or team_id = c.cost_center ) ) ";
		
		datas = reportService.findMapObjBySQL(sql);
		tabsMap.put("Ref", String.class.getName());
		tabsMap.put("Status", String.class.getName());
		tabsMap.put("ContractRole", String.class.getName());
		tabsMap.put("Counterparty", String.class.getName());
		tabsMap.put("ContractResourceRef", String.class.getName());
		tabsMap.put("Commodity", String.class.getName());
		tabsMap.put("Quantity", BigDecimal.class.getName());
		tabsMap.put("Price", String.class.getName());
		tabsMap.put("OperationUser", String.class.getName());
		tabsMap.put("OfferDate", Date.class.getName());
		tabsMap.put("createDate", Date.class.getName());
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
		tableExport.initData("Offer Report", pagedFilterTable);

		CustFileDownloader xlsxDownloader = new CustFileDownloader(new StreamResource(tableExport, "Offer_Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Offer Report", pagedFilterTable);

			CustFileDownloader downloader = new CustFileDownloader(new StreamResource(tableExport, "Offer_Report.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					com.vaadin.v7.data.Item item = event.getItem();
					String contractId = (String) item.getItemProperty("Ref").getValue();
					Contract contract = contractService.findByContractId(contractId);
					if (contract.getStatusId().getStatusName().startsWith("Offer")) {
						UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
						IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contract);
					} else {
						UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
						ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contract);
					}
				}

			}
		});

		return ActionLayout;
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"b80a9deb-8979-11e7-8868-005056be5fdf");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		// filterTable.setFilterDecorator(new OfferFilterDecorator());
		OfferFilterGenerator offerFilterGenerator = new OfferFilterGenerator();
		offerFilterGenerator.setSelectFilterColumns("Ref","Counterparty", "ContractResourceRef","Commodity");
		filterTable.setFilterGenerator(offerFilterGenerator);
		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);
		container.addAll(datas);
		return filterTable;
	}



	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.Offer_Report;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return OFFER_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
