package com.bpt.ui.view.finance.tr;


import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.finance.tr.search.TrustReceiptSearch;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = TrustReceiptView.TRUST_RECEIPT_VIEW)
public class TrustReceiptView extends CustomComponent implements BaseView {
	public final static String TRUST_RECEIPT_VIEW = "trustReceiptView";
		
	@Autowired
	private ApplicationContext context;
	
	private TrustReceiptSearch activeTRSearch;
	private TrustReceiptSearch settledTRSearch;
	
	@PostConstruct
	private void init() {
		initUI();
		initData();
	}

	//查询数据
	private void initData() {
		activeTRSearch.updateData();
		settledTRSearch.updateData();
	}

	private void initUI() {
		setSizeFull();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 选项卡
		TabSheet tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		// active 
		Item activeTR = new Item();
		activeTR.setId(ItemConstants.ITEM_TR_STATUS_ACTIVE);
		activeTRSearch = context.getBean(TrustReceiptSearch.class, activeTR,TrustReceiptView.this);
		tabSheet.addTab(activeTRSearch, StringConstants.Active);
		
		// settled
		Item settledTR = new Item();
		settledTR.setId(ItemConstants.ITEM_TR_STATUS_SETTLED);
		settledTRSearch = context.getBean(TrustReceiptSearch.class, settledTR,TrustReceiptView.this);
		tabSheet.addTab(settledTRSearch, StringConstants.Settled);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private Table buildTable() {
		container = new BeanItemContainer<TrustReceipt>(TrustReceipt.class);

		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setContainerDataSource(container);
		table.setSelectable(true);

		table.setColumnHeader("id", StringConstants.Job_No);
		table.setColumnHeader("lcRef", StringConstants.LC_Reference);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("account", StringConstants.USER_ACCOUNT);
		table.setColumnHeader("bankName", StringConstants.Bank_Name);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("usageDate", StringConstants.Usage_Date);
		table.setColumnHeader("expireDate", StringConstants.Expire_Date);
		table.setColumnHeader("createUser", StringConstants.Create_User);
		table.setColumnHeader("createDate", StringConstants.Creat_Date);
		table.setColumnHeader("updateUser", StringConstants.Update_User);
		table.setColumnHeader("updateDate", StringConstants.UPDATE_DATE);
		table.setColumnHeader("action", StringConstants.ACTION);
		
		table.setColumnHeader("id", StringConstants.Job_No);
		table.setColumnHeader("lcRef", StringConstants.LC_Reference);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("account", StringConstants.USER_ACCOUNT);
		table.setColumnHeader("bankName", StringConstants.Bank_Name);
		table.setColumnHeader("amt", StringConstants.AMOUNT);
		table.setColumnHeader("remainingAmt", StringConstants.Remaining_Amount);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("usageDate", StringConstants.Usage_Date);
		table.setColumnHeader("expireDate", StringConstants.Expire_Date);
		table.setColumnHeader("createUser", StringConstants.Create_User);
		table.setColumnHeader("createDate", StringConstants.Creat_Date);
		table.setColumnHeader("updateUser", StringConstants.Update_User);
		table.setColumnHeader("updateDate", StringConstants.UPDATE_DATE);
		table.setColumnHeader("settlingAmt", StringConstants.Settling_Amt);
		table.setColumnHeader("action", StringConstants.ACTION);
		
		// Job No
		table.addGeneratedColumn("id", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt.getId() != null) {
					return new Label(trustReceipt.getId().toString());
				}
				return null;
			}
		});
		
		// 信用证编号
		table.addGeneratedColumn("lcRef", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				Letterofcredit lc = trustReceipt.getLetterOfCredit();
				if (lc != null) {
					if (lc.getLcReference() != null) {
						return new Label(lc.getLcReference());
					}
				}
				return null;
			}
		});
		table.addGeneratedColumn("amt", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				DecimalFormat df = new DecimalFormat("###,###,###,##0.00");
				return df.format(new BigDecimal(trustReceipt.getAmount()));
			}
		});
		table.addGeneratedColumn("remainingAmt", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				DecimalFormat df = new DecimalFormat("###,###,###,##0.00");
				Double settled = trustReceipt.getSettledAmt();
				Double settling = trustReceipt.getSettlingAmt();
				Double total = trustReceipt.getAmount();
				Double remainAmt = total - settled - settling;
				String rmAmt = df.format(new BigDecimal(remainAmt));
				return rmAmt;
			}
		});
		
		// 状态
		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt.getStatus() != null)
					return new Label(trustReceipt.getStatus().getName());
				return null;
			}
		});
		// 帐号
		table.addGeneratedColumn("account", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt.getBankAccount() != null)
					return new Label(trustReceipt.getBankAccount().getAccountNo().toString());
				return null;
			}
		});
		// 银行code
		table.addGeneratedColumn("bankName", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt != null) {
					BankAccount bankAccount = trustReceipt.getBankAccount();
					if (bankAccount != null && bankAccount.getCompany() != null) {
						Company cp = bankAccount.getCompany();
						if (cp != null && cp.getCompanyCode() != null)
							return new Label(cp.getCompanyCode());
					}
				}
				return null;
			}
		});
		// 币种
		table.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt.getCurrency() != null)
					return new Label(trustReceipt.getCurrency().getName());
				return null;
			}
		});
		table.addGeneratedColumn("usageDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt.getUsageDate() != null)
					return new Label(trustReceipt.getUsageDate().toString());
				return null;
			}
		});
		table.addGeneratedColumn("expireDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt.getExpireDate() != null)
					return new Label(trustReceipt.getExpireDate().toString());
				return null;
			}
		});
		// 创建者
		table.addGeneratedColumn("createUser", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				User user = trustReceipt.getCreateUser();
				if (user != null)
					return new Label(user.getFirstname() + user.getFirstname());
				return null;
			}
		});

		// 更新者
		table.addGeneratedColumn("updateUser", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				User user = trustReceipt.getUpdateUser();
				if (user != null)
					return new Label(user.getFirstname() + user.getFirstname());
				return null;
			}
		});
		
		table.addGeneratedColumn("settlingAmt", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DecimalFormat df = new DecimalFormat("#0.00");
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				Double initAmt = trustReceipt.getSettlingAmt();
				String SettlingAmt = df.format(new BigDecimal(initAmt));
				TextField textField = new TextField();
				textField.setValue(SettlingAmt);
				textField.addTextChangeListener((e) -> {

					trustReceipt.setSettlingAmt(Double.parseDouble(e.getText()));
					source.refreshRowCache();
				});
				return textField;
			}
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				Button editBtn=new Button("settle");		
				editBtn.addStyleName("link");
				if(trustReceipt.getStatus().getId()==ItemConstants.ITEM_TR_STATUS_ACTIVE){
					editBtn.setVisible(true);
				}else{
					editBtn.setVisible(false);
				}
				editBtn.addClickListener(e->{

					DecimalFormat decimalFormat = new DecimalFormat("###,###,##0.###");
					String input = decimalFormat.format(table.getItem(trustReceipt).getItemProperty("settlingAmt").getValue());
					try{
					
						UI.getCurrent().addWindow(buildCommitMessageBox(trustReceipt,input));
						
					}catch(NumberFormatException nfe){
						NotificationUtil.errorRedCenter("Format Error : "+ input);
					}
				});				
				
				return editBtn; 
			}
		});
		
		table.setVisibleColumns("id", "lcRef", "status", "account", "bankName", "amt", "remainingAmt", "currency",
				"usageDate", "expireDate", "settlingAmt", "action");
		table.setEditable(true);
		
		return table;
	}
	public MessageBox buildCommitMessageBox( TrustReceipt trustReceipt,String d){
		
		// 消息提示框
		MessageBox box = new MessageBox();
		box.setBtnConfirmIcon();
		box.setInfo("Are you settling : "+ d + " ?");
		box.setYesBtnEvent(e ->{
			box.close();
			updateStatus(trustReceipt);
		});
		box.setNoBtnEvent(e ->{
			box.close();
		});
		return box;
	}
	// 更新状态
	private void updateStatus(TrustReceipt trustReceipt) {

		//settled, partial settled
		if(trustReceipt.getStatus().getId()==ItemConstants.ITEM_TR_STATUS_ACTIVE){
			trustReceipt.setSettledAmt(trustReceipt.getSettledAmt()+trustReceipt.getSettlingAmt());
			
			if(validate(trustReceipt)){

				if(trustReceipt.getAmount().equals(trustReceipt.getSettledAmt())){
					trustReceipt.getStatus().setId(eu.getId(TRStatus.settled));
				}
				
				trustReceiptService.save(trustReceipt);
			}else{
				NotificationUtil.errorRedCenter("Settling Amount More Than Remaining Amount");
			}
			updateTable();
		} 

	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		initData();
	}
	
	// 刷新Table
	private void updateTable() {
		Item status = itemService.findById(ItemConstants.ITEM_TR_STATUS_ACTIVE);
		container.removeAllItems();
		container.addAll(trustReceiptService.findByStatus(status));

	}
	// 创建状态条
	private MenuBar buildMenuBar() {
		statusBar = new MenuBar();
		statusBar.addStyleName("erp-menubar");
		List<Item> statuses = itemService.findByGroup(ItemConstants.GROUP_TRUST_RECEIPT_STATUS);
		for (Item status : statuses) {
			statusBar.addItem(status.getName(), new SearchCommand(status)).setCheckable(true);
		}
		return statusBar;
	}

	
	class SearchCommand implements Command {

		private Item status;

		public SearchCommand(Item status) {
			this.status = status;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {

			for (MenuItem item : statusBar.getItems()) {
				item.setChecked(false);
			}
			
			selectedItem.setChecked(true);
			if (status.getName().equals(TRStatus.settled.getName())) {
				table.setVisibleColumns("id", "lcRef", "status", "account", "bankName", "amt", "currency", "usageDate",
						"expireDate");
			} else if (status.getName().equals(TRStatus.active.getName())) {
				table.setVisibleColumns("id", "lcRef", "status", "account", "bankName", "amt", "remainingAmt",
						"currency", "usageDate", "expireDate", "settlingAmt", "action");
			}
			
			container.removeAllItems();
			container.addAll(trustReceiptService.findByStatus(status));
		}

	}

	@Override
	public String getPathName() {
		return "Trust Receipt";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return TRUST_RECEIPT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return FinanceView.FINANCE_VIEW;
	}
}
