package com.bpt.ui.component;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.datefilter.DateFilterPopup;
import org.tepi.filtertable.datefilter.DateInterval;
import org.tepi.filtertable.numberfilter.NumberFilterPopup;
import org.tepi.filtertable.numberfilter.NumberInterval;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.PersonalizeColumn;
import com.bpt.entity.PersonalizeConfigure;
import com.bpt.entity.PersonalizeTable;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.PersonalizeColumnService;
import com.bpt.service.PersonalizeConfigureService;
import com.bpt.service.PersonalizeTableService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.report.SelectFilterPopup;
import com.bpt.util.FormatUtil;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.constant.SysConst;
import com.vaadin.server.VaadinSession;
import com.vaadin.shared.MouseEventDetails;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Container;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.filter.And;
import com.vaadin.v7.data.util.filter.Between;
import com.vaadin.v7.data.util.filter.Compare;
import com.vaadin.v7.data.util.filter.Compare.Equal;
import com.vaadin.v7.data.util.filter.SimpleStringFilter;
import com.vaadin.v7.shared.ui.table.TableConstants;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;

/**
 * ErpPagedFilterTable:分页过滤表格，修复了原有表格有关分页的BUG，同时动态生成连接列，以及实现个性化设置。
 * 
 * @author 宋永
 *
 * @param <IndexedContainer>
 */
@SuppressWarnings({ "serial", "rawtypes", "deprecation" })
@Component
@Scope("prototype")
public class ErpPagedFilterTable<IndexedContainer> extends PagedFilterTable {

	// 实体类类型
	private Class beanType;
	// Table的唯一标志符
	private String code;
	// 当前用户
	private User user;
	// 对应的PersonalizeTable
	private PersonalizeTable personalizeTable;

	@Autowired
	private PersonalizeTableService personalizeTableService;
	@Autowired
	private PersonalizeColumnService personalizeColumnService;
	@Autowired
	private PersonalizeConfigureService personalizeConfigureService;
	@Autowired
	private ContractService contractService;

	private List<ColumnOperation> columnOperationList = new ArrayList<>();

	private ErpPagedFilterTable() {
		super();
		setFilterBarVisible(true);
		setImmediate(true);
		setColumnReorderingAllowed(true);
		setColumnCollapsingAllowed(true);
		setSelectable(true);
		setMultiSelect(true);
		setRowHeaderMode(RowHeaderMode.INDEX);
		addStyleName("erp-table erp-table-striped");

	}

	/**
	 * 可以使用
	 * 
	 * @param code
	 */
	public ErpPagedFilterTable(String code) {
		this();
		this.code = code;
	}

	/**
	 * 当需要通过注解来控制列的调整时，可使用。Report不行
	 * 
	 * @param code
	 * @param beanType
	 */
	public ErpPagedFilterTable(String code, Class beanType) {
		this(code);
		// 无法通过Container来获取实体类类型，只好通过构造方法处理了。
		this.beanType = beanType;

		buildEntityKey();
	}

	/**
	 * 重写该方法，为了在界面显示的时候根据用户的配置信息来调整Table的效果
	 */
	@Override
	public void attach() {
		super.attach();
		if (personalizeTable == null) {
			// 根据用户配置初始化表格显示
			initTable();

			// 为表格添加相关的监听事件
			initEvent();
		}
	}

