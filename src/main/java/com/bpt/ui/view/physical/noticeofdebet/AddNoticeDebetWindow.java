package com.bpt.ui.view.physical.noticeofdebet;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Item;
import com.bpt.entity.NoticeDebet;
import com.bpt.entity.NoticeDebetDetail;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ItemService;
import com.bpt.service.NoticeDebetDetailService;
import com.bpt.service.NoticeDebetService;
import com.bpt.service.UserService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button.ClickEvent;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddNoticeDebetWindow extends Window{
	
	private Button submitBtn;
	private TextField noticeDebetRefValue;
	private ComboBox noticeDebetTypeBox;
	private ComboBox counterPartyBox;
	private TextField amountValue;
	private DateField noticeDateValue;
	private ComboBox createByBox;
	private DateField createTimeValue;
	private Button addInvoiceBtn;
	private BeanItemContainer<Item> typeContainer;
	private BeanItemContainer<Company> companyContainer;
	private BeanItemContainer<User> usercontainer;
	
	private Table infoTable;
	private int j = 1;
	private List<NoticeDebetDetail> noticeDebetDetailList;
	
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private UserService userService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private NoticeDebetDetailService  noticeDebetDetailService;
	@Autowired
	private NoticeDebetService noticeDebetService;
	
	private NoticeDebet noticeDebet;
	private NoticeDebetDetail noticeDebetDetail;
	
	@PostConstruct
	public void init(){
		noticeDebetDetailList= new Vector(); 
		initUI();
		initEvent();		
	}
	
	public void initUI(){
		setCaption("Add Debet");
		setWidth("800px");
		center();
		setModal(true);
		
		Panel panel =new Panel();
		
		VerticalLayout mainLayout=new VerticalLayout();
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		
		//催款信息
		GridLayout grid=buildGrid();
		mainLayout.addComponent(grid);
		
		//添加发票按钮
		HorizontalLayout addInvoiceLayout=new HorizontalLayout();
		addInvoiceLayout.setWidth("100%");
		addInvoiceBtn=new Button(StringConstants.ADD_INVOICE);
		addInvoiceBtn.addStyleName("erp-btn erp-primary");
		addInvoiceLayout.addComponent(addInvoiceBtn);
		addInvoiceLayout.setComponentAlignment(addInvoiceBtn, Alignment.MIDDLE_CENTER);		
		mainLayout.addComponent(addInvoiceLayout);
		
		//已选择的发票信息
		Table table=buildTable();
		mainLayout.addComponent(table);
		
		//提交按钮
		submitBtn=new Button(StringConstants.SUBMIT);
		submitBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submitBtn);
		mainLayout.setComponentAlignment(submitBtn, Alignment.MIDDLE_CENTER);
		
		setContent(panel);
	}
	
	
	public void initEvent(){
		
		//添加发票按钮
		addInvoiceBtn.addClickListener(e->{
			SelectDebetInvoiceWindow window= context.getBean(SelectDebetInvoiceWindow.class,this);
			window.initData(noticeDebetDetailList);
			UI.getCurrent().addWindow(window);
		});
		
		//提交按钮
		submitBtn.addClickListener(e->{
			noticeDebet=new NoticeDebet();
			if(!submitBefore()){
				return;
			}
			noticeDebet.setDebetNoticeRef(noticeDebetRefValue.getValue());
			noticeDebet.setNoticeType((Item) noticeDebetTypeBox.getValue());
			noticeDebet.setCounterParty((Company) counterPartyBox.getValue());		
			noticeDebet.setCreateBy((User) createByBox.getValue());
			noticeDebet.setCreateTime(createTimeValue.getValue());
			noticeDebet.setNoticeDate(noticeDateValue.getValue());
						
			List<NoticeDebetDetail> noticeDebetDetailList=checkDetailTable();
			if(noticeDebetDetailList==null){
				 return;
			}
			
			noticeDebet.setAmount(new Double(amountValue.getValue()));
			noticeDebet=noticeDebetService.save(noticeDebet);
			
			for(NoticeDebetDetail noticeDebetDetail:noticeDebetDetailList){
				noticeDebetDetail.setNoticeDebet(noticeDebet);
			}
			noticeDebetDetailService.save(noticeDebetDetailList);
			
			submitAfter();
		});
	}
	
	//在选择发票弹出窗，选择了发票提交后，进行table中数据的添加
	public void initEditNoticeDebet(List<NoticeDebetDetail> noticeDebetDetailList) {		
		Set<Integer> existSet = new HashSet<Integer>();
		 //"当前催款详细"保存到集合中
		for (NoticeDebetDetail noticeDebetDetail : this.noticeDebetDetailList) {
			existSet.add(noticeDebetDetail.getId());
		}
		
		//遍历由"发票弹出窗选出的发票",添加到table中
		for (NoticeDebetDetail noticeDebetDetail : noticeDebetDetailList) {		
				Label invoiceRef = new Label(noticeDebetDetail.getContractInvoice().getInvoiceRef());
				Label invoiceType = new Label();
				if (noticeDebetDetail.getContractInvoice().getInvoiceType() != null) {
					invoiceType.setValue(noticeDebetDetail.getContractInvoice().getInvoiceType().getName());
				}
				Label invoiceDetail = new Label(noticeDebetDetail.getContractInvoice().getDetail());
				Label counterParty = new Label(noticeDebetDetail.getContractInvoice().getCounterpartyId().getCompanyCode());			
				Label amount = new Label(noticeDebetDetail.getContractInvoice().getAmount().toString());

				Label currency = new Label(noticeDebetDetail.getContractInvoice().getCurrency().getName());
				TextField debetAmount = new TextField();
				debetAmount.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
						"The Pay Amount Value is a Double and has 1-3 decimal places."));
				Label invoiceId = new Label(noticeDebetDetail.getContractInvoice().getId().toString());

				Button remove = new Button("Remove");
				remove.addClickListener(new RowDeleteListener(new Integer(j)));

				Object[] linesTypical = new Object[9];
				linesTypical[0] = invoiceId;
				linesTypical[1] = invoiceRef;
				linesTypical[2] = invoiceType;
				linesTypical[3] = counterParty;
				linesTypical[4] = invoiceDetail;
				linesTypical[5] = amount;
				linesTypical[6] = debetAmount;
				linesTypical[7] = currency;
				linesTypical[8] = remove;
				infoTable.addItem(linesTypical, new Integer(j));
				j++;
			}		
		this.noticeDebetDetailList.addAll(noticeDebetDetailList);
	}

	public class RowDeleteListener implements Button.ClickListener {
		Object rowId;

		public RowDeleteListener(Object rowId) {
			this.rowId = rowId;
		}

		public void buttonClick(ClickEvent event) {
			//得到移除行的顺序号
			com.vaadin.data.Item item = infoTable.getItem(rowId);
			//取到表格中显示的发票Id
			Label contractInvoiceid = (Label) (item.getItemProperty("invoiceId").getValue());
			
			infoTable.removeItem(rowId);
			//去掉remove了的ContractPaymentDetail
			Iterator<NoticeDebetDetail> stuIter = noticeDebetDetailList.iterator();   			  
			while(stuIter.hasNext()){
				NoticeDebetDetail noticeDebetDetailOld=stuIter.next();
				 if(noticeDebetDetailOld.getContractInvoice().getId() == new Integer(contractInvoiceid.getValue()).intValue())
					 stuIter.remove();				 				 
			 }
		}
	}
		
	//检查公司是否一样
	private List<NoticeDebetDetail> checkDetailTable() {
		
		List<NoticeDebetDetail> noticeDebetDetailList = new ArrayList<NoticeDebetDetail>();
		
		String companyName = ""; 		
		Double totalAmount = 0.0;  //用来存放总的付款金额
		
		for (Iterator ids = infoTable.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();
			com.vaadin.data.Item item = infoTable.getItem(iid);
			
			Label  counterParty= (Label) item.getItemProperty("counterParty").getValue();
			
			companyName = counterParty.getValue();
			//判断催款单上的公司是否与发票的公司一致
			if(!noticeDebet.getCounterParty().getCompanyCode().equals(companyName)){
				NotificationUtil.error("Counter Party is not same");
				return null;
			}
			
			//取出表格中输入的金额,判断是否为空
			TextField debetAmountSelect = (TextField) (item.getItemProperty("debetAmount").getValue());
		     if(debetAmountSelect.getValue().equals("")){
		    	   NotificationUtil.error("Please input a number in debet/credit amount");
		    	   return null;
		    }

			Label invoiceid = (Label) (item.getItemProperty("invoiceId").getValue());
					
			//根据发票Id得到发票
			ContractInvoice invoice = contractInvoiceService
					.findById(new Integer(invoiceid.getValue()).intValue());	
			
			//debet收款金额相加
			if(invoice.getInvoiceType().getId().equals(157)){
				totalAmount=totalAmount+new Double(debetAmountSelect.getValue());
			}
			//credit付款金额相减
			if(invoice.getInvoiceType().getId().equals(158)){
				totalAmount=totalAmount-new Double(debetAmountSelect.getValue());
			}
			noticeDebetDetail = new NoticeDebetDetail();				
			noticeDebetDetail.setContractInvoice(invoice);
			noticeDebetDetail.setNoticeDebet(noticeDebet);						
			noticeDebetDetailList.add(noticeDebetDetail);
		}	
		amountValue.setValue(totalAmount.toString());
		return noticeDebetDetailList;
	}
	
	//提交前判断必输项
	public boolean submitBefore(){
		//催款单号
		if(noticeDebetRefValue.getValue().equals("")||noticeDebetRefValue.getValue().trim().equals("")){
			NotificationUtil.error(StringConstants.NOTICE_DEBET_REF_CAN_NOT_BE_NULL);
			return  false;				
		}		
		//公司
		if(counterPartyBox.getValue()==null){			
			NotificationUtil.error(StringConstants.COUNTER_PARTY_CAN_NOT_BE_NULL);
			return  false;					
		}
		//类型
		if(noticeDebetTypeBox.getValue()==null){
			NotificationUtil.error(StringConstants.NOTICE_DEBET_TYPE_CAN_NOT_BE_NULL);
			return  false;			
		}
		
		return true;		
	}

    public void submitAfter(){
    	close();
    	NoticeDebetView view=(NoticeDebetView) UI.getCurrent().getNavigator().getCurrentView();
    	view.refresh();
    }
	//催款信息
	public GridLayout buildGrid(){
		GridLayout infoGrid=new GridLayout(4,6);
		infoGrid.setWidth("100%");
		infoGrid.setSpacing(true);
		infoGrid.addStyleName("erp-from");
		
		//催款单号
		Label debetNoticeRefLabel=new Label(StringConstants.NOTICE_DEBET_REF);
		debetNoticeRefLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(debetNoticeRefLabel,0,0);
		noticeDebetRefValue=new TextField();
		noticeDebetRefValue.addStyleName("erp-form-control");
		infoGrid.addComponent(noticeDebetRefValue,1,0);
		
		//type
		Label noticeTypeLabel=new Label(StringConstants.NOTICE_TYPE);
		noticeTypeLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(noticeTypeLabel,2,0);
		noticeDebetTypeBox=new ComboBox();
		List<Item> typeList=itemService.findByGroup(62);
		typeContainer=new BeanItemContainer<Item>(Item.class);
		typeContainer.addAll(typeList);
		noticeDebetTypeBox.setContainerDataSource(typeContainer);
		noticeDebetTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		noticeDebetTypeBox.setItemCaptionPropertyId("name");
		noticeDebetTypeBox.addStyleName("erp-form-control");
		infoGrid.addComponent(noticeDebetTypeBox,3,0);
		
		//counterParty
		Label counterPartyLabel=new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(counterPartyLabel,0,1);
		counterPartyBox=new ComboBox();
		List<Company> companyList=companyService.findAll();
		companyContainer=new BeanItemContainer<Company>(Company.class);
		companyContainer.addAll(companyList);
		counterPartyBox.setContainerDataSource(companyContainer);
		counterPartyBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterPartyBox.setItemCaptionPropertyId("companyCode");
		counterPartyBox.addStyleName("erp-form-control");
		infoGrid.addComponent(counterPartyBox,1,1);
		
		//amount
		Label amountLabel=new Label(StringConstants.AMOUNT);
		amountLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(amountLabel,2,1);
		amountValue=new TextField();
		amountValue.setEnabled(false);
		amountValue.addStyleName("erp-form-control");
		infoGrid.addComponent(amountValue,3,1);
		
		//notice_date
		Label noticeDateLabel=new Label(StringConstants.NOTICE_DATE);
		noticeDateLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(noticeDateLabel,0,2);
		noticeDateValue=new DateField();
		noticeDateValue.addStyleName("erp-form-control");
		infoGrid.addComponent(noticeDateValue,1,2);
		
		//createBy
		Label createByLabel=new Label(StringConstants.CREATE_BY);
		createByLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(createByLabel,2,2);
		createByBox=new ComboBox();
		List<User> userList=userService.findAll();
		usercontainer=new BeanItemContainer<User>(User.class);
		usercontainer.addAll(userList);
		createByBox.setContainerDataSource(usercontainer);
		createByBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		createByBox.setItemCaptionPropertyId("userid");
		createByBox.addStyleName("erp-form-control");
		infoGrid.addComponent(createByBox,3,2);
    
		//createTime
		Label createTimeLabel=new Label(StringConstants.CREATE_DATE);
		createTimeLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(createTimeLabel,0,3);
		createTimeValue=new DateField();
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
		infoTable.setColumnHeader("invoiceId", "Invoice ID");
		infoTable.setColumnHeader("invoiceRef", "Invoice Ref");
		infoTable.setColumnHeader("invoiceType", "Invoice Type");
		infoTable.setColumnHeader("counterParty", "Counter Party");
		infoTable.setColumnHeader("invoiceDetail", "Invoice Detail");
		infoTable.setColumnHeader("amount", "Total Amount");
		infoTable.setColumnHeader("debetAmount", "Debet/Credit Amount");
		infoTable.setColumnHeader("currency", "Currency");
		infoTable.setColumnHeader("action", "Action");

		infoTable.addContainerProperty("invoiceId", Label.class, null);
		infoTable.addContainerProperty("invoiceRef", Label.class, null);
		infoTable.addContainerProperty("invoiceType", Label.class, null);
		infoTable.addContainerProperty("counterParty", Label.class, null);
		infoTable.addContainerProperty("invoiceDetail", Label.class, null);
		infoTable.addContainerProperty("amount", Label.class, null);
		infoTable.addContainerProperty("debetAmount", TextField.class,null);
		infoTable.addContainerProperty("currency", Label.class, null);
		infoTable.addContainerProperty("action", Button.class, null);
		
		infoTable.setVisibleColumns("invoiceId", "invoiceRef", "invoiceType", "counterParty", "invoiceDetail",
				"amount","debetAmount", "currency", "action");
		return infoTable;
	}
	

}
