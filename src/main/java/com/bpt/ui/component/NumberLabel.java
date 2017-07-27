/*
 * Copyright 2000-2014 Vaadin Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package com.bpt.ui.component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.vaadin.ui.Label;

@SuppressWarnings("serial")
public class NumberLabel extends Label {
	
	/**
	 * 支持:Short, Integer, Float, Double,BigDecimal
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
	/**
	 * 千分号设置 true:设置
	 */
	private boolean setSeparate = true;
	
	private Pattern iPattern = Pattern.compile("^[+-]?\\d+(\\.\\d*)?$");
	private Pattern dPpattern = Pattern.compile("^([+-]?\\d*)?\\.\\d+$");

	private DecimalFormat decimalFormat = new DecimalFormat("#");
	
    /**
     * 默认:Double, 精确位数:2, 四舍五入, 设置千分号
     */
    public NumberLabel() {
    	this(Double.class, 2, true, true);
    }
    /**
     * 支持:Short, Integer
     * @param content
     * @param classType 数据类型
     * @param isRounding 是否四舍五入 true:四舍五入
     * @param setSeparate 千分号设置 true:设置
     */
    public NumberLabel(Class<?> classType, boolean isRounding, boolean setSeparate) {
        if (classType != Short.class && classType != Integer.class) {
        	classType = Integer.class;
    	}
        
        this.classType = classType;
        this.isRounding = isRounding;
        this.setSeparate = setSeparate;
    }
    /**
     * 支持:Float, Double
     * @param content
     * @param classType 数据类型
     * @param precision 精确位数
     * @param isRounding 是否四舍五入 true:四舍五入
     * @param setSeparate 千分号设置 true:设置
     */
    public NumberLabel(Class<?> classType, int precision, boolean isRounding, boolean setSeparate) {
        if (classType != Float.class && classType != Double.class) {
        	classType = Double.class;
    	}

        this.classType = classType;
        this.precision = precision;
        this.isRounding = isRounding;
        this.setSeparate = setSeparate;
    }
    /**
     * 默认:Double, 精确位数:2, 四舍五入, 设置千分号
     * @param content
     */
    public NumberLabel(String content) {
    	this(content, Double.class, 2, true, true);
    }
    /**
     * 默认:四舍五入, 设置千分号
     * @param content
     */
    public NumberLabel(Short content) {
    	this(content, Short.class, true, true);
    }
    /**
     * 默认:四舍五入, 设置千分号
     * @param content
     */
    public NumberLabel(Integer content) {
    	this(content, Integer.class, true, true);
    }
    /**
     * 默认:精确位数:2, 四舍五入, 设置千分号
     * @param content
     */
    public NumberLabel(Float content) {
    	this(content, Float.class, 2, true, true);
    }
    /**
     * 默认:精确位数:2, 四舍五入, 设置千分号
     * @param content
     */
    public NumberLabel(Double content) {
    	this(content, Double.class, 2, true, true);
    }
    public NumberLabel(BigDecimal content) {
    	this(content, BigDecimal.class, 2, true, true);
    }
    
    
    /**
     * 支持:Short, Integer
     * @param content
     * @param classType 数据类型
     * @param isRounding 是否四舍五入 true:四舍五入
     * @param setSeparate 千分号设置 true:设置
     */
    public NumberLabel(String content, Class<?> classType, boolean isRounding, boolean setSeparate) {
        if (classType != Short.class && classType != Integer.class) {
        	classType = Integer.class;
    	}
        
        this.classType = classType;
        this.isRounding = isRounding;
        this.setSeparate = setSeparate;
        precision = 0;
        
        content = formatForSet(content);
        
        super.setValue(content);
    }
    /**
     * 默认:Integer
     * @param content
     * @param isRounding 是否四舍五入 true:四舍五入
     * @param setSeparate 千分号设置 true:设置
     */
    public NumberLabel(String content, boolean isRounding, boolean setSeparate) {
    	this(content, Integer.class, isRounding, setSeparate);
    }
    /**
     * 默认:Integer, 设置千分号
     * @param content
     * @param isRounding 是否四舍五入 true:四舍五入
     */
    public NumberLabel(String content, boolean isRounding) {
    	this(content, Integer.class, isRounding, true);
    }
    /**
     * 默认:四舍五入, 支持:Short, Integer
     * @param content
     * @param classType 数据类型
     * @param setSeparate 千分号设置 true:设置
     */
    public NumberLabel(String content, Class<?> classType, boolean setSeparate) {
    	this(content, classType, true, setSeparate);
    }
    /**
     * 默认:四舍五入, 设置千分号, 支持:Short, Integer
     * @param content
     * @param classType 数据类型
     */
    public NumberLabel(String content, Class<?> classType) {
    	this(content, Integer.class, true, true);
    }
    /**
     * 支持:Float, Double
     * @param content
     * @param classType 数据类型
     * @param precision 精确位数
     * @param isRounding 是否四舍五入 true:四舍五入
     * @param setSeparate 千分号设置 true:设置
     */
    public NumberLabel(String content, Class<?> classType, int precision, boolean isRounding, boolean setSeparate) {
        if (classType != Float.class && classType != Double.class) {
        	classType = Double.class;
    	}

        this.classType = classType;
        this.precision = precision;
        this.isRounding = isRounding;
        this.setSeparate = setSeparate;
        
        content = formatForSet(content);
        
        super.setValue(content);
    }
    /**
     * 默认:Double
     * @param content
     * @param precision 精确位数
     * @param isRounding 是否四舍五入 true:四舍五入
     * @param setSeparate 千分号设置 true:设置
     */
    public NumberLabel(String content, int precision, boolean isRounding, boolean setSeparate) {
        this(content, Double.class, precision, isRounding, setSeparate);
    }
    /**
     * 默认:Double, 四舍五入
     * @param content
     * @param precision 精确位数
     * @param setSeparate 千分号设置 true:设置
     */
    public NumberLabel(String content, int precision, boolean setSeparate) {
    	 this(content, Double.class, precision, true, setSeparate);
    }
    
    /**
     * 默认:Double, 四舍五入, 设置千分号
     * @param content
     * @param precision 精确位数
     */
    public NumberLabel(String content, int precision) {
    	 this(content, Double.class, precision, true, true);
    }
    
    /**
     * 支持:Short, Integer
     * @param content
     * @param classType 数据类型
     * @param precision 精确位数
     * @param isRounding 是否四舍五入 true:四舍五入
     * @param setSeparate 千分号设置 true:设置
     */
    public NumberLabel(Number content, Class<?> classType, boolean isRounding, boolean setSeparate) {
    	if (classType != Short.class && classType != Integer.class) {
        	classType = Integer.class;
    	}

        this.classType = classType;
        this.precision = 0;
        this.isRounding = isRounding;
        this.setSeparate = setSeparate;
        
        if (content == null) {
        	super.setValue(null);
        } else {
        	BigDecimal num = new BigDecimal(0);
        	if (classType == Short.class)
        		num = new BigDecimal(content.shortValue());
        	else 
        		num = new BigDecimal(content.intValue());
        	
             String str = formatForSet(num.setScale(0, BigDecimal.ROUND_HALF_UP).toString());
             super.setValue(str);
        }
    }
    
    /**
     * 支持:Float, Double
     * @param content
     * @param classType 数据类型
     * @param precision 精确位数
     * @param isRounding 是否四舍五入 true:四舍五入
     * @param setSeparate 千分号设置 true:设置
     */
    public NumberLabel(Number content, Class<?> classType, int precision, boolean isRounding, boolean setSeparate) {
        if (classType != Float.class && classType != Double.class) {
        	classType = Double.class;
    	}

        this.classType = classType;
        this.precision = precision;
        this.isRounding = isRounding;
        this.setSeparate = setSeparate;
        
        if (content == null) {
        	super.setValue(null);
		} else {
			BigDecimal num = new BigDecimal(0);
			if (classType == Float.class)
				num = new BigDecimal(content.floatValue());
			else if(classType == Double.class)
				num = new BigDecimal(content.doubleValue());
			else
				num = new BigDecimal(content.doubleValue());
			
			int scale = getPrecision(num);
			
			
			String str;
			if(content.getClass()== BigDecimal.class){
				str = ((BigDecimal) content).setScale(precision, BigDecimal.ROUND_HALF_UP).toString();
			}else{
				str = formatForSet(num.setScale(precision, BigDecimal.ROUND_HALF_UP).toString());
			}
			super.setValue(str);
		}
    
    }
    
    /**
     * 格式化
     * @param newValue
     * @return
     */
    public String formatForSet(String newValue) {
    	if (newValue == null || newValue.equals("")) {
    		 return "";
    	}
    	
    	if (Pattern.matches("^\\s+$", newValue)) {
    		return "";
		}
    	
    	if (iPattern.matcher(newValue).matches() 
				|| dPpattern.matcher(newValue).matches()) {
    		
    		setDecimalFormat(classType, newValue, setSeparate);
    		
    		BigDecimal num = new BigDecimal(newValue);
    		
    		if (classType == Short.class || classType == Integer.class) {
    			// 四舍五入
    			if (isRounding) {
    				num = num.setScale(0, BigDecimal.ROUND_HALF_UP);
    			} else {
    				num = num.setScale(0, BigDecimal.ROUND_DOWN);
    			}
    			
    			if (classType == Short.class) {
    				return decimalFormat.format(num.shortValue());
    			}
    			
    			return decimalFormat.format(num.intValue());
        	} else if (classType == Float.class || classType == Double.class) {
        		// 四舍五入
    			if (isRounding) {
    				num = num.setScale(precision, BigDecimal.ROUND_HALF_UP);
    			} else {
    				num = num.setScale(precision, BigDecimal.ROUND_DOWN);
    			}
    			
    			if (classType == Short.class) {
    				return decimalFormat.format(num.floatValue());
    			}
    			
    			return decimalFormat.format(num.doubleValue());
        	} else {
        		return newValue;
        	}
    	} else {
    		return newValue;
    	}
    }
    
    private void setDecimalFormat(Class<?> classType, String newValue, boolean setSeparate) {
    	String[] arr = newValue.split("\\.");
    	String iPattern = getPattern(arr[0].length(), setSeparate);
    	
    	if (classType == Short.class || classType == Integer.class) {
    		decimalFormat = new DecimalFormat(iPattern);
    		
    		return ;
    	}
    	
    	if (classType == Float.class || classType == Double.class) {
    		String dPattern = getPattern(precision, false);
    		decimalFormat = new DecimalFormat(iPattern + "." + dPattern);
    		
    		return ;
    	}
    }
    
    private String getPattern(int length, boolean setSeparate) {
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
    
    public void setNumberValue(String newValue) {
    	setValue(newValue);
    }

    public void setNumberValue(Number num) {
    	if (num == null)
    		setValue(null);
    	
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
    	
    	int roundingMode = BigDecimal.ROUND_DOWN;
    	if (isRounding)
    		roundingMode = BigDecimal.ROUND_HALF_UP;
    	
    	setValue(dou.setScale(precision, roundingMode).toString());
    }
    
    public Short getShortValue() {
    	BigDecimal num = formatForGet(getValue());
    	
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
		}

    	return newValue;
    }
}