	// 初始化自身
	private void initTable() {
		user = (User) VaadinSession.getCurrent().getAttribute(User.class.getName());

		// 根据当前开发的情况自动维护表相关的信息
		personalizeTable = personalizeTableService.findByCode(code);

		// 如果表尚未维护，就自动新增
		if (personalizeTable == null) {
			personalizeTable = new PersonalizeTable();
			personalizeTable.setCode(code);
			personalizeTable = personalizeTableService.save(personalizeTable);
		}

		Integer count = personalizeConfigureService.countByPersonalizeColumnPersonalizeTableAndUser(personalizeTable,
				user);

		// 如果列尚未维护，就自动新增；对于不存在的遗留数据还要删除
		// 处理新增
		List<String> visibleColumns = new ArrayList<>();
		for (Object obj : getVisibleColumns()) {
			// 存起来处于处理删除操作
			visibleColumns.add(obj.toString());

			// 界面上有的，数据库没有，就存起来
			PersonalizeColumn personalizeColumn = personalizeColumnService
					.findByPersonalizeTableAndName(personalizeTable, obj.toString());
			if (personalizeColumn == null) {
				personalizeColumn = new PersonalizeColumn();
				personalizeColumn.setName(obj.toString());
				personalizeColumn.setPersonalizeTable(personalizeTable);
				personalizeColumn = personalizeColumnService.save(personalizeColumn);
			}

			PersonalizeConfigure personalizeConfigure = personalizeConfigureService
					.findByPersonalizeColumnAndUser(personalizeColumn, user);

			if (personalizeConfigure == null) {
				personalizeConfigure = new PersonalizeConfigure();
				personalizeConfigure.setIsCollapsed(isColumnCollapsed(obj));
				personalizeConfigure.setWidth(getColumnWidth(obj));
				personalizeConfigure.setOrderNo(count++);
				personalizeConfigure.setPersonalizeColumn(personalizeColumn);
				personalizeConfigure.setUser(user);
				personalizeConfigureService.save(personalizeConfigure);
			}
		}

		// 处理删除
		List<PersonalizeColumn> personalizeColumns = personalizeColumnService.findByPersonalizeTable(personalizeTable);
		for (PersonalizeColumn personalizeColumn : personalizeColumns) {
			// 数据库有的，界面没有的就需要删除掉
			if (!visibleColumns.contains(personalizeColumn.getName())) {
				// 删除一个列，同时删除所有用户关于该列的个性化配置
				personalizeColumnService.delete(personalizeColumn);
			}
		}

		// 根据用户现有的配置信息，控制表格
		List<PersonalizeConfigure> personalizeConfigures = personalizeConfigureService
				.findByPersonalizeColumnPersonalizeTableAndUserOrderByOrderNo(personalizeTable, user);
		List<String> columns = new ArrayList<>();
		for (PersonalizeConfigure personalizeConfigure : personalizeConfigures) {
			columns.add(personalizeConfigure.getPersonalizeColumn().getName());

			// 设置列宽
			setColumnWidth(personalizeConfigure.getPersonalizeColumn().getName(), personalizeConfigure.getWidth());

			// 设置是否显示
			setColumnCollapsed(personalizeConfigure.getPersonalizeColumn().getName(),
					personalizeConfigure.getIsCollapsed());

			// 格式化数据
			setColumnConverter(personalizeConfigure);
		}
		setVisibleColumns(columns.toArray());

	}

	/**
	 * 对于一些数据的显示，可以根据用户的个性化设置，使用相应的转换器来格式化数据。
	 * 
	 * @param personalizeConfigure
	 */
	private void setColumnConverter(PersonalizeConfigure personalizeConfigure) {
		String propertyId = personalizeConfigure.getPersonalizeColumn().getName();
		// 注意：对于pattern为空的情况，交由特定的Converter内部做默认值处理。
		String pattern = personalizeConfigure.getPattern();

		// 获取属性的数据类型，以便使用合适的转换器。
		Class type = getContainerDataSource().getType(propertyId);
		// 对于类似Action这样是一个布局等类型的，这里会返回值为null
		if (type != null) {
			switch (type.getSimpleName()) {
			case "BigDecimal":
				setConverter(propertyId, new StringBigDecimalConverter(pattern));
				break;
			case "Date":
				setConverter(propertyId, new StringDateConverter(pattern));
				break;
			case "Timestamp":
				setConverter(propertyId, new StringDateConverter("yyyy-MM-dd HH:mm:ss"));
				break;
			}
		}

	}

