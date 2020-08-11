package com.bpt.ui.view.excel.tradeinfo;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import javax.annotation.PostConstruct;
import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.MarketElementTmp;
import com.bpt.entity.RMBTradeInfo;
import com.bpt.entity.User;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.FtpService;
import com.bpt.service.MarketElementTmpService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.RMBTradeInfoService;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.excel.market.MarketElementExcelHandler;
import com.bpt.ui.view.excel.template.MarketElementFile;
import com.bpt.ui.view.physical.Contract.loi.template.ExcelTemplate;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.FinishedEvent;
import com.vaadin.v7.ui.Upload.FinishedListener;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = TradeInfoExcelView.TRADEINFO_EXCEL_VIEW)
public class TradeInfoExcelView extends ExtendedBaseView {

	public final static String TRADEINFO_EXCEL_VIEW = "tradeinfoExcelView";


	@Autowired
	private ApplicationContext context;
	private Upload upload;
	private FtpFileReceiver receiver;
	private Button save;
	@Autowired
	private FormService formService;
	@Autowired
	private RMBTradeInfoService tradeInfoService;
	private BeanItemContainer<RMBTradeInfo> container = new BeanItemContainer<>(RMBTradeInfo.class);
	private List<RMBTradeInfo> marketElementList = new ArrayList<RMBTradeInfo>();;
	@Autowired
	private FtpService ftpService;
	private final Logger logger = LoggerFactory.getLogger(TradeInfoExcelView.class);

	@PostConstruct
	private void init() {
		receiver = new FtpFileReceiver();
		initUI();
		initEvent();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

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

		setCompositionRoot(mainLayout);
	}

	private void initEvent() {
		save.addClickListener(e -> {
			if (ObjectUtils.isEmpty(marketElementList)) {
				NotificationUtil.error("列表为空,数据导入失败！");
			} else {
				try {
					List<RMBTradeInfo> savaDate = new Vector();
					
					for(RMBTradeInfo tradeInfo:marketElementList) {
						if(tradeInfo.getResource()!=null) {
							
							RMBTradeInfo oldTradeInfo = tradeInfoService.findByResourceAndTradeDateAndBuyerAndPortAndPrice(tradeInfo.getResource(), tradeInfo.getTradeDate(), tradeInfo.getBuyer(), tradeInfo.getPort(), tradeInfo.getPrice());
							
							if(oldTradeInfo!=null) {
								oldTradeInfo.setUpdateDate(new Date());
								oldTradeInfo.setQty(tradeInfo.getQty());
								oldTradeInfo.setComment(tradeInfo.getComment());
								oldTradeInfo.setUpdateBy(getCurrentUser());
								
								savaDate.add(oldTradeInfo);
							}else {
								tradeInfo.setUpdateDate(new Date());
								tradeInfo.setCreateDate(new Date());
								tradeInfo.setCreateBy(getCurrentUser());
								tradeInfo.setUpdateBy(getCurrentUser());
								
								savaDate.add(tradeInfo);
							}
						}
					}
					
					// 保存列表中的数据到临时表
					tradeInfoService.save(savaDate);
					
					marketElementList.clear();
					container.removeAllItems();
					container.addAll(marketElementList);
					
					NotificationUtil.success("数据导入成功！");

					
				} catch (Exception er) {
					NotificationUtil.error("数据导入失败");
				}
			}
		});
	}

