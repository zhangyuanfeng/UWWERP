package com.bpt.ui.component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import com.vaadin.v7.data.util.converter.Converter;

@SuppressWarnings({ "deprecation", "serial" })
public class StringDateConverter implements Converter<String, Date> {
	private SimpleDateFormat formater;

	public StringDateConverter(String pattern) {
		// 默认格式
		if (pattern == null || pattern.equals(""))
			pattern = getDefaultPattern();
		formater = new SimpleDateFormat(pattern);
	}

	@Override
	public Date convertToModel(String value, Class<? extends Date> targetType, Locale locale)
			throws com.vaadin.v7.data.util.converter.Converter.ConversionException {
		return new Date(value);
	}

	@Override
	public String convertToPresentation(Date value, Class<? extends String> targetType, Locale locale)
			throws com.vaadin.v7.data.util.converter.Converter.ConversionException {
		if (value == null)
			return "";
		return formater.format(value);
	}

	@Override
	public Class<Date> getModelType() {
		return Date.class;
	}

	@Override
	public Class<String> getPresentationType() {
		return String.class;
	}

	public static String getDefaultPattern() {
		return "yyyy-MM-dd";
	}

	public SimpleDateFormat getFormater() {
		return formater;
	}

	public void setFormater(SimpleDateFormat formater) {
		this.formater = formater;
	}
	
	

}