	/**
	 * 当用户对Table做了任何个性化设置后会自动更新
	 */
	private void initEvent() {

		// 当使用右键点击列头时，打开更新格式弹窗
		addHeaderClickListener((e) -> {
			updateFormat(e);
		});

		// 当调整列的宽度时的触发事件
		addColumnResizeListener((e) -> {
			saveConfigure();
		});

		// 当调整列的顺序时的触发事件
		addColumnReorderListener((e) -> {
			saveConfigure();
		});

		// 当调整列的显示时的触发事件
		addColumnCollapseListener((e) -> {
			saveConfigure();
		});

	}

	private void updateFormat(HeaderClickEvent e) {
		// 这里使用右键来触发
		if (e.getButton() == MouseEventDetails.BUTTON_RIGHT) {
			FormatWindow window = new FormatWindow();
			window.initData(e.getPropertyId().toString(), personalizeConfigureService
					.findByPersonalizeColumnPersonalizeTableAndUserOrderByOrderNo(personalizeTable, user));
			UI.getCurrent().addWindow(window);
		}
	}

	/**
	 * 保存用户的个性化设置
	 */
	private void saveConfigure() {
		Object[] objs = getVisibleColumns();
		for (int i = 0; i < objs.length; i++) {
			Object obj = objs[i];
			PersonalizeColumn personalizeColumn = personalizeColumnService
					.findByPersonalizeTableAndName(personalizeTable, obj.toString());

			PersonalizeConfigure personalizeConfigure = personalizeConfigureService
					.findByPersonalizeColumnAndUser(personalizeColumn, user);
			if(personalizeConfigure == null){
				personalizeConfigure = new PersonalizeConfigure();
				personalizeConfigure.setUser(user);
				personalizeConfigure.setPersonalizeColumn(personalizeColumn);
			}
			personalizeConfigure.setIsCollapsed(isColumnCollapsed(obj.toString()));
			personalizeConfigure.setWidth(getColumnWidth(obj));
			personalizeConfigure.setOrderNo(i);
			personalizeConfigureService.save(personalizeConfigure);

		}
	}

	/**
	 * 触发列显示事件
	 * 
	 * @param propertyId
	 */
	private void fireColumnCollapseEvent(Object propertyId) {
		fireEvent(new ColumnCollapseEvent(this, propertyId));
	}

	/**
	 * 重写了父类的方法以便在控制列显示或隐藏时触发列显示事件
	 */
	@Override
	public void setColumnCollapsed(Object propertyId, boolean collapsed) throws IllegalStateException {
		super.setColumnCollapsed(propertyId, collapsed);
		fireColumnCollapseEvent(propertyId);
	}

	/**
	 * 添加列显示监听器
	 * 
	 * @param listener
	 */
	public void addColumnCollapseListener(ColumnCollapseListener listener) {
		addListener(TableConstants.COLUMN_COLLAPSE_EVENT_ID, ColumnCollapseEvent.class, listener,
				ColumnCollapseEvent.METHOD);
	}

	/**
	 * 移除列显示监听器
	 * 
	 * @param listener
	 */
	public void removeColumnCollapseListener(ColumnCollapseListener listener) {
		removeListener(TableConstants.COLUMN_COLLAPSE_EVENT_ID, ColumnCollapseEvent.class, listener);
	}

	/**
	 * 重写该方法以便当Container的数据发生变化时自动更新界面
	 */
	@Override
	public void setContainerDataSource(Container newDataSource) {
		super.setContainerDataSource(newDataSource);
		// 监听Container，当其中的元素发生变化时进行其他的处理
		getContainerDataSource().addItemSetChangeListener((event) -> {
			// 重新处理分页相关的
			setCurrentPage(1);
			// 计算列
			addCalFilterGenerator();
			// 处理过滤下拉框中的选项
			handleFilterGenerator();
			// 数据操作：汇总、平均值等
			dataOperation();
		});
	}

