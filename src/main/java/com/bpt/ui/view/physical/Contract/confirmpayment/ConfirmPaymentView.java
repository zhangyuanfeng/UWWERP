package com.bpt.ui.view.physical.Contract.confirmpayment;


import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.ContractPayment;
import com.bpt.service.ConfirmPaymentSearchService;
import com.bpt.service.ContractPaymentService;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.Contract.confirmpayment.search.ConfirmPaymentRequest;
import com.bpt.ui.view.physical.Contract.confirmpayment.search.ConfirmPaymentResponse;
import com.bpt.ui.view.physical.Contract.confirmpayment.search.ConfirmPaymentSearch;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ConfirmPaymentView.CONFIRMPAYMENT_VIEW)
public class ConfirmPaymentView extends ExtendedBaseView {

	public final static String CONFIRMPAYMENT_VIEW = "confirmPaymentView";


	@Autowired
	private ApplicationContext context;
	@Autowired
	private ConfirmPaymentSearchService confirmPaymentSearchService;
	@Autowired
	private ContractPaymentService contractPaymentService;
	
	private TableExport tableExport;
	
	private BeanItemContainer<ConfirmPaymentResponse> container;
	private ConfirmPaymentRequest confirmPaymentRequest = new ConfirmPaymentRequest();

	private ErpPagedFilterTable<IndexedContainer> table;

	public ConfirmPaymentView() {

	}
	
	public void updateData() {
		List<ConfirmPaymentResponse> confirmPaymentResponses = confirmPaymentSearchService
				.findContractPaymentBySql(confirmPaymentRequest);
		container.removeAllItems();
		container.addAll(confirmPaymentResponses);
	}

	@PostConstruct
	private void init() {
		initUI();
		initData();
	}

	public void initUI() {
		setSizeFull();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 表格
		table = buildPagedFilterTable();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);
		
		mainLayout.addComponent(buildActionLayout());
		
		setSizeFull();
		setCompositionRoot(mainLayout);

	}

	public void initData() {
		updateData();
	}

	public void refresh() {
		initData();
	}
	

	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = context.getBean(ErpPagedFilterTable.class, "2b069c1d-896e-11e7-8868-005056be5fdf");
		table.setSizeFull();
		table.setFilterBarVisible(true);

		table.setFilterDecorator(new PaymentDecorator());

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("paymentDate", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ConfirmPaymentResponse confirmPaymentResponse = (ConfirmPaymentResponse) itemId;
				if (confirmPaymentResponse.getPaymentDate() != null) {
					return new Label(sdf.format(confirmPaymentResponse.getPaymentDate()));
				} else {
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				HorizontalLayout horLayout = new HorizontalLayout();

				ConfirmPaymentResponse confirmPaymentResponse = (ConfirmPaymentResponse) itemId;
				Button confirmBtn = new Button(StringConstants.Confirm);
				confirmBtn.addStyleName("erp-txt-blue link");
				horLayout.addComponent(confirmBtn);
				confirmBtn.addClickListener(e -> {
					ContractPayment contractPayment = contractPaymentService
							.findById(confirmPaymentResponse.getPaymentId());
					ConfirmPaymentWindow window = context.getBean(ConfirmPaymentWindow.class);
					window.initData(contractPayment);
					UI.getCurrent().addWindow(window);
				});

				return horLayout;
			}
		});

		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		table.setFilterGenerator(erpFilterGenerator);
		
		container = new BeanItemContainer<>(ConfirmPaymentResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("paymentRef", StringConstants.Payment_Ref);
		table.setColumnHeader("contractNo", StringConstants.CONTRACT_REF);
		table.setColumnHeader("lcRef", StringConstants.LC_Reference);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("paymentTerm", StringConstants.Payment_Terms);
		table.setColumnHeader("invoiceType", StringConstants.Invoice_Type);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		table.setColumnHeader("bank", StringConstants.Bank);
		table.setColumnHeader("accountNo", StringConstants.USER_ACCOUNT);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("paymentParty", StringConstants.PAYMENT_PARTY);
		table.setColumnHeader("paymentDate", StringConstants.Payment_Date);
		table.setColumnHeader("creatDate", StringConstants.Creat_Date);
		table.setColumnHeader("creatBy", StringConstants.Creat_By);
		table.setColumnHeader("action", StringConstants.ACTION);

		// 控制排序和字段
		table.setVisibleColumns("paymentRef","contractNo","lcRef", "counterParty", "paymentTerm", "amount", "currency", "paymentRole",
				"bank", "accountNo", "resourceRef", "paymentParty", "paymentDate", "creatDate", "creatBy", "action");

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
		tableExport.initData("ConfirmPayment Report", table);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "ConfirmPayment_Report.xlsx"));
		xlsxDownloader.extend(export);

		table.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("ConfirmPayment Report", table);

			CustFileDownloader downloader = new CustFileDownloader(
					new StreamResource(tableExport, "ConfirmPayment_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		if(isAccessible()){
			refresh();
		}else{
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	@Override
	public String getPathName() {
		return "Fund Received Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return CONFIRMPAYMENT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

}
