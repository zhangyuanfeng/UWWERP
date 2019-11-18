package com.bpt.ui.view.physical.Contract.needingLC;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.ReportComment;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ReportCommentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.ContractCopyWindow;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.ContractFilterGenerator;
import com.bpt.ui.view.physical.Contract.MainDetail.ContractDetailAddView;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRequest;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.SearchContractWindow;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.Contract.amend.AmendContractEditWindow;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
//import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.TextField;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = NeedingLCContractView.NEEDING_LC_CONTRACT_VIEW)
// public class ContractView extends CustomComponent implements BaseView {
public class NeedingLCContractView extends ExtendedBaseView {
	public final static String NEEDING_LC_CONTRACT_VIEW = "needingLCContractView";

	private BeanItemContainer<NeedLCRespond> container;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ReportCommentService reportCommentService;
	@Autowired
	private ApplicationContext context;


	private TableExport tableExport;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private MainMenu mainMenu;
	
	@PostConstruct
	private void initView() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		init();
	}

	public void init() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);
		
		// 表格数据布局
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);

		mainLayout.addComponent(buildActionLayout());

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"69cbe96b-276d-41bd-a0a5-12cb3c41295c");
		filterTable.setWidth("100%");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		filterTable.addItemClickListener(new ItemClickListener() {
			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					NeedLCRespond contractRespond = (NeedLCRespond) event.getItemId();				
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(contractRespond.getContractRef()));
				}

			}
		});

		filterTable.setFilterDecorator(new PaymentDecorator());
		ContractFilterGenerator contractFilterGenerator = new ContractFilterGenerator();
		
		contractFilterGenerator.setSelectFilterColumns("contractRef", "contractStatus", "lcStatus", "beneficiary", "picName");
		
		filterTable.setFilterGenerator(contractFilterGenerator);

		container = new BeanItemContainer<NeedLCRespond>(NeedLCRespond.class);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("contractRef", StringConstants.CONTRACT_REF);
		filterTable.setColumnHeader("contractStatus", StringConstants.Contract_Status);
		filterTable.setColumnHeader("contractResourceRef", StringConstants.RESOURCE_REF);
		filterTable.setColumnHeader("vessel", StringConstants.NAMEA_OF_VESSEL);
		filterTable.setColumnHeader("beneficiary", StringConstants.LC_BENEFICIARY);
		filterTable.setColumnHeader("latestDate", StringConstants.LATEST_LC_DATE);
		filterTable.setColumnHeader("lcStatus", StringConstants.LC_STATUS);
		filterTable.setColumnHeader("requestDate", StringConstants.Request_Date);
		filterTable.setColumnHeader("updateDate", StringConstants.Update_Date);
		filterTable.setColumnHeader("requestPrice", "Request Price");
		filterTable.setColumnHeader("estLCAmount", "Est LC Amount");
		filterTable.setColumnHeader("picName", "PIC Name");
		filterTable.setColumnHeader("contractCmmt", "Contract Team Cmmt");
		filterTable.setColumnHeader("picCmmt", "PIC Cmmt");
		filterTable.setColumnHeader("checkerCmmt","Checker Cmmt");


		filterTable.addGeneratedColumn("contractRef", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NeedLCRespond contractRespond = (NeedLCRespond) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button btn = new Button(contractRespond.getContractRef());
				btn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(btn);
				btn.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(contractRespond.getContractRef()));
				});
				return btnLayout;
			}
		});

		filterTable.addGeneratedColumn("latestDate", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
					StringBuffer buffer = new StringBuffer();
					NeedLCRespond contractRespond = (NeedLCRespond) itemId;
					String lastLC = contractRespond.getLatestDate();
					
					if(lastLC!=null && !lastLC.equalsIgnoreCase("Event Not Happen")) {
						SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
						try {
							Date lastDate = format.parse(lastLC);
							Date dt = new Date();
							Calendar c = Calendar.getInstance(); 
							c.setTime(dt); 
							c.add(Calendar.DATE, 2);
							dt = c.getTime();
							if(lastDate.before(dt)) {
									buffer.append("<font style=\"color:red;\">");
									buffer.append(lastLC);
									buffer.append("</font>");
							}else {
								buffer.append(lastLC);
							}
						} catch (ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					}else if(lastLC!=null){
						buffer.append(lastLC);
					}
					
					return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		filterTable.addGeneratedColumn("contractCmmt", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NeedLCRespond contractRespond = (NeedLCRespond) itemId;
				String key_comment = contractRespond.getContractCmmt();
				String key_Name = "ctr"+contractRespond.getContractResourceRef();
				TextField button = new TextField();
				if(key_comment!=null)
					button.setValue(key_comment);
				button.addValueChangeListener(e -> {
					String reportName = "LC Need";
					ReportComment reportComment = new ReportComment();
					List<ReportComment> reportComments = reportCommentService.findByReportNameAndKeyName(reportName, key_Name);
					if(reportComments.size()>0){
						reportComment = reportComments.get(0);
					}
					if(reportComment.getId() ==null){
						reportComment = new ReportComment(); 
						reportComment.setKeyName(key_Name);
						reportComment.setReportName(reportName);
					}
					reportComment.setKeyComment(button.getValue());
					reportComment.setKeyDate(new Date());
					reportCommentService.save(reportComment);
					NotificationUtil.success("Contract Team Comment Update Success.");
					contractRespond.setContractCmmt(button.getValue());
				});
				return button;
			}
		});

		filterTable.addGeneratedColumn("picCmmt", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NeedLCRespond contractRespond = (NeedLCRespond) itemId;
				String key_comment = contractRespond.getPicCmmt();
				String key_Name = "pic"+contractRespond.getContractResourceRef();
				TextField button = new TextField();
				if(key_comment!=null)
					button.setValue(key_comment);
				button.addValueChangeListener(e -> {
					String reportName = "LC Need";
					ReportComment reportComment = new ReportComment();
					List<ReportComment> reportComments = reportCommentService.findByReportNameAndKeyName(reportName, key_Name);
					if(reportComments.size()>0){
						reportComment = reportComments.get(0);
					}
					if(reportComment.getId() ==null){
						reportComment = new ReportComment(); 
						reportComment.setKeyName(key_Name);
						reportComment.setReportName(reportName);
					}
					reportComment.setKeyComment(button.getValue());
					reportComment.setKeyDate(new Date());
					reportCommentService.save(reportComment);
					NotificationUtil.success("PIC Comment Update Success.");
					contractRespond.setPicCmmt(button.getValue());
				});
				return button;
			}
		});
		
		filterTable.addGeneratedColumn("checkerCmmt", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NeedLCRespond contractRespond = (NeedLCRespond) itemId;
				String key_comment = contractRespond.getCheckerCmmt();
				String key_Name = "check"+contractRespond.getContractResourceRef();
				TextField button = new TextField();
				if(key_comment!=null)
					button.setValue(key_comment);
				button.addValueChangeListener(e -> {
					String reportName = "LC Need";
					ReportComment reportComment = new ReportComment();
					List<ReportComment> reportComments = reportCommentService.findByReportNameAndKeyName(reportName, key_Name);
					if(reportComments.size()>0){
						reportComment = reportComments.get(0);
					}
					if(reportComment.getId() ==null){
						reportComment = new ReportComment(); 
						reportComment.setKeyName(key_Name);
						reportComment.setReportName(reportName);
					}
					reportComment.setKeyComment(button.getValue());
					reportComment.setKeyDate(new Date());
					reportCommentService.save(reportComment);
					NotificationUtil.success("Checker Comment Update Success.");
					contractRespond.setCheckerCmmt(button.getValue());
				});
				return button;
			}
		});
		filterTable.setVisibleColumns("contractRef", "contractStatus", "contractResourceRef", 
				"vessel", "beneficiary", "latestDate", "lcStatus", "requestDate","updateDate", "requestPrice","estLCAmount", "picName", "contractCmmt", "picCmmt", "checkerCmmt");
		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		if (isAccessible()) {
			refresh();
		} else {
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	public void refresh() {
		container.removeAllItems();
		List<NeedLCRespond> respondOfferList = contractService.queryNeedingLCContract(mainMenu.getCompanyTeamId());
		container.addAll(respondOfferList);
	}
		

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		Button refresh = new Button("Refresh");
		refresh.setIcon(FontAwesome.REFRESH);
		refresh.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(refresh);
		
		refresh.addClickListener(e->{
			refresh();
		});

		return mainLayout;
	}
	
	@Override
	public String getPathName() {
		return "Contract Needing the LC";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return NEEDING_LC_CONTRACT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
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
		tableExport.initData("Contract Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "Contract_Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Contract Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "Contract_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}
}