	@SuppressWarnings("unchecked")
	private void addCalFilterGenerator() {
		// 重新处理过滤组件
		if (getFilterGenerator() != null) {
			// 获取过滤器
			ErpFilterGenerator erpFilterGenerator = (ErpFilterGenerator) getFilterGenerator();
			List<String> calList = erpFilterGenerator.getCalList();
			Container container = getContainerDataSource();
			List<Object> items = (List<Object>) container.getItemIds();
			for (String property : calList) {
				BigDecimal sum = new BigDecimal(0);
				for (Object item : items) {
					Object value = container.getContainerProperty(item, property).getValue();
					if (value != null && !value.equals("")) {
						if (value.getClass() == java.lang.String.class) {
							if (((String) value).contains("+")) {
								sum = sum.add(new BigDecimal(((String) value).substring(1, ((String) value).length())));
							} else if (((String) value).contains("-")) {
								sum = sum.subtract(
										new BigDecimal(((String) value).substring(1, ((String) value).length())));
							} else {
								sum = sum.add(new BigDecimal((String) value));
							}
						}
						if (value.getClass() == java.math.BigDecimal.class) {
							sum = sum.add((BigDecimal) value);
						}
					}
				}
				
				super.setColumnFooter(property, NumberUtils.numberToMoneryString(sum.setScale(2, BigDecimal.ROUND_HALF_UP),true));
			}

		}
	}

	@SuppressWarnings("unchecked")
	private void handleFilterGenerator() {
		// 重新处理过滤组件
		if (getFilterGenerator() != null) {
			// 获取过滤器
			ErpFilterGenerator erpFilterGenerator = (ErpFilterGenerator) getFilterGenerator();
			HashMap<String, SelectFilterPopup> selectMap = erpFilterGenerator.getSelectMap();
			// 初始化
			erpFilterGenerator.clear();

			Container container = getContainerDataSource();
			List<Object> items = (List<Object>) container.getItemIds();
			for (Object item : items) {
				for (Entry<String, SelectFilterPopup> entry : selectMap.entrySet()) {
					String key = entry.getKey();
						SelectFilterPopup selectFilterPopup = entry.getValue();
					if(container.getContainerProperty(item, key)!=null){
						Object value = container.getContainerProperty(item, key).getValue();
						if (value != null && !value.equals("")) {
						}else{
							selectFilterPopup.addItem("");
						}
					}else{
						selectFilterPopup.addItem("");
					}
				}
			}
			for (Object item : items) {
				for (Entry<String, SelectFilterPopup> entry : selectMap.entrySet()) {
					String key = entry.getKey();
					SelectFilterPopup selectFilterPopup = entry.getValue();
					Object value = container.getContainerProperty(item, key).getValue();
					if (value != null && !value.equals("")) {
						selectFilterPopup.addItem(value.toString());
					}
				}
			}

			// 更新显示
			erpFilterGenerator.update();
		}
	}

	@SuppressWarnings("unchecked")
	private void dataOperation() {

		Container container = getContainerDataSource();
		List<Object> items = (List<Object>) container.getItemIds();
		for (Object item : items) {
			// 对一些列做数据处理前摇
			for (ColumnOperation columnOperation : columnOperationList) {
				Object value = container.getContainerProperty(item, columnOperation.getColumn()).getValue();
				if (value != null && !value.equals(""))
					columnOperation.addValue(new BigDecimal(value.toString()));
			}
		}

		// 处理每一列的数值，并根据设置来控制显示
		for (ColumnOperation columnOperation : columnOperationList) {
			columnOperation.handle();

			StringBuffer footer = new StringBuffer();
			if (columnOperation.isSum())
				footer.append(FormatUtil.formatIndexReportBigDecimal(columnOperation.getSumValue()));
			if (columnOperation.isAvg())
				footer.append(FormatUtil.formatIndexReportBigDecimal(columnOperation.getAvgValue()));
			if (columnOperation.isMax())
				footer.append(FormatUtil.formatIndexReportBigDecimal(columnOperation.getMaxValue()));
			if (columnOperation.isMin())
				footer.append(FormatUtil.formatIndexReportBigDecimal(columnOperation.getMinValue()));

			setColumnFooter(columnOperation.getColumn(), footer.toString());
		}

	}

