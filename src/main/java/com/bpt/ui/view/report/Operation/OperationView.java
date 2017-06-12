package com.bpt.ui.view.report.Operation;
 
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
 
import javax.annotation.PostConstruct;
 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import org.tepi.filtertable.paged.PagedFilterTable;
 
import com.bpt.service.ReportService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.report.OperationFilterDecorator;
import com.bpt.ui.view.report.OperationFilterGenerator;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.data.Container;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.themes.Reindeer;
 
@SuppressWarnings("serial")
@UIScope
@SpringView(name = OperationView.OPERATION_VIEW)
public class OperationView extends CustomComponent implements BaseView {

    public final static String OPERATION_VIEW = "OperationView";
    @Autowired
    private ReportService reportService;
    @Autowired
    private ApplicationContext context;
    
    private PagedFilterTable<IndexedContainer> pagedFilterTable;
    
    /**
     * 列名
     */
    // private List<String> tabs = null;
    private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();
    /**
     * 需要传给filterTable.setVisibleColumns的数组
     */
    private String[] stringTabs = null;
 
    /**
     * 数据集合
     */
    private List<Map<String, Object>> datas = null;
    /**
     * 元素集合
     */
    private List<Map<String, Object>> elementDatas = null;
    /**
     * BUY对应SELL集合
     */
    private List<Map<String, Object>> sellDatas = null;
    
    private TableExport tableExport;
 
    @PostConstruct
    public void OperationView() {
        // 查询处理数据
        ProcessingData(StringConstants.Operation_Report_Query);
 
        setLocale(new Locale("ENGLISH"));
        VerticalLayout mainLayout = new VerticalLayout();
        mainLayout.setMargin(new MarginInfo(true, false, false, false));
        mainLayout.setSizeFull();
 
        final TabSheet ts = new TabSheet();
        ts.setStyleName(Reindeer.TABSHEET_MINIMAL);
        ts.setSizeFull();
        mainLayout.addComponent(ts);
        mainLayout.setExpandRatio(ts, 1);
 
        ts.addTab(buildPagedTableTab(), "Operation Report");
        
        mainLayout.addComponent(buildActionLayout());
 
        // setContent(mainLayout);
        setSizeFull();
        setCompositionRoot(mainLayout);
    }
 
