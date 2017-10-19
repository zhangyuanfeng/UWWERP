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

import com.vaadin.v7.ui.Label;

@SuppressWarnings("serial")
public class BigDecimalLabel extends Label {
	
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
     * 默认:四舍五入, 设置千分号
     */
    public BigDecimalLabel() {
    	this(-99, true, true);
    }
    
    /**
     * 默认:四舍五入
     * @param content
     * @param precision 精确位数
     * @param setSeparate 千分号设置 true:设置
     */
    public BigDecimalLabel(int precision, boolean setSeparate) {
        this(precision, true, setSeparate);
    }

    /**
     * BigDecimalLabel
     * @param content
     * @param precision 精确位数
     * @param isRounding 是否四舍五入 true:四舍五入
     * @param setSeparate 千分号设置 true:设置
     */
    public BigDecimalLabel(int precision, boolean isRounding, boolean setSeparate) {
        this.precision = precision;
        this.isRounding = isRounding;
        this.setSeparate = setSeparate;
    }
    
    /**
     * 默认: 四舍五入, 设置千分号
     * @param content
     */
    public BigDecimalLabel(BigDecimal content) {
    	this(content, -99, true, true);
    }
    
    /**
     * 默认:四舍五入
     * @param content
     * @param precision 精确位数
     * @param setSeparate 千分号设置 true:设置
     */
    public BigDecimalLabel(BigDecimal content, int precision, boolean setSeparate) {
    	this(content, precision, true, setSeparate);
    }
    
    /**
     * 支持:Float, Double
     * @param content
     * @param precision 精确位数
     * @param isRounding 是否四舍五入 true:四舍五入
     * @param setSeparate 千分号设置 true:设置
     */
    public BigDecimalLabel(BigDecimal content, int precision, boolean isRounding, boolean setSeparate) {
        this.precision = precision;
        this.isRounding = isRounding;
        this.setSeparate = setSeparate;
        
        if (content == null) {
        	super.setValue(null);
		} else {
			if (precision != -99) {
				int roundingMode = BigDecimal.ROUND_DOWN;
		    	if (isRounding)
		    		roundingMode = BigDecimal.ROUND_HALF_UP;
		    	
		    	content = content.setScale(precision, roundingMode);
			}
			
			setDecimalFormat(content.toString(), content.precision(), setSeparate);
    		
			super.setValue(decimalFormat.format(content.doubleValue()));
		}
    }
    
    /**
     * 默认:精确位数:2, 四舍五入, 设置千分号
     * @param content
     */
    public BigDecimalLabel(String content) {
    	this(content, 2, true, true);
    }
    
    /**
     * 默认:四舍五入
     * @param content
     * @param precision 精确位数
     * @param setSeparate 千分号设置 true:设置
     */
    public BigDecimalLabel(String content, int precision, boolean setSeparate) {
    	this(content, precision, true, setSeparate);
    }

    /**
     * BigDecimalLabel
     * @param content
     * @param precision 精确位数
     * @param isRounding 是否四舍五入 true:四舍五入
     * @param setSeparate 千分号设置 true:设置
     */
    public BigDecimalLabel(String content, int precision, boolean isRounding, boolean setSeparate) {
        this.precision = precision;
        this.isRounding = isRounding;
        this.setSeparate = setSeparate;
        
        content = formatForSet(content);
        
        super.setValue(content);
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
    		
    		BigDecimal num = new BigDecimal(newValue);
    		
    		if (precision != -99) {
				int roundingMode = BigDecimal.ROUND_DOWN;
		    	if (isRounding)
		    		roundingMode = BigDecimal.ROUND_HALF_UP;
		    	
		    	num = num.setScale(precision, roundingMode);
			}
    		
    		String[] arr = num.toString().split("\\.");
    		int scale = 0;
    		if (arr.length > 1)
    			scale = arr[1].length();
    		
    		setDecimalFormat(num.toString(), scale, setSeparate);
    		
    		return decimalFormat.format(num.doubleValue());
    	} else {
    		return newValue;
    	}
    }
    
    private void setDecimalFormat(String newValue, int scale, boolean setSeparate) {
    	String[] arr = newValue.split("\\.");
    	String iPattern = getPattern(arr[0].length(), setSeparate);
    	
    	if (precision == 0) {
    		decimalFormat = new DecimalFormat(iPattern);
    		
    		return ;
    	}
    	
    	if (precision == -99 && scale != 0) {
    		String dPattern = getZero(scale);
    		decimalFormat = new DecimalFormat(iPattern + "." + dPattern);
    		
    		return ;
    	}
    	
    	String dPattern = getZero(precision);
		decimalFormat = new DecimalFormat(iPattern + "." + dPattern);
		
		return ;
    }
    
    private String getPattern(int length, boolean setSeparate) {
    	StringBuffer sb = new StringBuffer();
    	
    	// 设置千分号
    	if (setSeparate) {
    		if (length > 3) {
    			int count = length/3 + (length % 3 == 0 ? 0 : 1);
    			
    			for (int i = 0; i < (count - 1); i ++) {
    				sb.append("###,");
    			}
    		}
    		
    		sb.append("##0");
    	} else {
    		for (int i = 0; i < length - 1; i ++) {
        		sb.append("#");
        	}
    		
    		sb.append("0");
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
    
    public void setBigDecimalValue(String newValue) {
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