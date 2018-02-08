package com.bpt.util;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.regex.Matcher;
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
		if(num.getClass()==BigDecimal.class){
			return num.toString();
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
	 * Double转成String
	 * @param num
	 * @param setSeparate 千分号设置 true:设置
	 * @return
	 */
	public static String numberToMoneryString(Number num, boolean setSeparate) {
		if (num == null) {
			return "";
		}
		
		DecimalFormat decimalFormat = getMoneyDecimalFormat(num, setSeparate);
		
		return decimalFormat.format(num);
	}
	
	public static DecimalFormat getMoneyDecimalFormat(Number num, boolean setSeparate) {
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
		} else if (num instanceof BigDecimal) {
			classType = BigDecimal.class;
			dou = (BigDecimal) num;
		}
		else {
			return decimalFormat;
		}

		String[] arr = dou.setScale(2, BigDecimal.ROUND_HALF_UP).toString().split("\\.");
		String iPattern = getPattern(arr[0].length(), setSeparate);

		if (classType == Short.class || classType == Integer.class || classType == Long.class) {
			decimalFormat = new DecimalFormat(iPattern);

			return decimalFormat;
		}

		if (classType == Float.class || classType == Double.class) {
			String dPattern = "00";
			decimalFormat = new DecimalFormat(iPattern + "." + dPattern);

			return decimalFormat;
		}
		
		if(classType == BigDecimal.class){
			String dPattern = "00";
			decimalFormat = new DecimalFormat(iPattern + "." + dPattern);
			return decimalFormat;
		}

		return decimalFormat;
	}
	
	public static String numberToString(Number num, boolean setSeparate,Integer precision) {
		if (num == null) {
			return "";
		}
		
		if(precision == null){
			precision = 0;
		}
		
		DecimalFormat decimalFormat = getDecimalFormat(num, setSeparate,precision);
		
		return decimalFormat.format(num);
	}
	
	public static DecimalFormat getDecimalFormat(Number num, boolean setSeparate,Integer precision ) {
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
		} else if (num instanceof BigDecimal) {
			classType = BigDecimal.class;
			dou = (BigDecimal) num;
		}
		else {
			return decimalFormat;
		}

		String[] arr = dou.setScale(precision, BigDecimal.ROUND_HALF_UP).toString().split("\\.");
		String iPattern = getPattern(arr[0].length(), setSeparate);

		if (classType == Short.class || classType == Integer.class || classType == Long.class) {
			decimalFormat = new DecimalFormat(iPattern);

			return decimalFormat;
		}

		if (classType == Float.class || classType == Double.class) {
			String dPattern = getDPattern(precision, false);
			decimalFormat = new DecimalFormat(iPattern + "." + dPattern);

			return decimalFormat;
		}
		
		if(classType == BigDecimal.class){
			String dPattern = getDPattern(precision, false);
			decimalFormat = new DecimalFormat(iPattern);
			if (precision > 0)
				decimalFormat = new DecimalFormat(iPattern + "." + dPattern);
			return decimalFormat;
		}

		return decimalFormat;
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
		} else if (num instanceof BigDecimal) {
			classType = BigDecimal.class;
			dou = (BigDecimal) num;
		}
		else {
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
			String dPattern = getDPattern(precision, false);
			decimalFormat = new DecimalFormat(iPattern + "." + dPattern);

			return decimalFormat;
		}
		
		if(classType == BigDecimal.class){
			String dPattern = getDPattern(precision, false);
			decimalFormat = new DecimalFormat(iPattern);
			if (precision > 0)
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
                
                sb.append("##0");
            }else{
            	sb.append("#0");
            }
        } else {
            for (int i = 0; i < length; i ++) {
                sb.append("#");
            }
            
            sb.append("0");
        }
        
        return sb.toString();
    }
	
	private static String getDPattern(int length, boolean setSeparate) {
        StringBuffer sb = new StringBuffer("");
        
        for (int i = 0; i < length; i ++) {
            sb.append("0");
        }
        
        return sb.toString();
    }
	
    private static String getZero(int scale) {
    	if (scale == 0)
    		return "";
    	
    	StringBuffer sb = new StringBuffer();
    	
    	for (int i = 0; i < scale; i ++) {
    		sb.append("0");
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
		} else if (num instanceof BigDecimal){
			double d = num.doubleValue();
			BigDecimal i = new BigDecimal(d).setScale(0, BigDecimal.ROUND_DOWN);
			int n = 0;
			while (d != i.doubleValue()) {
				d = d * 10;
				i = new BigDecimal(d).setScale(0, BigDecimal.ROUND_DOWN);
				
				n ++;
			}
			
			return n;
		}
		else {
			return 0;
		}
	}
	
	/**
	 * String转成BigDecimal
	 * @param num
	 * @return
	 */
	public static BigDecimal toBigDecimal(String num) {
		if (num == null || num.trim().equals("")) {
			return new BigDecimal(0);
		}
		
		num = num.trim();
		
		Pattern pattern = Pattern.compile("^[+-]?(\\d+([,，]|\\s+))*\\d+(\\s+)?(\\.\\d*)?$");
		if (pattern.matcher(num).matches()) {
			// 过滤多个空格 多个转换一个
         	Pattern spacePattern = Pattern.compile("\\s+");
     		Matcher spaceMatcher = spacePattern.matcher(num);

     		num = spaceMatcher.replaceAll(" ");
     		
     		// 过滤空格
     		spacePattern = Pattern.compile("\\s\\.");
     		spaceMatcher = spacePattern.matcher(num);

     		num = spaceMatcher.replaceAll(".");
			// 过滤分隔符
     		spacePattern = Pattern.compile("[,，\\s]");
     		spaceMatcher = spacePattern.matcher(num);

			num = spaceMatcher.replaceAll("");
		}
		
    	if (Pattern.matches("^\\s+$", num)) {
    		return new BigDecimal(0);
		}
		
		Pattern iPattern = Pattern.compile("^[+-]?\\d+(\\.\\d*)?$");
		Pattern dPpattern = Pattern.compile("^[+-]?(\\d+)?\\.\\d+$");
		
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
			return "0";
		}
		
		return num.toString();
	}
	
	/**
	 * BigDecimal转成String
	 * @param num
	 * @param pattern 模式字符串,以[#]开头.分隔符支持:, 空格
	 * @return
	 */
	public static String toString(BigDecimal num, String patternStr) {
		if (patternStr == null || patternStr.equals("")) {
			return num.toString();
		}
		
		// 整理模式字符串
		patternStr = formatPatternStr(patternStr);
		
		DecimalFormat decimalFormat = new DecimalFormat(patternStr);
		
		if (num == null) {
			return decimalFormat.format(0);
		}
		
		return decimalFormat.format(num);
	}

	/**
	 * BigDecimal转成String
	 * @param num
	 * @param setSeparate 千分号设置 true:设置
	 * @return
	 */
	public static String toString(BigDecimal num, boolean setSeparate) {
		return toString(num, -99, setSeparate);
	}
	
	/**
	 * BigDecimal转成String
	 * @param num
	 * @param scale 小数位数
	 * @return
	 */
	public static String toString(BigDecimal num, int scale) {
		return toString(num, scale, false);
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
			if (scale != -99) {
				String dPattern = getZero(scale);
				
				return "0." + dPattern;
			}
			
			return "0";
		}
		
		DecimalFormat decimalFormat = getDecimalFormat(num, scale, setSeparate);
		
		return decimalFormat.format(num);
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
		
		int precision = num.scale();
		
		String[] arr = num.toString().split("\\.");
		String iPattern = getPattern(arr[0].length(), setSeparate);

		if (precision == 0 && scale == -99) {
			decimalFormat = new DecimalFormat(iPattern);

			return decimalFormat;
		} else{
			if (scale != -99) {
				precision = scale;
			}
			
			String dPattern = getZero(precision);
			decimalFormat = new DecimalFormat(iPattern + "." + dPattern);

			return decimalFormat;
		}
	}
	
	/**
	 * 格式化分隔符
	 * @param patternValue
	 * @return
	 */
	private static String formatSeparate(String patternValue, String separate) {
		if (patternValue == null || patternValue.equals("")) {
			return "";
		}
		
		// 多个转换一个空格
    	Pattern spacePattern = Pattern.compile("\\s+");
		Matcher spaceMatcher = spacePattern.matcher(patternValue);

		patternValue = spaceMatcher.replaceAll(" ");
		
		// 过滤空格
 		spacePattern = Pattern.compile("\\s\\.");
 		spaceMatcher = spacePattern.matcher(patternValue);

 		patternValue = spaceMatcher.replaceAll(".");
		
		Pattern pattern = Pattern.compile("^([#0]+[,，\\s])*[#0]+(\\.0*#*)?$");
		if (pattern.matcher(patternValue).matches()) {
			// 过滤分隔符
    		Pattern separatePattern = Pattern.compile("[,，\\s]");
			Matcher separateMatcher = separatePattern.matcher(patternValue);

			patternValue = separateMatcher.replaceAll(separate);
		}

    	return patternValue;
    }
	/**
	 * 过滤模式字符串 格式：^#+0*(\\.0*#*)?$
	 * @param patternStr
	 * @return
	 */
	private static String filterPatternStr(String patternStr) {
		if (patternStr == null || patternStr.equals("")) {
			return "#";
		}
		
		patternStr = formatSeparate(patternStr, "");
		// 验证 模式字符串,以[#]开头
		Pattern pattern = Pattern.compile("^#+0*(\\.0*#*)?$");
		if (!pattern.matcher(patternStr).matches()) {
			String[] arr = patternStr.split("\\.");
			
			Pattern rPattern = Pattern.compile("[^#]");
			
			String iPatternStr = arr[0];
			
			Pattern iPattern = Pattern.compile("^#+0*$");
			if (!iPattern.matcher(iPatternStr).matches()) {
				iPatternStr = rPattern.matcher(iPatternStr).replaceAll("#");
    		}
	    	
	    	if (arr.length > 1) {
	    		String dPatternStr = arr[1];
	    		
	    		Pattern dPattern = Pattern.compile("^0*#+$");
	    		if (dPattern.matcher(dPatternStr).matches()) {
	    			return iPatternStr + "." + dPatternStr;
	    		} else {
	    			dPatternStr = rPattern.matcher(dPatternStr).replaceAll("#");
	    			
	    			return iPatternStr + "." + dPatternStr;
	    		}
	    	}
	    	
	    	return iPatternStr;
		}
		
    	return patternStr;
    }
	/**
	 * 整理模式字符串
	 * @param patternStr
	 * @return
	 */
	private static String formatPatternStr(String patternStr) {
		if (patternStr == null || patternStr.equals("")) {
			return "#";
		}
		
		patternStr = filterPatternStr(patternStr);
		char[] charP = patternStr.toCharArray();
		
		String patternTmp = formatSeparate(patternStr, ",");
		char[] charT = patternTmp.toCharArray();
		
		StringBuffer pattern = new StringBuffer();
		int count = 0;
		for (char c : charT) {
			if (count < charP.length) {
				String s = String.valueOf(c);
				if (s.equals(",")) {
					pattern.append(c);
				} else {
					pattern.append(charP[count]);
					
					count ++;
				}
			} else {
				break;
			}
		}
		
		return pattern.toString();
	}
	
	 public static BigDecimal sqrt(BigDecimal x, int scale) {
	        //计算精度
	        MathContext mc = new MathContext(scale, RoundingMode.HALF_UP);
	        BigDecimal finalnum = new BigDecimal(Math.sqrt(x.doubleValue()) ,mc);
	        return finalnum;
	 }

}