	/**
	 * 重写，修复分页BUG
	 */
	@Override
	public int getPageLength() {
		if (getContainerDataSource() == null)
			return super.getPageLength();
		return getContainerDataSource().getPageLength();
	}

	// 处理扩展字段的功能，通过注解来实现跳转
	@SuppressWarnings("unchecked")
	private void buildEntityKey() {

		// 如果无法获取实体类型，不做处理
		if (beanType == null)
			return;

		Field[] fields = beanType.getDeclaredFields();
		for (Field field : fields) {

			// 如果某个字段没有EntityKey类型的注解，跳过循环
			EntityKey entityKey = field.getAnnotation(EntityKey.class);
			if (entityKey == null)
				continue;

			// 获取该字段对应的get方法，如果获取不到，跳过循环
			StringBuffer stringBuffer = new StringBuffer(field.getName());
			stringBuffer.setCharAt(0, Character.toUpperCase(stringBuffer.charAt(0)));
			Method method;
			try {
				method = beanType.getMethod("get" + stringBuffer.toString());
			} catch (Exception e) {
				continue;
			}

			this.addGeneratedColumn(field.getName(), new ColumnGenerator() {

				@Override
				public Object generateCell(Table source, Object itemId, Object columnId) {
					Object value = null;
					try {
						value = method.invoke(itemId);
						// 如果字段的值为空，返回Null
						if (value == null)
							return null;
					} catch (Exception e1) {
						return null;
					}

					String entityId = value.toString();
					Button linkBtn = new Button();
					linkBtn.addStyleName("link erp-txt-blue");
					linkBtn.setCaption(value.toString());
					linkBtn.addClickListener((e) -> {
						jumpByEntityKeyAndValue(entityKey, entityId);
					});
					return linkBtn;
				}
			});
		}
	}

	private void jumpByEntityKeyAndValue(EntityKey entityKey, String value) {
		Object data = getData(entityKey, value);
		jumpView(entityKey, data);
	}

	private void jumpView(EntityKey entityKey, Object data) {
		switch (entityKey.viewType()) {
		case VIEW:
			UI.getCurrent().getNavigator().navigateTo(entityKey.viewName());
			EntityInit view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.initData(data);
			break;
		case WINDOW:

			break;
		}
	}

	@SuppressWarnings({ "incomplete-switch" })
	private Object getData(EntityKey entityKey, String value) {
		switch (entityKey.entityType()) {
		case CONTRACT:
			switch (entityKey.keyType()) {
			case ID:
				return contractService.findById(Integer.valueOf(value));
			case CODE:
				return contractService.findByContractId(value);
			}
			break;

		}
		return null;
	}

	/**
	 * 为某列在列脚处添加数据操作，如取该列最大值，最小值，平均值，汇总值。
	 * 
	 * @param column
	 * @param type
	 */
	public void addColumnOperation(String column, boolean max, boolean min, boolean avg, boolean sum) {
		columnOperationList.add(new ColumnOperation(column, max, min, avg, sum));
	}

	private class ColumnOperation {

		private String column;

		private boolean max;

		private boolean min;

		private boolean avg;

		private boolean sum;

		private List<BigDecimal> valueList = new ArrayList<>();

		private BigDecimal maxValue;
		private BigDecimal minValue;
		private BigDecimal avgValue;
		private BigDecimal sumValue;

		public ColumnOperation(String column, boolean max, boolean min, boolean avg, boolean sum) {
			super();
			this.column = column;
			this.max = max;
			this.min = min;
			this.avg = avg;
			this.sum = sum;
		}

