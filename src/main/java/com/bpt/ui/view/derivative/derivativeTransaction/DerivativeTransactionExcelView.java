package com.bpt.ui.view.derivative.derivativeTransaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeTransaction;
import com.bpt.service.DerivativeAccountService;
import com.bpt.service.DerivativeTransactionService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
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
	
	private ApplicationContext context;
	
	@Autowired
	private DerivativeTransactionService derivativeTransactionService;
	@Autowired
	private DerivativeAccountService derivativeAccountService;
	
	private List<DerivativeTransaction> derivativeTransactionList;
	private final Logger logger = LoggerFactory.getLogger(DerivativeTransactionExcelView.class);

	private Table table;
	private DateField tradeDateValue;
	private ComboBox accountValue;
	private TextField tradeCostValue;
	private TextField depositAmountValue;
	private Button save;
	
	public DerivativeTransactionExcelView(@Autowired ApplicationContext context) {
		this.context = context;
		
		derivativeTransactionService = context.getBean(DerivativeTransactionService.class);
		derivativeAccountService = context.getBean(DerivativeAccountService.class);
		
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

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);
		
		// 数据表
		Table table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1f);
		
		GridLayout gridLayout = buildGridLayout();
		contentLayout.addComponent(gridLayout);

		CssLayout operation = buildOperation();
		operation.setHeight("40px");
		mainLayout.addComponent(operation);

		setSizeFull();
		setCompositionRoot(mainLayout);
		
		initEvent();
	}
	

	private Table buildTable() {

		table = new Table();
		table.addStyleName("erp-table erp-table-striped erp-table-hover");
		
        // 加入基础字段的列标题
		table.setColumnHeader("productCode", "Product Code");
		table.setColumnHeader("tradeType", "Trading Type");
		table.setColumnHeader("positionType", "Position Type");
		table.setColumnHeader("lot", "Trading Lot");
		table.setColumnHeader("price", "Trading Price");
		table.setColumnHeader("formatTime", "Trading Time");
		table.setColumnHeader("result", "Analysis Result");
		
		table.addContainerProperty("productCode", Label.class, null);
		table.addContainerProperty("positionType", Label.class, null);
		table.addContainerProperty("tradeType", Label.class, null);
		table.addContainerProperty("lot", Label.class, null);
		table.addContainerProperty("price", Label.class, null);
		table.addContainerProperty("formatTime", Label.class, null);
		table.addContainerProperty("result", Label.class, null);
		
		table.setVisibleColumns("productCode","tradeType", "positionType", "lot", "price", "formatTime", "result");
		
		return table;
	}

	public GridLayout buildGridLayout() {
		GridLayout amountGrid = new GridLayout(8, 1);
		amountGrid.addStyleName("erp-form");
		amountGrid.setWidth("100%");
		amountGrid.setSpacing(true);
		
		BeanItemContainer<DerivativeAccount> accountContainer = new BeanItemContainer<>(DerivativeAccount.class);
		accountContainer.removeAllItems();
		
		accountContainer.addAll(derivativeAccountService.findAll());
		
		Label tradeDateLabel = new Label(StringConstants.Trade_Date);
		tradeDateLabel.addStyleName("erp-form-label");
		
		tradeDateValue = new DateField();
		tradeDateValue.setRequired(true);
		tradeDateValue.setRequiredError(StringConstants.Trade_Date + " can not be null.");
		tradeDateValue.setDateFormat("yyyy-MM-dd");
		
		Label accountLabel = new Label(StringConstants.ACCOUNT);
		accountLabel.addStyleName("erp-form-label");
		
		accountValue = new ComboBox();
		accountValue.setContainerDataSource(accountContainer);
		accountValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		accountValue.setItemCaptionPropertyId("accountName");
		accountValue.setRequired(true);
		accountValue.setRequiredError(StringConstants.ACCOUNT + " can not be null.");
		
		Label tradeCostLabel = new Label(StringConstants.Trade_Cost);
		tradeCostLabel.addStyleName("erp-form-label");
		
		tradeCostValue = new TextField();
		tradeCostValue.setRequired(true);
		tradeCostValue.setRequiredError(StringConstants.Trade_Cost + " can not be null.");
		tradeCostValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,2})?$",
				"The " + StringConstants.Trade_Cost + " is a BigDecimal and has 1-2 decimal places."));
		
		Label depositAmountLabel = new Label(StringConstants.Deposit_Amount);
		depositAmountLabel.addStyleName("erp-form-label");
		
		depositAmountValue = new TextField();
		depositAmountValue.setRequired(true);
		depositAmountValue.setRequiredError(StringConstants.Deposit_Amount + " can not be null.");
		depositAmountValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,2})?$",
				"The " + StringConstants.Deposit_Amount + " is a BigDecimal and has 1-2 decimal places."));
		
		amountGrid.addComponent(tradeDateLabel, 0, 0);
		amountGrid.addComponent(tradeDateValue, 1, 0);
		amountGrid.addComponent(accountLabel, 2, 0);
		amountGrid.addComponent(accountValue, 3, 0);
		amountGrid.addComponent(tradeCostLabel, 4, 0);
		amountGrid.addComponent(tradeCostValue, 5, 0);
		amountGrid.addComponent(depositAmountLabel, 6, 0);
		amountGrid.addComponent(depositAmountValue, 7, 0);
		
		return amountGrid;
	}
	
	private CssLayout buildOperation() {
		CssLayout mainLayout = new CssLayout();
		mainLayout.addStyleName("erp-transactionExcel-upload");

		mainLayout.removeAllComponents();
		
		Label label = new Label("Excel文件上传:");
		label.setStyleName("erp-texcel-upload-caption");
		mainLayout.addComponent(label);
		
		FtpFileReceiver receiver = new FtpFileReceiver();
		Upload upload = new Upload(null, receiver);
		upload.setStyleName("upload-button-hide");
		mainLayout.addComponent(upload);
		
		Button uploadBtn = new Button("开始上传");
		uploadBtn.addStyleName("erp-btn erp-warning erp-btn-xs");
		mainLayout.addComponent(uploadBtn);
		
		upload.addSucceededListener(new SucceededListener() {

			@Override
			public void uploadSucceeded(SucceededEvent event) {
				System.out.println("SucceededEvent");
				DerivativeTransactionExcelHandler handler = context.getBean(DerivativeTransactionExcelHandler.class);
				try {
					List<DerivativeTransaction> list = handler.decodeExcelFile(receiver);
					
					if (!ObjectUtils.isEmpty(list)) {
						derivativeTransactionList = new ArrayList<>();
						derivativeTransactionList.clear();
						
						table.removeAllItems();
						
						int j = 0;
						for(DerivativeTransaction tmp : list){
							Label productCode = new Label();
							if (tmp.getProduct() != null)
								productCode.setValue(tmp.getProduct().getProductCode());
							
							Label tradeType = new Label();
							if (tmp.getTradeType() != null)
								tradeType.setValue(getNameCN(tmp.getTradeType().getName()));
							
							Label positionType = new Label();
							if (tmp.getPositionType() != null)
								positionType.setValue(getNameCN(tmp.getPositionType().getName()));
							
							Label lot = new Label(tmp.getLot() == null ? "" : tmp.getLot().toString());
							Label price = new Label(NumberUtils.toString(tmp.getPrice(), 2));
							Label formatTime = new Label(tmp.getFormatTime());
							Label result = new Label(tmp.getResult().replaceAll("##", "\\r\\n"));

							Object[] linesTypical = new Object[7];
							linesTypical[0] = productCode;
							linesTypical[1] = tradeType;
							linesTypical[2] = positionType;
							linesTypical[3] = lot;
							linesTypical[4] = price;
							linesTypical[5] = formatTime;
							linesTypical[6] = result;
							
				    		table.addItem(linesTypical , new Integer(j));
				    		
				    		j++;
				    		
				    		if (StringUtils.isTrimEmpty(tmp.getResult()))
				    			derivativeTransactionList.add(tmp);
						}
						
						save.setEnabled(true);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		
		upload.addFinishedListener(new FinishedListener() {

			@Override
			public void uploadFinished(FinishedEvent event) {
				logger.debug("FinishedEvent");
				
				uploadBtn.setEnabled(true);
			}
		});
		
		uploadBtn.addClickListener(e -> {
			uploadBtn.setEnabled(false);
			
			upload.submitUpload();
		});

		save = new Button("提交");
		save.addStyleName("erp-btn erp-danger erp-btn-xs");
		mainLayout.addComponent(save);
		
		save.setEnabled(false);

		return mainLayout;
	}

	private String getNameCN(String criteria) {
		Map<String, String> map = new HashMap<>();
		
		map.put(ItemEnum.getInstance().DERIVATIVE_TRADING_TYPE_BUY.getName(), "买入");
		map.put(ItemEnum.getInstance().DERIVATIVE_TRADING_TYPE_SELL.getName(), "卖出");
		
		map.put(ItemEnum.getInstance().DERIVATIVE_POSITION_TYPE_OPEN.getName(), "开仓");
		map.put(ItemEnum.getInstance().DERIVATIVE_POSITION_TYPE_CLOSE.getName(), "平仓");
		
		return map.get(criteria);
	}
	
	private VerticalLayout buildTitle() {
		VerticalLayout mainLayout = new VerticalLayout();

		CssLayout titleLayout = new CssLayout();
		titleLayout.addStyleName("erp-page-header");
		mainLayout.addComponent(titleLayout);
		
		Label titleLabel = new Label("每日期货交易明细导入");
		titleLabel.addStyleName("erp-ph-title");
		titleLayout.addComponent(titleLabel);
		
		// Excel下载模板
		CssLayout templateDownload = new CssLayout();
		templateDownload.addStyleName("erp-ph-controls");
		titleLayout.addComponent(templateDownload);

		Button downloadButton = new Button("模板下载", FontAwesome.DOWNLOAD);
		templateDownload.addComponent(downloadButton);
		downloadButton.addStyleName("crm-btn crm-primary");
		downloadButton.setDescription("模板下载");
		
		DownloaderUtil fileDownloader = new DownloaderUtil(context, "/ERP/Template/Derivative_Transaction.xlsx", "Derivative_Transaction.xlsx");
		fileDownloader.extend(downloadButton);

		return mainLayout;
	}

	private void initEvent() {
		tradeDateValue.addValueChangeListener(e -> {
			try {
				tradeDateValue.validate();
				
				save.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				tradeDateValue.setValidationVisible(true);
				
				save.setEnabled(false);
			}
		});

		accountValue.addValueChangeListener(e -> {
			try {
				accountValue.validate();
				
				save.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				accountValue.setValidationVisible(true);
				
				save.setEnabled(false);
			}
		});

		tradeCostValue.addValueChangeListener(e -> {
			try {
				tradeCostValue.validate();
				
				save.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				tradeCostValue.setValidationVisible(true);
				
				save.setEnabled(false);
			}
		});

		depositAmountValue.addValueChangeListener(e -> {
			try {
				depositAmountValue.validate();
				
				save.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				depositAmountValue.setValidationVisible(true);
				
				save.setEnabled(false);
			}
		});
		
		save.addClickListener(e -> {
			save.setEnabled(false);
			
			if (ObjectUtils.isEmpty(derivativeTransactionList)) {
				NotificationUtil.error("列表为空,数据导入失败！");
				
				if (derivativeTransactionList != null && derivativeTransactionList.size() == 0) {
					NotificationUtil.error("列表数据不全,数据导入失败！");
				}
				
				return ;
			}
			
			try {
				tradeDateValue.validate();
				accountValue.validate();
				tradeCostValue.validate();
				depositAmountValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				tradeDateValue.setValidationVisible(true);
				accountValue.setValidationVisible(true);
				tradeCostValue.setValidationVisible(true);
				depositAmountValue.setValidationVisible(true);
				
				save.setEnabled(true);
				return;
			}
			
			DerivativeBalance derivativeBalance = new DerivativeBalance();
			
			derivativeBalance.setTradeDate(tradeDateValue.getValue());
			derivativeBalance.setAccount((DerivativeAccount) accountValue.getValue());
			derivativeBalance.setDepositAmount(NumberUtils.toBigDecimal(depositAmountValue.getValue()));
			derivativeBalance.setTradeCost(NumberUtils.toBigDecimal(tradeCostValue.getValue()));
			
			try{
				derivativeTransactionService.save(derivativeBalance, derivativeTransactionList);
				NotificationUtil.success("数据导入成功！");
			}catch (Exception er) {
				NotificationUtil.error("数据导入失败！");
				er.printStackTrace();
			}
		});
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
