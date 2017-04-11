package com.bpt.ui.view.excel.market.search;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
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
import com.bpt.ui.view.report.OperationFilterDecorator;
import com.bpt.ui.view.report.OperationFilterGenerator;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.vaadin.data.Container;
import com.vaadin.data.Property.ReadOnlyException;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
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
import com.vaadin.ui.Notification;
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

	private BeanItemContainer<MarketElementTmpResponse> container;
	private MarketElementTmpRequest marketElementTmpRequest = new MarketElementTmpRequest();
	
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();
	private List<Map<String, Object>> datas = null;
	
	private PagedFilterTable<IndexedContainer> pagedFilterTable;
	private Map<Integer, MarketElementTmp> selectedMap = new HashMap<Integer, MarketElementTmp>();

	public MarketElementTmpRequest getMarketElementTmpRequest() {
		return marketElementTmpRequest;
	}

	public void updateData() {
		List<MarketElementTmpResponse> marketElementTmpResponses = 
				marketElementTmpSearchService.findMarketElementTmpBySql(marketElementTmpRequest);

		container.removeAllItems();
		container.addAll(marketElementTmpResponses);
		
		selectedMap.clear();
	}

	@PostConstruct
	private void init() throws ReadOnlyException, UnsupportedEncodingException {
		initUI();
	}

	private void initUI() throws ReadOnlyException, UnsupportedEncodingException {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 选项
		CssLayout operationBar = buildOperationBar();
		mainLayout.addComponent(operationBar);

		// 表格
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
	}
	
	private CssLayout buildOperationBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");
		
		CheckBox checkBox = new CheckBox();
		mainLayout.addComponent(checkBox);
		
		checkBox.setCaption("Select All　");
		checkBox.addStyleName("erp-checkbox");
		checkBox.addValueChangeListener(new ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				if (checkBox.getValue()) {
					
					Collection<?> dd = pagedFilterTable.getListeners(ValueChangeListener.class);

					for (Iterator<?> i = pagedFilterTable.getItemIds().iterator(); i.hasNext();) {
						
						Object obj = i.next();
						
						MarketElementTmpResponse response = (MarketElementTmpResponse) i.next();

					}
				} else {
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
			box.setInfo("Do You Want to Agree this Index data in bulk ?");
			box.setYesBtnEvent(new ClickListener() {
				@Override
				public void buttonClick(ClickEvent event) {
					// 保存的提示确认框
					box.close();
					
					if (ObjectUtils.isEmpty(selectedMap)) {
						Notification.show("Please select the Index data.");
						return;
					}
					 
					List<MarketElementTmp> marketElementTmpList = new ArrayList<MarketElementTmp>();
					
					Iterator<Entry<Integer, MarketElementTmp>> iterator = selectedMap.entrySet().iterator();
					while (iterator.hasNext()) {
						marketElementTmpList.add(iterator.next().getValue());
					}
					
					marketElementTmpService.approved(marketElementTmpList);
					
					updateData();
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
			box.setInfo("Do You Want to Reject this Index data in bulk ?");
			box.setYesBtnEvent(new ClickListener() {
				@Override
				public void buttonClick(ClickEvent event) {
					// 保存的提示确认框
					box.close();
					
					if (ObjectUtils.isEmpty(selectedMap)) {
						Notification.show("Please select the Index data.");
						return;
					}
					
					List<MarketElementTmp> marketElementTmpList = new ArrayList<MarketElementTmp>();
					
					Iterator<Entry<Integer, MarketElementTmp>> iterator = selectedMap.entrySet().iterator();
					while (iterator.hasNext()) {
						marketElementTmpList.add(iterator.next().getValue());
					}
					
					marketElementTmpService.Rejected(marketElementTmpList);
					
					updateData();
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

/*	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		PagedFilterTable<IndexedContainer> table = new PagedFilterTable<IndexedContainer>();
		table.setSizeFull();
		table.setFilterBarVisible(true);
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);
		table.setImmediate(true);
		table.setMultiSelect(true);

		table.setRowHeaderMode(RowHeaderMode.INDEX);
		table.setColumnReorderingAllowed(true);
		table.setColumnCollapsingAllowed(true);
		
		table.setFilterDecorator(new MarketElementTmpDecorator());

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				MarketElementTmpResponse response = (MarketElementTmpResponse) itemId;
				
				HorizontalLayout operationLayout = new HorizontalLayout();
				
				Button AgreeBtn = new Button("Agree");
				operationLayout.addComponent(AgreeBtn);
				
				AgreeBtn.addStyleName("link erp-txt-blue");
				
				AgreeBtn.addClickListener(e -> {

					// 消息提示框
					MessageBox box = new MessageBox();
					box.setBtnConfirmIcon();
					box.setInfo("Do You Want to Agree this Index data ?");
					box.setYesBtnEvent(new ClickListener() {
						@Override
						public void buttonClick(ClickEvent event) {
							// 保存的提示确认框
							box.close();
							
							MarketElementTmp marketElementTmp = marketElementTmpService.findById(response.getElementId());
							marketElementTmpService.approved(marketElementTmp);
							updateData();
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
					box.setInfo("Do You Want to Reject this Index data ?");
					box.setYesBtnEvent(new ClickListener() {
						@Override
						public void buttonClick(ClickEvent event) {
							// 保存的提示确认框
							box.close();
							
							MarketElementTmp marketElementTmp = marketElementTmpService.findById(response.getElementId());
							marketElementTmpService.Rejected(marketElementTmp);
							updateData();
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

				return operationLayout;
			}
		});
		
		table.addGeneratedColumn("select", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				MarketElementTmpResponse response = (MarketElementTmpResponse) itemId;
				
				HorizontalLayout operationLayout = new HorizontalLayout();
				
				CheckBox checkBox = new CheckBox();
				operationLayout.addComponent(checkBox);
				
				checkBox.setId(StringUtils.ObjectToString(response.getElementId()));
				checkBox.addStyleName("erp-checkbox");
				checkBox.addValueChangeListener(new ValueChangeListener() {

					@Override
					public void valueChange(ValueChangeEvent event) {
						if (checkBox.getValue()) {
							MarketElementTmp marketElementTmp = marketElementTmpService.findById(response.getElementId());
							selectedMap.put(response.getElementId(), marketElementTmp);
						} else {
							selectedMap.remove(response.getElementId());
						}
					}
				});
				
				return operationLayout;
			}
		});

		container = new BeanItemContainer<>(MarketElementTmpResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("select", "Select");
		table.setColumnHeader("elementDate", "Date");
		table.setColumnHeader("componentName", "Index Name");
		table.setColumnHeader("componentCode", "Index Code");
		table.setColumnHeader("elementValue", "Index Value");
		table.setColumnHeader("action", "Action");

		// 控制排序和字段
		table.setVisibleColumns("select", "elementDate", "componentName", "componentCode", "elementValue", "action");

		return table;
	}
*/
	private PagedFilterTable<IndexedContainer> buildPagedFilterTable()
			throws ReadOnlyException, UnsupportedEncodingException {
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

		filterTable.setColumnReorderingAllowed(true);
		filterTable.setContainerDataSource(buildContainer());
		return filterTable;
	}
	
	@SuppressWarnings("unchecked")
	private Container buildContainer() throws ReadOnlyException, UnsupportedEncodingException {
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
}