		public String getColumn() {
			return column;
		}

		public void addValue(BigDecimal value) {
			valueList.add(value);
		}

		/**
		 * 请在获取值之前调用
		 */
		public void handle() {
			maxValue = new BigDecimal("0");
			minValue = new BigDecimal("0");
			avgValue = new BigDecimal("0");
			sumValue = new BigDecimal("0");
			// 如果没有元素
			if (valueList.size() == 0)
				return;

			Collections.sort(valueList);
			maxValue = valueList.get(valueList.size() - 1);
			minValue = valueList.get(0);

			for (BigDecimal value : valueList) {
				sumValue = sumValue.add(value);
			}

			avgValue = sumValue.divide(new BigDecimal(valueList.size()), SysConst.DEFAULT_SCALE,
					BigDecimal.ROUND_HALF_UP);

			// 清空，为了下次处理
			valueList.clear();
		}

		public BigDecimal getMaxValue() {
			return maxValue;
		}

		public BigDecimal getMinValue() {

			return minValue;
		}

		public BigDecimal getAvgValue() {
			return avgValue;
		}

		public BigDecimal getSumValue() {
			return sumValue;
		}

		public boolean isMax() {
			return max;
		}

		public boolean isMin() {
			return min;
		}

		public boolean isAvg() {
			return avg;
		}

		public boolean isSum() {
			return sum;
		}

	}

	/**
	 * 设置格式的弹窗
	 * 
	 * @author 宋永
	 *
	 */
	class FormatWindow extends Window {

		private BeanItemContainer<PersonalizeConfigure> container;
		private Table table;
		private String propertyId;

		public FormatWindow() {
			setModal(true);
			setCaption("Format Setting");
			center();

			VerticalLayout mailLayout = new VerticalLayout();
			setContent(mailLayout);

			table = new Table();
			table.addStyleName("erp-table erp-table-striped");
			mailLayout.addComponent(table);
			table.setColumnHeader("name", StringConstants.NAME);
			table.setColumnHeader("pattern", StringConstants.PATTERN);

			table.addGeneratedColumn("name", new ColumnGenerator() {

				@Override
				public Object generateCell(Table source, Object itemId, Object columnId) {
					PersonalizeConfigure personalizeConfigure = (PersonalizeConfigure) itemId;
					return getColumnHeader(personalizeConfigure.getPersonalizeColumn().getName());
				}
			});

			table.addGeneratedColumn("pattern", new ColumnGenerator() {

				@Override
				public Object generateCell(Table source, Object itemId, Object columnId) {
					PersonalizeConfigure personalizeConfigure = (PersonalizeConfigure) itemId;

					TextField textField = new TextField();
					String pattern = personalizeConfigure.getPattern();
					if (pattern != null) {
						textField.setValue(pattern);
					}
					textField.addValueChangeListener((e) -> {
						personalizeConfigure.setPattern(textField.getValue());
					});

					Class type = getContainerDataSource()
							.getType(personalizeConfigure.getPersonalizeColumn().getName());
					if (type != null && !type.getSimpleName().equals("String")) {
						switch (type.getSimpleName()) {
						case "BigDecimal":
							textField.setInputPrompt(StringBigDecimalConverter.getDefaultPattern());
							break;
						case "Integer":
							textField.setInputPrompt(StringBigDecimalConverter.getDefaultPattern());
							break;
						case "Date":
							textField.setInputPrompt(StringDateConverter.getDefaultPattern());
							break;
						}

					}

					// 如果用户在某列头上右击了，在打开的弹窗中如果该列可修改，则自动获取焦点
					if (propertyId.equals(personalizeConfigure.getPersonalizeColumn().getName())) {
						textField.focus();
					}
					return textField;
				}
			});

			container = new BeanItemContainer<>(PersonalizeConfigure.class);
			table.setContainerDataSource(container);

			table.setVisibleColumns("name", "pattern");

			Button submitBtn = new Button(StringConstants.SUBMIT);
			submitBtn.setWidth("100%");
			submitBtn.addStyleName("erp-btn erp-primary");
			mailLayout.addComponent(submitBtn);
			mailLayout.setComponentAlignment(submitBtn, Alignment.MIDDLE_CENTER);
			submitBtn.addClickListener((e) -> {
				List<PersonalizeConfigure> personalizeConfigures = container.getItemIds();
				personalizeConfigureService.save(personalizeConfigures);
				close();

				// 刷新界面
				for (PersonalizeConfigure personalizeConfigure : personalizeConfigures) {
					setColumnConverter(personalizeConfigure);
				}
			});
		}

