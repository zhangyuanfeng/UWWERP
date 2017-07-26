package com.bpt.ui.view.report.Settlement;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.FilterTable;
import org.tepi.filtertable.FilterTreeTable;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.service.ReportService;
import com.bpt.ui.view.report.OperationFilterDecorator;
import com.bpt.ui.view.report.OperationFilterGenerator;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.data.Container;
import com.vaadin.data.Property;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.StreamResource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.Component;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.themes.Reindeer;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = SettlementView.SETTLEMENT_VIEW)
public class SettlementView extends CustomComponent implements View{
	public final static String SETTLEMENT_VIEW = "SettlementView";

	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	
	private PagedFilterTable<IndexedContainer> pagedFilterTable;
	
	/**
	 * 列名
	 */
	private List<String> tabs = null;
	/**
	 * 需要传给filterTable.setVisibleColumns的数组
	 */
	private String[] stringTabs = null;

	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;
	
	private TableExport tableExport;

	/**
	 * PAYMODE筛选所需的枚举
	 *
	 */
	public enum PAYMODE {
		TT, LC, CHQ, DD, TT_LC;
	}

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.Resource_Report_Query);

		setLocale(new Locale("ENGLISH"));
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		final TabSheet ts = new TabSheet();
		ts.setStyleName(Reindeer.TABSHEET_MINIMAL);
		ts.setSizeFull();
		mainLayout.addComponent(ts);
		mainLayout.setExpandRatio(ts, 1);

		ts.addTab(buildPagedTableTab(), "Settlement Report");
		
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
		// 处理数据 获得所有列名
		tabs = new ArrayList<String>();
		if (datas != null) {
			for (Map<String, Object> map : datas) {
				Iterator<?> iter = map.entrySet().iterator();
				while (iter.hasNext()) {
					Map.Entry entry = (Map.Entry) iter.next();
					Object key = entry.getKey();
					Object val = entry.getValue();
					tabs.add(key.toString());
				}
				break;
			}
		}
		// 需要传给filterTable.setVisibleColumns的数组
		if (tabs != null && tabs.size() > 0) {
			stringTabs = (String[]) tabs.toArray(new String[tabs.size()]);
		}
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
		tableExport.initData("Settlement Report", pagedFilterTable);
		
		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Settlement_Report.xlsx"));
		xlsxDownloader.extend(export);
		
		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();
			
			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");
			
			tableExport.clear();
			tableExport.initData("Settlement Report", pagedFilterTable);
			
			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Settlement_Report.xlsx"));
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
//		filterTable.setVisibleColumns(stringTabs);

		return filterTable;
	}

	private Component buildButtons(final FilterTable relatedFilterTable) {
		HorizontalLayout buttonLayout = new HorizontalLayout();
		buttonLayout.setHeight(null);
		buttonLayout.setWidth("100%");
		buttonLayout.setSpacing(true);

		Label hideFilters = new Label(StringConstants.Show_Filters);
		hideFilters.setSizeUndefined();
		buttonLayout.addComponent(hideFilters);
		buttonLayout.setComponentAlignment(hideFilters, Alignment.MIDDLE_LEFT);

		for (Object propId : relatedFilterTable.getContainerPropertyIds()) {
			Component t = createToggle(relatedFilterTable, propId);
			buttonLayout.addComponent(t);
			buttonLayout.setComponentAlignment(t, Alignment.MIDDLE_LEFT);
		}

		CheckBox showFilters = new CheckBox(StringConstants.TFBV);
		showFilters.setValue(relatedFilterTable.isFilterBarVisible());
		showFilters.setImmediate(true);
		showFilters.addValueChangeListener(new Property.ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				relatedFilterTable.setFilterBarVisible((Boolean) event.getProperty().getValue());

			}
		});
		buttonLayout.addComponent(showFilters);
		buttonLayout.setComponentAlignment(showFilters, Alignment.MIDDLE_RIGHT);
		buttonLayout.setExpandRatio(showFilters, 1);

		CheckBox wrapFilters = new CheckBox(StringConstants.Wrap_Filter_Fields);
		wrapFilters.setValue(relatedFilterTable.isWrapFilters());
		wrapFilters.setImmediate(true);
		wrapFilters.addValueChangeListener(new Property.ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				relatedFilterTable.setWrapFilters((Boolean) event.getProperty().getValue());
			}
		});
		buttonLayout.addComponent(wrapFilters);
		buttonLayout.setComponentAlignment(wrapFilters, Alignment.MIDDLE_RIGHT);

		final Button runNow = new Button(StringConstants.Filter_now);
		runNow.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				relatedFilterTable.runFilters();
			}
		});

		CheckBox runOnDemand = new CheckBox(StringConstants.Filter_lazily);
		runOnDemand.setValue(relatedFilterTable.isFilterOnDemand());
		runNow.setEnabled(relatedFilterTable.isFilterOnDemand());
		runOnDemand.setImmediate(true);
		runOnDemand.addValueChangeListener(new ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				boolean value = (Boolean) event.getProperty().getValue();
				relatedFilterTable.setFilterOnDemand(value);
				runNow.setEnabled(value);
			}
		});
		buttonLayout.addComponent(runOnDemand);
		buttonLayout.setComponentAlignment(runOnDemand, Alignment.MIDDLE_RIGHT);
		buttonLayout.addComponent(runNow);

		Button setVal = new Button("Set the State filter to 'Processed'");
		setVal.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				// relatedFilterTable.setFilterFieldValue("state",
				// State.PROCESSED);
			}
		});
		buttonLayout.addComponent(setVal);

		Button reset = new Button(StringConstants.Reset);
		reset.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				relatedFilterTable.resetFilters();
			}
		});
		buttonLayout.addComponent(reset);

		Button clear = new Button(StringConstants.Clear);
		clear.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				relatedFilterTable.clearFilters();
			}
		});
		buttonLayout.addComponent(clear);

		return buttonLayout;
	}

	private Component buildButtons(final FilterTreeTable relatedFilterTable) {
		HorizontalLayout buttonLayout = new HorizontalLayout();
		buttonLayout.setHeight(null);
		buttonLayout.setWidth("100%");
		buttonLayout.setSpacing(true);

		Label hideFilters = new Label(StringConstants.Show_Filters);
		hideFilters.setSizeUndefined();
		buttonLayout.addComponent(hideFilters);
		buttonLayout.setComponentAlignment(hideFilters, Alignment.MIDDLE_LEFT);

		for (Object propId : relatedFilterTable.getContainerPropertyIds()) {
			Component t = createToggle(relatedFilterTable, propId);
			buttonLayout.addComponent(t);
			buttonLayout.setComponentAlignment(t, Alignment.MIDDLE_LEFT);
		}

		CheckBox showFilters = new CheckBox(StringConstants.TFBV);
		showFilters.setValue(relatedFilterTable.isFilterBarVisible());
		showFilters.setImmediate(true);
		showFilters.addValueChangeListener(new Property.ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				relatedFilterTable.setFilterBarVisible((Boolean) event.getProperty().getValue());
			}
		});
		buttonLayout.addComponent(showFilters);
		buttonLayout.setComponentAlignment(showFilters, Alignment.MIDDLE_RIGHT);
		buttonLayout.setExpandRatio(showFilters, 1);

		CheckBox wrapFilters = new CheckBox(StringConstants.Wrap_Filter_Fields);
		wrapFilters.setValue(relatedFilterTable.isWrapFilters());
		wrapFilters.setImmediate(true);
		wrapFilters.addValueChangeListener(new Property.ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				relatedFilterTable.setWrapFilters((Boolean) event.getProperty().getValue());
			}
		});
		buttonLayout.addComponent(wrapFilters);
		buttonLayout.setComponentAlignment(wrapFilters, Alignment.MIDDLE_RIGHT);

		final Button runNow = new Button(StringConstants.Filter_now);
		runNow.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				relatedFilterTable.runFilters();
			}
		});

		CheckBox runOnDemand = new CheckBox(StringConstants.Filter_lazily);
		runOnDemand.setValue(relatedFilterTable.isFilterOnDemand());
		runNow.setEnabled(relatedFilterTable.isFilterOnDemand());
		runOnDemand.setImmediate(true);
		runOnDemand.addValueChangeListener(new ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				boolean value = (Boolean) event.getProperty().getValue();
				relatedFilterTable.setFilterOnDemand(value);
				runNow.setEnabled(value);
			}
		});
		buttonLayout.addComponent(runOnDemand);
		buttonLayout.setComponentAlignment(runOnDemand, Alignment.MIDDLE_RIGHT);
		buttonLayout.addComponent(runNow);

		Button setVal = new Button("Set the State filter to 'Processed'");
		setVal.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				// relatedFilterTable.setFilterFieldValue("state",
				// State.PROCESSED);
			}
		});
		buttonLayout.addComponent(setVal);

		Button reset = new Button(StringConstants.Reset);
		reset.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				relatedFilterTable.resetFilters();
			}
		});
		buttonLayout.addComponent(reset);

		Button clear = new Button(StringConstants.Clear);
		clear.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				relatedFilterTable.clearFilters();
			}
		});
		buttonLayout.addComponent(clear);

		return buttonLayout;
	}

	/**
	 * 处理页面数据部分
	 * 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	private Container buildContainer() {
		IndexedContainer cont = new IndexedContainer();

		if (datas != null && datas.size() > 0) {
			int i = 0;
			for (Map dMap : datas) {
				cont.addItem(i);
				if (tabs != null && tabs.size() > 0) {
					for (String cp : tabs) {
						if (dMap.get(cp) != null) {
							if (dMap.get(cp) instanceof Long || dMap.get(cp) instanceof Double || dMap.get(cp) instanceof BigDecimal) {
								if (cont.getContainerProperty(0, cp) == null) {
									cont.addContainerProperty(cp, BigDecimal.class, null);
									cont.getContainerProperty(i, cp).setValue(new BigDecimal(dMap.get(cp).toString()));
								} else {
									cont.getContainerProperty(i, cp).setValue(new BigDecimal(dMap.get(cp).toString()));
								}
							} else if (dMap.get(cp) instanceof Timestamp || dMap.get(cp) instanceof java.sql.Date) {
								if (cont.getContainerProperty(0, cp) == null) {
									cont.addContainerProperty(cp, Date.class, null);
									cont.getContainerProperty(i, cp).setValue(dMap.get(cp));
								} else {
									cont.getContainerProperty(i, cp).setValue(dMap.get(cp));
								}
							} else if ("PAYMODE".equals(cp)) {
								if (cont.getContainerProperty(0, cp) == null) {
									cont.addContainerProperty(cp, PAYMODE.class, null);
									if (dMap.get(cp).toString().indexOf("TT") > 0) {
										if (dMap.get(cp).toString().indexOf("LC") > 0) {
											cont.getContainerProperty(i, cp).setValue(PAYMODE.TT_LC);
										} else {
											cont.getContainerProperty(i, cp).setValue(PAYMODE.TT);
										}
									} else if (dMap.get(cp).toString().indexOf("LC") > 0
											&& dMap.get(cp).toString().indexOf("TT") <= 0) {
										cont.getContainerProperty(i, cp).setValue(PAYMODE.LC);
									} else if (dMap.get(cp).toString().indexOf("DD") > 0) {
										cont.getContainerProperty(i, cp).setValue(PAYMODE.DD);
									} else if (dMap.get(cp).toString().indexOf("CHQ") > 0) {
										cont.getContainerProperty(i, cp).setValue(PAYMODE.CHQ);
									}
								} else {
									if (dMap.get(cp).toString().indexOf("TT") > 0) {
										if (dMap.get(cp).toString().indexOf("LC") > 0) {
											cont.getContainerProperty(i, cp).setValue(PAYMODE.TT_LC);
										} else {
											cont.getContainerProperty(i, cp).setValue(PAYMODE.TT);
										}
									} else if (dMap.get(cp).toString().indexOf("LC") > 0
											&& dMap.get(cp).toString().indexOf("TT") <= 0) {
										cont.getContainerProperty(i, cp).setValue(PAYMODE.LC);
									} else if (dMap.get(cp).toString().indexOf("DD") > 0) {
										cont.getContainerProperty(i, cp).setValue(PAYMODE.DD);
									} else if (dMap.get(cp).toString().indexOf("CHQ") > 0) {
										cont.getContainerProperty(i, cp).setValue(PAYMODE.CHQ);
									}
								}
							} else {
								if (cont.getContainerProperty(0, cp) == null) {
									cont.addContainerProperty(cp, String.class, null);
									cont.getContainerProperty(i, cp).setValue(dMap.get(cp).toString());
								} else {
									cont.getContainerProperty(i, cp).setValue(dMap.get(cp).toString());
								}
							}
						}
					}
				}
				i++;
			}
		}
		return cont;
	}

	private Component createToggle(final FilterTable relatedFilterTable, final Object propId) {
		CheckBox toggle = new CheckBox(propId.toString());
		toggle.setValue(relatedFilterTable.isFilterFieldVisible(propId));
		toggle.setImmediate(true);
		toggle.addValueChangeListener(new Property.ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				relatedFilterTable.setFilterFieldVisible(propId, !relatedFilterTable.isFilterFieldVisible(propId));
			}
		});
		return toggle;
	}

	private Component createToggle(final FilterTreeTable relatedFilterTable, final Object propId) {
		CheckBox toggle = new CheckBox(propId.toString());
		toggle.setValue(relatedFilterTable.isFilterFieldVisible(propId));
		toggle.setImmediate(true);
		toggle.addValueChangeListener(new Property.ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				relatedFilterTable.setFilterFieldVisible(propId, !relatedFilterTable.isFilterFieldVisible(propId));
			}
		});
		return toggle;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}
}