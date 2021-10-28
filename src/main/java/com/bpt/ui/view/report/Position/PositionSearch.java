package com.bpt.ui.view.report.Position;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.service.ReportService;
import com.bpt.ui.view.physical.Contract.Cost.AddCostWindow;
import com.bpt.ui.view.physical.Contract.Cost.search.CostRequestWindow;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class PositionSearch extends CustomComponent {

	// 62a4f4fa-9e9a-11e7-8868-005056be5fdf
	// 87d84d25-9e9a-11e7-8868-005056be5fdf
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;

	private PositionView positionView;
	private Button setPositionRequest;
	private IndexedContainer container;
	private PositionRequest positionRequest = new PositionRequest();
	List<String> columns;
	List<String> monthList;
	List<Map<String, Object>> tableDatas;
	/**
	 * 英文标题集合
	 */
	private Map<String, String> headerEndatas = new LinkedHashMap<String, String>();

	private String path;

	public PositionSearch(String path, PositionView positionView) {
		this.path = path;
		this.positionView = positionView;
	}

	public PositionRequest getPositionRequest() {
		return positionRequest;
	}

	public void setPositionRequest(PositionRequest positionRequest) {
		this.positionRequest = positionRequest;
	}

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initEvent() {
		setPositionRequest.addClickListener(e -> {
			Window window = context.getBean(PositionSearchWindow.class, this);
			UI.getCurrent().addWindow(window);
		});
	}

	private void initUI() {
		setSizeFull();
		craeteUI(positionRequest);

	}

	// 处理数据
	private void processData(PositionRequest positionRequest) {
		List<Map<String, Object>> positionResponses = reportService.findPositionMapObj(path, positionRequest);
		monthList = new ArrayList<String>();
		columns = new ArrayList<String>();
		List<Map<String, Object>> datas = new ArrayList<Map<String, Object>>();
		tableDatas = new ArrayList<Map<String, Object>>();
		for (Map<String, Object> position : positionResponses) {
			// long or short
			if ((Integer) position.get("roleId") == 1) {
				position.put(position.get("qpDate") + "long", new BigDecimal((Double) position.get("quantity")));
				position.put(position.get("qpDate") + "short", new BigDecimal(0));
				if (!columns.contains(position.get("qpDate") + "long")) {
					columns.add(position.get("qpDate") + "long");
				}
			} else {
				position.put(position.get("qpDate") + "long", new BigDecimal(0));
				position.put(position.get("qpDate") + "short", new BigDecimal((Double) position.get("quantity")));
				if (!columns.contains(position.get("qpDate") + "short")) {
					columns.add(position.get("qpDate") + "short");
				}
			}

			boolean exist = true;
			for (Map<String, Object> data : datas) {
				if (data.get("shortName").equals(position.get("shortName"))
						&& data.get("qpDate").equals(position.get("qpDate")) && (Integer) position.get("roleId") == 1) {
					data.put(data.get("qpDate") + "long", ((BigDecimal) data.get(data.get("qpDate") + "long"))
							.add((BigDecimal) position.get(position.get("qpDate") + "long")));
					exist = false;
				} else if (data.get("shortName").equals(position.get("shortName"))
						&& data.get("qpDate").equals(position.get("qpDate")) && (Integer) position.get("roleId") == 2) {
					data.put(data.get("qpDate") + "short", ((BigDecimal) data.get(data.get("qpDate") + "short"))
							.add((BigDecimal) position.get(position.get("qpDate") + "short")));
					exist = false;
				}
			}
			if (exist) {
				datas.add(position);
			}
			if (!monthList.contains(position.get("qpDate").toString())) {
				monthList.add(position.get("qpDate").toString());
			}
		}

		for (Map<String, Object> data : datas) {
			for (String col : columns) {
				if (data.get(col) == null) {
					for (Map<String, Object> data2 : datas) {
						if (data2.get("shortName").equals(data.get("shortName")) && data2.get(col) != null) {
							data.put(col, data2.get(col));
						}
					}
				}
			}
			boolean exist = true;

			for (Map<String, Object> tableData : tableDatas) {
				if (tableData.get("shortName").equals(data.get("shortName"))) {
					exist = false;
					break;
				}
			}
			if (exist) {
				tableDatas.add(data);
			}
		}
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");
		setPositionRequest = new Button(StringConstants.Set_Condition);
		setPositionRequest.setIcon(FontAwesome.SEARCH);
		setPositionRequest.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(setPositionRequest);
		return mainLayout;
	}

	public void craeteUI(PositionRequest positionRequest) {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);
		
		if(positionRequest.getQpMonthStart()==null) {
			Calendar cal = Calendar.getInstance();
		    Date cdate = cal.getTime();
		    cal.add(Calendar.YEAR, -1); 
		    Date lyear = cal.getTime();
		    
		    positionRequest.setQpMonthStart(lyear);
		}

		// 处理数据
		processData(positionRequest);

		VerticalLayout gLayout = new VerticalLayout();
		gLayout.setSpacing(true);
		gLayout.setHeight("90%");
		gLayout.setStyleName("erp-scrollable-y");
		gLayout.addStyleName("erp-scrollable-x");
		gLayout.addStyleName("pos-search-ly");
		GridLayout grid = new GridLayout(monthList.size() * 2 + 1, tableDatas.size() + 2);
		grid.setStyleName("pos-search-grid");
		grid.setSpacing(true);
		Label qpLabel = new Label("QP Month");
		grid.addComponent(qpLabel, 0, 0);
		Label commodityLabel = new Label("Commodity");
		commodityLabel.setWidth("80px");
		grid.addComponent(commodityLabel, 0, 1);
		int flagMonth = 0;
		for (String m : monthList) {
			Label month = new Label(m);
			Label longLabel = new Label("long(tons)");
			longLabel.setWidth("80px");
			Label shortLabel = new Label("short(tons)");
			shortLabel.setWidth("80px");
			grid.addComponent(month, flagMonth + 1, 0, flagMonth + 2, 0);
			grid.addComponent(longLabel, flagMonth + 1, 1);
			grid.addComponent(shortLabel, flagMonth + 2, 1);
			flagMonth += 2;
		}
		// 插入数据
		if (monthList != null) {
			int row = 2;
			Pattern pattern = Pattern.compile("^([1-9][0-9]*)+(.[0-9]{1,2})?$");
			for (Map<String, Object> data : tableDatas) {
				Label commodity = new Label(data.get("shortName").toString());
				grid.addComponent(commodity, 0, row);
				int col = 1;
				for (String month : monthList) {
					Label longLabel = new Label("");
					Label shortLabel = new Label("");
					if (data.get(month + "long") != null) {
						if (!pattern.matcher(((BigDecimal) data.get(month + "long")).toString()).matches()) {
							if (!((BigDecimal) data.get(month + "long")).equals(BigDecimal.ZERO)) {
								longLabel = new Label(((BigDecimal) data.get(month + "long"))
										.setScale(2, BigDecimal.ROUND_UP).toString());
							}
						} else {
							longLabel = new Label(data.get(month + "long").toString());
						}
					}
					grid.addComponent(longLabel, col, row);
					if (data.get(month + "short") != null) {
						if (!pattern.matcher(((BigDecimal) data.get(month + "short")).toString()).matches()) {
							if (!((BigDecimal) data.get(month + "short")).equals(BigDecimal.ZERO)) {
								shortLabel = new Label(((BigDecimal) data.get(month + "short"))
										.setScale(2, BigDecimal.ROUND_UP).toString());
							}
						} else {
							shortLabel = new Label(data.get(month + "short").toString());
						}
					}
					grid.addComponent(shortLabel, col + 1, row);
					col += 2;
				}
				row++;
			}
		}

		gLayout.addComponent(grid);
		gLayout.setExpandRatio(grid, 1.0f);
		mainLayout.addComponent(gLayout);
		mainLayout.setExpandRatio(gLayout, 1.0f);

		setSizeFull();
		initEvent();
	}
}