    /**
     * 查询和处理数据
     */
    @SuppressWarnings("rawtypes")
    private void ProcessingData(String fileName) {
        // 获取所需数据
        datas = reportService.findMapObj(fileName);
        elementDatas = reportService.findMapObj(StringConstants.ELEMENT_Report_Query);
        sellDatas = reportService.findMapObj(StringConstants.OPERATION_BUYTOSELL_Report_Query);
        tabsMap.put("COST_CONTER", String.class.getName());
        tabsMap.put("BUYER", String.class.getName());
        tabsMap.put("B_REF", String.class.getName());
        tabsMap.put("B_GRADE", String.class.getName());
        tabsMap.put("B_QTY", Double.class.getName());
        tabsMap.put("TRANSPORT", String.class.getName());
        tabsMap.put("DWT", String.class.getName());
        tabsMap.put("PARAMETERS_OF_TRANSPORT", String.class.getName());
        tabsMap.put("ISSUE_DATE", Date.class.getName());
        tabsMap.put("ISSUE_WEIGHT", Double.class.getName());
        tabsMap.put("TRANSPORT_DYNAMICS", String.class.getName());
        tabsMap.put("REMARKS", String.class.getName());
        tabsMap.put("B_PRICE_SHORT_FORM", String.class.getName());
        tabsMap.put("B_INCOTERMS", String.class.getName());
        tabsMap.put("B_latest_lc_date", Date.class.getName());
        tabsMap.put("B_LC_ISSUE_DATE", Date.class.getName());
        tabsMap.put("B_LC_ISSUE_BANK", String.class.getName());
        tabsMap.put("B_tolerance", String.class.getName());
        tabsMap.put("B_LC_AMOUNT", Double.class.getName());
        tabsMap.put("B_LC_REFERENCE", String.class.getName());
        tabsMap.put("B_LC_EXPIRY_DATE", String.class.getName());
        tabsMap.put("B_DUE_DATE", String.class.getName());
        tabsMap.put("B_DOC_Presentation_Status", String.class.getName());
        tabsMap.put("B_Provisional_Unit_Price", String.class.getName());
        tabsMap.put("B_Provisional_Amount_Cost", String.class.getName());
        tabsMap.put("B_Adjustment_Unit_Price", String.class.getName());
        tabsMap.put("B_Adjustment_Amount_Cost", String.class.getName());
        tabsMap.put("B_Final_Unit_Price", String.class.getName());
        tabsMap.put("B_Demurrage_Dispatch_Amount", String.class.getName());
        tabsMap.put("B_Final_Amount_Cost", String.class.getName());
        tabsMap.put("B_Shipment_Fee", Double.class.getName());
        tabsMap.put("B_Port_Charge", String.class.getName());
        tabsMap.put("SELLER", String.class.getName());
        tabsMap.put("S_QTY", Double.class.getName());
        tabsMap.put("S_Laycan_Date", String.class.getName());
        tabsMap.put("S_PRICE_SHORT_FORM", String.class.getName());
        tabsMap.put("S_INCOTERMS", String.class.getName());
        tabsMap.put("S_latest_lc_date", Date.class.getName());
        tabsMap.put("S_LC_ISSUE_DATE", Date.class.getName());
        tabsMap.put("S_LC_EXPIRY_DATE", String.class.getName());
        tabsMap.put("S_LC_AMOUNT", Double.class.getName());
        tabsMap.put("S_tolerance", String.class.getName());
        tabsMap.put("S_Provisional_Amount_Cost", String.class.getName());
        tabsMap.put("S_Provisional_Unit_Price", String.class.getName());
        tabsMap.put("S_DHL_No", String.class.getName());
        tabsMap.put("S_Provisional_Status", String.class.getName());
        tabsMap.put("S_Adjustment_Unit_Price", String.class.getName());
        tabsMap.put("S_Adjustment_Amount_Cost", String.class.getName());
        tabsMap.put("S_Adjustment_Term", String.class.getName());
        tabsMap.put("S_Adjustment_Status", String.class.getName());
        tabsMap.put("S_Final_Unit_Price", String.class.getName());
        tabsMap.put("S_Final_Term", String.class.getName());
        tabsMap.put("S_Demurrage_Dispatch_Amount", String.class.getName());
        tabsMap.put("S_Final_Amount_Cost", String.class.getName());
        tabsMap.put("S_Final_Status", String.class.getName());
        tabsMap.put("S_Shipment_Fee", Double.class.getName());
        tabsMap.put("S_Port_Charge", String.class.getName());
        tabsMap.put("DISPORT", String.class.getName());
        tabsMap.put("Agent", String.class.getName());
        tabsMap.put("Agent_Nominator", String.class.getName());
        tabsMap.put("NOR", String.class.getName());
        tabsMap.put("Discharge_Finish_Date", Date.class.getName());
        tabsMap.put("FE", Double.class.getName());
        tabsMap.put("SI", Double.class.getName());
        tabsMap.put("AL", Double.class.getName());
        tabsMap.put("P", Double.class.getName());
        tabsMap.put("S", Double.class.getName());
        tabsMap.put("H2O", Double.class.getName());
        tabsMap.put("B_latest_ciq_date", Date.class.getName());
    }
 
    /**
     * 分页
     * 
     * @return
     */
    private Component buildPagedTableTab() {
        /* Create FilterTable */
        pagedFilterTable = buildPagedFilterTable();
 
        final VerticalLayout mainLayout = new VerticalLayout();
        mainLayout.setSpacing(true);
        mainLayout.setMargin(true);
        mainLayout.addComponent(pagedFilterTable);
        mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
        // 取消最下面的Show Filters
        // mainLayout.addComponent(buildButtons(pagedFilterTable));
        return mainLayout;
    }
    
