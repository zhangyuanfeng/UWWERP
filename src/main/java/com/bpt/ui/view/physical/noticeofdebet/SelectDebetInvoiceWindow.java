package com.bpt.ui.view.physical.noticeofdebet;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.entity.Company;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.NoticeDebetDetail;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectDebetInvoiceWindow extends Window {

	private ComboBox CounterpartyValue;
	private TextField invoiceRefValue;
	private Button search;
	private Table infoTable;
	private Button submitBtn;
	private Company counterparty;

	private List<ContractInvoice> contractInvoiceList;
	private List<NoticeDebetDetail> selectNoticeDebetDetailList;
	private List<NoticeDebetDetail> noticeDebetDetailList = new ArrayList<NoticeDebetDetail>();

	@Autowired
	private CompanyService companyService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	private AddNoticeDebetWindow addNoticeDebetWindow;

	public SelectDebetInvoiceWindow(AddNoticeDebetWindow addNoticeDebetWindow) {
		this.addNoticeDebetWindow = addNoticeDebetWindow;
		counterparty = new Company();
	}

	@PostConstruct
	public void init() {
		initUI();
		initEvent();
	}

	public void initUI() {
		setCaption(StringConstants.Select_Invoice_Window);
		center();
		setModal(true);

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		// 查询布局
		HorizontalLayout serachLayout = new HorizontalLayout();
		mainLayout.addComponent(serachLayout);
		// 查询条件(选择公司)
		Label Counterparty = new Label(StringConstants.COUNTER_PARTY);
		CounterpartyValue = new ComboBox();
		List<Company> CounterpartyValueList = 
				companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");

		Label space1 = new Label("");
		space1.setWidth("10px");

		Label invoiceRef = new Label(StringConstants.Invoice_Ref);
		invoiceRefValue = new TextField();

		Label space2 = new Label("");
		space2.setWidth("10px");
		// 查询按钮
		search = new Button(StringConstants.Search);
		search.addStyleName("erp-btn erp-primary");

		serachLayout.addComponent(Counterparty);
		serachLayout.setComponentAlignment(Counterparty, Alignment.MIDDLE_RIGHT);
		serachLayout.addComponent(CounterpartyValue);
		serachLayout.addComponent(space1);
		serachLayout.addComponent(invoiceRef);
		serachLayout.setComponentAlignment(invoiceRef, Alignment.MIDDLE_RIGHT);
		serachLayout.addComponent(invoiceRefValue);
		serachLayout.addComponent(space2);
		serachLayout.addComponent(search);
		serachLayout.setComponentAlignment(search, Alignment.MIDDLE_RIGHT);
		// 发票信息
		Table table = buildtable();
		mainLayout.addComponent(table);

		// 添加按钮
		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.setWidth("100%");
		submitBtn = new Button(StringConstants.ADD);
		submitBtn.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(submitBtn);
		btnLayout.setComponentAlignment(submitBtn, Alignment.MIDDLE_CENTER);
		mainLayout.addComponent(btnLayout);

		setContent(panel);
	}

	public Table buildtable() {
		infoTable = new Table();
		infoTable.addStyleName("erp-table erp-table-striped");
		infoTable.setColumnHeader("select", " ");
		infoTable.setColumnHeader("id", StringConstants.Id);
		infoTable.setColumnHeader("invoiceRef", StringConstants.INVOICE_REF);
		infoTable.setColumnHeader("invoiceType", StringConstants.Invoice_Type);
		infoTable.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		infoTable.setColumnHeader("invoiceDetail", StringConstants.Invoice_Detail);
		infoTable.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		infoTable.setColumnHeader("amount", StringConstants.Total_Amount);
		infoTable.setColumnHeader("currency", StringConstants.Currency);

		infoTable.setPageLength(10);

		infoTable.addContainerProperty("select", CheckBox.class, null);
		infoTable.addContainerProperty("invoiceRef", Label.class, null);
		infoTable.addContainerProperty("invoiceType", Label.class, null);
		infoTable.addContainerProperty("counterParty", Label.class, null);
		infoTable.addContainerProperty("invoiceDetail", Label.class, null);
		infoTable.addContainerProperty("paymentRole", Label.class, null);
		infoTable.addContainerProperty("amount", Label.class, null);
		infoTable.addContainerProperty("currency", Label.class, null);
		infoTable.addContainerProperty("id", Label.class, null);

		infoTable.setVisibleColumns("select", "id", "invoiceRef","invoiceType", "counterParty", "invoiceDetail","paymentRole", "amount",
				"currency");
		return infoTable;

	}

	public void initEvent() {
		// 搜索按钮
		search.addClickListener(e -> {
			if (CounterpartyValue.getValue() == null && StringUtils.isTrimEmpty(invoiceRefValue.getValue())) {
				NotificationUtil.show("Please enter a query condition.");
				return;
			}
			contractInvoiceList.clear();
			Company tmp = new Company();
			if (CounterpartyValue.getValue() != null) {
				tmp = (Company) CounterpartyValue.getValue();
			}
			// 根据公司找到该公司下有效的发票(不包括Draft,Request,Rejected,Cancel这四种状态的发票)
			contractInvoiceList = contractInvoiceDetailService
					.findByCompanyAndInvoiceAndNoticeDebetAndResourceAndNotStatus(tmp.getId(),
							invoiceRefValue.getValue(), null, null);
			// 向Tableh中添加发票数据
			initData();
		});

		submitBtn.addClickListener(e -> {
			submitBtn.setEnabled(false);
			for (Iterator ids = infoTable.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.v7.data.Item item = infoTable.getItem(iid);
				CheckBox select = (CheckBox) (item.getItemProperty("select").getValue());
				// 判断combox是否选中,且处于可用状态，是则新建催款单详细，用来存放催款单信息(即屏蔽掉已选过的催款单)
				if (select.getValue() == true && select.isEnabled()) {
					NoticeDebetDetail noticeDebetDetail = new NoticeDebetDetail();

					Label id = (Label) (item.getItemProperty("id").getValue());
					// 由Table中显示的发票Id找到发票
					ContractInvoice contractInvoice = contractInvoiceService
							.findById(new Integer(id.getValue()).intValue());

					noticeDebetDetail.setContractInvoice(contractInvoice);
					if (!selectNoticeDebetDetailList.contains(noticeDebetDetail))
						selectNoticeDebetDetailList.add(noticeDebetDetail);
				}
			}
			// 将得到的催款单详细的集合返回上一界面，添加到table中
			addNoticeDebetWindow.initEditNoticeDebet(selectNoticeDebetDetailList);
			close();
		});
	}

	public void initData() {
		int j = 1;
		infoTable.removeAllItems();

		if (ObjectUtils.isEmpty(contractInvoiceList)) {
			return;
		}
		// 遍历由公司查询出的发票
		for (ContractInvoice contractInvoice : contractInvoiceList) {
			CheckBox select = new CheckBox();
			select.addStyleName("erp-checkbox");
			// 遍历由上一界面传过来的催款单
			for (NoticeDebetDetail selectNoticeDebetDetail : selectNoticeDebetDetailList) {
				// 如果查询出的发票Id与"由上一界面传过来的催款单"的发票Id相等,combox不可用,处于选中状态(即判断该发票是否已添加过)
				if (selectNoticeDebetDetail.getContractInvoice().getId().equals(contractInvoice.getId())) {
					// 勾选CheckBox
					select.setValue(true);
					// CheckBox不可用
					select.setEnabled(false);
				}
			}
			Label invoiceType = new Label(
					contractInvoice.getInvoiceType() == null ? null : contractInvoice.getInvoiceType().getName());
			Label invoiceDetail = new Label(contractInvoice.getDetail());
			Label invoiceRef = new Label(contractInvoice.getInvoiceRef());
			Label counterParty = new Label(contractInvoice.getCounterpartyId().getCompanyName());
			Label paymentRole = new Label(contractInvoice.getPaymentRole().getName());
			Label amount = new Label(contractInvoice.getAmount().toString());
			Label currency = new Label(contractInvoice.getCurrency().getName());
			Label id = new Label(contractInvoice.getId().toString());

			Object[] linesTypical = new Object[9];
			linesTypical[0] = select;
			linesTypical[1] = id;
			linesTypical[2] = invoiceRef;
			linesTypical[3] = invoiceType;
			linesTypical[4] = invoiceDetail;
			linesTypical[5] = counterParty;
			linesTypical[6] = paymentRole;
			linesTypical[7] = amount;
			linesTypical[8] = currency;
			infoTable.addItem(linesTypical, new Integer(j));
			j++;
		}
	}

	public void initData(List<NoticeDebetDetail> selectNoticeDebetDetailList) {
		contractInvoiceList = new ArrayList<ContractInvoice>();
		this.selectNoticeDebetDetailList = selectNoticeDebetDetailList;
	}

	public void initData(Company counterparty, List<NoticeDebetDetail> selectInvoiceDetailList) {

		contractInvoiceList = new ArrayList<ContractInvoice>();
		this.selectNoticeDebetDetailList = selectInvoiceDetailList;

		if (counterparty != null) {
			this.counterparty = counterparty;
			CounterpartyValue.setValue(counterparty);
		}
		initData();
	}

}