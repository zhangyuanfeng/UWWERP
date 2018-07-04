package com.bpt.ui.component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.bpt.util.NotificationUtil;
import com.vaadin.v7.data.Validator;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.TextField;

@SuppressWarnings("serial")
public class BigDecimalField extends TextField {

	/**
	 * 精确位数
	 */
	private int precision = 2;

	private Pattern sPattern = Pattern.compile("^[+-]?(\\d+([,，]|\\s+))*\\d+(\\s+)?(\\.\\d*)?$");
	private Pattern iPattern = Pattern.compile("^[+-]?\\d+(\\.\\d*)?$");
	private Pattern dPpattern = Pattern.compile("^[+-]?(\\d+)?\\.\\d+$");

	/**
	 * 默认:支持位数:2
	 */
	public BigDecimalField() {
		this(-99);
	}

	/**
	 * BigDecimalField
	 * 
	 * @param precision
	 *            支持位数
	 */
	public BigDecimalField(int precision) {
		super();

		this.precision = precision == -99 ? this.precision : precision;

		clear();

		Validator validator = new RegexpValidator("^[+-]?(((\\d+)?\\.\\d+)|((\\d+([,，]|\\s+))*\\d+(\\s+)?(\\.\\d*)?))$",
				"The Text is not a number.");
		addValidator(validator);

		if (precision > 0) {
			validator = new RegexpValidator("^[+-]?[\\d,，\\s]*(\\.\\d{0," + this.precision + "})?$",
					"The number has 1-" + this.precision + " decimal places.");
			addValidator(validator);
		}
	}
	
	public void setPrecision(int precision){
		this.precision = precision;
		clear();

		Validator validator = new RegexpValidator("^[+-]?(((\\d+)?\\.\\d+)|((\\d+([,，]|\\s+))*\\d+(\\s+)?(\\.\\d*)?))$",
				"The Text is not a number.");
		addValidator(validator);

		if (precision > 0) {
			validator = new RegexpValidator("^[+-]?[\\d,，\\s]*(\\.\\d{0," + this.precision + "})?$",
					"The number has 1-" + this.precision + " decimal places.");
			addValidator(validator);
		}
	}
	
	/**
	 * 格式化分隔符 分隔符,代替：，空格
	 * 
	 * @param newValue
	 * @param hasSeparate
	 *            整数部分是否含有分隔符,分隔符：,，空格
	 * @return
	 */
	private String formatForSet(String newValue) {
		if (newValue == null || newValue.equals("")) {
			return "";
		}

		if (Pattern.matches("^\\s+$", newValue)) {
			return "";
		}

		// 过滤首尾空格
		newValue = newValue.trim();

		if (iPattern.matcher(newValue).matches() || dPpattern.matcher(newValue).matches()) {
			BigDecimal num = new BigDecimal(newValue);
			return num.toString();
		} else if (sPattern.matcher(newValue).matches()) {
			// 过滤多个空格 多个转换一个
			Pattern spacePattern = Pattern.compile("\\s+");
			Matcher spaceMatcher = spacePattern.matcher(newValue);

			newValue = spaceMatcher.replaceAll(" ");

			// 过滤空格
			spacePattern = Pattern.compile("\\s\\.");
			spaceMatcher = spacePattern.matcher(newValue);

			newValue = spaceMatcher.replaceAll(".");

			// 分隔符,代替：，空格
			spacePattern = Pattern.compile("[,，\\s]");
			spaceMatcher = spacePattern.matcher(newValue);

			return spaceMatcher.replaceAll(",");
		} else {
			return newValue;
		}
	}

	public void setBigDecimalValue(BigDecimal num) {
		if (num == null)
			setValue(null);
		setValue(num.toString());
	}

	private String formatSeparate(String newValue, Boolean hasSeparate) {
		if (newValue == null || newValue.equals("")) {
			return "0";
		}
		// 过滤首尾空格
		newValue = newValue.trim();
		// 含有分隔符
		if (hasSeparate) {
			// 过滤多空格， 多个转换一
			Pattern spacePattern = Pattern.compile("\\s+");
			Matcher spaceMatcher = spacePattern.matcher(newValue);

			if (Pattern.matches("^\\s+$", newValue)) {
				return "0";
			}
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

				newValue = spaceMatcher.replaceAll(" ");

				// 过滤空格
				spacePattern = Pattern.compile("\\s\\.");
				spaceMatcher = spacePattern.matcher(newValue);

				newValue = spaceMatcher.replaceAll(".");
				// 过滤分隔符
				spacePattern = Pattern.compile("[,，\\s]");
				spaceMatcher = spacePattern.matcher(newValue);

				return spaceMatcher.replaceAll("");
			}
		}
		return "0";
	}

	/**
	 * 格式化
	 * 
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

		if (iPattern.matcher(newValue).matches() || dPpattern.matcher(newValue).matches()) {
			return new BigDecimal(newValue);
		}

		return new BigDecimal(0);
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
		setValue(formatForSet(newValue));
	}

	public BigDecimal getBigDecimalValue() {
		BigDecimal num = formatForGet(formatSeparate(getValue()));

		int roundingMode = BigDecimal.ROUND_HALF_UP;

		return num.setScale(precision, roundingMode);
	}

	private String formatSeparate(String newValue) {
		if (newValue == null || newValue.equals("")) {
			return "0";
		}

		if (Pattern.matches("^\\s+$", newValue)) {
			return "0";
		}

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
