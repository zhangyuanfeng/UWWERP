package com.bpt.ui.component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.bpt.util.NotificationUtil;
import com.vaadin.v7.data.Validator;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.TextField;

@SuppressWarnings("serial")
public class NumberField extends TextField {
	
	/**
	 * 支持:Short, Integer, Float, Double
	 */
	private Class<?> classType = Double.class;
	/**
	 * 精确位数
	 */
	private int precision = 2;
	/**
	 * 是否四舍五入 true:四舍五入
	 */
	private boolean isRounding = true;
	
	private Pattern iPattern = Pattern.compile("^[+-]?\\d+(\\.\\d*)?$");
	private Pattern dPpattern = Pattern.compile("^([+-]?\\d*)?\\.\\d+$");

	/**
	 * 默认:Double, 精确位数:2, 四舍五入
	 */
    public NumberField() {
    	this(Double.class, 2, true);
    }
    /**
     * 支持:Short, Integer
     * @param classType 数据类型
     * @param isRounding 是否四舍五入 true:四舍五入
     */
    public NumberField(Class<?> classType, boolean isRounding) {
    	super();
    	
        if (classType != Short.class && classType != Integer.class) {
        	classType = Integer.class;
    	}
        
        this.classType = classType;
        this.isRounding = isRounding;
        precision = 2;
        
        Validator validator = new RegexpValidator("^[+-]?\\d+$", "The Text is a positive integer number.");
		addValidator(validator);
    }
    /**
     *  默认:Integer
     * @param isRounding 是否四舍五入 true:四舍五入
     */
    public NumberField(boolean isRounding) {
       this(Integer.class, isRounding);
    }
    /**
     * 默认:四舍五入, 支持:Short, Integer
     * @param classType 数据类型
     */
    public NumberField(Class<?> classType) {
    	this(classType, true);
    }
    /**
     * 支持:Float, Double
     * @param classType 数据类型
     * @param precision 精确位数
     * @param isRounding 是否四舍五入 true:四舍五入
     */
    public NumberField(Class<?> classType, int precision, boolean isRounding) {
    	super();
    	
        if (classType != Float.class && classType != Double.class) {
        	classType = Double.class;
    	}

        this.classType = classType;
        this.precision = precision;
        this.isRounding = isRounding;
        
        clear();
        
        Validator validator = new RegexpValidator("^(([+-]?\\d*)?\\.\\d+)|([+-]?\\d+(\\.\\d*)?)$", 
				"The Text is a a floating point number.");
		addValidator(validator);
		
		if (precision > 0) {
			validator = new RegexpValidator("^([+1]?[\\d]+(\\.\\d{0,"+precision+"})?)|(\\.\\d{0,"+precision+"})$", 
					"The Text has 1-"+precision+" decimal places.");
			addValidator(validator);
		}
    }
    /**
     * 默认:Double
     * @param precision 精确位数
     * @param isRounding 是否四舍五入 true:四舍五入
     */
    public NumberField(int precision, boolean isRounding) {
        this(Double.class, precision, isRounding);
    }
    /**
     * 默认:Double, 四舍五入
     * @param precision
     */
    public NumberField(int precision) {
    	this(Double.class, precision, true);
    }
    
