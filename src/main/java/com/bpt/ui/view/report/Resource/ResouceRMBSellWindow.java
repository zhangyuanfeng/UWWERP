package com.bpt.ui.view.report.Resource;

import java.math.BigDecimal;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ReportComment;
import com.bpt.service.ReportCommentService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.view.report.Resource.Search.ResourceRequestWindow;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ResouceRMBSellWindow extends Window{
	
	private BeanItemContainer<ReportComment> saleRecordContainer;
	
	private String keyName;
	
	private BigDecimal blQty;
	
	private Label balanceQty;
	
	@Autowired
	private ApplicationContext context;
	
	@Autowired
	private ReportCommentService reportCommentService;
	
	@PostConstruct
	private void init() {
		initUI();
	}
	
	private void initUI() {
		setModal(true);
		center();
		setCaption("RMB Sell Records");
		
		// 主布局panel
		Panel panel = new Panel();
		setContent(panel);
		
		// 垂直布局放在Panel中
		VerticalLayout main = new VerticalLayout();
		main.setWidth("1200px");
		
		panel.setContent(main);
		
		VerticalLayout addbtnLayout = new VerticalLayout();
		addbtnLayout.setWidth("100%");
		Button btnAdd = new Button(StringConstants.ADD);
		btnAdd.setWidth("100px");
		btnAdd.addStyleName("erp-btn erp-primary");
		addbtnLayout.addComponent(btnAdd);
		addbtnLayout.setComponentAlignment(btnAdd, Alignment.MIDDLE_RIGHT);
		btnAdd.addStyleName("crm-btn crm-dark");
		btnAdd.addClickListener(e -> {
			EditRMBSellWindows window = context.getBean(EditRMBSellWindows.class);
			UI.getCurrent().addWindow(window);
			ReportComment item = new ReportComment();
			item.setKeyName(keyName);
			item.setReportName("Resource Report");
			window.initData(item);
			window.addCloseListener(e1->{
				refresh();
			});
		});
		main.addComponents(addbtnLayout);
		
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(10);
		table.setWidth("100%");
		
		saleRecordContainer = new BeanItemContainer<ReportComment>(ReportComment.class);
		
		table.setColumnHeader("keyComment", "Buyer Name");
		table.setColumnHeader("keyDate", "Sale Date");
		table.setColumnHeader("keyVaule", "Sale Price");
		table.setColumnHeader("keyAmount", "Sale Amount");
		table.setColumnHeader("action", StringConstants.ACTION);
		table.setWidth("100%");
		table.setContainerDataSource(saleRecordContainer);
		
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ReportComment elementData = (ReportComment) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				
				Button editButton = new Button(StringConstants.EDIT);
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {
					EditRMBSellWindows window = context.getBean(EditRMBSellWindows.class);
					UI.getCurrent().addWindow(window);
					window.initData(elementData);
					window.addCloseListener(e1->{
						refresh();
					});
				});
				
				ConfirmButton deleteBtn = new ConfirmButton(StringConstants.DELETE,"Comfirm Delete This Record?");
				deleteBtn.addStyleName("link");
				deleteBtn.addClickListener(e -> {
					reportCommentService.delete(elementData);
					refresh();
				});
				operationLayout.addComponents(editButton, deleteBtn);
				
				return operationLayout;
			}
		});
		
		table.setVisibleColumns("keyComment","keyDate","keyVaule","keyAmount","action");
		
		main.addComponent(table);
		
		balanceQty = new Label();
		balanceQty.addStyleName("erp-control-label");
		main.addComponent(balanceQty);
				
		VerticalLayout btnLayout = new VerticalLayout();
		btnLayout.setWidth("100%");
		Button btnClose = new Button(StringConstants.Close);
		btnClose.setWidth("100px");
		btnClose.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(btnClose);
		btnLayout.setComponentAlignment(btnClose, Alignment.MIDDLE_CENTER);
		btnClose.addStyleName("crm-btn crm-dark");
		btnClose.addClickListener(e -> {
			close();
		});
		main.addComponents(btnLayout);
	}
	
	public void initData(String keyName,BigDecimal blQty){
		this.keyName = keyName;
		this.blQty = blQty;
		
		saleRecordContainer.removeAllItems();
		
		List<ReportComment> reportList = reportCommentService.findByReportNameAndKeyName("Resource Report", keyName);
		saleRecordContainer.addAll(reportList);
		
		BigDecimal sellQty = reportCommentService.findSumKeyAmountByReportNameAndKeyName("Resource Report", keyName);
		if(sellQty==null){
			sellQty = new BigDecimal("0");
		}
		balanceQty.setValue("Balance Qty:"+blQty.subtract(sellQty).setScale(0,BigDecimal.ROUND_HALF_UP));
		
	}
	
	public void refresh(){
		saleRecordContainer.removeAllItems();
		
		List<ReportComment> reportList = reportCommentService.findByReportNameAndKeyName("Resource Report", keyName);
		saleRecordContainer.addAll(reportList);
		
		BigDecimal sellQty = reportCommentService.findSumKeyAmountByReportNameAndKeyName("Resource Report", keyName);
		if(sellQty==null){
			sellQty = new BigDecimal("0");
		}
		balanceQty.setValue("Balance Qty:"+blQty.subtract(sellQty).setScale(0,BigDecimal.ROUND_HALF_UP));
	}
}
