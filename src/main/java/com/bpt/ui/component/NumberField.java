package com.bpt.ui.component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.bpt.util.NotificationUtil;
import com.vaadin.data.Validator;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.ui.TextField;

@SuppressWarnings("serial")
public class NumberField extends TextField {
	
	/**
	 * 支持:Short, Integer, Float, Double
	 */
	private Class<?> classType = Integer.class;
	/**
	 * 精确位数
	 */
	private int precision = 0;
	/**
	 * 是否四舍五入
	 */
	private boolean isRounding = true;
	
	private Pattern iPattern = Pattern.compile("^[+-]?\\d+(\\.\\d*)?$");
	private Pattern dPpattern = Pattern.compile("^([+-]?\\d*)?\\.\\d+$");

	/**
	 * 默认:Integer,四舍五入
	 */
    public NumberField() {
        clear();

        Validator validator = new RegexpValidator("^[+-]?\\d+", "The Text is a positive integer number.");
		addValidator(validator);
    }
    /**
     *  默认:Integer
     * @param isRounding 是否四舍五入 true:四舍五入
     */
    public NumberField(boolean isRounding) {
        clear();

        this.isRounding = isRounding;
        
        Validator validator = new RegexpValidator("^[+-]?\\d+", "The Text is a positive integer number.");
		addValidator(validator);
    }
    /**
     * 支持:Short, Integer
     * @param classType 数据类型
     * @param isRounding 是否四舍五入 true:四舍五入
     */
    public NumberField(Class<?> classType, boolean isRounding) {
        if (classType != Short.class && classType != Integer.class) {
			setValidationVisible(false);
    		throw new InvalidValueException("This "+classType+" is not supported. Supported types:Short, Integer.");
    	}
        
        this.classType = classType;
        this.isRounding = isRounding;
        
        clear();
        
        Validator validator = new RegexpValidator("^[+-]?\\d+", "The Text is a positive integer number.");
		addValidator(validator);
    }
    /**
     * 默认:四舍五入, 支持:Short, Integer
     * @param classType 数据类型
     */
    public NumberField(Class<?> classType) {
        if (classType != Short.class && classType != Integer.class) {
			setValidationVisible(false);
    		throw new InvalidValueException("This "+classType+" is not supported. Supported types:Short, Integer.");
    	}
        
        this.classType = classType;
        
        clear();
        
        Validator validator = new RegexpValidator("^[+-]?\\d+", "The Text is a positive integer number.");
		addValidator(validator);
    }
    /**
     * 支持:Float, Double
     * @param classType 数据类型
     * @param precision 精确位数
     * @param isRounding 是否四舍五入 true:四舍五入
     */
    public NumberField(Class<?> classType, int precision, boolean isRounding) {
        if (classType != Float.class && classType != Double.class) {
			setValidationVisible(false);
    		throw new InvalidValueException("This "+classType+" is not supported. Supported types:Float, Double.");
    	}

        this.classType = classType;
        this.precision = precision;
        this.isRounding = isRounding;
        
        clear();
        
        Validator validator = new RegexpValidator("^(([+-]?\\d*)?\\.\\d+)|([+-]?\\d+(\\.\\d*)?)$", 
				"The Text is a a floating point number.");
		addValidator(validator);
		
		if (precision > 0) {
			validator = new RegexpValidator("(\\.\\d{0,"+precision+"})?$", 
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
        if (classType != Float.class && classType != Double.class) {
			setValidationVisible(false);
    		throw new InvalidValueException("This "+classType+" is not supported. Supported types:Float, Double.");
    	}

        this.classType = Double.class;
        this.precision = precision;
        this.isRounding = isRounding;
        
        clear();
        
        Validator validator = new RegexpValidator("^(([+-]?\\d*)?\\.\\d+)|([+-]?\\d+(\\.\\d*)?)$", 
				"The Text is a a floating point number.");
		addValidator(validator);
		
		if (precision > 0) {
			validator = new RegexpValidator("(\\.\\d{0,"+precision+"})?$", 
					"The Text has 1-"+precision+" decimal places.");
			addValidator(validator);
		}
    }
    /**
     * 默认:Double, 四舍五入
     * @param precision
     */
    public NumberField(int precision) {
    	clear();
        
        this.classType = Double.class;
        this.precision = precision;
        
        Validator validator = new RegexpValidator("^(([+-]?\\d*)?\\.\\d+)|([+-]?\\d+(\\.\\d*)?)$", 
				"The Text is a a floating point number.");
		addValidator(validator);
		
		if (precision > 0) {
			validator = new RegexpValidator("(\\.\\d{0,"+precision+"})?$", 
					"The Text has 1-"+precision+" decimal places.");
			addValidator(validator);
		}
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
    			
    			if (arr.length > 1) {
    				int precision = arr[1].length();
    				
    				BigDecimal dBigDecimal = new BigDecimal("0." + arr[1]).setScale(precision, BigDecimal.ROUND_DOWN);
        			
        			pattern = precision > 0 ? ("0." + getPattern(precision)) : "";
        			DecimalFormat dDecimalFormat = new DecimalFormat(pattern);
        			
        			String decimal = dDecimalFormat.format(dBigDecimal.doubleValue());
        			
        			newValue += decimal.split("\\.")[1];
    			}
    			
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
    		try {
				validate();
			} catch (InvalidValueException invalidValueException) {
				setValidationVisible(true);
				NotificationUtil.show(invalidValueException.getMessage());
				
				return;
			}
    	}
    	
    	super.changeVariables(source, variables);
    }
    
    public void setNumberValue(String newValue, boolean hasSeparate) {
    	newValue = formatForSet(newValue, hasSeparate);
    	
        super.setValue(newValue);
    }
    
    public void setNumberValue(String newValue) {
    	super.setValue(newValue == null ? null : newValue.toString());
    }

    public void setNumberValue(Short newValue) {
    	super.setValue(newValue == null ? null : newValue.toString());
    }
    
    public void setNumberValue(Integer newValue) {
    	super.setValue(newValue == null ? null : newValue.toString());
    }
    
    public void setNumberValue(Float newValue) {
    	super.setValue(newValue == null ? null : newValue.toString(), true);
    }
    
    public void setNumberValue(Double newValue) {
    	super.setValue(newValue == null ? null : newValue.toString(), true);
    }
    
    public Short getShortValue() {
    	BigDecimal num = formatForGet(getValue());
    	
    	return num.shortValue();
    }
    
    public Integer getIntegerValue() {
    	BigDecimal num = formatForGet(getValue());
    	
    	return num.intValue();
    }
    
    public Float getFloatValue() {
    	BigDecimal num = formatForGet(getValue());
    	
    	return num.floatValue();
    }
    
    public Double getDoubleValue() {
    	BigDecimal num = formatForGet(getValue());
    	
    	return num.doubleValue();
    }
}
