package com.bpt.ui.component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Element;

import com.vaadin.data.Property;
import com.vaadin.data.Validator;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.ui.AbstractTextField;
import com.vaadin.ui.declarative.DesignAttributeHandler;
import com.vaadin.ui.declarative.DesignContext;

@SuppressWarnings("serial")
public class NumberField extends AbstractTextField {

    /**
     * Constructs an empty <code>TextField</code> with no caption.
     */
    public NumberField() {
        clear();
    }

    /**
     * Constructs an empty <code>TextField</code> with given caption.
     *
     * @param caption
     *            the caption <code>String</code> for the editor.
     */
    public NumberField(String caption) {
        this();
        setCaption(caption);
    }

    /**
     * Constructs a new <code>TextField</code> that's bound to the specified
     * <code>Property</code> and has no caption.
     *
     * @param dataSource
     *            the Property to be edited with this editor.
     */
    public NumberField(@SuppressWarnings("rawtypes") Property dataSource) {
        setPropertyDataSource(dataSource);
    }

    /**
     * Constructs a new <code>TextField</code> that's bound to the specified
     * <code>Property</code> and has the given caption <code>String</code>.
     *
     * @param caption
     *            the caption <code>String</code> for the editor.
     * @param dataSource
     *            the Property to be edited with this editor.
     */
    public NumberField(String caption, @SuppressWarnings("rawtypes") Property dataSource) {
        this(dataSource);
        setCaption(caption);
    }

    /**
     * Constructs a new <code>TextField</code> with the given caption and
     * initial text contents. The editor constructed this way will not be bound
     * to a Property unless
     * {@link com.vaadin.data.Property.Viewer#setPropertyDataSource(Property)}
     * is called to bind it.
     *
     * @param caption
     *            the caption <code>String</code> for the editor.
     * @param value
     *            the initial text content of the editor.
     */
    public NumberField(String caption, String value) {
        setValue(value);
        setCaption(caption);
    }

    /*
     * (non-Javadoc)
     *
     * @see com.vaadin.ui.AbstractTextField#readDesign(org.jsoup.nodes.Element,
     * com.vaadin.ui.declarative.DesignContext)
     */
    @Override
    public void readDesign(Element design, DesignContext designContext) {
        super.readDesign(design, designContext);
        Attributes attr = design.attributes();
        if (attr.hasKey("value")) {
            String newFieldValue = DesignAttributeHandler.readAttribute("value",
                    attr, String.class);
            setValue(newFieldValue, false, true);
        }
    }

    /*
     * (non-Javadoc)
     *
     * @see com.vaadin.ui.AbstractTextField#writeDesign(org.jsoup.nodes.Element
     * , com.vaadin.ui.declarative.DesignContext)
     */
    @Override
    public void writeDesign(Element design, DesignContext designContext) {
        super.writeDesign(design, designContext);
        AbstractTextField def = (AbstractTextField) designContext
                .getDefaultInstance(this);
        Attributes attr = design.attributes();
        DesignAttributeHandler.writeAttribute("value", attr, getValue(),
                def.getValue(), String.class);
    }

    /*
     * (non-Javadoc)
     *
     * @see com.vaadin.ui.AbstractField#clear()
     */
    @Override
    public void clear() {
        setValue("0");
    }
    
