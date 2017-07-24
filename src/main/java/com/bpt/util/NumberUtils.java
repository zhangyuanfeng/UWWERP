package com.bpt.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.regex.Pattern;

public abstract class NumberUtils {
	public NumberUtils() {
	}

	public static int parseInt(Integer i) {
		int value;
		try {
			if (i == null) {
				value = 0;
			} else {
				value = i;
			}
		} catch (Exception e) {
			value = 0;
		}
		return value;
	}

	public static int parseInt(Object s) {
		if (s == null)
			return 0;
		
		return parseInt(s + "");
	}

	public static int parseInt(String s) {
		int value;
		try {
			value = s == null ? 0 : Integer.parseInt(s.trim());
		} catch (Exception e) {
			value = 0;
		}
		return value;
	}

	public static long parseLong(Object s) {
		if (s == null)
			return 0;
		
		return parseInt(s + "");
	}

	public static long parseLong(String s) {
		long value;
		try {
			value = s == null ? 0 : Long.parseLong(s.trim());
		} catch (Exception e) {
			value = 0L;
		}
		return value;
	}

	public static float parseFloat(String s) {
		float value;
		try {
			value = s == null ? 0F : Float.parseFloat(s.trim());
		} catch (Exception e) {
			value = 0.0F;
		}
		return value;
	}

	public static double parseDouble(String s) {
		double value;
		try {
			value = s == null ? 0D : Double.parseDouble(s.trim());
		} catch (Exception e) {
			value = 0.0D;
		}
		return value;
	}

	public static boolean isIntegerNumber(String str) {
		if (StringUtils.isTrimEmpty(str)) {
			return false;
		}

		str = str.trim();

		Pattern pattern = Pattern.compile("-?[0-9]+");

		return pattern.matcher(str).matches();
	}

	public static boolean isFloatNumber(String str) {
		if (StringUtils.isTrimEmpty(str)) {
			return false;
		}

		str = str.trim();

		Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");

		return pattern.matcher(str).matches();
	}

	/**
	 * Double转成String
	 */
	public static String doubleToString(Double dou) {
		if (dou == null) {
			return "";
		}
		
		String str = dou.toString();
		return str.trim();
	}
	
	/**
	 * Double转成String
	 */
	public static String bigDecimalToString(BigDecimal dou) {
		if (dou == null) {
			return "";
		}
		
		String str = dou.toString();
		return str.trim();
	}
	
	/**
	 * Number转成String
	 * @param num
	 * @return
	 */
	public static String numberToString(Number num) {
		if (num == null) {
			return "";
		}
		
		return numberToString(num, false);
	}

	/**
	 * Double转成String
	 * @param num
	 * @param setSeparate 千分号设置 true:设置
	 * @return
	 */
	public static String numberToString(Number num, boolean setSeparate) {
		if (num == null) {
			return "";
		}
		
		DecimalFormat decimalFormat = getDecimalFormat(num, setSeparate);
		
		return decimalFormat.format(num);
	}
	
	/**
	 * getDecimalFormat
	 * @param classType
	 * @param newValue
	 * @param setSeparate
	 * @return
	 */
	public static DecimalFormat getDecimalFormat(Number num, boolean setSeparate) {
		DecimalFormat decimalFormat = new DecimalFormat("#");

		if (num == null ) {
			return decimalFormat;
		}
		
		Class<?> classType = Double.class;
		BigDecimal dou = new BigDecimal(0);
		
		if (num instanceof Short) {
			classType = Short.class;
			dou = new BigDecimal(num.shortValue());
		}
		else if (num instanceof Integer) {
			classType = Integer.class;
			dou = new BigDecimal(num.intValue());
		}
		else if (num instanceof Long) {
			classType = Long.class;
			dou = new BigDecimal(num.longValue());
		}
		else if (num instanceof Float) {
			classType = Float.class;
			dou = new BigDecimal(num.floatValue());
		}
		else if (num instanceof Double) {
			classType = Double.class;
			dou = new BigDecimal(num.doubleValue());
		} else {
			return decimalFormat;
		}

		int precision = getPrecision(num);
		
		String[] arr = dou.setScale(precision, BigDecimal.ROUND_HALF_UP).toString().split("\\.");
		String iPattern = getPattern(arr[0].length(), setSeparate);

		if (classType == Short.class || classType == Integer.class || classType == Long.class) {
			decimalFormat = new DecimalFormat(iPattern);

			return decimalFormat;
		}

		if (classType == Float.class || classType == Double.class) {
			String dPattern = getPattern(precision, false);
			decimalFormat = new DecimalFormat(iPattern + "." + dPattern);

			return decimalFormat;
		}

		return decimalFormat;
	}
    