		/**
		 * 初始化
		 * 
		 * @param propertyId
		 * @param personalizeConfigures
		 */
		public void initData(String propertyId, List<PersonalizeConfigure> personalizeConfigures) {
			this.propertyId = propertyId;
			// 过滤掉特殊的属性
			for (PersonalizeConfigure personalizeConfigure : personalizeConfigures) {
				Class type = getContainerDataSource().getType(personalizeConfigure.getPersonalizeColumn().getName());
				if (type == null || type.getSimpleName().equals("String")|| type.getSimpleName().equals("Integer")) {
					continue;
				}
				container.addItem(personalizeConfigure);
			}

			// 十个字段以上，下拉处理；否则全部展示
			table.setPageLength(container.size() < 10 ? container.size() : 10);
		}
	}
	
	// 刷新筛选条件-开始
	public void refreshFilter() {
		Map<Object, com.vaadin.ui.Component> columnIdToFilterMap = getColumnIdToFilterMap();
		for (Object key : columnIdToFilterMap.keySet()) {
			com.vaadin.ui.Component field = columnIdToFilterMap.get(key);
			if (field instanceof com.vaadin.v7.ui.AbstractField) {
				Filter filter = generateFilter(field, key, ((com.vaadin.v7.ui.AbstractField) field).getValue());
				if (filter == null) {
					continue;
				}
				
				this.getFilterable().addContainerFilter(filter);
			}
		}
	}
	
	private Filter generateFilter(com.vaadin.ui.Component field, Object propertyId, Object value) {
		try {
			/* First try to get custom filter based on the field */
			if (this.getFilterGenerator() != null) {
				Filter newFilter = this.getFilterGenerator().generateFilter(propertyId, field);
				if (newFilter != null) {
					return newFilter;
				}
			}
			if (field instanceof NumberFilterPopup) {
				return generateNumberFilter(field, propertyId, value);
			} else if (field instanceof DateFilterPopup) {
				return generateDateFilter(field, propertyId, value);
			} else if (value != null && !value.equals("")) {
				return generateGenericFilter(field, propertyId, value);
			}
			return null;
		} catch (Exception reason) {
			/* Clear the field on failure during generating filter */
//			field.setValue(null);
			/* Notify FilterGenerator, or re-throw if not available */
			if (this.getFilterGenerator() != null) {
				return this.getFilterGenerator().filterGeneratorFailed(reason, propertyId, value);
			} else {
				throw new RuntimeException(
						"Creating a filter for property '" + propertyId + "' with value '" + value + "'has failed.",
						reason);
			}
		}
	}
	
