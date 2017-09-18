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
public class BigDecimalField extends TextField {
	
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
	 * 默认:精确位数:2, 四舍五入
	 */
    public BigDecimalField() {
    	this(-99, true);
    }
    
    /**
     * 默认:四舍五入
     * @param precision 精确位数
     */
    public BigDecimalField(int precision) {
    	this(precision, true);
    }
    
    /**
     * BigDecimalField
     * @param precision 精确位数
     * @param isRounding 是否四舍五入 true:四舍五入
     */
    public BigDecimalField(int precision, boolean isRounding) {
    	super();
    	
        this.precision = precision;
        this.isRounding = isRounding;
        
        clear();
        
        Validator validator = new RegexpValidator("^(([+-]?\\d*)?\\.\\d+)|([+-]?\\d+(\\.\\d*)?)$", 
				"The Text is not a number.");
		addValidator(validator);
		
		if (precision > 0) {
			validator = new RegexpValidator("^([+1]?[\\d]+(\\.\\d{0,"+precision+"})?)|(\\.\\d{0,"+precision+"})$", 
					"The number has 1-"+precision+" decimal places.");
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

		if (iPattern.matcher(newValue).matches() 
				|| dPpattern.matcher(newValue).matches()) {
			
			BigDecimal num = new BigDecimal(newValue);
			
			String[] arr = num.toString().split("\\.");
			
			// 格式化 整数部分
			String pattern = getPattern(arr[0].length());
			DecimalFormat iDecimalFormat = new DecimalFormat(pattern);
			
			newValue = iDecimalFormat.format(arr[0]);
			
			// 格式化 小数部分
			int scale = 0;
			BigDecimal dBigDecimal = new BigDecimal(0);
			
			if (arr.length > 1) {
				int roundingMode = BigDecimal.ROUND_DOWN;
		    	if (isRounding)
		    		roundingMode = BigDecimal.ROUND_HALF_UP;
		    	
		    	if (precision == -99 && num.precision() != 0) {
		    		scale = num.precision();
		    		
		    		dBigDecimal = new BigDecimal("0." + arr[1]);
		    	} else {
		    		scale = precision;
		    		
		    		dBigDecimal = new BigDecimal("0." + arr[1]).setScale(precision, roundingMode);
		    	}
			}
			
			if (scale == 0) {
				return newValue;
			}
			
			pattern = "0." + getZero(scale);
			DecimalFormat dDecimalFormat = new DecimalFormat(pattern);
			
			String decimal = dDecimalFormat.format(dBigDecimal.doubleValue());
			
			newValue += "." + decimal.split("\\.")[1];
			
			return newValue;
		} else {
			setValidationVisible(false);
			NotificationUtil.show("The Text is not a number.");
			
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
    
    private String getZero(int scale) {
    	if (scale == 0)
    		return "";
    	
    	StringBuffer sb = new StringBuffer();
    	
    	for (int i = 0; i < scale; i ++) {
    		sb.append("0");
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
    		// 过滤多空格， 多个转换一
    		Pattern spacePattern = Pattern.compile("\\s+");
    		Matcher spaceMatcher = spacePattern.matcher(newValue);

    		newValue = spaceMatcher.replaceAll(" ");
    		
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
    		return new BigDecimal(newValue);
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
    
    public void setBigDecimalValue(String newValue) {
    	newValue = formatForSet(newValue, true);
    	
    	setValue(newValue);
    }
    
    public void setBigDecimalValue(BigDecimal num) {
    	if (num == null)
    		setValue(null);
    		
    	setValue(num.toString());
    }
    
    public BigDecimal getBigDecimalValue() {
    	BigDecimal num = formatForGet(formatSeparate(getValue()));
    	
    	int roundingMode = BigDecimal.ROUND_DOWN;
    	if (isRounding)
    		roundingMode = BigDecimal.ROUND_HALF_UP;
    	
    	return num.setScale(precision, roundingMode);
    }
    
    private String formatSeparate(String newValue) {
    	// 过滤多空格， 多个转换一
		Pattern spacePattern = Pattern.compile("\\s+");
		Matcher spaceMatcher = spacePattern.matcher(newValue);

		newValue = spaceMatcher.replaceAll(" ");
		
		// 过滤空格
		spacePattern = Pattern.compile("\\s\\.");
		spaceMatcher = spacePattern.matcher(newValue);
		
		newValue = spaceMatcher.replaceAll(".");
		
		Pattern pattern = Pattern.compile("^[+-]?(\\d+[,，\\s]?)*\\d+(\\s+)?(\\.\\d*)?$");
		if (pattern.matcher(newValue).matches()) {
			// 过滤分隔符
    		Pattern separatePattern = Pattern.compile("[,，\\s]");
			Matcher separateMatcher = separatePattern.matcher(newValue);

			newValue = separateMatcher.replaceAll("");
		}

    	return newValue;
    }
}
