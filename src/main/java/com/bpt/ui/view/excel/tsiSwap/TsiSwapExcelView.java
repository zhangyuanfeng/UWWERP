package com.bpt.ui.view.excel.tsiSwap;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.TSISwap;
import com.bpt.service.TSISwapService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.excel.tsiSwap.analyze.TsiSwapExcelHandler;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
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
@SpringView(name = TsiSwapExcelView.TSI_SWAP_EXCEL_VIEW)
public class TsiSwapExcelView extends ExtendedBaseView {

	public final static String TSI_SWAP_EXCEL_VIEW = "tsiSwapExcelView";

	@Autowired
	private TSISwapService tsiSwapTmpService;
	@Autowired
	private ApplicationContext context;
	private BeanItemContainer<TSISwap> container = new BeanItemContainer<>(TSISwap.class);
	private List<TSISwap> tsiSwapList = new ArrayList<TSISwap>();;
	private final Logger logger = LoggerFactory.getLogger(TsiSwapExcelView.class);
	
	@PostConstruct
	private void init() {
		initUI();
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

		CssLayout operation = buildOperation();
		operation.setHeight("40px");
		mainLayout.addComponent(operation);

		setCompositionRoot(mainLayout);
	}

	private Table buildTable() {

		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped erp-table-hover");
		// 加入基础字段的列标题
		table.setColumnHeader("date", "Date");
		table.setColumnHeader("value", "Index Value");
		table.setColumnHeader("result", "Analysis Result");

		table.addGeneratedColumn("result", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				TSISwap tsiSwapTmp = (TSISwap) itemId;
				String result = tsiSwapTmp.getResult();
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

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("date", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				TSISwap tsiSwapTmp = (TSISwap) itemId;
				if (tsiSwapTmp.getDate() != null)
					return new Label(sdf.format(tsiSwapTmp.getDate()));

				return null;
			}
		});

		table.addGeneratedColumn("value", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				TSISwap tsiSwapTmp = (TSISwap) itemId;
				TextField textField = new TextField();
				if (tsiSwapTmp.getValue() != null) {
					textField.setValue(tsiSwapTmp.getValue().toString());
				}
				textField.addValueChangeListener((e) -> {
					if (!textField.getValue().equals("")) {
						tsiSwapTmp.setValue(new BigDecimal(textField.getValue()));
					} else {
						tsiSwapTmp.setValue(null);
					}
				});
				return textField;
			}
		});

		table.setContainerDataSource(container);

		table.setVisibleColumns("date", "value", "result");

		return table;
	}

	private CssLayout buildOperation() {
		CssLayout mainLayout = new CssLayout();
		mainLayout.addStyleName("erp-transactionExcel-upload");

		Label label = new Label("Excel文件上传:");
		label.setStyleName("erp-texcel-upload-caption");
		mainLayout.addComponent(label);

		FtpFileReceiver receiver = new FtpFileReceiver();
		Upload upload = new Upload(null, receiver);
		mainLayout.addComponent(upload);

		upload.addSucceededListener(new SucceededListener() {

			@Override
			public void uploadSucceeded(SucceededEvent event) {

				String fileName = receiver.getOldName();
				String extensionName = FileUtil.getExtensionName(fileName).toUpperCase();

				switch (extensionName) {
//				case "PDF":
//					PDF(receiver);
//					break;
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

		Button save = new Button("提交");
		save.addStyleName("erp-btn erp-danger erp-btn-xs");
		mainLayout.addComponent(save);

		save.addClickListener(e -> {
			if (ObjectUtils.isEmpty(tsiSwapList)) {
				NotificationUtil.error("列表为空,数据导入失败！");
			} else {
				try {
					List<TSISwap> tsiSwapTmps = new ArrayList<TSISwap>();
					for (TSISwap tsiSwapTmp : tsiSwapList) {
						if (tsiSwapTmp.getDate() != null && tsiSwapTmp.getValue() != null) {
							tsiSwapTmps.add(tsiSwapTmp);
						}
					}

					// 保存列表中的数据到临时表
					tsiSwapTmpService.save(tsiSwapTmps);
					NotificationUtil.success("数据导入成功！");
				} catch (Exception er) {
					NotificationUtil.error("数据导入失败");
				}
			}
		});

		return mainLayout;

	}

	private void XLSX(FtpFileReceiver receiver) {
		TsiSwapExcelHandler handler = context.getBean(TsiSwapExcelHandler.class);
		try {
			initTable(handler.decodeExcelFile(receiver));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void initTable(List<TSISwap> tsiSwaps) {
		tsiSwapList.clear();
		tsiSwapList.addAll(tsiSwaps);
		container.removeAllItems();
		container.addAll(tsiSwapList);
	}

	private VerticalLayout buildTitle() {
		VerticalLayout mainLayout = new VerticalLayout();

		CssLayout titleLayout = new CssLayout();
		titleLayout.addStyleName("erp-page-header");
		mainLayout.addComponent(titleLayout);

		Label titleLabel = new Label("TSI-Swap数据导入");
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
		
		DownloaderUtil fileDownloader = new DownloaderUtil(context, "/ERP/Template/TSI_Swap_Value.xlsx", "TSI_Swap_Value.xlsx");
		fileDownloader.extend(downloadButton);
		
		return mainLayout;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		if(isAccessible()){
			init();
		}else{
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	@Override
	public String getPathName() {
		return "TSI_Swap data import ";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return TSI_SWAP_EXCEL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}
}