	private static String getPattern(int length, boolean setSeparate) {
        StringBuffer sb = new StringBuffer("#");
        
        // 设置千分号
        if (setSeparate) {
            if (length > 3) {
                int count = length/3 + (length % 3 == 0 ? 0 : 1);
                
                for (int i = 0; i < (count - 1); i ++) {
                    sb.append("###,");
                }
                
                sb.append("###");
            }
        } else {
            for (int i = 0; i < length; i ++) {
                sb.append("#");
            }
        }
        
        return sb.toString();
    }
	
	/**
	 * 获取有效小数位数
	 * @param num
	 * @return
	 */
	public static int getPrecision(Number num) {
		if (num instanceof Short) {
			return 0;
		}
		else if (num instanceof Integer) {
			return 0;
		}
		else if (num instanceof Long) {
			return 0;
		}
		else if (num instanceof Float) {
			float f = num.floatValue();
			BigDecimal i = new BigDecimal(f).setScale(0, BigDecimal.ROUND_DOWN);
			int n = 0;
			while (f != i.floatValue()) {
				f = f * 10;
				i = new BigDecimal(f).setScale(0, BigDecimal.ROUND_DOWN);
				
				n ++;
			}
			
			return n;
		}
		else if (num instanceof Double) {
			double d = num.doubleValue();
			BigDecimal i = new BigDecimal(d).setScale(0, BigDecimal.ROUND_DOWN);
			int n = 0;
			while (d != i.doubleValue()) {
				d = d * 10;
				i = new BigDecimal(d).setScale(0, BigDecimal.ROUND_DOWN);
				
				n ++;
			}
			
			return n;
		} else {
			return 0;
		}
	}
	
	/**
	 * String转成BigDecimal
	 * @param num
	 * @return
	 */
	public static BigDecimal toBigDecimal(String num) {
		if (num == null || num.equals("")) {
			return new BigDecimal(0);
		}
		
    	if (Pattern.matches("^\\s+$", num)) {
    		return new BigDecimal(0);
		}
		
		Pattern iPattern = Pattern.compile("^[+-]?\\d+(\\.\\d*)?$");
		Pattern dPpattern = Pattern.compile("^([+-]?\\d*)?\\.\\d+$");
		
		if (iPattern.matcher(num).matches() 
				|| dPpattern.matcher(num).matches()) {
			return new BigDecimal(num);
		}
		
		return new BigDecimal(0);
	}
	
	/**
	 * BigDecimal转成String
	 * @param num
	 * @return
	 */
	public static String toString(BigDecimal num) {
		if (num == null) {
			return "";
		}
		
		return num.toString();
	}

	/**
	 * BigDecimal转成String
	 * @param num
	 * @param setSeparate 千分号设置 true:设置
	 * @return
	 */
	public static String toString(BigDecimal num, boolean setSeparate) {
		if (num == null) {
			return "";
		}
		
		DecimalFormat decimalFormat = getDecimalFormat(num, -1, setSeparate);
		
		return decimalFormat.format(num.doubleValue());
	}
	
	/**
	 * BigDecimal转成String
	 * @param num
	 * @param scale 小数位数
	 * @param setSeparate 千分号设置 true:设置
	 * @return
	 */
	public static String toString(BigDecimal num, int scale, boolean setSeparate) {
		if (num == null) {
			return "";
		}
		
		DecimalFormat decimalFormat = getDecimalFormat(num, scale, setSeparate);
		
		return decimalFormat.format(num.doubleValue());
	}
	
	/**
	 * getDecimalFormat
	 * @param num
	 * @param scale 小数位数
	 * @param setSeparate 千分号设置 true:设置
	 * @return
	 */
	public static DecimalFormat getDecimalFormat(BigDecimal num, int scale, boolean setSeparate) {
		DecimalFormat decimalFormat = new DecimalFormat("#");

		if (num == null ) {
			return decimalFormat;
		}
		
		int precision = num.precision();
		
		String[] arr = num.toString().split("\\.");
		String iPattern = getPattern(arr[0].length(), setSeparate);

		if (precision <= 0) {
			decimalFormat = new DecimalFormat(iPattern);

			return decimalFormat;
		} else{
			if (scale != -1) {
				precision = scale;
			}
			
			String dPattern = getPattern(precision, false);
			decimalFormat = new DecimalFormat(iPattern + "." + dPattern);

			return decimalFormat;
		}
	}
}
