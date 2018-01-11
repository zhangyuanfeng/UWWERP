package com.bpt.ui.component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Locale;

import com.vaadin.v7.data.util.converter.Converter;

@SuppressWarnings({ "deprecation", "serial" })
public class StringBigDecimalConverter implements Converter<String, BigDecimal> {

	private DecimalFormat formater;

	public StringBigDecimalConverter(String pattern) {
		// 默认格式
		if (pattern == null || pattern.equals(""))
			pattern = getDefaultPattern();
		formater = new DecimalFormat(pattern);
	}

	@Override
	public BigDecimal convertToModel(String value, Class<? extends BigDecimal> targetType, Locale locale)
			throws com.vaadin.v7.data.util.converter.Converter.ConversionException {
		return new BigDecimal(value);
	}

	@Override
	public String convertToPresentation(BigDecimal value, Class<? extends String> targetType, Locale locale)
			throws com.vaadin.v7.data.util.converter.Converter.ConversionException {
		if (value == null)
			return "";
		return formater.format(value);
	}

	@Override
	public Class<BigDecimal> getModelType() {
		return BigDecimal.class;
	}

	@Override
	public Class<String> getPresentationType() {
		return String.class;
	}

	public static String getDefaultPattern() {
		return "#,##0.00###";
	}

}
