package com.bpt.ui.view.physical.noticeofdebet;

import java.math.BigDecimal;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.NoticeDebet;
import com.bpt.entity.NoticeDebetDetail;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.NoticeDebetDetailService;
import com.bpt.ui.view.physical.Contract.loi.template.ExcelTemplate;
import com.bpt.ui.view.physical.noticeofdebet.template.NoticeDebetFile;
import com.bpt.util.FormatUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseNoicedebetWindow extends Window{
	
	private Label noticeDebetRefValue;
	private Label noticeDebetTypeBox;
	private Label counterPartyBox;
	private Label amountValue;
	private Label noticeDateValue;
	private Label createByBox;
	private Label createTimeValue;
	private Table infoTable;
	private Button noticeDebetDownload;
	
	private NoticeDebet noticeDebet;
	
	private BeanItemContainer<NoticeDebetDetail>   noticeDebetDetailContainer;
	@Autowired
	private NoticeDebetDetailService noticeDebetDetailService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ApplicationContext context;
	
	@PostConstruct
	public void init(){
		initUI();
	}
	
	public void initUI(){
		setCaption(StringConstants.Browse_Debet);
		setWidth("800px");
		center();
		setModal(true);
		
		Panel panel =new Panel();
		
		VerticalLayout mainLayout=new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		panel.setContent(mainLayout);
		
		//催款信息
		GridLayout grid=buildGrid();
		mainLayout.addComponent(grid);
		
		//显示信息标题
		HorizontalLayout infoLayout=new HorizontalLayout();
		Label label=new Label(StringConstants.INFORMATION_OF_INVOICE);
		infoLayout.addComponent(label);
		infoLayout.setComponentAlignment(label, Alignment.MIDDLE_CENTER);
		mainLayout.addComponent(infoLayout);
		
		//已选择的发票信息
		Table table=buildTable();
		mainLayout.addComponent(table);
		
		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-mb-15");
		ActionLayout.setWidth("100%");
		mainLayout.addComponent(ActionLayout);
		
		noticeDebetDownload = new Button("Download : Generate Notice Debet");
		ActionLayout.addComponent(noticeDebetDownload);
		ActionLayout.setComponentAlignment(noticeDebetDownload, Alignment.MIDDLE_RIGHT);
		noticeDebetDownload.addStyleName("erp-btn erp-primary erp-mr-5");

		setContent(panel);
	}
	
	//催款信息
	public GridLayout buildGrid(){
		GridLayout infoGrid=new GridLayout(4,6);
		infoGrid.setWidth("100%");
		infoGrid.addStyleName("erp-form-view");
		
		//催款单号
		Label debetNoticeRefLabel=new Label(StringConstants.NOTICE_DEBET_REF);
		debetNoticeRefLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(debetNoticeRefLabel,0,0);
		noticeDebetRefValue=new Label();
		noticeDebetRefValue.addStyleName("erp-form-control");
		infoGrid.addComponent(noticeDebetRefValue,1,0);
		
		//type
		Label noticeTypeLabel=new Label(StringConstants.NOTICE_TYPE);
		noticeTypeLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(noticeTypeLabel,2,0);
		noticeDebetTypeBox=new Label();
		noticeDebetTypeBox.addStyleName("erp-form-control");
		infoGrid.addComponent(noticeDebetTypeBox,3,0);
		
		//counterParty
		Label counterPartyLabel=new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(counterPartyLabel,0,1);
		counterPartyBox=new Label();
		counterPartyBox.addStyleName("erp-form-control");
		infoGrid.addComponent(counterPartyBox,1,1);
		
		//amount
		Label amountLabel=new Label(StringConstants.AMOUNT);
		amountLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(amountLabel,2,1);
		amountValue=new Label();
		amountValue.addStyleName("erp-form-control");
		infoGrid.addComponent(amountValue,3,1);
		
		//notice_date
		Label noticeDateLabel=new Label(StringConstants.NOTICE_DATE);
		noticeDateLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(noticeDateLabel,0,2);
		noticeDateValue=new Label();
		noticeDateValue.addStyleName("erp-form-control");
		infoGrid.addComponent(noticeDateValue,1,2);
		
		//createBy
		Label createByLabel=new Label(StringConstants.CREATE_BY);
		createByLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(createByLabel,2,2);
		createByBox=new Label();
		createByBox.addStyleName("erp-form-control");
		infoGrid.addComponent(createByBox,3,2);
    
		//createTime
		Label createTimeLabel=new Label(StringConstants.CREATE_DATE);
		createTimeLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(createTimeLabel,0,3);
		createTimeValue=new Label();
		createTimeValue.addStyleName("erp-form-control");
		infoGrid.addComponent(createTimeValue,1,3);		
		return infoGrid;		
	}
	
	//发票的信息显示
	public Table buildTable(){
		infoTable=new Table();
		infoTable.setWidth("100%");
		infoTable.addStyleName("erp-table erp-table-striped");
		infoTable.setPageLength(3);
		List<NoticeDebetDetail> noticeDebetDetailList=noticeDebetDetailService.findByNoticeDebet(noticeDebet);
		noticeDebetDetailContainer=new BeanItemContainer<NoticeDebetDetail>(NoticeDebetDetail.class);
		noticeDebetDetailContainer.addAll(noticeDebetDetailList);
		infoTable.setContainerDataSource(noticeDebetDetailContainer);
		infoTable.setColumnHeader("invoiceId", "Invoice ID");
		infoTable.setColumnHeader("invoiceRef", "Invoice Ref");
		infoTable.setColumnHeader("invoiceType", "Invoice Type");
		infoTable.setColumnHeader("counterParty", "Counter Party");
		infoTable.setColumnHeader("invoiceDetail", "Invoice Detail");
		infoTable.setColumnHeader("amount", "Total Amount");
		infoTable.setColumnHeader("currency", "Currency");

		infoTable.addGeneratedColumn("invoiceId", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebetDetail noticeDebetDetail=(NoticeDebetDetail) itemId;
				return new Label(noticeDebetDetail.getContractInvoice().getId().toString());
			}
		});
		infoTable.addGeneratedColumn("invoiceRef", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebetDetail noticeDebetDetail=(NoticeDebetDetail) itemId;
				return new Label(noticeDebetDetail.getContractInvoice().getInvoiceRef());
			}
		});

		infoTable.addGeneratedColumn("invoiceType", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebetDetail noticeDebetDetail=(NoticeDebetDetail) itemId;
				return new Label(noticeDebetDetail.getContractInvoice().getInvoiceType().getName());
			}
		});

		infoTable.addGeneratedColumn("counterParty", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebetDetail noticeDebetDetail=(NoticeDebetDetail) itemId;
				return new Label(noticeDebetDetail.getContractInvoice().getCounterpartyId().getCompanyName());
			}
		});

		infoTable.addGeneratedColumn("invoiceDetail", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebetDetail noticeDebetDetail=(NoticeDebetDetail) itemId;
				return new Label(noticeDebetDetail.getContractInvoice().getDetail());
			}
		});

		infoTable.addGeneratedColumn("amount", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebetDetail noticeDebetDetail=(NoticeDebetDetail) itemId;
				BigDecimal amount = noticeDebetDetail.getContractInvoice().getAmount();
				if(noticeDebetDetail.getContractInvoice().getPaymentRole().getId().intValue() != ItemEnum.getInstance().PAYMENT_ROLE_AR.getItem().getId().intValue()){
					amount = amount.multiply(new BigDecimal("-1"));
				}
				return new Label(FormatUtil.formatBigDecimal(amount));
			}
		});

		infoTable.addGeneratedColumn("currency", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebetDetail noticeDebetDetail=(NoticeDebetDetail) itemId;
				return new Label(noticeDebetDetail.getContractInvoice().getCurrency().getName());
			}
		});

		infoTable.setVisibleColumns("invoiceId", "invoiceRef", "invoiceType", "counterParty", "invoiceDetail",
				"amount", "currency");
		
		return infoTable;
	}
	
	public void initData(NoticeDebet noticeDebet){
		this.noticeDebet=noticeDebet;
		if(!noticeDebet.getDebetNoticeRef().equals(""))
		noticeDebetRefValue.setValue(noticeDebet.getDebetNoticeRef());
		if(noticeDebet.getCounterParty() != null)
	      counterPartyBox.setValue(noticeDebet.getCounterParty().getCompanyCode());
		if(noticeDebet.getNoticeType() != null)
			noticeDebetTypeBox.setValue(noticeDebet.getNoticeType().getName());
		if(noticeDebet.getAmount() != null)
		amountValue.setValue(FormatUtil.formatBigDecimal(noticeDebet.getAmount()));
		if(noticeDebet.getCreateBy()!=null)
		createByBox.setValue(noticeDebet.getCreateBy().getUserid());
		if(noticeDebet.getCreateTime() != null)
		createTimeValue.setValue(noticeDebet.getCreateTime().toString());
		if(noticeDebet.getNoticeDate() != null)
		noticeDateValue.setValue(noticeDebet.getNoticeDate().toString());
		
		noticeDebetDetailContainer.removeAllItems();
		noticeDebetDetailContainer.addAll(noticeDebetDetailService.findByNoticeDebet(noticeDebet));
		
		NoticeDebetFile noticeDebetFile = context.getBean(NoticeDebetFile.class);
		ExcelTemplate excelTemplate = context.getBean(ExcelTemplate.class);
		
		// 根据合同数据以及模板文件，进行初始化
		
		List<NoticeDebetDetail> detailList = noticeDebetDetailService.findByNoticeDebet(noticeDebet);
		
		Contract contract = new Contract();
		
		for (NoticeDebetDetail datail : detailList) {
			ContractInvoice invoice = datail.getContractInvoice();
			if (invoice == null)
					continue;
			
			List<ContractInvoiceDetail> invoiceDetailList = contractInvoiceDetailService
					.findByContractInvoice(invoice);
			if (!ObjectUtils.isEmpty(invoiceDetailList)) {
				ContractCost contractCost = invoiceDetailList.get(0).getContractCost();
	
				contract = contractCost.getContract();
				
				break;
			}
		
		}
		
		if(contract.getProfitCenter()!=null&&contract.getProfitCenter().getId().intValue()==40)
			excelTemplate.initData(noticeDebetFile.getConfig(noticeDebet), "NoticeDebet_FC.xlsx");
		else
			excelTemplate.initData(noticeDebetFile.getConfig(noticeDebet), "NoticeDebet.xlsx");
		StreamResource streamResource = new StreamResource(excelTemplate, "NoticeDebet.xlsx");
		FileDownloader fileDownloader = new FileDownloader(streamResource);
		fileDownloader.extend(noticeDebetDownload);
	}

}
