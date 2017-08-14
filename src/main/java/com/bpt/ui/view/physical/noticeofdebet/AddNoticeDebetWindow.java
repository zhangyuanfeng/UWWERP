package com.bpt.ui.view.physical.noticeofdebet;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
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
import com.bpt.ui.component.MessageBox;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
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
public class AddNoticeDebetWindow extends Window {

	private Button submitBtn;
	private TextField noticeDebetRefValue;
	private ComboBox noticeDebetTypeBox;
	private ComboBox counterPartyBox;
	private TextField amountValue;
	private DateField noticeDateValue;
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
	private NoticeDebetDetailService noticeDebetDetailService;
	@Autowired
	private NoticeDebetService noticeDebetService;

	private NoticeDebet noticeDebet;
	private NoticeDebetDetail noticeDebetDetail;

	@PostConstruct
	public void init() {
		noticeDebetDetailList = new Vector();
		initUI();
		initEvent();
	}

	public void initUI() {
		setCaption(StringConstants.Add_Debet_Notice);
		setWidth("800px");
		center();
		setModal(true);

		Panel panel = new Panel();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		// 催款信息
		GridLayout grid = buildGrid();
		mainLayout.addComponent(grid);

		// 添加发票按钮
		HorizontalLayout addInvoiceLayout = new HorizontalLayout();
		addInvoiceLayout.setWidth("100%");
		addInvoiceBtn = new Button(StringConstants.ADD_INVOICE);
		addInvoiceBtn.addStyleName("erp-btn erp-primary");
		addInvoiceLayout.addComponent(addInvoiceBtn);
		addInvoiceLayout.setComponentAlignment(addInvoiceBtn, Alignment.MIDDLE_CENTER);
		mainLayout.addComponent(addInvoiceLayout);

		// 已选择的发票信息
		infoTable = new Table();
		infoTable.setWidth("100%");
		infoTable.addStyleName("erp-table erp-table-striped");
		infoTable.setPageLength(5);
		infoTable.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		infoTable.setColumnHeader("invoiceType", StringConstants.Invoice_Type);
		infoTable.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		infoTable.setColumnHeader("invoiceDetail", StringConstants.Invoice_Detail);
		infoTable.setColumnHeader("amount", StringConstants.Total_Amount);
		infoTable.setColumnHeader("currency", StringConstants.CURRENCY);
		infoTable.setColumnHeader("action", StringConstants.ACTION);

		infoTable.addContainerProperty("invoiceRef", Label.class, null);
		infoTable.addContainerProperty("invoiceType", Label.class, null);
		infoTable.addContainerProperty("counterParty", Label.class, null);
		infoTable.addContainerProperty("invoiceDetail", Label.class, null);
		infoTable.addContainerProperty("amount", Label.class, null);
		infoTable.addContainerProperty("currency", Label.class, null);
		infoTable.addContainerProperty("action", Button.class, null);

		infoTable.setVisibleColumns("invoiceRef", "invoiceType", "counterParty", "invoiceDetail", "amount", "currency",
				"action");

		mainLayout.addComponent(infoTable);

		// 提交按钮
		submitBtn = new Button(StringConstants.SUBMIT);
		submitBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submitBtn);
		mainLayout.setComponentAlignment(submitBtn, Alignment.MIDDLE_CENTER);