	private Table buildTable() {

		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped erp-table-hover");
		// 加入基础字段的列标题
		table.setColumnHeader("tradeDate", "交易日期");
		table.setColumnHeader("resourceRef", "资源号");
		table.setColumnHeader("buyer", "买家");
		table.setColumnHeader("port", "港口");
		table.setColumnHeader("price", "交易价格");
		table.setColumnHeader("qty", "交易量");
		table.setColumnHeader("comment", "备注");

		table.addGeneratedColumn("resourceRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				RMBTradeInfo marketElementTmp = (RMBTradeInfo) itemId;
				Contractresource result = marketElementTmp.getResource();
				
				if(result!=null)
					return new Label(result.getResourceRef());
				else
					return new Label("Cannot convert data");

			}
		});

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("tradeDate", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				RMBTradeInfo marketElementTmp = (RMBTradeInfo) itemId;
				if (marketElementTmp.getTradeDate() != null)
					return new Label(sdf.format(marketElementTmp.getTradeDate()));
				return null;
			}
		});
		
		table.addGeneratedColumn("buyer", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				RMBTradeInfo marketElementTmp = (RMBTradeInfo) itemId;
				TextField textField = new TextField();
				if (marketElementTmp.getBuyer() != null) {
					textField.setValue(marketElementTmp.getBuyer() );
				}
				textField.addValueChangeListener((e) -> {
					if (!textField.getValue().equals("")) {
						marketElementTmp.setBuyer(textField.getValue());
					} else {
						marketElementTmp.setBuyer(null);
					}
				});
				return textField;
			}
		});

		table.addGeneratedColumn("port", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				RMBTradeInfo marketElementTmp = (RMBTradeInfo) itemId;
				TextField textField = new TextField();
				if (marketElementTmp.getBuyer() != null) {
					textField.setValue(marketElementTmp.getPort() );
				}
				textField.addValueChangeListener((e) -> {
					if (!textField.getValue().equals("")) {
						marketElementTmp.setPort(textField.getValue());
					} else {
						marketElementTmp.setPort(null);
					}
				});
				return textField;
			}
		});
		
		table.addGeneratedColumn("price", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				RMBTradeInfo marketElementTmp = (RMBTradeInfo) itemId;
				TextField textField = new TextField();
				if (marketElementTmp.getPrice() != null) {
					textField.setValue(marketElementTmp.getPrice().toString());
				}
				textField.addValueChangeListener((e) -> {
					if (!textField.getValue().equals("")) {
						marketElementTmp.setPrice(new BigDecimal(textField.getValue()));
					} else {
						marketElementTmp.setPrice(null);
					}
				});
				return textField;
			}
		});

		table.addGeneratedColumn("qty", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				RMBTradeInfo marketElementTmp = (RMBTradeInfo) itemId;
				TextField textField = new TextField();
				if (marketElementTmp.getQty() != null) {
					textField.setValue(marketElementTmp.getQty().toString());
				}
				textField.addValueChangeListener((e) -> {
					if (!textField.getValue().equals("")) {
						marketElementTmp.setQty(new BigDecimal(textField.getValue()));
					} else {
						marketElementTmp.setQty(null);
					}
				});
				return textField;
			}
		});
		
		table.addGeneratedColumn("comment", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				RMBTradeInfo marketElementTmp = (RMBTradeInfo) itemId;
				TextField textField = new TextField();
				if (marketElementTmp.getComment() != null) {
					textField.setValue(marketElementTmp.getComment());
				}
				textField.addValueChangeListener((e) -> {
					if (!textField.getValue().equals("")) {
						marketElementTmp.setComment(textField.getValue());
					} else {
						marketElementTmp.setComment(null);
					}
				});
				return textField;
			}
		});
		
		table.setContainerDataSource(container);

		table.setVisibleColumns("tradeDate","resourceRef", "buyer", "port", "price", "qty","comment");

		return table;
	}

	private CssLayout buildOperation() {
		CssLayout mainLayout = new CssLayout();
		mainLayout.addStyleName("erp-transactionExcel-upload");

		Label label = new Label("Excel文件上传:");
		label.setStyleName("erp-texcel-upload-caption");
		mainLayout.addComponent(label);

		// FileReceiver receiver = new FileReceiver("temp");
		// FtpFileReceiver receiver = new FtpFileReceiver();
		upload = new Upload(null, receiver);
		mainLayout.addComponent(upload);

		upload.addSucceededListener(new SucceededListener() {

			@Override
			public void uploadSucceeded(SucceededEvent event) {

				String fileName = receiver.getOldName();
				String extensionName = FileUtil.getExtensionName(fileName).toUpperCase();

				switch (extensionName) {
				case "XLSX":
				case "XLS":
					XLSX(receiver);
					break;
				default:
					break;
				}
			}
		});

		upload.addFinishedListener(new FinishedListener() {

			@Override
			public void uploadFinished(FinishedEvent event) {
				logger.debug("FinishedEvent");
			}
		});

		/*
		 * Button uploadBtn = new Button("开始上传");
		 * uploadBtn.addStyleName("erp-btn erp-warning erp-btn-xs");
		 * mainLayout.addComponent(uploadBtn);
		 * 
		 * uploadBtn.addClickListener(e -> { upload.submitUpload(); });
		 */

		save = new Button("提交");
		save.addStyleName("erp-btn erp-danger erp-btn-xs");
		mainLayout.addComponent(save);

		return mainLayout;

	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}


	private void XLSX(FtpFileReceiver receiver) {
		TradeInfoExcelHandler handler = context.getBean(TradeInfoExcelHandler.class);
		try {
			initTable(handler.decodeExcelFile(receiver));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void initTable(List<RMBTradeInfo> marketElementTmps) {
		marketElementList.clear();
		marketElementList.addAll(marketElementTmps);
		container.removeAllItems();
		container.addAll(marketElementList);
	}

	private VerticalLayout buildTitle() {
		VerticalLayout mainLayout = new VerticalLayout();

		CssLayout titleLayout = new CssLayout();
		titleLayout.addStyleName("erp-page-header");
		mainLayout.addComponent(titleLayout);

		Label titleLabel = new Label("集团成交数据导入");
		titleLabel.addStyleName("erp-ph-title");
		titleLayout.addComponent(titleLabel);

		return mainLayout;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		if (isAccessible()) {
			init();
		} else {
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	@Override
	public String getPathName() {
		return "RMB Trade Data Import ";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return TRADEINFO_EXCEL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}
}