    /**
     * 格式化
     * @param newValue
     * @return
     */
    private String formatForSet(String newValue) {
    	if (newValue == null || newValue.equals("")) {
    		 return "";
    	}
    	
    	if (Pattern.matches("^\\s+$", newValue)) {
    		return "";
		}
    	
    	if (classType == Short.class || classType == Integer.class
    			|| classType == Float.class || classType == Double.class) {
    		if (iPattern.matcher(newValue).matches() 
    				|| dPpattern.matcher(newValue).matches()) {
    			String[] arr = newValue.split("\\.");
    			
    			BigDecimal iBigDecimal = new BigDecimal(newValue).setScale(0, BigDecimal.ROUND_DOWN);
    			
    			String pattern = getPattern(arr[0].length());
    			DecimalFormat iDecimalFormat = new DecimalFormat(pattern);
    			
    			newValue = iDecimalFormat.format(iBigDecimal.intValue());
    			
    			int count = 0;
    			if (classType == Float.class || classType == Double.class) {
    				count = precision;
    			}
    			
    			BigDecimal dBigDecimal = new BigDecimal(0);
    			if (arr.length > 1) {
    				if (count < arr[1].length()) {
    					count = arr[1].length();
    				}
    				
    				int p = arr[1].length();
    				dBigDecimal = new BigDecimal("0." + arr[1]).setScale(p, BigDecimal.ROUND_DOWN);
    			}
    			
    			pattern = count > 0 ? ("0.0" + getPattern(count - 1)) : "";
    			DecimalFormat dDecimalFormat = new DecimalFormat(pattern);
    			
    			String decimal = dDecimalFormat.format(dBigDecimal.doubleValue());
    			
    			newValue += "." + decimal.split("\\.")[1];
    			
    			return newValue;
    		} else {
    			setValidationVisible(false);
    			NotificationUtil.show("The Text is a positive integer number.");
    			
    			return newValue;
    		}
    	} else {
    		setValidationVisible(false);
			NotificationUtil.show("This "+classType+" is not supported. Supported types:Short, Integer, Float, Double.");
			
			return newValue;
		}
    }
    
    private String getPattern(int length) {
    	StringBuffer sb = new StringBuffer("#");
    	
    	for (int i = 0; i < length; i ++) {
    		sb.append("#");
    	}
    	
    	return sb.toString();
    }
    