    /**
     * 导出按钮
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
        tableExport.initData("Operation Report", pagedFilterTable);
        
        FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Operation_Report.xlsx"));
        xlsxDownloader.extend(export);
        
        pagedFilterTable.addValueChangeListener(e -> {
            ActionLayout.removeAllComponents();
            
            Button exportBT = new Button(StringConstants.Export);
            ActionLayout.addComponent(exportBT);
            ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
            exportBT.addStyleName("erp-btn erp-primary erp-mr-5");
            
            tableExport.clear();
            tableExport.initData("Operation Report", pagedFilterTable);
            
            FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Operation_Report.xlsx"));
            downloader.extend(exportBT);
        });
        
        return ActionLayout;
    }
 
    private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
        PagedFilterTable<IndexedContainer> filterTable = new PagedFilterTable<IndexedContainer>();
        filterTable.setPageLength(10);
        filterTable.setWidth("100%");
 
        filterTable.setFilterDecorator(new OperationFilterDecorator());
        filterTable.setFilterGenerator(new OperationFilterGenerator());
 
        filterTable.setFilterBarVisible(true);
 
        filterTable.setSelectable(true);
        filterTable.setImmediate(true);
        filterTable.setMultiSelect(true);
 
        filterTable.setRowHeaderMode(RowHeaderMode.INDEX);
 
        filterTable.setColumnCollapsingAllowed(true);
 
        // filterTable.setColumnCollapsed("temp", true);
 
        filterTable.setColumnReorderingAllowed(true);
        filterTable.setContainerDataSource(buildContainer());
        // filterTable.setVisibleColumns(stringTabs);
 
        return filterTable;
    }
 
 
    /**
     * 处理页面数据部分
     * 
     * @return
     */
    @SuppressWarnings("unchecked")
    private Container buildContainer() {
        IndexedContainer cont = new IndexedContainer();
        // 列名List
        List<String> tabs = new ArrayList<String>();
        // 处理列名Map
        Iterator<?> iter = tabsMap.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry entry = (Map.Entry) iter.next();
            Object key = entry.getKey();
            Object val = entry.getValue();
            // 给列名赋值
            try {
                cont.addContainerProperty(key.toString(), Class.forName(val.toString()), null);
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }
            tabs.add(key.toString());
        }
        if (datas != null && datas.size() > 0) {
            int i = 0;
            for (Map dMap : datas) {
                //遍历元素数据
                for(Map eMap : elementDatas){
                    if(dMap.get("ID").equals(eMap.get("ID"))){
                        dMap.putAll(eMap);
                        elementDatas.remove(eMap);
                        break;
                    }
                }
                //遍历BUYTOSELL数据
                for(Map eMap : sellDatas){
                    if(dMap.get("ID").equals(eMap.get("s_cpidTocsid"))){
                        dMap.putAll(eMap);
                        sellDatas.remove(eMap);
                        break;
                    }
                }
                cont.addItem(i);
                if (tabs != null && tabs.size() > 0) {
                    for (String cp : tabs) {
                        if (dMap.get(cp) != null) {
                            if (dMap.get(cp) instanceof Long || dMap.get(cp) instanceof BigDecimal
                                    || dMap.get(cp) instanceof Double) {
                                cont.getContainerProperty(i, cp).setValue(Double.valueOf(dMap.get(cp).toString()));
                            } else if (dMap.get(cp) instanceof Timestamp) {
                                Date d=new Date(((Timestamp) dMap.get(cp)).getTime());
                                cont.getContainerProperty(i, cp).setValue(d);
                            } else if (dMap.get(cp) instanceof Date) {
                                cont.getContainerProperty(i, cp).setValue(dMap.get(cp));
                            } else {
                                cont.getContainerProperty(i, cp).setValue(dMap.get(cp).toString());
                            }
                        }
                    }
                }
                i++;
            }
        }
        return cont;
    }
 
    @Override
    public void enter(ViewChangeEvent event) {
 
    }
 
    @Override
    public String getPathName() {
        return StringConstants.Operation_Report;
    }
 
    @Override
    public FontAwesome getPathIcon() {
        return FontAwesome.FILE_WORD_O;
    }
 
    @Override
    public String getViewName() {
        return OPERATION_VIEW;
    }
 
    @Override
    public String getParentViewName() {
        return ReportView.REPORT_VIEW;
    }
}
