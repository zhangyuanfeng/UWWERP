package com.bpt.ui.view.report.pnl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.VerticalLayout;

@UIScope
@SpringView(name = PNLView.PNL_VIEW)
public class PNLView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String PNL_VIEW = "PNL View";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;

	/**
	 * 列名
	 */
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();

	/**
	 * 英文标题集合
	 */
	private Map<String, String> headerEndatas = new LinkedHashMap<String, String>();

	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;
	private List<Map<String, Object>> sellDatas = null;

	private TableExport tableExport;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.PNL_QUERY);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	/**
	 * 查询和处理数据
	 */
	private void ProcessingData(String fileName) {
		// 获取所需数据
		datas = reportService.findMapObj(fileName);
		sellDatas = reportService.findMapObj(StringConstants.PNL_SellToBuy_QUERY);
		List<Object> temp=new ArrayList<Object>();
		List<Object> tempSum=new ArrayList<Object>();
		List<Map<String,Object>> tempPNL = new ArrayList<Map<String,Object>>();
		for(Map<String,Object> data:datas){
			// 匹配sell数据
			out:for (Map<String, Object> eMap : sellDatas) {
				if (data.get("id").equals(eMap.get("buy_id"))) {
					data.putAll(eMap);
					removeList(sellDatas, eMap);
					break out;
				}
			}
			// 同一个进口合同有多个出口合同  合并出口合同的amount
			if(!tempSum.contains(data.get("id"))&&data.get("sell_id")!=null){
				tempSum.add(data.get("id"));
				data.put("PNLExportAmount", data.get("ExportAmount"));
				data.put("PNLImportAmount", data.get("ImportAmount"));
				tempPNL.add(data);
			}else{
				for(Map<String,Object> tMap:tempPNL){
					if(tMap.get("id").equals(data.get("id"))){
						if(tMap.get("ExportAmount")!=null&&data.get("ExportAmount")!=null){
							BigDecimal ex=new BigDecimal(tMap.get("ExportAmount").toString());
							BigDecimal im=new BigDecimal(data.get("ExportAmount").toString());
							if(!ex.equals(0)&&!im.equals(0)){
								tMap.put("PNLExportAmount", ex.add(im));
							}
						}
					}
				}
			}
			
		}
		// 给PNL赋值 并且删除多余的进口Amount
		for(Map<String,Object> data:datas){
			for(Map<String,Object> tMap:tempPNL){
				if(tMap.get("PNLExportAmount")!=null&&tMap.get("PNLImportAmount")!=null&&tMap.get("id").equals(data.get("id"))){
					BigDecimal ex=new BigDecimal(tMap.get("PNLExportAmount").toString());
					BigDecimal im=new BigDecimal(tMap.get("PNLImportAmount").toString());
					data.put("PNL", ex.subtract(im));
				}
			}
			if(!temp.contains(data.get("id"))){
	            temp.add(data.get("id"));
	        }else{
	            data.put("ImportAmount", null);
	        }
		}

		tabsMap.put("resource_ref", String.class.getName());
		tabsMap.put("ship_name", String.class.getName());
		tabsMap.put("Regard_As", String.class.getName());
		tabsMap.put("BL_Weight", BigDecimal.class.getName());
		tabsMap.put("BL_DMT", BigDecimal.class.getName());
		tabsMap.put("Buy_Price", String.class.getName());
		tabsMap.put("Sell_To", String.class.getName());
		tabsMap.put("Sell_Price", String.class.getName());
		tabsMap.put("Buy_Price_Fixed", BigDecimal.class.getName());
		tabsMap.put("Sell_Price_Fixed", BigDecimal.class.getName());
		tabsMap.put("ImportAmount", BigDecimal.class.getName());
		tabsMap.put("ExportAmount", BigDecimal.class.getName());
		tabsMap.put("PNL", BigDecimal.class.getName());

		headerEndatas.put("resource_ref", "Ref");
		headerEndatas.put("ship_name", "Ship Name");
		headerEndatas.put("Regard_As", "Regard As");
		headerEndatas.put("BL_Weight", "BL Weight");
		headerEndatas.put("BL_DMT", "BL DMT");
		headerEndatas.put("Buy_Price", "Buy Price");
		headerEndatas.put("Sell_To", "Sell To");
		headerEndatas.put("Sell_Price", "Sell Price");
		headerEndatas.put("Buy_Price_Fixed", "Buy Price-Fixed");
		headerEndatas.put("Sell_Price_Fixed", "Sell Price-Fixed");
		headerEndatas.put("ImportAmount", "ImportAmount");
		headerEndatas.put("ExportAmount", "ExportAmount");
		headerEndatas.put("PNL", "PNL");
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
		tableExport.initData("PNL Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "PNL Report.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("PNL Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "PNL Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "unchecked"})
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"0f9e4c25-897a-11e7-8868-005056be5fdf");
		filterTable.setSizeFull();
		ErpFilterGenerator filterGenerator = new ErpFilterGenerator();
		// 设置多选查询列
		filterGenerator.setSelectFilterColumns("resource_ref", "ship_name", "Regard_As", "Sell_To");
		// 设置计算列
		filterGenerator.setCalFilterColumns("ImportAmount", "ExportAmount","PNL");
		filterTable.setFilterGenerator(filterGenerator);

		filterTable.setFilterBarVisible(true);
		filterTable.setFooterVisible(true);
		// Summary标志
		filterTable.setColumnFooter("resource_ref", "Summary");

		ErpIndexedContainer container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		container.addAll(datas);
		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "PNL";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return PNL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

	/**
	 * remove List中的元素
	 * 
	 * @param list
	 * @param target
	 */
	public static void removeList(List<Map<String, Object>> list, Map<String, Object> target) {
		for (int i = list.size() - 1; i >= 0; i--) {
			Map<String, Object> item = list.get(i);
			if (target.equals(item)) {
				list.remove(item);
			}
		}
	}
}
