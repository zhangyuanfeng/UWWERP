package com.bpt.util;
import java.lang.reflect.Field;
import com.vaadin.v7.ui.Table;

/**
 * @author zcx
 * 定义一个公共的方法，供Table所需的显示调用
 */
public class UtilMethod {
	
	@SuppressWarnings("rawtypes")
	public static void setColumnHeaderForTable(Table table, Class entity) {

		ColumnHeader columnHeader;
		for (Field field : entity.getDeclaredFields()) 
		{
			columnHeader = field.getAnnotation(ColumnHeader.class);
			if (columnHeader != null)
				table.setColumnHeader(field.getName(), columnHeader.name());
		}
	}

}
