package com.bpt.ui.view.excel.market.search;

import java.io.UnsupportedEncodingException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.MarketElementTmp;
import com.bpt.service.MarketElementTmpSearchService;
import com.bpt.service.MarketElementTmpService;
import com.bpt.ui.component.MessageBox;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.vaadin.data.Container;
import com.vaadin.data.Item;
import com.vaadin.data.Property.ReadOnlyException;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.event.FieldEvents.FocusEvent;
import com.vaadin.event.FieldEvents.FocusListener;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class MarketElementTmpSearch extends CustomComponent {

	@Autowired
	private MarketElementTmpSearchService marketElementTmpSearchService;
	@Autowired
	private MarketElementTmpService marketElementTmpService;

	private MarketElementTmpRequest marketElementTmpRequest = new MarketElementTmpRequest();

	private PagedFilterTable<IndexedContainer> pagedFilterTable;
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();
	private List<MarketElementTmpResponse> datas = null;
	private Map<Integer, MarketElementTmpResponse> dataMap = new HashMap<Integer, MarketElementTmpResponse>();

	private Map<Integer, MarketElementTmpResponse> selectedMap = new HashMap<Integer, MarketElementTmpResponse>();

	public MarketElementTmpRequest getMarketElementTmpRequest() {
		return marketElementTmpRequest;
	}

	public void updateData() {
		selectedMap.clear();

		selectedMap.clear();

		tabsMap.put("Select", VerticalLayout.class.getName());
		tabsMap.put("Date", Date.class.getName());
		tabsMap.put("Index Name", String.class.getName());
		tabsMap.put("Index Code", String.class.getName());
		tabsMap.put("Index Value", Double.class.getName());
		tabsMap.put("Action", HorizontalLayout.class.getName());

		// 查询数据，并显示
		datas = marketElementTmpSearchService.findMarketElementTmpBySql(marketElementTmpRequest);
		try {

			pagedFilterTable.setContainerDataSource(buildContainer());
			pagedFilterTable.setVisibleColumns("Select", "Date", "Index Name", "Index Code", "Index Value", "Action");

			pagedFilterTable.setFilterFieldVisible("Select", false);
			pagedFilterTable.setFilterFieldVisible("Action", false);
		} catch (Exception e) {
			NotificationUtil.error("Data load failed");
			e.printStackTrace();
		}

	}

	@PostConstruct
	private void init() throws ReadOnlyException, UnsupportedEncodingException {
		initUI();
	}

	private void initUI() throws ReadOnlyException, UnsupportedEncodingException {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		setCompositionRoot(mainLayout);

		// 选项
		CssLayout operationBar = buildOperationBar();
		mainLayout.addComponent(operationBar);

		// 表格
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
	}

	private CssLayout buildOperationBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		CheckBox selectAll = new CheckBox();
		mainLayout.addComponent(selectAll);

		selectAll.setCaption("Select All");

		selectAll.addValueChangeListener(new ValueChangeListener() {
			@Override
			public void valueChange(ValueChangeEvent event) {
				for (Iterator<?> iterator = pagedFilterTable.getItemIds().iterator(); iterator.hasNext();) {
					int iteratorId = (Integer) iterator.next();

					Item item = pagedFilterTable.getItem(iteratorId);

					VerticalLayout verticalLayout = (VerticalLayout) (item.getItemProperty("Select").getValue());

					if (verticalLayout.getComponentCount() >= 2) {
						CheckBox checkBoxAll = (CheckBox) verticalLayout.getComponent(0);
						CheckBox checkBox = (CheckBox) verticalLayout.getComponent(1);

						if (selectAll.getValue()) {
							checkBox.setValue(true);
							checkBoxAll.setVisible(true);

							checkBox.setVisible(false);

							Integer elementId = Integer.valueOf(checkBoxAll.getId());
							selectedMap.put(elementId, dataMap.get(elementId));
						} else {
							checkBoxAll.setVisible(false);

							checkBox.setValue(false);
							checkBox.setVisible(true);
						}
					}
				}

				if (!selectAll.getValue()) {
					selectedMap.clear();
				}
			}
		});

		Button AgreeBtn = new Button("Batch Agree");
		mainLayout.addComponent(AgreeBtn);

		AgreeBtn.addStyleName("erp-btn erp-primary erp-pull-right");

		AgreeBtn.addClickListener(e -> {

			// 消息提示框
			MessageBox box = new MessageBox();
			box.setBtnConfirmIcon();
			box.setInfo("Do You Want to Agree this Index data in bulk.");
			box.setYesBtnEvent(new ClickListener() {
				@Override
				public void buttonClick(ClickEvent event) {
					// 保存的提示确认框
					box.close();

					if (ObjectUtils.isEmpty(selectedMap)) {
						NotificationUtil.error("Please select the Index data.");
						return;
					}

					List<MarketElementTmp> marketElementTmpList = new ArrayList<MarketElementTmp>();

					Iterator<Entry<Integer, MarketElementTmpResponse>> iterator = selectedMap.entrySet().iterator();
					while (iterator.hasNext()) {

						Entry<Integer, MarketElementTmpResponse> entry = iterator.next();

						MarketElementTmp marketElementTmp = marketElementTmpService.findById(entry.getKey());

						if (marketElementTmp != null)
							marketElementTmpList.add(marketElementTmp);
					}

					marketElementTmpService.approved(marketElementTmpList);

					refreshTable(selectedMap);
				}
			});

			box.setNoBtnEvent(new ClickListener() {
				@Override
				public void buttonClick(ClickEvent event) {
					box.close();
				}
			});

			UI.getCurrent().addWindow(box);

		});

		Button RejectBtn = new Button("Batch Reject");
		mainLayout.addComponent(RejectBtn);

		RejectBtn.addStyleName("erp-btn erp-primary erp-pull-right");

		RejectBtn.addClickListener(e -> {

			// 消息提示框
			MessageBox box = new MessageBox();
			box.setBtnConfirmIcon();
			box.setInfo("Do You Want to Reject this Index data in bulk.");
			box.setYesBtnEvent(new ClickListener() {
				@Override
				public void buttonClick(ClickEvent event) {
					// 保存的提示确认框
					box.close();

					if (ObjectUtils.isEmpty(selectedMap)) {
						NotificationUtil.error("Please select the Index data.");
						return;
					}

					List<MarketElementTmp> marketElementTmpList = new ArrayList<MarketElementTmp>();

					Iterator<Entry<Integer, MarketElementTmpResponse>> iterator = selectedMap.entrySet().iterator();
					while (iterator.hasNext()) {
						Entry<Integer, MarketElementTmpResponse> entry = iterator.next();

						MarketElementTmp marketElementTmp = marketElementTmpService.findById(entry.getKey());

						if (marketElementTmp != null)
							marketElementTmpList.add(marketElementTmp);
					}

					marketElementTmpService.Rejected(marketElementTmpList);

					refreshTable(selectedMap);
				}
			});

			box.setNoBtnEvent(new ClickListener() {
				@Override
				public void buttonClick(ClickEvent event) {
					box.close();
				}
			});

			UI.getCurrent().addWindow(box);

		});

		return mainLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable()
			throws ReadOnlyException, UnsupportedEncodingException {
		PagedFilterTable<IndexedContainer> filterTable = new PagedFilterTable<IndexedContainer>();
		filterTable.setPageLength(10);
		filterTable.setWidth("100%");
		filterTable.addStyleName("erp-table erp-table-striped");

		filterTable.setFilterBarVisible(true);

		filterTable.setSelectable(true);
		filterTable.setImmediate(true);
		filterTable.setMultiSelect(true);

		filterTable.setRowHeaderMode(RowHeaderMode.INDEX);
		filterTable.setColumnCollapsingAllowed(true);
		filterTable.setColumnReorderingAllowed(true);

		filterTable.setFilterDecorator(new MarketElementTmpDecorator());
		// Index Value这一列为Double类型，默认最多只显示3位小数，所以通过自增长列处理一下，显示原始值
		filterTable.addGeneratedColumn("Index Value", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				return source.getItem(itemId).getItemProperty(columnId).getValue();
			}
		});

		// Index Value这一列为Double类型，默认最多只显示3位小数，所以通过自增长列处理一下，显示原始值
		filterTable.addGeneratedColumn("Index Value", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				return source.getItem(itemId).getItemProperty(columnId).getValue();
			}
		});

		selectedMap.clear();

		selectedMap.clear();

		tabsMap.clear();

		tabsMap.put("Select", VerticalLayout.class.getName());
		tabsMap.put("Date", Date.class.getName());
		tabsMap.put("Index Name", String.class.getName());
		tabsMap.put("Index Code", String.class.getName());
		tabsMap.put("Index Value", Double.class.getName());
		tabsMap.put("Action", HorizontalLayout.class.getName());

		// 查询数据，并显示
		datas = marketElementTmpSearchService.findMarketElementTmpBySql(marketElementTmpRequest);

		filterTable.setContainerDataSource(buildContainer());

		filterTable.setVisibleColumns("Select", "Date", "Index Name", "Index Code", "Index Value", "Action");

		filterTable.setFilterFieldVisible("Select", false);
		filterTable.setFilterFieldVisible("Action", false);

		return filterTable;
	}

	@SuppressWarnings("unchecked")
	private Container buildContainer() throws ReadOnlyException, UnsupportedEncodingException {
		IndexedContainer cont = new IndexedContainer();
		// 列名List
		List<String> tabs = new ArrayList<String>();
		// 处理列名Map
		Iterator<Entry<String, Object>> iterator = tabsMap.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, Object> entry = iterator.next();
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

		if (!ObjectUtils.isEmpty(datas)) {
			int i = 0;
			for (MarketElementTmpResponse response : datas) {
				dataMap.put(response.getElementId(), response);

				cont.addItem(i);

				if (tabs != null && tabs.size() > 0) {
					for (String cp : tabs) {
						if (cp.equals("Select")) {
							VerticalLayout checkBoxLayout = new VerticalLayout();

							CheckBox checkBoxAll = new CheckBox();
							checkBoxLayout.addComponent(checkBoxAll);

							checkBoxAll.setId(StringUtils.ObjectToString(response.getElementId()));
							checkBoxAll.setValue(true);
							checkBoxAll.setVisible(false);

							CheckBox checkBox = new CheckBox();
							checkBoxLayout.addComponent(checkBox);

							checkBoxAll.addFocusListener(new FocusListener() {
								@Override
								public void focus(FocusEvent event) {
									checkBox.setValue(true);
									checkBoxAll.setVisible(false);

									checkBox.setValue(false);
									checkBox.setVisible(true);

									selectedMap.remove(response.getElementId());
								}
							});

							checkBox.addValueChangeListener(new ValueChangeListener() {
								@Override
								public void valueChange(ValueChangeEvent event) {
									if (checkBox.getValue()) {
										selectedMap.put(response.getElementId(), response);
									} else {
										selectedMap.remove(response.getElementId());
									}
								}
							});

							cont.getContainerProperty(i, cp).setValue(checkBoxLayout);
						} else if (cp.equals("Action")) {
							HorizontalLayout operationLayout = new HorizontalLayout();

							Button AgreeBtn = new Button("Agree");
							operationLayout.addComponent(AgreeBtn);

							AgreeBtn.addStyleName("link erp-txt-blue");

							AgreeBtn.addClickListener(e -> {

								// 消息提示框
								MessageBox box = new MessageBox();
								box.setBtnConfirmIcon();
								box.setInfo("Do You Want to Agree this Index data.");
								box.setYesBtnEvent(new ClickListener() {
									@Override
									public void buttonClick(ClickEvent event) {
										// 保存的提示确认框
										box.close();

										MarketElementTmp marketElementTmp = marketElementTmpService
												.findById(response.getElementId());

										if (marketElementTmp != null) {
											marketElementTmpService.approved(marketElementTmp);
										}

										Map<Integer, MarketElementTmpResponse> selectedMap = new HashMap<Integer, MarketElementTmpResponse>();
										selectedMap.put(response.getElementId(), response);

										refreshTable(selectedMap);
									}
								});

								box.setNoBtnEvent(new ClickListener() {
									@Override
									public void buttonClick(ClickEvent event) {
										box.close();
									}
								});

								UI.getCurrent().addWindow(box);

							});

							Button RejectBtn = new Button("Reject");
							operationLayout.addComponent(RejectBtn);

							RejectBtn.addStyleName("link erp-txt-blue");

							RejectBtn.addClickListener(e -> {

								// 消息提示框
								MessageBox box = new MessageBox();
								box.setBtnConfirmIcon();
								box.setInfo("Do You Want to Reject this Index data.");
								box.setYesBtnEvent(new ClickListener() {
									@Override
									public void buttonClick(ClickEvent event) {
										// 保存的提示确认框
										box.close();

										MarketElementTmp marketElementTmp = marketElementTmpService
												.findById(response.getElementId());

										if (marketElementTmp != null) {
											marketElementTmpService.Rejected(marketElementTmp);
											// marketElementTmpService.approved(marketElementTmp);
										}

										Map<Integer, MarketElementTmpResponse> selectedMap = new HashMap<Integer, MarketElementTmpResponse>();
										selectedMap.put(response.getElementId(), response);

										refreshTable(selectedMap);
									}
								});

								box.setNoBtnEvent(new ClickListener() {
									@Override
									public void buttonClick(ClickEvent event) {
										box.close();
									}
								});

								UI.getCurrent().addWindow(box);

							});

							cont.getContainerProperty(i, cp).setValue(operationLayout);
						} else if (cp.equals("Date")) {
							Date date = new Date(response.getElementDate().getTime());
							cont.getContainerProperty(i, cp).setValue(date);
						} else if (cp.equals("Index Name")) {
							cont.getContainerProperty(i, cp).setValue(response.getComponentName());
						} else if (cp.equals("Index Code")) {
							cont.getContainerProperty(i, cp).setValue(response.getComponentCode());
						} else if (cp.equals("Index Value")) {
							cont.getContainerProperty(i, cp).setValue(response.getElementValue());
						}
					}
				}

				i++;
			}
		}

		return cont;
	}

	/**
	 * 刷新页面
	 */
	private void refreshTable(Map<Integer, MarketElementTmpResponse> selectedMap) {
		if (ObjectUtils.isEmpty(selectedMap))
			return;

		List<Integer> ids = new ArrayList<Integer>();

		int count = 0;
		for (Iterator<?> iterator = pagedFilterTable.getItemIds().iterator(); iterator.hasNext();) {

			int iteratorId = (Integer) iterator.next();

			Item item = pagedFilterTable.getItem(iteratorId);

			VerticalLayout verticalLayout = (VerticalLayout) (item.getItemProperty("Select").getValue());

			if (verticalLayout.getComponentCount() >= 2) {
				CheckBox checkBoxAll = (CheckBox) verticalLayout.getComponent(0);

				Integer elementId = Integer.valueOf(checkBoxAll.getId());

				if (selectedMap.containsKey(elementId)) {
					ids.add(iteratorId);

					count++;
				}
			}

			if (selectedMap.size() == count)
				break;
		}

		for (Integer id : ids) {
			pagedFilterTable.removeItem(id);
		}

		selectedMap.clear();
	}
}
