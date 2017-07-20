package com.bpt.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;

public class FormatUtil {

	private static DecimalFormat decimalFormat = new DecimalFormat(",##0.00");


	public static String formatBigDecimal(BigDecimal bigDecimal) {
		return decimalFormat.format(bigDecimal);
	}
}
