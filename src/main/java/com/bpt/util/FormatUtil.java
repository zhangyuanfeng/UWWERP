package com.bpt.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;

public class FormatUtil {

	private static DecimalFormat decimalFormatForLabel = new DecimalFormat(",##0.00#");

	private static DecimalFormat decimalFormatForIndexReport = new DecimalFormat(",##0.0000");
	
	private static DecimalFormat decimalFormatForValue = new DecimalFormat(",##0.000");
	
	private static DecimalFormat decimalFormatForParameter = new DecimalFormat(",##0.0000");

	private static DecimalFormat decimalFormatForNumber = new DecimalFormat("##0.00#");

	public static String formatIndexReportBigDecimal(BigDecimal bigDecimal) {
		if (bigDecimal == null) {
			bigDecimal = new BigDecimal("0");
		}
		return decimalFormatForIndexReport.format(bigDecimal);
	}

	
	public static String formatBigDecimal(BigDecimal bigDecimal) {
		if (bigDecimal == null) {
			bigDecimal = new BigDecimal("0");
		}
		return decimalFormatForLabel.format(bigDecimal);
	}

	public static String formatBigDecimalForValue(BigDecimal bigDecimal) {
		if (bigDecimal == null) {
			bigDecimal = new BigDecimal("0");
		}
		return decimalFormatForValue.format(bigDecimal);
	}

	public static String formatBigDecimalForNumber(BigDecimal bigDecimal) {
		if (bigDecimal == null) {
			bigDecimal = new BigDecimal("0");
		}
		return decimalFormatForNumber.format(bigDecimal);
	}
	
	public static String formatBigDecimalForParameter(BigDecimal bigDecimal) {
		if (bigDecimal == null) {
			bigDecimal = new BigDecimal("0");
		}
		return decimalFormatForParameter.format(bigDecimal);
	}
}