    /**
     * 赋值, 不含含有分隔符
     * @param newValue		当前输入字符串
     * @param classType		支持:Short, Integer, Float, Double
     * @param precision		精确位数, >0
     */
    public void setValue(String newValue, Class<?> classType, int precision) {
    	if (newValue == null) {
    		super.setValue(null);
    		 return ;
    	}
    	
    	if (Pattern.matches("^\\s+$", newValue)) {
    		super.setValue(null);
    		return ;
		}
    	
    	if (classType != Short.class && classType != Integer.class 
    			&& classType != Float.class && classType != Double.class) {
    		super.setValue(null);
			setValidationVisible(false);
    		throw new InvalidValueException("This "+classType+" is not supported. Supported types:Short, Integer, Float, Double.");
    	}
    	
    	if (precision < 0) {
    		super.setValue(null);
			setValidationVisible(false);
			throw new InvalidValueException("The Precision number is greater than 0.");
    	}
    	
    	if (classType == Short.class || classType == Integer.class) {
    		Pattern pattern = Pattern.compile("^[+-]?\\d+(\\.\\d*)?$");
    		
    		if (pattern.matcher(newValue).matches()) {
    			if (classType == Short.class) {
    				newValue = Short.valueOf(newValue.split(".")[0]).toString();
    			}
    			else {
    				newValue = Integer.valueOf(newValue.split(".")[0]).toString();
    			}
    			
    			Validator validator = new RegexpValidator("^[+-]?\\d+", "The Text is a positive integer number.");
    			addValidator(validator);
    		} else {
    			super.setValue(null);
    			setValidationVisible(false);
    			throw new InvalidValueException("The Text is a positive integer.");
    		}
    	} else {
    		Pattern pattern = Pattern.compile("^([+-]?\\d*)?\\.\\d+$");
    		if (pattern.matcher(newValue).matches()) {
    			boolean isNegative = false;
    			
    			// 负数
    			Pattern negative = Pattern.compile("^-");
    			if (negative.matcher(newValue).matches()) {
    				isNegative = true;
    				
    				newValue = negative.matcher(newValue).replaceAll("");
    			}
    			
    			// 只含小数部分
    			Pattern decimal = Pattern.compile("^\\.\\d+$");
    			if (decimal.matcher(newValue).matches()) {
    				Integer d = 0;
    				if (precision > 0) {
    					String d_str = newValue.split(".")[1];
    					d_str = d_str.substring(0, (precision < d_str.length() ? precision : d_str.length()));
    					
    					d = Integer.valueOf(d_str);
    				}
    				
    				newValue = (isNegative ? "-" : "") + "0." + d.toString();
    			} else {
    				Integer i = Integer.valueOf(newValue.split(".")[0]);
    				
    				String d_str = newValue.split(".")[1];
					d_str = d_str.substring(0, (precision < d_str.length() ? precision : d_str.length()));
    				Integer d = Integer.valueOf(d_str);
    				
    				newValue = (isNegative ? "-" : "") + i.toString() + "." + d.toString();
    			}
    			
    			Validator validator = new RegexpValidator("^([+-]?\\d*)?\\.\\d+$", 
    					"The Text is a a floating point number and has 1-"+precision+" decimal places.");
    			addValidator(validator);
    		} else {
    			super.setValue(null);
    			setValidationVisible(false);
    			throw new InvalidValueException("The Text is a positive integer.");
    		}
    	}
    	
    	super.setValue(newValue);
    }
    
    /**
     * 赋值
     * @param newValue		当前输入字符串
     * @param classType		支持:Short, Integer, Float, Double
     * @param precision		精确位数, >0
     * @param hasSeparate	是否含有分隔符,分隔符：,，空格
     */
    public void setValue(String newValue, Class<?> classType, int precision, boolean hasSeparate) {
    	if (newValue == null) {
    		super.setValue(null);
    		 return ;
    	}
    	
    	if (Pattern.matches("^\\s+$", newValue)) {
    		super.setValue(null);
    		return ;
		}
    	
    	if (classType != Short.class && classType != Integer.class 
    			&& classType != Float.class && classType != Double.class) {
    		super.setValue(null);
			setValidationVisible(false);
    		throw new InvalidValueException("This "+classType+" is not supported. Supported types:Short, Integer, Float, Double.");
    	}
    	
    	if (precision < 0) {
    		super.setValue(null);
			setValidationVisible(false);
			throw new InvalidValueException("The Precision number is greater than 0.");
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
    			Pattern separatePattern = Pattern.compile("[,，\\s]");
    			Matcher separateMatcher = separatePattern.matcher(newValue);

    			newValue = separateMatcher.replaceAll("");
    		} else {
    			super.setValue(null);
    			setValidationVisible(false);
    			throw new InvalidValueException("The Text format is not supported.");
    		}
    	}
    	
    	setValue(newValue, classType, precision);
    }
    
    /**
     * 赋值, 默认：Double, 不含含有分隔符
     * @param newValue		当前输入字符串
     * @param precision		精确位数, >0
     */
    public void setValue(String newValue, int precision) {
    	setValue(newValue, Double.class, precision, false);
    }
    
    /**
     * 赋值, 默认：Integer, 不含含有分隔符
     * @param newValue		当前输入字符串
     */
    public void setValue(String newValue) {
    	setValue(newValue, Integer.class, 0, false);
    }

    public void setValue(Short newValue) {
    	super.setValue(newValue == null ? null : newValue.toString());
    }
    
    public void setValue(Integer newValue) {
    	super.setValue(newValue == null ? null : newValue.toString());
    }
    
    public void setValue(Float newValue) {
    	super.setValue(newValue == null ? null : newValue.toString());
    }
    
    public void setValue(Double newValue) {
    	super.setValue(newValue == null ? null : newValue.toString());
    }
    
    public Short getShortValue() {
    	String num = getValue();
    	if (num == null) {
    		return null;
    	}
    	
    	return Short.valueOf(num);
    }
    
    public Integer getIntegerValue() {
    	String num = getValue();
    	if (num == null) {
    		return null;
    	}
    	
    	return Integer.valueOf(num);
    }
    
    public Float getFloatValue() {
    	String num = getValue();
    	if (num == null) {
    		return null;
    	}
    	
    	return Float.valueOf(num);
    }
    
    public Double getDoubleValue() {
    	String num = getValue();
    	if (num == null) {
    		return null;
    	}
    	
    	return Double.valueOf(num);
    }
}
