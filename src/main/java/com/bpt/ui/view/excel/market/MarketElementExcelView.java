package com.bpt.ui.view.excel.market;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.configure.FtpSource;
import com.bpt.entity.MarketElement;
import com.bpt.entity.MarketElementTmp;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.User;
import com.bpt.service.MarketElementService;
import com.bpt.service.MarketElementTmpService;
import com.bpt.service.PriceIndexService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.Upload;
import com.vaadin.ui.Upload.FinishedEvent;
import com.vaadin.ui.Upload.FinishedListener;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = MarketElementExcelView.MARKET_ELEMENT_EXCEL_VIEW)
public class MarketElementExcelView extends CustomComponent implements BaseView {

	public final static String MARKET_ELEMENT_EXCEL_VIEW = "marketElementExcelView";

	@Autowired
	private MarketElementTmpService marketElementTmpService;
	@Autowired
	private MarketElementService marketElementService;
	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;
	private BeanItemContainer<MarketElementTmp> container = new BeanItemContainer<>(MarketElementTmp.class);
	private List<MarketElementTmp> marketElementList = new ArrayList<MarketElementTmp>();;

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

		Table table = buildTable();
		table.setWidth("100%");
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);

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
						marketElementTmp.setValue(new Double(textField.getValue()));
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
		FtpFileReceiver receiver = new FtpFileReceiver();
		Upload upload = new Upload(null, receiver);
		upload.setStyleName("upload-button");
		mainLayout.addComponent(upload);

		upload.addSucceededListener(new SucceededListener() {

			@Override
			public void uploadSucceeded(SucceededEvent event) {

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
				System.out.println("FinishedEvent");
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
			if (ObjectUtils.isEmpty(marketElementList)) {
				NotificationUtil.error("列表为空,数据导入失败！");
			} else {
				try {
					PriceIndex priceDMTU = priceComponentService.findByCode("FOB_NB_DMTU");
					PriceIndex priceDMTAC = priceComponentService.findByCode("NB_AU_PMI");

					List<MarketElementTmp> marketElementTmps = new ArrayList<MarketElementTmp>();
					for (MarketElementTmp marketElementTmp : marketElementList) {
						if (marketElementTmp.getElement() != null && marketElementTmp.getValue() != null) {
							marketElementTmps.add(marketElementTmp);

							// 如果有特殊的指数还需要针对其生成额外的的指数
							if (marketElementTmp.getElement().getComponentCode().toUpperCase().equals("FOB_NB_62AU")) {
								BigDecimal priceValue = new BigDecimal(marketElementTmp.getValue());
								if (priceDMTU != null && priceValue.compareTo(new BigDecimal(0)) > 0) {
									MarketElementTmp fob = new MarketElementTmp();

									fob.setDate(marketElementTmp.getDate());
									fob.setElement(priceDMTU);
									fob.setValue(priceValue.divide(new BigDecimal(62), 4, BigDecimal.ROUND_HALF_UP)
											.doubleValue());

									marketElementTmps.add(fob);
								}
							} else if (marketElementTmp.getElement().getComponentCode().toUpperCase().equals("NB_AU")) {
								BigDecimal priceValue = new BigDecimal(marketElementTmp.getValue());
								if (priceDMTAC != null && priceValue.compareTo(new BigDecimal(0)) > 0) {
									MarketElementTmp DMTAC = new MarketElementTmp();

									DMTAC.setDate(marketElementTmp.getDate());
									DMTAC.setElement(priceDMTAC);
									DMTAC.setValue(priceValue
											.divide(new BigDecimal(0.9197), 2, BigDecimal.ROUND_HALF_UP).doubleValue());

									marketElementTmps.add(DMTAC);
								}
							}
						}
					}

					// 保存列表中的数据到临时表
					marketElementTmpService.save(marketElementTmps);
					NotificationUtil.success("数据导入成功！");

					/*
					 * 1.要自动计算并存入数据库中历史数据 LP_W的值 2. 每次上传周三的LP_D的数值的时候自动计算
					 * LP_W的值。并一起提交审批 3.LP_W 为每周四到下周三的 LP_D的平均值。
					 */
					Calendar c = Calendar.getInstance();
					List<MarketElementTmp> marketElementTmpList = marketElementTmpService.findAll();
					Date elementDate = new Date();
					for (MarketElementTmp marketElementTmp : marketElementTmpList) {
						c.setTime(marketElementTmp.getDate());
						elementDate = marketElementTmp.getDate();
						// 如果当前临时表中存在LP_D 且日期为周三，即 需要计算LP_W的值
						if (marketElementTmp.getElement().getComponentCode().equals("LP_D")
								&& c.get(Calendar.DAY_OF_WEEK) == 4) {
							Date beforeTime = new Date();
							// 获取上周四的日期
							beforeTime.setTime(marketElementTmp.getDate().getTime() - 6 * 24 * 60 * 60 * 1000);
							List<MarketElement> list = marketElementService.findByDate(beforeTime,
									marketElementTmp.getDate(), ItemConstants.LP_D);
							Double valueNum = 0.0;
							int count = 0;
							for (MarketElement marketElement : list) {
								valueNum += marketElement.getValue();
								count = count + 1;
							}
							// 计算平均值
							Double val = (valueNum + marketElementTmp.getValue()) / (count + 1);
							SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
							MarketElementTmp tem = marketElementTmpService.findByDateAndAlement(
									df.format(marketElementTmp.getDate()),
									priceComponentService.findById(ItemConstants.LP_W));
							// 如果此时临时表中上传了LP_W 则覆盖
							if (tem != null) {
								tem.setValue(val);
								marketElementTmpService.save(tem);
							} else {
								// 将LP_W这条数据插入到临时表中
								MarketElementTmp market = new MarketElementTmp();
								market.setValue(val);
								market.setDate(marketElementTmp.getDate());
								market.setElement(priceComponentService.findById(27));
								marketElementTmpService.save(market);
							}

						}
					}

					ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
							.processDefinitionKey("NoticeOfApprove").latestVersion().singleResult();
					Map<String, String> variables = new HashMap<String, String>();
					variables.put("eventType", "MarketIndex");
					variables.put("eventUser", getCurrentUser().getUserid());
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
					variables.put("eventId", sdf.format(elementDate));

					formService.submitStartFormData(processDefintition.getId(), variables);
				} catch (Exception er) {
					NotificationUtil.error("数据导入失败");
				}
			}
		});

		return mainLayout;

	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private void PDF(FtpFileReceiver receiver) {
		MarketElementPdfHandler handler = context.getBean(MarketElementPdfHandler.class);
		try {
			initTable(handler.decodePDFFile(receiver));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void XLSX(FtpFileReceiver receiver) {
		MarketElementExcelHandler handler = context.getBean(MarketElementExcelHandler.class);
		try {
			initTable(handler.decodeExcelFile(receiver));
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
		FileDownloader fileDownloader = new FileDownloader(new StreamResource(
				context.getBean(FtpSource.class, "/ERP/Template/Market_Value.xlsx"), "Market_Value.xlsx"));
		fileDownloader.extend(downloadButton);
		return mainLayout;
	}

	@Override
	public void enter(ViewChangeEvent event) {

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
