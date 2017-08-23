package com.bpt.ui.component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.service.ContractService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.vaadin.data.Container;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.UI;

/**
 * 修复了分页的BUG，同时动态生成连接列。
 * 
 * @author 宋永
 *
 * @param <IndexedContainer>
 */
@SuppressWarnings({ "serial", "rawtypes" })
@Component
@Scope("prototype")
public class ErpPagedFilterTable<IndexedContainer> extends PagedFilterTable {

	// 实体类类型
	private Class beanType;

	@Autowired
	private ContractService contractService;

	public ErpPagedFilterTable() {
		super();
	}

	public ErpPagedFilterTable(Class beanType) {
		super();
		// 无法通过Container来获取实体类类型，只好通过构造方法处理了。
		this.beanType = beanType;
		buildEntityKey();
	}

	public void setContainerDataSource(Container newDataSource) {
		super.setContainerDataSource(newDataSource);
		getContainerDataSource().addItemSetChangeListener((e) -> {
			// resetFilters();
			setCurrentPage(1);
		});
	}

	@Override
	public int getPageLength() {
		if (getContainerDataSource() == null)
			return super.getPageLength();
		return getContainerDataSource().getPageLength();
	}

	// 处理扩展字段的功能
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
				public Object generateCell(CustomTable source, Object itemId, Object columnId) {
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

}