    /**
	 * 获取有效小数位数
	 * @param num
	 * @return
	 */
	private int getPrecision(Number num) {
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
    * 格式化
    * @param newValue
    * @param hasSeparate 整数部分是否含有分隔符,分隔符：,，空格
    * @return
    */
    private String formatForSet(String newValue, boolean hasSeparate) {
    	if (newValue == null || newValue.equals("")) {
    		 return "";
    	}
    	
    	if (Pattern.matches("^\\s+$", newValue)) {
    		return "";
		}
    	
    	// 过滤首尾空格
    	newValue = newValue.trim();
    	
		// 含有分隔符
    	if (hasSeparate) {
    		// 多个转换一个空格
        	Pattern spacePattern = Pattern.compile("\\s+");
    		Matcher spaceMatcher = spacePattern.matcher(newValue);

    		newValue = spaceMatcher.replaceAll(" ");
			
    		Pattern pattern = Pattern.compile("^[+-]?(\\d+[,，\\s]?)*\\d+(\\s+?)(\\.\\d*)?$");
    		if (pattern.matcher(newValue).matches()) {
    			// 过滤分隔符
        		Pattern separatePattern = Pattern.compile("[,，\\s]");
    			Matcher separateMatcher = separatePattern.matcher(newValue);

    			newValue = separateMatcher.replaceAll("");
    		} else {
    			setValidationVisible(false);
    			NotificationUtil.show("The Text format is not supported.");
				
				return newValue;
    		}
    	}
    	
    	return formatForSet(newValue);
    }

    /**
     * 格式化
     * @param newValue
     */
    public BigDecimal formatForGet(String newValue) {
    	BigDecimal num = new BigDecimal(0);
    	
    	if (newValue == null || newValue.equals("")) {
    		 return num;
    	}
    	
    	if (Pattern.matches("^\\s+$", newValue)) {
    		return num;
		}
    	
    	if (iPattern.matcher(newValue).matches() 
				|| dPpattern.matcher(newValue).matches()) {
    		num = new BigDecimal(newValue);
    		
    		if (classType == Short.class || classType == Integer.class) {
    			// 四舍五入
    			if (isRounding) {
    				num = num.setScale(0, BigDecimal.ROUND_HALF_UP);
    			} else {
    				num = num.setScale(0, BigDecimal.ROUND_DOWN);
    			}
    			
    			return num;
        	} else if (classType == Float.class || classType == Double.class) {
        		// 四舍五入
    			if (isRounding) {
    				num = num.setScale(precision, BigDecimal.ROUND_HALF_UP);
    			} else {
    				num = num.setScale(precision, BigDecimal.ROUND_DOWN);
    			}
    			
    			return num;
        	} else {
        		return new BigDecimal(0);
        	}
    	} else {
    		return new BigDecimal(0);
    	}
    }
    
    @Override
    public void setValue(String newValue) throws ReadOnlyException {
    	newValue = formatForSet(newValue);
    	
        super.setValue(newValue);
    }
    
    @Override
    public void changeVariables(Object source, Map<String, Object> variables) {
    	if (variables.containsKey("text") && !isReadOnly()) {
    		variables.put("text", formatForSet((String) variables.get("text")));
    	}
    	
    	super.changeVariables(source, variables);
    	
    	if (variables.containsKey("text") && !isReadOnly()) {
    		try {
				validate();
			} catch (InvalidValueException invalidValueException) {
				setValidationVisible(true);
				NotificationUtil.show(invalidValueException.getMessage());
				
				return;
			}
    		
    		variables.put("text", formatForSet((String) variables.get("text")));
    	}
    }
    
    public void setNumberValue(String newValue, boolean hasSeparate) {
    	newValue = formatForSet(newValue, hasSeparate);
    	
        super.setValue(newValue);
    }
    
    public void setNumberValue(String newValue) {
    	super.setValue(newValue == null ? null : newValue.toString());
    }
    
    public void setNumberValue(Number num) {
    	if (num == null)
    		setValue(null);
    	
    	int scale = getPrecision(num);
    	BigDecimal dou = new BigDecimal(0);
    	
    	if (num instanceof Short) {
			dou = new BigDecimal(num.shortValue());
		}
		else if (num instanceof Integer) {
			dou = new BigDecimal(num.intValue());
		}
		else if (num instanceof Long) {
			dou = new BigDecimal(num.longValue());
		}
		else if (num instanceof Float) {
			dou = new BigDecimal(num.floatValue());
		}
		else if (num instanceof Double) {
			dou = new BigDecimal(num.doubleValue());
		}
    		
    	setValue(dou.setScale(scale, BigDecimal.ROUND_HALF_UP).toString());
    }
    
    public Short getShortValue() {
    	BigDecimal num = formatForGet(formatSeparate(getValue()));
    	
    	int roundingMode = BigDecimal.ROUND_DOWN;
    	if (isRounding)
    		roundingMode = BigDecimal.ROUND_HALF_UP;
    	
    	return num.setScale(0, roundingMode).shortValue();
    }
    
    public Integer getIntegerValue() {
    	BigDecimal num = formatForGet(formatSeparate(getValue()));
    	
    	int roundingMode = BigDecimal.ROUND_DOWN;
    	if (isRounding)
    		roundingMode = BigDecimal.ROUND_HALF_UP;
    	
    	return num.setScale(0, roundingMode).intValue();
    }
    
    public Float getFloatValue() {
    	BigDecimal num = formatForGet(formatSeparate(getValue()));
    	
    	int roundingMode = BigDecimal.ROUND_DOWN;
    	if (isRounding)
    		roundingMode = BigDecimal.ROUND_HALF_UP;
    	
    	return num.setScale(precision, roundingMode).floatValue();
    }
    
    public Double getDoubleValue() {
    	BigDecimal num = formatForGet(formatSeparate(getValue()));
    	
    	int roundingMode = BigDecimal.ROUND_DOWN;
    	if (isRounding)
    		roundingMode = BigDecimal.ROUND_HALF_UP;
    	
    	return num.setScale(precision, roundingMode).doubleValue();
    }
    
    private String formatSeparate(String newValue) {
    	// 过滤多空格， 多个转换一
		Pattern spacePattern = Pattern.compile("\\s+");
		Matcher spaceMatcher = spacePattern.matcher(newValue);

		newValue = spaceMatcher.replaceAll(" ").trim();
		
		// 过滤空格
		spacePattern = Pattern.compile("\\s\\.");
		spaceMatcher = spacePattern.matcher(newValue);
		
		newValue = spaceMatcher.replaceAll(".");
		
		Pattern pattern = Pattern.compile("^[+-]?(\\d+[,，\\s]?)*\\d+(\\.\\d*)?$");
		if (pattern.matcher(newValue).matches()) {
			// 过滤分隔符
    		Pattern separatePattern = Pattern.compile("[,，\\s]");
			Matcher separateMatcher = separatePattern.matcher(newValue);

			newValue = separateMatcher.replaceAll("");
		}

    	return newValue;
    }
}
