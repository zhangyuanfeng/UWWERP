package com.bpt.ui.view.excel.tradeRecord;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.TradeRecord;
import com.bpt.service.BLPoolService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.TradeRecordService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.finance.receivepayment.BrowseReceivePayMent;
import com.bpt.ui.view.finance.receivepayment.EditReceivePayMent;
import com.bpt.ui.view.finance.receivepayment.ReceivePayMentWindow;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.ContractFilterGenerator;
import com.bpt.ui.view.physical.Contract.LC.LCDecorator;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.report.Resource.ResourceFilterGenerator;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.bpt.entity.BLPool;
import com.bpt.entity.Commodity;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = TradeRecordCNView.TradeRecordCN_VIEW)
public class TradeRecordCNView extends CustomComponent implements BaseView {
	public final static String TradeRecordCN_VIEW = "TradeRecordCNView";

	@Autowired
	private ApplicationContext context;
	@Autowired
	private TradeRecordService tradeRecordService;
	@Autowired
	private CommodityService commodityService;
	private ErpPagedFilterTable<IndexedContainer> table;
	private BeanItemContainer<TradeRecord> container;
	private Button addBtn;
	
	private TableExport tableExport;
	
	@PostConstruct
	private void init() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.setWidth("100%");
		addBtn = new Button(StringConstants.Add_New_Record);
		addBtn.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(addBtn);
		btnLayout.setComponentAlignment(addBtn, Alignment.MIDDLE_RIGHT);
		mainLayout.addComponent(btnLayout);

		addBtn.addClickListener(e -> {
			AddTradeRecordCNWindow window = context.getBean(AddTradeRecordCNWindow.class);
			window.initData(new TradeRecord());
			
			window.addCloseListener(e1->{
				refreshData();
			});
			UI.getCurrent().addWindow(window);
		});
		
		// 表格
		table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);
		
		mainLayout.addComponent(buildActionLayout());
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {

		ErpPagedFilterTable<IndexedContainer> table = context.getBean(ErpPagedFilterTable.class,
				"b6165024-98f9-11e7-8868-005056be5fdf");

		table.setSizeFull();
		table.setFilterBarVisible(true);
		
		ResourceFilterGenerator rfg = new ResourceFilterGenerator();
		rfg.setSelectFilterColumns("commodityName");
		// rfg.setFilterItems(filterItems);
		table.setFilterGenerator(rfg);
		
		container = new BeanItemContainer<>(TradeRecord.class);
		table.setContainerDataSource(container);
	
		// 控制标题
		table.setColumnHeader("commodityName", StringConstants.COMMODITY);
		table.setColumnHeader("price", StringConstants.PRICE);
		table.setColumnHeader("qty", StringConstants.Qty);
		table.setColumnHeader("tradeDate", StringConstants.trade_date);
		table.setColumnHeader("port", StringConstants.PORT);
		table.setColumnHeader("fe", StringConstants.FE);
		table.setColumnHeader("comment", StringConstants.Comment);
		table.setColumnHeader("action", StringConstants.ACTION);
		
		table.addGeneratedColumn("port", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				TradeRecord item = (TradeRecord) itemId;
				if(item.getPort()!=null)
					return item.getPort().getName();
				else
					return "";
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TradeRecord elementData = (TradeRecord) itemId;
				HorizontalLayout horLayout = new HorizontalLayout();
				Integer id =  elementData.getId();
				Button editBtn = new Button(StringConstants.EDIT);
				editBtn.addStyleName("link");
				horLayout.addComponent(editBtn);
				
				editBtn.addClickListener(e -> {
					AddTradeRecordCNWindow window = context.getBean(AddTradeRecordCNWindow.class);
					window.initData(elementData);
					UI.getCurrent().addWindow(window);
					
					window.addCloseListener(e1->{
						refreshData();
					});
				});
				
				ConfirmButton cancelBtn = new ConfirmButton(StringConstants.Cancel,
						StringConstants.CONFIRM_CANCEL);
				cancelBtn.addStyleName("link");
				horLayout.addComponent(cancelBtn);
				cancelBtn.addClickListener(e -> {
					tradeRecordService.delete(elementData);
					refreshData();
				});
				return horLayout;
			}
		});
		
		table.setVisibleColumns("commodityName", "price", "qty", "tradeDate", "port","fe","comment","action");

		return table;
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
		tableExport.initData("RMBTrading Report", table);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "RMBTrading_Report.xlsx"));
		xlsxDownloader.extend(export);

		table.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("RMBTrading Report", table);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "RMBTrading_Report.xlsx"));
			downloader.extend(exportBT);
		});


		return ActionLayout;
	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		refreshData();
	}

	public void refreshData() {
		container.removeAllItems();
		container.addAll(tradeRecordService.findByTradeType(ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem()));
	}

	@Override
	public String getPathName() {
		return "Trade Record CN";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE;
	}

	@Override
	public String getViewName() {
		return TradeRecordCN_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}

}
