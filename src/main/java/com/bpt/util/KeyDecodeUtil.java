package com.bpt.util;

import java.util.ArrayList;
import java.util.List;

public class KeyDecodeUtil {

	/**
	 * 返回解析字符串得到的条件集合
	 * 
	 * @param conditions
	 * @return
	 */
	public static List<Condition> decode(String conditions) {
		// 待返回的条件集合
		List<Condition> itemList = new ArrayList<Condition>();

		// 保险起见
		if (conditions == null)
			return itemList;

		// 先去除两端的空格，因为要做空判断，然而对于" "而言，是不为空的。
		conditions = conditions.trim();

		// 对于TextField，如果什么都不输入返回的是""，而不是null。
		if (conditions.isEmpty()) {
			return itemList;
		}

		// 通过正则表达式对条件按空格进行切割，\s是空格的转义字符。
		String[] conditionList = conditions.split("\\s+");
		for (String str : conditionList)
			itemList.add(scopeTypeDecode(str));

		return itemList;
	}

	/**
	 * 数值的比较：等于、小于、大于，优化处理为：等于、小于等于、大于等于 *
	 * 
	 * @param str
	 */
	public static Condition scopeTypeDecode(String str) {
		// 待返回的条件
		Condition condition = new Condition();

		// 先处理特殊符号"-"，这样可以缩小范围便于后续的处理
		String fix = "-";

		if (str.startsWith(fix)) {// 小于等于
			str = str.substring(1);
			int type = dataTypeDecode(str);
			condition.setScopeType(1);
			condition.setDataType(type);
			condition.getStrList().add(str);

		} else if (str.endsWith(fix)) {// 大于等于
			str = str.substring(0, str.length() - 1);
			int type = dataTypeDecode(str);
			condition.setScopeType(2);
			condition.setDataType(type);
			condition.getStrList().add(str);
		} else if (0 < str.indexOf(fix) && str.lastIndexOf(fix) < str.length() - 1 && str.split(fix).length%2 == 0) {// 在范围之间
			
			String firstStr = "";
			String lastStr = "";

			// 获取中间特殊符的个数，以区别是数值范围还是日期范围
			int size = str.split(fix).length;
			if (size == 6) {
				// 日期类型:size == 6(5个分割符，将字符串分割成6部分：1992-04-02-2016-11-15)
				firstStr = str.substring(0, 10);
				lastStr = str.substring(11, str.length());
			} else {
				// 非日期类型:size == 2(1个分割符，将字符串分割成2部分：255-6000)
				int index = str.indexOf(fix);
				firstStr = str.substring(0, index);
				lastStr = str.substring(index + 1, str.length());
			}

			int fistType = dataTypeDecode(firstStr);
			int lastType = dataTypeDecode(lastStr);

			// 这里简单的处理了一下，主要目的是，确保范围的最小值和最大值都是统一种数据类型
			// 整型范围：200-300、浮点型范围：200-500.6
			int type = Integer.max(fistType, lastType);

			condition.setScopeType(3);
			condition.setDataType(type);
			condition.getStrList().add(firstStr);
			condition.getStrList().add(lastStr);

		} else {// 相等或者包含
			int type = dataTypeDecode(str);
			condition.setScopeType(4);
			condition.setDataType(type);
			condition.getStrList().add(str);
		}

		return condition;
	}

	public static int dataTypeDecode(String str) {
		// 数据类型1：整形、2：浮点型、3、字符型、4、日期型

		// 非负整数
		String intType = "^\\d+$";
		// 非负浮点数
		String doubleType = "^\\d+(\\.\\d+)?$";
		// 日期
		String dateType = "[0-9]{4}-[0-9]{2}-[0-9]{2}";

		// 如果是
		if (str.matches(intType)) {
			return 1;
		}
		if (str.matches(doubleType)) {
			return 2;
		}
		if (str.matches(dateType)) {
			return 4;
		}
		return 3;
	}
}
