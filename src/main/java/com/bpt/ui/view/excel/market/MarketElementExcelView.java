package com.bpt.ui.view.excel.market;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Item;
import com.bpt.entity.MarketElementTmp;
import com.bpt.entity.User;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.FtpService;
import com.bpt.service.MarketElementTmpService;
import com.bpt.service.PriceIndexService;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.excel.ExcelView;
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
@SpringView(name = MarketElementExcelView.MARKET_ELEMENT_EXCEL_VIEW)
public class MarketElementExcelView extends ExtendedBaseView {

	public final static String MARKET_ELEMENT_EXCEL_VIEW = "marketElementExcelView";

	@Autowired
	private MarketElementTmpService marketElementTmpService;
	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private RepositoryService repositoryService;
	private Upload upload;
	private FtpFileReceiver receiver;
	private ContractEventFile contractEventFile;
	private Button save;
	@Autowired
	private FormService formService;
	private BeanItemContainer<MarketElementTmp> container = new BeanItemContainer<>(MarketElementTmp.class);
	private List<MarketElementTmp> marketElementList = new ArrayList<MarketElementTmp>();;
	@Autowired
	private MarketElementPdfHandler pdfHandler;;
	@Autowired
	private FtpService ftpService;
	private final Logger logger = LoggerFactory.getLogger(MarketElementExcelView.class);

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
					// 保存列表中的数据到临时表
					marketElementTmpService.saveMarketElementTmp(marketElementList);
					NotificationUtil.success("数据导入成功！");
					// 创建提醒
					marketElementTmpService.autoalculation(getCurrentUser());
					// 保存到FTP
					if (contractEventFile != null) {
						if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {
							contractEventFileService.save(contractEventFile);

							try {
							ftpService.storeFile("EventFile", receiver.getNewName(),
									new ByteArrayInputStream(receiver.getFos().toByteArray()));
							}catch(Exception e1) {
								NotificationUtil.error(e1.getMessage());
							}
							// 提示信息
							// NotificationUtil.success(StringConstants.UPLOAD_SUCCESS);
						}
					}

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
		table.setColumnHeader("date", "Date");
		table.setColumnHeader("element", "Index Code");
		table.setColumnHeader("value", "Index Value");
		table.setColumnHeader("result", "Analysis Result");

		table.addGeneratedColumn("result", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				MarketElementTmp marketElementTmp = (MarketElementTmp) itemId;
				String result = marketElementTmp.getResult();
				String caption = "";
				if (result.equals("")) {
					caption = "√";
				} else {
					for (String msg : result.split("##")) {
						if (!StringUtils.isTrimEmpty(msg))
							caption += msg;
					}
				}
				return new Label(caption);

			}
		});

		table.addGeneratedColumn("element", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				MarketElementTmp marketElementTmp = (MarketElementTmp) itemId;
				if (marketElementTmp.getElement() != null)
					return new Label(marketElementTmp.getElement().getComponentCode());
				return null;
			}
		});

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("date", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				MarketElementTmp marketElementTmp = (MarketElementTmp) itemId;
				if (marketElementTmp.getDate() != null)
					return new Label(sdf.format(marketElementTmp.getDate()));

				return null;
			}
		});

		table.addGeneratedColumn("value", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				MarketElementTmp marketElementTmp = (MarketElementTmp) itemId;
				TextField textField = new TextField();
				if (marketElementTmp.getValue() != null) {
					textField.setValue(marketElementTmp.getValue().toString());
				}
				textField.addValueChangeListener((e) -> {
					if (!textField.getValue().equals("")) {
						marketElementTmp.setValue(new BigDecimal(textField.getValue()));
					} else {
						marketElementTmp.setValue(null);
					}
				});
				return textField;
			}
		});

		table.setContainerDataSource(container);

		table.setVisibleColumns("date", "element", "value", "result");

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
				// 保存临时文件
				contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setUpLoadUser(getCurrentUser());
				// 附件类型
				Item itemType = ItemEnum.getInstance().CONTRACTEVENTFILE_TYPE_MarketIndexAttachment.getItem();
				contractEventFile.setAttachmentType(itemType);

				String fileName = receiver.getOldName();
				String extensionName = FileUtil.getExtensionName(fileName).toUpperCase();

				switch (extensionName) {
				case "PDF":
					PDF(receiver);
					break;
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

	private void PDF(FtpFileReceiver receiver) {
		try {
			initTable(pdfHandler.decodePDFFile(new ByteArrayInputStream(receiver.getFos().toByteArray())));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void XLSX(FtpFileReceiver receiver) {
		MarketElementExcelHandler handler = context.getBean(MarketElementExcelHandler.class);
		try {
			
			String fileName = receiver.getOldName();
			System.out.println("fileName"+fileName);
			if(fileName.contains("SK Daily Price")) {
				initTable(handler.decodeSKExcelFile(receiver));
			}else {
				initTable(handler.decodeExcelFile(receiver));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void initTable(List<MarketElementTmp> marketElementTmps) {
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

		Label titleLabel = new Label("市场数据导入");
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

		ExcelTemplate excelTemplate = context.getBean(ExcelTemplate.class);
		MarketElementFile marketElementFile = context.getBean(MarketElementFile.class);

		// 根据合同数据以及模板文件，进行初始化
		excelTemplate.initData(marketElementFile.getConfig(), "Market_Value.xlsx");

		StreamResource marketElementSR = new StreamResource(excelTemplate, "Market_Value.xlsx");
		FileDownloader fileDownloader = new FileDownloader(marketElementSR);
		fileDownloader.extend(downloadButton);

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
		return "Market data import ";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return MARKET_ELEMENT_EXCEL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}
}
