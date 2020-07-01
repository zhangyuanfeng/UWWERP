package com.bpt.ui.view.finance.tr;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.TSISwap;
import com.bpt.entity.TrRate;
import com.bpt.service.TRRateService;
import com.bpt.service.TSISwapService;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.excel.tsiSwap.TsiSwapExcelView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.finance.LC.search.LCPendingUpdateResponse;
import com.bpt.ui.view.finance.receivepayment.ReceivePayMentWindow;
import com.bpt.ui.view.physical.Contract.ContractCopyWindow;
import com.bpt.ui.view.physical.Contract.ContractFilterGenerator;
import com.bpt.ui.view.physical.Contract.LC.LCDecorator;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = TrRateView.TR_RATE_VIEW)
public class TrRateView extends ExtendedBaseView {

	public final static String TR_RATE_VIEW = "TrRateView";
	
	@Autowired
	private TRRateService trRateService;
	
	@Autowired
	private ApplicationContext context;
	
	private BeanItemContainer<TrRate> container = new BeanItemContainer<>(TrRate.class);
	
	private List<TrRate> trRateList = new ArrayList<TrRate>();;
	
	private final Logger logger = LoggerFactory.getLogger(TrRateView.class);
	
	private TableExport tableExport;
	
	private ErpPagedFilterTable<IndexedContainer> table;
	
	@PostConstruct
	private void init() {
		initUI();
		updateData();
	}
	
	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1f);
		contentLayout.addComponent(table.createControls(new PagedFilterControlConfig()));

		mainLayout.addComponent(buildActionLayout());

		setCompositionRoot(mainLayout);
	}
	
	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		Button addCOF = new Button("New COF");
		addCOF.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(addCOF);
		
		addCOF.addClickListener(e -> {
			TrRateAddWindows addWindow = new TrRateAddWindows(context);
			addWindow.setWidth("1100px");
			UI.getCurrent().addWindow(addWindow);
			
			addWindow.addCloseListener(e1->{
				updateData() ;
			});

		});
		return mainLayout;
	}
	
	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer>  buildTable() {

		table = context.getBean(ErpPagedFilterTable.class,
				"51222d2a-836b-21e7-4468-005056be5fdf");
		table.setWidth("100%");
		table.setSizeFull();
		table.setFilterBarVisible(true);

		ContractFilterGenerator contractFilterGenerator = new ContractFilterGenerator();
		contractFilterGenerator.setSelectFilterColumns("bankCode", "dataType");
		table.setFilterGenerator(contractFilterGenerator);
		
		table.setContainerDataSource(container);
		
//		table.addStyleName("erp-table erp-table-striped erp-table-hover");
		
		// 加入基础字段的列标题
		table.setColumnHeader("bankCode", "Bank");
		table.setColumnHeader("dataType", "Data Type");
		table.setColumnHeader("dataDate", "Data Date");
		table.setColumnHeader("overNightValue", "Over Night");
		table.setColumnHeader("oneWeekValue", "1W");
		table.setColumnHeader("twoWeekValue", "2W");
		table.setColumnHeader("threeWeekValue", "3W");
		table.setColumnHeader("oneMonthValue", "1M");
		table.setColumnHeader("threeMonthValue", "3M");
		table.setColumnHeader("action", "Action");
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("dataDate", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				TrRate tsiSwapTmp = (TrRate) itemId;
				if (tsiSwapTmp.getDataDate() != null)
					return new Label(sdf.format(tsiSwapTmp.getDataDate()));

				return null;
			}
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				
				TrRate tsiSwapTmp = (TrRate) itemId;
				HorizontalLayout horLayout = new HorizontalLayout();
				
				Button editBtn = new Button(StringConstants.EDIT);
				horLayout.addComponent(editBtn);
				editBtn.addStyleName("link erp-txt-blue");
				editBtn.addClickListener(e -> {
					TrRateAddWindows addWindow = new TrRateAddWindows(context);
					addWindow.setWidth("1100px");
					
					addWindow.initData(tsiSwapTmp);
					
					UI.getCurrent().addWindow(addWindow);
					
					addWindow.addCloseListener(e1->{
						updateData() ;
					});
				});

				Button delBtn = new Button(StringConstants.DELETE);
				horLayout.addComponent(delBtn);
				delBtn.addStyleName("link erp-txt-blue");
				delBtn.addClickListener(e -> {
					trRateService.delete(tsiSwapTmp);
					
					updateData() ;
				});
				
				return horLayout;
			}
		});

		table.setVisibleColumns("bankCode", "dataType", "dataDate", "overNightValue","oneWeekValue","twoWeekValue","threeWeekValue","oneMonthValue","threeMonthValue","action");

		return table;
	}

	public void updateData() {
		container.removeAllItems();
		container.addAll(trRateService.findAll());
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
		tableExport.initData("COF Report", table);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "COF_Report.xlsx"));
		xlsxDownloader.extend(export);

		table.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("COF Report", table);

			CustFileDownloader downloader = new CustFileDownloader(new StreamResource(tableExport, "COF_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}
	
	@Override
	public String getPathName() {
		return "COF Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getViewName() {
		// TODO Auto-generated method stub
		return TR_RATE_VIEW;
	}

	@Override
	public String getParentViewName() {
		// TODO Auto-generated method stub
		return FinanceView.FINANCE_VIEW;
	}
	
}
