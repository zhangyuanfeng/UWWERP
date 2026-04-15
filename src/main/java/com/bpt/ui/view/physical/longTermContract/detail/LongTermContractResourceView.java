package com.bpt.ui.view.physical.longTermContract.detail;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Contractresource;
import com.bpt.entity.LongTermContract;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@Component
@UIScope
@SuppressWarnings("serial")
public class LongTermContractResourceView extends CustomComponent {

	private LongTermContract contract;
	
	@Autowired
	private ContractService contractService;
	
	
	@Autowired
	private ContractresourceService contractresourceService;
	
	@Autowired
	private ApplicationContext context;
	
	private ERPPanel panel;
	
	private Table table;
	
	private BeanItemContainer<Contract> container;
	
	private TableExport tableExport;
	
	public LongTermContractResourceView (@Autowired ApplicationContext context) {
		this.context = context;
		contractService = context.getBean(ContractService.class);
		setCaption("SubContracts");
	}
	
	@PostConstruct
	private void init() {
		initUI();
	}
	
	public void initData(LongTermContract contract) {
		// TODO Auto-generated method stub
		this.contract = contract;
		
		container.removeAllItems();
		container.addAll(contractService.findByLongTermContract(contract));
		
	}

	public void initUI() {
		//
		setSizeFull();
		// 主布局
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);
		
		// 自定义容器
		panel = new ERPPanel();
		panel.setHeader(StringConstants.CONTRACT_REFERENCE);
		mainLayout.addComponent(panel);
		
		// 表格
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		panel.addBodyContent(table);
		
		mainLayout.addComponent(buildActionLayout());
		
		//
		container = new BeanItemContainer<Contract>(Contract.class);
		table.setContainerDataSource(container);
		
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REF);
		table.setColumnHeader("profitCenter", StringConstants.ProfitCenter);
		table.setColumnHeader("statusName", StringConstants.Contract_Status);
		table.setColumnHeader("shipName", StringConstants.NAMEA_OF_VESSEL);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("regardAs", StringConstants.Regard_as_Counterpart);
		table.setColumnHeader("qty", StringConstants.Qty);
		table.setColumnHeader("contractResourceRef", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("laycan", StringConstants.LAYCAN);
		
		table.addGeneratedColumn("contractRef", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contractRespond = (Contract) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button btn = new Button(contractRespond.getContractId());
				btn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(btn);
				btn.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractRespond);
				});

				return btnLayout;
			}
		});
		
		table.addGeneratedColumn("profitCenter", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contractRespond = (Contract) itemId;
				return contractRespond.getProfitCenter()!=null?contractRespond.getProfitCenter().getName():"";
			}
		});
		
		table.addGeneratedColumn("counterParty", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contractRespond = (Contract) itemId;
				return contractRespond.getCounterpartyId()!=null?contractRespond.getCounterpartyId().getCompanyName():"";
			}
		});
		
		table.addGeneratedColumn("regardAs", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contractRespond = (Contract) itemId;
				return contractRespond.getRegardCounterpartyId()!=null?contractRespond.getRegardCounterpartyId().getCompanyName():"";
			}
		});
		
		table.addGeneratedColumn("qty", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contractRespond = (Contract) itemId;
				List<Contractresource> resourceList = contractresourceService.findByContract(contractRespond);
				BigDecimal totalQty = new BigDecimal("0");
				for(Contractresource resource:resourceList) {
					totalQty = totalQty.add(resource.getQuantity());
				}
				return totalQty;
			}
		});
		
		table.addGeneratedColumn("statusName", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contractRespond = (Contract) itemId;
				return contractRespond.getStatusId()!=null?contractRespond.getStatusId().getStatusName():"";
			}
		});
		
		table.addGeneratedColumn("shipName", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contractRespond = (Contract) itemId;
				String shipName = contractService.findShipNameByContract(contractRespond);
				return shipName;
			}
		});
		
		table.addGeneratedColumn("contractResourceRef", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contractRespond = (Contract) itemId;
				String commodity = contractService.findReousrceNameByContract(contractRespond);
				return commodity;
			}
		});
		
		table.addGeneratedColumn("laycan", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Contract contractRespond = (Contract) itemId;
				List<Contractresource> resourceList = contractresourceService.findByContract(contractRespond);
				if(resourceList.size()>0) {
					Contractresource resource = resourceList.get(0);
					if(resource.getLaycanStartDate()!=null && resource.getLaycanEndDate()!=null) {
						SimpleDateFormat sdf = new SimpleDateFormat("yy-MM-dd");
						String laycanStart = sdf.format(resource.getLaycanStartDate());
						String laycanEnd = sdf.format(resource.getLaycanEndDate());
						return laycanStart + " to "+laycanEnd;
					}else {
						return "";
					}
				}else {
					return "";
				}
			}
		});
		
		table.setVisibleColumns("contractRef", "profitCenter", "statusName", "contractResourceRef", "regardAs","qty","shipName", "counterParty","laycan");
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
		tableExport.initData("LTC Subcontract Report", table);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "LTC_Subcontract_Report.xlsx"));
		xlsxDownloader.extend(export);

		table.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("LTC Subcontract Report", table);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "LTC_Subcontract_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}
	
}