	private Filter generateNumberFilter(com.vaadin.ui.Component field, Object propertyId, Object value) throws SecurityException,
		NoSuchMethodException, IllegalArgumentException, IllegalAccessException, InvocationTargetException {
		/* Handle number filtering */
		NumberInterval interval = ((NumberFilterPopup) field).getValue();
		if (interval == null) {
			/* Number interval is empty -> no filter */
			return null;
		}
		if (this.getFilterGenerator() != null) {
			Filter newFilter = this.getFilterGenerator().generateFilter(propertyId, interval);
			if (newFilter != null) {
				return newFilter;
			}
		}
		String ltValue = interval.getLessThanValue();
		String gtValue = interval.getGreaterThanValue();
		String eqValue = interval.getEqualsValue();
		Class<?> typeClass = this.getContainerDataSource().getType(propertyId);
		
		if (!eqValue.isEmpty()) {
			return new Compare.Equal(propertyId, parseNumberValue(typeClass, eqValue));
		} else if (!ltValue.isEmpty() && !gtValue.isEmpty()) {
			return new And(new Compare.Less(propertyId, parseNumberValue(typeClass, ltValue)),
					new Compare.Greater(propertyId, parseNumberValue(typeClass, gtValue)));
		} else if (!ltValue.isEmpty()) {
			return new Compare.Less(propertyId, parseNumberValue(typeClass, ltValue));
		} else if (!gtValue.isEmpty()) {
			return new Compare.Greater(propertyId, parseNumberValue(typeClass, gtValue));
		}
		
		return null;
	}

	private Filter generateDateFilter(com.vaadin.ui.Component field, Object propertyId, Object value) {
		/* Handle date filtering */
		DateInterval interval = ((DateFilterPopup) field).getValue();
		if (interval == null || interval.isNull()) {
			/* Date interval is empty -> no filter */
			return null;
		}
		/* Try to get a custom filter from a provided filter generator */
		if (this.getFilterGenerator() != null) {
			Filter newFilter = this.getFilterGenerator().generateFilter(propertyId, interval);
			if (newFilter != null) {
				return newFilter;
			}
		}
		/* On failure we generate the default filter */
		Comparable<?> actualFrom = interval.getFrom(), actualTo = interval.getTo();
		Class<?> type = this.getType(propertyId);
		if (java.sql.Date.class.equals(type)) {
			actualFrom = actualFrom == null ? null : new java.sql.Date(interval.getFrom().getTime());
			actualTo = actualTo == null ? null : new java.sql.Date(interval.getTo().getTime());
		} else if (Timestamp.class.equals(type)) {
			actualFrom = actualFrom == null ? null : new Timestamp(interval.getFrom().getTime());
			actualTo = actualTo == null ? null : new Timestamp(interval.getTo().getTime());
		}
		if (actualFrom != null && actualTo != null) {
			return new Between(propertyId, actualFrom, actualTo);
		} else if (actualFrom != null) {
			return new Compare.GreaterOrEqual(propertyId, actualFrom);
		} else {
			return new Compare.LessOrEqual(propertyId, actualTo);
		}
	}

	private Filter generateGenericFilter(com.vaadin.ui.Component field, Object propertyId, Object value) {
		/* Handle filtering for other data */
		if (this.getFilterGenerator() != null) {
			Filter newFilter = this.getFilterGenerator().generateFilter(propertyId, value);
			if (newFilter != null) {
				return newFilter;
			}
		}
		/* Special handling for ComboBox (= enum properties) */
		if (field instanceof ComboBox) {
			return new Equal(propertyId, value);
		} else {
			return new SimpleStringFilter(propertyId, String.valueOf(value), true, false);
		}
	}

	private static Object parseNumberValue(Class<?> typeClass, String value) {
		if (typeClass == BigDecimal.class)
			return new BigDecimal(value);
		if (typeClass == BigInteger.class)
			return new BigInteger(value);
		if (typeClass == byte.class || typeClass == Byte.class)
			return Byte.valueOf(value);
		if (typeClass == short.class || typeClass == Short.class)
			return Short.valueOf(value);
		if (typeClass == int.class || typeClass == Integer.class)
			return Integer.valueOf(value);
		if (typeClass == long.class || typeClass == Long.class)
			return Long.valueOf(value);
		if (typeClass == float.class || typeClass == Float.class)
			return Float.valueOf(value);
		if (typeClass == double.class || typeClass == Double.class)
			return Double.valueOf(value);

		throw new UnsupportedOperationException("Unsupported number type; " + typeClass.getName());
	}
	// 刷新筛选条件-结束
}
