package com.bpt.ui.view.derivative.derivativeTransaction;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.DerivativeTransaction;
import com.bpt.service.DerivativeTransactionService;
import com.bpt.ui.component.ExcelBuilder;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.util.FileReceiver;
import com.bpt.util.ObjectUtils;
import com.bpt.util.TemplateDownload;
import com.constant.StringConstants;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.Page;
import com.vaadin.server.StreamResource;
import com.vaadin.shared.Position;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Table;
import com.vaadin.ui.Upload;
import com.vaadin.ui.Upload.FinishedEvent;
import com.vaadin.ui.Upload.FinishedListener;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = DerivativeTransactionExcelView.DERIVATIVE_TRANSACTION_EXCEL_VIEW)
public class DerivativeTransactionExcelView extends CustomComponent implements BaseView {
	public final static String DERIVATIVE_TRANSACTION_EXCEL_VIEW = "derivativeTransactionExcelView";
	@Autowired
	private DerivativeTransactionService derivativeTransactionService;

	private ApplicationContext context;

	private Table table;
	private List<DerivativeTransaction> derivativeTransactionList;

	public DerivativeTransactionExcelView(@Autowired ApplicationContext context) {
		this.context = context;
		derivativeTransactionService = context.getBean(DerivativeTransactionService.class);
		init();
	}

	private void init() {
		// 主布局

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// mainLayout.setHeight("100%");

		VerticalLayout title = buildTitle();
		title.setHeight("40px");
		mainLayout.addComponent(title);

		Table table = buildTable();
		table.setWidth("100%");
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);

		CssLayout operation = buildOperation();
		operation.setHeight("40px");
		mainLayout.addComponent(operation);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private Table buildTable() {

		table = new Table();
		table.addStyleName("erp-table erp-table-striped erp-table-hover");
        // 加入基础字段的列标题
		table.setColumnHeader("account", StringConstants.USER_ACCOUNT);
		table.setColumnHeader("tradeDate", StringConstants.trade_date);
		table.setColumnHeader("brokerCode", StringConstants.broker_code);
		table.setColumnHeader("productCode", StringConstants.product_code);
		table.setColumnHeader("positionType", StringConstants.position_type);
		table.setColumnHeader("lot", StringConstants.Lot_No);
		table.setColumnHeader("price", StringConstants.PRICE);
		table.setColumnHeader("tradeType", StringConstants.trade_type);
		table.setColumnHeader("commission", StringConstants.commission);
		table.setColumnHeader("clearingFee", StringConstants.clearing_fee);
		
		table.addContainerProperty("account", Label.class, null);
		table.addContainerProperty("tradeDate", Label.class, null);
		table.addContainerProperty("brokerCode", Label.class, null);
		table.addContainerProperty("productCode", Label.class, null);
		table.addContainerProperty("positionType", Label.class, null);
		table.addContainerProperty("lot", Label.class, null);
		table.addContainerProperty("price", Label.class, null);
		table.addContainerProperty("tradeType", Label.class, null);
		table.addContainerProperty("commission", Label.class, null);
		table.addContainerProperty("clearingFee", Label.class, null);
		
		table.setVisibleColumns("account", "tradeDate","brokerCode", "productCode", "positionType","lot", "price", "tradeType", "commission", "clearingFee");
		
		return table;
	}

