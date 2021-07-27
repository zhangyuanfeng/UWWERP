package com.bpt.ui.view.finance.creditusage;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LCMerginAdj;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.LCMerginAdjService;
import com.bpt.service.LCService;
import com.bpt.service.LcCreditService;
import com.bpt.ui.view.physical.Contract.MainDetail.UpdateFinalInvoiceWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.ui.view.report.remindtask.RemindTaskResponse;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BankCreditUsedWindows extends Window{
	
	@Autowired
	private LcCreditService lcCreditService;
	
	@Autowired
	private LCService lcService;
	
	@Autowired
	private LCMerginAdjService lcMerginAdjService;
	
	@Autowired
	private ApplicationContext context;
	
	private Table table;
	
	private Company bank;
	
	private Item lcType;
	
	private Label bankName;
	
	private TableExport tableExport;
	
	public BankCreditUsedWindows(){
		
	}
	
	@PostConstruct
	private void init() {
		initUI();
	}
	
	private void initUI() {
		setModal(true);
		center();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		bankName = new Label();
		
		mainLayout.addComponent(bankName);
		
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(table);
		
		mainLayout.addComponent(buildActionLayout());
		
		setWidth("1500px");
		setHeight("80%");
		setContent(mainLayout);
	}
	
	public void initData(Company bank,Item lcType) {
		
		this.bank = bank;
		this.lcType = lcType;
		
		if(lcType!=null) {
			bankName.setValue(bank.getCompanyName()+" "+lcType.getName());
		}else {
			bankName.setValue(bank.getCompanyName()+" Pending Issue");
		}

		int j = 1;

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		
		table.setColumnHeader("lcNo", "LC No");
		table.setColumnHeader("lcType", "LC Type");
		table.setColumnHeader("resourceNo", "Resource Ref");
		table.setColumnHeader("vessel", "Vessel Name");
		table.setColumnHeader("lcAmount", "LC Amount");
		table.setColumnHeader("lcBalance", "LC Balance");
		table.setColumnHeader("trUsage", "TR Usage");
		table.setColumnHeader("totalUsage", "Total Usage");
		table.setColumnHeader("dp95",  "DP 95%");
		table.setColumnHeader("margin",  "Margin");
		table.setColumnHeader("lcExpriedDate", "LC Expired Date");
		table.setColumnHeader("settlementTime", "Settlement Time");

		table.addContainerProperty("lcNo", String.class, null);
		table.addContainerProperty("lcType", String.class, null);
		table.addContainerProperty("resourceNo", String.class, null);
		table.addContainerProperty("vessel", String.class, null);
		table.addContainerProperty("lcAmount", String.class, null);
		table.addContainerProperty("lcBalance", String.class, null);
		table.addContainerProperty("trUsage",  String.class, null);
		table.addContainerProperty("totalUsage",  String.class, null);
		table.addContainerProperty("dp95",  String.class, null);
		table.addContainerProperty("margin",  Button.class, null);
		table.addContainerProperty("lcExpriedDate",  String.class, null);
		table.addContainerProperty("settlementTime",  String.class, null);
		
		table.setVisibleColumns("lcNo","lcType","resourceNo","vessel", "lcAmount", "lcBalance", "trUsage", "totalUsage","dp95","margin", "lcExpriedDate","settlementTime");
		
		List<BankCreditUsedResponse> datas = new Vector();
		
		if(lcType!=null && lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_All.getId()) {
			datas = lcCreditService.getBankCreditUsage(bank);
		}else {
			datas = lcCreditService.getBankCreditUsage(bank, lcType);
		}
		
		Object[] lines= new Object[12];
		
		table.removeAllItems();
		
		for(BankCreditUsedResponse data:datas) {
			
			Button button = new Button("");
			button.addStyleName("link erp-txt-blue");
			
			if(data.getMargin()!=null) {
				button.setCaption(decimalFormat.format(data.getMargin()));
				button.addClickListener(e -> {
					
					if(data.getLcNo()!=null) {
						Letterofcredit lc = lcService.findByLcReference(data.getLcNo());
						
						LCMerginAdj lcMergin = lcMerginAdjService.findByLC(lc);
						
						if(lcMergin==null) {
							lcMergin = new LCMerginAdj();
							lcMergin.setLc(lc);
							lcMergin.setMargin(data.getMargin());
							
							lcMergin.setUpdateBy(getCurrentUser());
							lcMergin.setUpdateTime(new Date());
						}
					
						Window window = context.getBean(UpdateLCMarginWindow.class, lcMergin , button);
						
						UI.getCurrent().addWindow(window);
					}else if(data.getTotalUsage()!=null) {
						//Bank Over Margin
						LCMerginAdj lcMergin = lcMerginAdjService.findByWcBank(bank);
						
						if(lcMergin==null) {
							lcMergin = new LCMerginAdj();
							lcMergin.setWcBank(bank);
							lcMergin.setMargin(data.getMargin());
							
							lcMergin.setUpdateBy(getCurrentUser());
							lcMergin.setUpdateTime(new Date());
						}
					
						Window window = context.getBean(UpdateLCMarginWindow.class, lcMergin , button);
						
						UI.getCurrent().addWindow(window);
					}
	
				});
			}
			
			lines[0] = data.getLcNo();
			lines[1] = data.getLcType();
			lines[2] = data.getResourceRef();
			lines[3] = data.getVesselName();
			
			if(data.getLcAmount()!=null) {
				lines[4] = decimalFormat.format(data.getLcAmount());
				lines[5] = decimalFormat.format(data.getLcBalance());
				lines[6] = decimalFormat.format(data.getTrUsage());
			}
			
			lines[7] = decimalFormat.format(data.getTotalUsage());
			
			if(data.getLcType()!=null&&data.getLcType().equalsIgnoreCase("DP")&&(bank.getCompanyCode().equalsIgnoreCase("ING")||bank.getCompanyCode().equalsIgnoreCase("BOC"))) {
				lines[8] = decimalFormat.format(data.getTotalUsage().multiply(new BigDecimal("0.95").setScale(2,BigDecimal.ROUND_HALF_UP)));
			}
			
			lines[9] = button;
			lines[10] = data.getLcExpriedDate()==null?"":dateFormat.format(data.getLcExpriedDate());
			lines[11] = data.getSettlementTime();
			j++;
			table.addItem(lines, new Integer(j));
		}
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
		tableExport.initData("Bank Credit Limit Report", table);

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "Bank Credit Limit Report.xlsx"));
		xlsxDownloader.extend(export);

		return ActionLayout;
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
}