		setContent(panel);
	}

	public void initEvent() {

		// 添加发票按钮
		addInvoiceBtn.addClickListener(e -> {
			SelectDebetInvoiceWindow window = context.getBean(SelectDebetInvoiceWindow.class,
					AddNoticeDebetWindow.this);
			window.initData((Company) counterPartyBox.getValue(), noticeDebetDetailList);
			UI.getCurrent().addWindow(window);
		});

		// 提交按钮
		submitBtn.addClickListener(e -> {
			noticeDebet = new NoticeDebet();
			if (!submitBefore()) {
				return;
			}
			noticeDebet.setStatus(ItemEnum.getInstance().NOTICE_DEBET_STATUS_CREATED.getItem());
			noticeDebet.setDebetNoticeRef(noticeDebetRefValue.getValue());
			noticeDebet.setNoticeType((Item) noticeDebetTypeBox.getValue());
			noticeDebet.setCounterParty((Company) counterPartyBox.getValue());
			noticeDebet.setCreateBy(getCurrentUser());
			noticeDebet.setCreateTime(new Date());
			noticeDebet.setNoticeDate(noticeDateValue.getValue());

			List<NoticeDebetDetail> noticeDebetDetailList = checkDetailTable();
			if (noticeDebetDetailList == null) {
				return;
			}

			noticeDebet.setAmount(new BigDecimal(amountValue.getValue()));
			noticeDebet = noticeDebetService.save(noticeDebet);

			for (NoticeDebetDetail noticeDebetDetail : noticeDebetDetailList) {
				noticeDebetDetail.setNoticeDebet(noticeDebet);
			}
			noticeDebetDetailService.save(noticeDebetDetailList);

			submitAfter();
		});
	}

	// 在选择发票弹出窗，选择了发票提交后，进行table中数据的添加
	public void initEditNoticeDebet(List<NoticeDebetDetail> noticeDebetDetailList) {
		// 遍历由"发票弹出窗选出的发票",添加到table中
		this.noticeDebetDetailList = noticeDebetDetailList;
		infoTable.removeAllItems();
		j = 0;
		BigDecimal totalAmount = new BigDecimal("0");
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

			Button remove = new Button(StringConstants.Remove);
			remove.addClickListener(new RowDeleteListener(new Integer(j)));

			Object[] linesTypical = new Object[7];
			linesTypical[0] = invoiceRef;
			linesTypical[1] = invoiceType;
			linesTypical[2] = counterParty;
			linesTypical[3] = invoiceDetail;
			linesTypical[4] = amount;
			linesTypical[5] = currency;
			linesTypical[6] = remove;

			infoTable.addItem(linesTypical, new Integer(j));

			j++;
			ContractInvoice invoice = noticeDebetDetail.getContractInvoice();
			if (invoice.getInvoiceType().getId() == ItemConstants.ITEM_INVOICE_DEBET_NOTE) {
				totalAmount = totalAmount.add(invoice.getAmount());
			} else if (invoice.getInvoiceType().getId() == ItemConstants.ITEM_INVOICE_CREDIT_NOTE) {
				totalAmount = totalAmount.subtract(invoice.getAmount());
			} else if (invoice.getInvoiceRef().startsWith("S")) {
				totalAmount = totalAmount.add(invoice.getAmount());
			} else if (invoice.getInvoiceRef().startsWith("P")) {
				totalAmount = totalAmount.subtract(invoice.getAmount());
			}

		}
		setCounterParty();

		amountValue.setValue(totalAmount.toString());

		infoTable.setPageLength(infoTable.getItemIds().size());
	}

	private void setCounterParty() {
		boolean enabled = noticeDebetDetailList.size() > 0;
		counterPartyBox.setEnabled(!enabled);

		Company company = null;
		if (noticeDebetDetailList.size() != 0) {
			NoticeDebetDetail detail = noticeDebetDetailList.get(0);
			company = detail.getContractInvoice().getCounterpartyId();

		}

		counterPartyBox.setValue(company);

	}

	public class RowDeleteListener implements Button.ClickListener {
		Object rowId;

		public RowDeleteListener(Object rowId) {
			this.rowId = rowId;
		}

		public void buttonClick(ClickEvent event) {
			UI.getCurrent().addWindow(deleteInvoiceMessageBox(rowId));
		}
	}

	public MessageBox deleteInvoiceMessageBox(Object rowId) {
		// Invoice删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e -> {
			box.close();
			deleteInvoice(rowId);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;
	}

	// Invoice删除方法
	public void deleteInvoice(Object rowId) {

		// 得到移除行的顺序号
		com.vaadin.data.Item item = infoTable.getItem(rowId);
		// 取到表格中显示的发票Id
		Label invoiceRef = (Label) (item.getItemProperty("invoiceRef").getValue());

		infoTable.removeItem(rowId);

		for (NoticeDebetDetail noticeDebetDetail : noticeDebetDetailList) {
			if (noticeDebetDetail.getContractInvoice().getInvoiceRef().equals(invoiceRef.getValue())) {
				noticeDebetDetailList.remove(noticeDebetDetail);
				break;
			}
		}

		BigDecimal totalAmount = new BigDecimal("0");
		for (Iterator ids = infoTable.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();
			com.vaadin.data.Item items = infoTable.getItem(iid);
			Label invoiceRefSelect = (Label) (items.getItemProperty("invoiceRef").getValue());

			// 根据发票Id得到发票
			ContractInvoice invoice = contractInvoiceService.findByApprovedInvoiceRef(invoiceRefSelect.getValue());
			if (invoice.getInvoiceType().getId() == ItemConstants.ITEM_INVOICE_DEBET_NOTE) {
				totalAmount = totalAmount.add(invoice.getAmount());
			} else if (invoice.getInvoiceType().getId() == ItemConstants.ITEM_INVOICE_CREDIT_NOTE) {
				totalAmount = totalAmount.subtract(invoice.getAmount());
			} else if (invoice.getInvoiceRef().startsWith("S")) {
				totalAmount = totalAmount.add(invoice.getAmount());
			} else if (invoice.getInvoiceRef().startsWith("P")) {
				totalAmount = totalAmount.subtract(invoice.getAmount());

			}
		}

		amountValue.setValue(totalAmount.toString());
		infoTable.setPageLength(infoTable.getItemIds().size());

	}

	// 检查公司是否一样
	private List<NoticeDebetDetail> checkDetailTable() {

		List<NoticeDebetDetail> noticeDebetDetailList = new ArrayList<NoticeDebetDetail>();

		String companyName = "";
		BigDecimal totalAmount = new BigDecimal("0.0"); // 用来存放总的金额

		for (Iterator ids = infoTable.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();
			com.vaadin.data.Item item = infoTable.getItem(iid);

			Label counterParty = (Label) item.getItemProperty("counterParty").getValue();

			companyName = counterParty.getValue();
			// 判断催款单上的公司是否与发票的公司一致
			if (!noticeDebet.getCounterParty().getCompanyCode().equals(companyName)) {
				NotificationUtil.error("Counter Party is not same");
				return null;
			}

			// 取出表格中输入的金额,判断是否为空
			Label debetAmountSelect = (Label) (item.getItemProperty("amount").getValue());
			if (debetAmountSelect.getValue().equals("")) {
				NotificationUtil.error("Please input a number in debit/credit amount");
				return null;
			}

			Label invoiceRefSelect = (Label) (item.getItemProperty("invoiceRef").getValue());
			// 根据发票Ref得到发票
			ContractInvoice invoice = contractInvoiceService.findByApprovedInvoiceRef(invoiceRefSelect.getValue());

			noticeDebetDetail = new NoticeDebetDetail();
			noticeDebetDetail.setContractInvoice(invoice);
			noticeDebetDetail.setNoticeDebet(noticeDebet);
			noticeDebetDetailList.add(noticeDebetDetail);
		}
		return noticeDebetDetailList;
	}

	// 提交前判断必输项
	public boolean submitBefore() {
		// 催款单号
		if (noticeDebetRefValue.getValue().equals("") || noticeDebetRefValue.getValue().trim().equals("")) {
			NotificationUtil.error(StringConstants.NOTICE_DEBET_REF_CAN_NOT_BE_NULL);
			return false;
		}
		// 公司
		if (counterPartyBox.getValue() == null) {
			NotificationUtil.error(StringConstants.COUNTER_PARTY_CAN_NOT_BE_NULL);
			return false;
		}
		// 类型
		if (noticeDebetTypeBox.getValue() == null) {
			NotificationUtil.error(StringConstants.NOTICE_DEBET_TYPE_CAN_NOT_BE_NULL);
			return false;
		}
		// 金额
		if (amountValue.getValue().equals("")) {
			NotificationUtil.error(StringConstants.AMOUNT_CAN_NOT_BE_NULL);
			return false;
		}
		// 日期
		if (noticeDateValue.getValue() == null) {
			NotificationUtil.error(StringConstants.NOTICE_DATE_CAN_NOT_BE_NULL);
			return false;
		}

		return true;
	}

	public void submitAfter() {
		close();
		NoticeDebetView view = (NoticeDebetView) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}

	// 催款信息
	public GridLayout buildGrid() {
		GridLayout infoGrid = new GridLayout(4, 6);
		infoGrid.setWidth("100%");
		infoGrid.setSpacing(true);
		infoGrid.addStyleName("erp-from");

		// 催款单号
		Label debetNoticeRefLabel = new Label(StringConstants.NOTICE_DEBET_REF);
		debetNoticeRefLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(debetNoticeRefLabel, 0, 0);
		noticeDebetRefValue = new TextField();
		noticeDebetRefValue.setRequired(true);
		noticeDebetRefValue.addStyleName("erp-form-control");
		infoGrid.addComponent(noticeDebetRefValue, 1, 0);
		noticeDebetRefValue.setRequiredError(StringConstants.NOTICE_DEBET_REF_CAN_NOT_BE_NULL);
		noticeDebetRefValue.addValidator(
				new StringLengthValidator("The Notice Debet Ref. must be 1-50 characters.", 1, 50, false));
		noticeDebetRefValue.setImmediate(true);
		noticeDebetRefValue.addValueChangeListener(e -> {
			try {
				noticeDebetRefValue.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				noticeDebetRefValue.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		// type
		Label noticeTypeLabel = new Label(StringConstants.NOTICE_TYPE);
		noticeTypeLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(noticeTypeLabel, 2, 0);
		noticeDebetTypeBox = new ComboBox();
		noticeDebetTypeBox.setRequired(true);
		noticeDebetTypeBox.setRequiredError(StringConstants.NOTICE_DEBET_TYPE_CAN_NOT_BE_NULL);
		List<Item> typeList = itemService.findByGroup(62);
		typeContainer = new BeanItemContainer<Item>(Item.class);
		typeContainer.addAll(typeList);
		noticeDebetTypeBox.setContainerDataSource(typeContainer);
		noticeDebetTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		noticeDebetTypeBox.setItemCaptionPropertyId("name");
		noticeDebetTypeBox.addStyleName("erp-form-control");
		infoGrid.addComponent(noticeDebetTypeBox, 3, 0);

		// counterParty
		Label counterPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(counterPartyLabel, 0, 1);
		counterPartyBox = new ComboBox();
		counterPartyBox.setRequired(true);
		counterPartyBox.setRequiredError(StringConstants.COUNTER_PARTY_CAN_NOT_BE_NULL);
		List<Company> companyList = companyService.findActiveAll();
		companyContainer = new BeanItemContainer<Company>(Company.class);
		companyContainer.addAll(companyList);
		counterPartyBox.setContainerDataSource(companyContainer);
		counterPartyBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterPartyBox.setItemCaptionPropertyId("companyCode");
		counterPartyBox.addStyleName("erp-form-control");
		infoGrid.addComponent(counterPartyBox, 1, 1);

		// amount
		Label amountLabel = new Label(StringConstants.AMOUNT);
		amountLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(amountLabel, 2, 1);
		amountValue = new TextField();
		amountValue.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Amount is a BigDecimal and has 1-3 decimal places."));
		amountValue.setRequired(true);
		amountValue.setRequiredError(StringConstants.AMOUNT_CAN_NOT_BE_NULL);
		amountValue.setEnabled(false);
		amountValue.addStyleName("erp-form-control");
		infoGrid.addComponent(amountValue, 3, 1);

		amountValue.addValueChangeListener(e -> {
			try {
				String str = amountValue.getValue();
				String newStr = amountValue.getValue().trim().replaceAll(",", "");

				if (!str.equals(newStr)) {
					amountValue.setValue(newStr);
					return;
				}

				amountValue.validate();
				// updateAmount();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				amountValue.setValidationVisible(true);
			}
		});

		// notice_date
		Label noticeDateLabel = new Label(StringConstants.NOTICE_DATE);
		noticeDateLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(noticeDateLabel, 0, 2);
		noticeDateValue = new DateField();
		noticeDateValue.setRequired(true);
		noticeDateValue.setRequiredError(StringConstants.NOTICE_DATE_CAN_NOT_BE_NULL);
		noticeDateValue.addStyleName("erp-form-control");
		infoGrid.addComponent(noticeDateValue, 1, 2);

		return infoGrid;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