	private CssLayout buildOperation() {
		CssLayout mainLayout = new CssLayout();
		mainLayout.addStyleName("erp-transactionExcel-upload");
		//mainLayout.setSizeFull();
		
		Label label = new Label("Excel文件上传:");
		label.setStyleName("erp-texcel-upload-caption");
		mainLayout.addComponent(label);
		
		FileReceiver receiver = new FileReceiver("temp");
		Upload upload = new Upload(null, receiver);
		upload.setStyleName("upload-button");
		mainLayout.addComponent(upload);
		
		upload.addSucceededListener(new SucceededListener() {

			@Override
			public void uploadSucceeded(SucceededEvent event) {
				System.out.println("SucceededEvent");
				File file = receiver.getFile();
				DerivativeTransactionExcelHandler handler = context.getBean(DerivativeTransactionExcelHandler.class);
				try {
					derivativeTransactionList = handler.decodeExcelFile(file);
					
					if (!ObjectUtils.isEmpty(derivativeTransactionList)) {
						SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); 
						
						int j = 0;
						for(DerivativeTransaction tmp : derivativeTransactionList){
							Label account = new Label(tmp.getAccount().getAccountName());
							Label tradeDate = new Label(sdf.format(tmp.getTradeDate()));
							Label brokerCode = new Label(tmp.getCompany().getCompanyCode());
							Label productCode = new Label(tmp.getProduct().getProductCode());
							Label positionType = new Label(tmp.getPositionType());
							Label lot = new Label(tmp.getLot() + "");
							Label price = new Label(tmp.getPrice() + "");
							Label tradeType = new Label(tmp.getTradeType().getName());
							Label commission = new Label(tmp.getCommission() + "");
							Label clearingFee = new Label(tmp.getClearingFee() + "");

							Object[] linesTypical = new Object[10] ;
							linesTypical[0] = account;
							linesTypical[1] = tradeDate;
							linesTypical[2] = brokerCode;
							linesTypical[3] = productCode;
							linesTypical[4] = positionType;
							linesTypical[5] = lot;
							linesTypical[6] = price;
							linesTypical[7] = tradeType;
							linesTypical[8] = commission;
							linesTypical[9] = clearingFee;
							
				    		table.addItem(linesTypical , new Integer(j));
				    		
				    		j++;
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		
		upload.addFinishedListener(new FinishedListener() {

			@Override
			public void uploadFinished(FinishedEvent event) {
				System.out.println("FinishedEvent");
			}
		});

		Button uploadBtn = new Button("开始上传");
		//uploadBtn.setWidth("100px");
		uploadBtn.addStyleName("erp-btn erp-warning erp-btn-xs");
		mainLayout.addComponent(uploadBtn);
		
		uploadBtn.addClickListener(e -> {
			upload.submitUpload();
		});

		Button save = new Button("提交");
		save.addStyleName("erp-btn erp-danger erp-btn-xs");
		mainLayout.addComponent(save);
		
		save.addClickListener(e -> {
			if (ObjectUtils.isEmpty(derivativeTransactionList)) {
				Notification success = new Notification("列表为空,数据导入失败！");
				
				if (derivativeTransactionList != null && derivativeTransactionList.size() == 0) {
					success = new Notification("列表数据不全,数据导入失败！");
				}
				
				success.setDelayMsec(1000);
				success.setStyleName("bar error small");
				success.setPosition(Position.BOTTOM_CENTER);
				success.show(Page.getCurrent());
			} else {
				try{
					derivativeTransactionService.save(derivativeTransactionList);
					Notification success = new Notification("数据导入成功！");
					success.setDelayMsec(1000);
					success.setStyleName("bar success small");
					success.setPosition(Position.BOTTOM_CENTER);
					success.show(Page.getCurrent());
				}catch (Exception er) {
					Notification success = new Notification("数据导入失败！");
					success.setDelayMsec(1000);
					success.setStyleName("bar error small");
					success.setPosition(Position.BOTTOM_CENTER);
					success.show(Page.getCurrent());
					er.printStackTrace();
				}
			}
		});

		return mainLayout;
	}

	private VerticalLayout buildTitle() {
		VerticalLayout mainLayout = new VerticalLayout();

		CssLayout titleLayout = new CssLayout();
		titleLayout.addStyleName("erp-page-header");
		mainLayout.addComponent(titleLayout);
		
		Label titleLabel = new Label("市场数据导入");
		titleLabel.addStyleName("erp-ph-title");
		titleLayout.addComponent(titleLabel);
		
		// Excel下载模板
		TemplateDownload templateDownload = new TemplateDownload();
		templateDownload.addStyleName("erp-ph-controls");
		titleLayout.addComponent(templateDownload);
		
		String name = "Derivative_Transaction_Data";
		ExcelBuilder builder = context.getBean(ExcelBuilder.class);
		builder.build("DerivativeTransaction");
		//2007版本下载
		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(builder, name + ".xlsx"));
		xlsxDownloader.extend(templateDownload.getXlsxButton());
		//2003版本下载
		FileDownloader xlsDownloader = new FileDownloader(new StreamResource(builder, name + ".xls"));
		xlsDownloader.extend(templateDownload.getXlsButton());

		return mainLayout;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.Daily_futures_trading;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return DERIVATIVE_TRANSACTION_EXCEL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return DerivativeView.DERIVATIVE_VIEW;
	}
}
