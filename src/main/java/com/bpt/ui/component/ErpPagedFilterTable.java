package com.bpt.ui.component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.PersonalizeColumn;
import com.bpt.entity.PersonalizeConfigure;
import com.bpt.entity.PersonalizeTable;
import com.bpt.entity.User;
import com.bpt.service.PersonalizeColumnService;
import com.bpt.service.PersonalizeConfigureService;
import com.bpt.service.PersonalizeTableService;
import com.vaadin.data.Container;
import com.vaadin.server.VaadinSession;
import com.vaadin.shared.ui.table.TableConstants;
import com.vaadin.ui.Table.ColumnCollapseEvent;
import com.vaadin.ui.Table.ColumnCollapseListener;

@SuppressWarnings({ "serial", "rawtypes" })
@Component
@Scope("prototype")
public class ErpPagedFilterTable<IndexedContainer> extends PagedFilterTable {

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

	public ErpPagedFilterTable() {
		super();

		setImmediate(true);
		setColumnReorderingAllowed(true);
		setColumnCollapsingAllowed(true);
		setSelectable(true);
		setMultiSelect(true);
		setRowHeaderMode(RowHeaderMode.INDEX);
		addStyleName("erp-table erp-table-striped");

	}

	public ErpPagedFilterTable(String code) {
		this();
		this.code = code;
	}

	/**
	 * 重写该方法，为了在界面显示的时候根据用户的配置信息来调整Table的效果
	 */
	@Override
	public void attach() {
		super.attach();

		// 初始化
		initTable();

		initEvent();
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

		// 如果列尚未维护，就自动新增;对于不存在的遗留数据还要删除
		// 处理新增
		Set<String> visibleColumns = new HashSet<>();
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
		}
		setVisibleColumns(columns.toArray());

	}

	/**
	 * 当用户对Table做了任何个性化设置后会自动更新
	 */
	private void initEvent() {

		addColumnResizeListener((e) -> {
			saveConfigure();
		});

		addColumnReorderListener((e) -> {
			saveConfigure();
		});

		addColumnCollapseListener((e) -> {
			saveConfigure();
		});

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
	public void setContainerDataSource(Container newDataSource) {
		super.setContainerDataSource(newDataSource);
		getContainerDataSource().addItemSetChangeListener((e) -> {
			setCurrentPage(1);
		});
	}

	/**
	 * 修复分页BUG
	 */
	@Override
	public int getPageLength() {
		if (getContainerDataSource() == null)
			return super.getPageLength();
		return getContainerDataSource().getPageLength();
	}
}
