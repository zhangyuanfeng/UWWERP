package com.bpt.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class StringUtils {

	public StringUtils() {
	}

	/**
	 * 文本文件转换为指定编码的字符串
	 * 
	 * @param file
	 *            文本文件
	 * @param encoding
	 *            编码类型
	 * @return 转换后的字符串
	 * @throws IOException
	 */
	public static String file2String(File file, String encoding) {
		InputStreamReader reader = null;
		StringWriter writer = new StringWriter();
		try {
			if (encoding == null || "".equals(encoding.trim())) {
				reader = new InputStreamReader(new FileInputStream(file), encoding);
			} else {
				reader = new InputStreamReader(new FileInputStream(file));
			}
			// 将输入流写入输出流
			char[] buffer = new char[1024];
			int n = 0;
			while (-1 != (n = reader.read(buffer))) {
				writer.write(buffer, 0, n);
			}
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		} finally {
			if (reader != null)
				try {
					reader.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
		}
		// 返回转换结果
		if (writer != null)
			return writer.toString();
		else
			return null;
	}

	/**
	 * 将字符串写入指定文件(当指定的父路径中文件夹不存在时，会最大限度去创建，以保证保存成功！)
	 * 
	 * @param res
	 *            原字符串
	 * @param filePath
	 *            文件路径
	 * @return 成功标记
	 */
	public static boolean string2File(String res, String filePath) {
		boolean flag = true;
		BufferedReader bufferedReader = null;
		BufferedWriter bufferedWriter = null;
		try {
			File distFile = new File(filePath);
			if (!distFile.getParentFile().exists())
				distFile.getParentFile().mkdirs();
			bufferedReader = new BufferedReader(new StringReader(res));
			bufferedWriter = new BufferedWriter(new FileWriter(distFile));
			char buf[] = new char[1024]; // 字符缓冲区
			int len;
			while ((len = bufferedReader.read(buf)) != -1) {
				bufferedWriter.write(buf, 0, len);
			}
			bufferedWriter.flush();
			bufferedReader.close();
			bufferedWriter.close();
		} catch (IOException e) {
			e.printStackTrace();
			flag = false;
			return flag;
		} finally {
			if (bufferedReader != null) {
				try {
					bufferedReader.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return flag;
	}

	public static boolean isNull(String s) {
		return ObjectUtils.isNull(s);
	}

	public static boolean notNull(String s) {
		return ObjectUtils.notNull(s);
	}

	public static String nullSafe(Object s) {
		return (String) ObjectUtils.nullSafe(s, "");
	}

	public static boolean isEmpty(String s) {
		return s == null || s.isEmpty();
	}

	public static boolean isTrimEmpty(String s) {
		return s == null || s.trim().isEmpty();
	}

	public static boolean equals(String s1, String s2) {
		if (s1 == null)
			return s2 == null;
		else
			return s1.equals(s2);
	}

	public static boolean equalsIgnoreCase(String s1, String s2) {
		if (s1 == null)
			return s2 == null;
		else
			return s1.equalsIgnoreCase(s2);
	}

	/**
	 * @MethodName replaceRegex
	 * @Description 间隔符以单角,代替
	 * @param sinput
	 * @return
	 */
	public static String replaceRegex(String sinput) {
		if (isTrimEmpty(sinput)) {
			return "";
		}

		// 移去标点符号，以空格代替
		Pattern pr = Pattern.compile("[：、，；。:,;]");
		Matcher m = pr.matcher(sinput);

		String stemp = m.replaceAll(" ");

		// 移除开头、结尾空白字符，如空格、制表符、换行符、中文全角空格等
		Pattern ps = Pattern.compile("(^\\s+)|(\\s+$)");
		m = ps.matcher(stemp);

		stemp = m.replaceAll("");

		// 间隔符以单角,代替
		Pattern p = Pattern.compile("\\s+");
		m = p.matcher(stemp);

		stemp = m.replaceAll(",");

		return stemp;
	}

	/**
	 * @MethodName replaceHidden
	 * @Description 隐藏中间字符,length>4
	 * @param sinput
	 * @return
	 */
	public static String replaceHidden(String sinput) {
		if (isTrimEmpty(sinput)) {
			return "";
		}

		int ilength = sinput.length();

		int istart = 0;
		int iend = 0;

		if (ilength < 5) {
			return sinput;
		}

		if (ilength == 5 || ilength == 6) {
			iend = ilength - 3 - 1;
		} else if (ilength > 6) {
			if (ilength > 8) {
				istart = ilength % 4;
			}

			iend = ilength - 4 - 1;
		}

		StringBuffer sb = new StringBuffer();

		char[] c = sinput.toCharArray();

		for (int i = 0; i < ilength; i++) {
			if (i < istart || i > iend) {
				sb.append(c[i]);
			} else {
				sb.append("*");
			}
		}

		return sb.toString();
	}

	public static String replace(String string, String oldString, String newString) {
		if (string == null)
			return "";
		int i = 0;
		if ((i = string.indexOf(oldString, i)) >= 0) {
			char string2[] = string.toCharArray();
			char newString2[] = newString.toCharArray();
			StringBuilder buf = new StringBuilder(string2.length);
			buf.append(string2, 0, i).append(newString2);
			int oldStrLength = oldString.length();
			i += oldStrLength;
			int j;
			for (j = i; (i = string.indexOf(oldString, i)) > 0; j = i) {
				buf.append(string2, j, i - j).append(newString2);
				i += oldStrLength;
			}

			return buf.append(string2, j, string2.length - j).toString();
		} else {
			return string;
		}
	}

	public static String replace(String string, String oldString, String newString, int count[]) {
		if (string == null)
			return "";
		int i = 0;
		if ((i = string.indexOf(oldString, i)) >= 0) {
			char string2[] = string.toCharArray();
			char newString2[] = newString.toCharArray();
			StringBuilder buf = new StringBuilder(string2.length);
			buf.append(string2, 0, i).append(newString2);
			int counter = 1;
			int oldStrLength = oldString.length();
			i += oldStrLength;
			int j;
			for (j = i; (i = string.indexOf(oldString, i)) > 0; j = i) {
				counter++;
				buf.append(string2, j, i - j).append(newString2);
				i += oldStrLength;
			}

			count[0] = counter;
			buf.append(string2, j, string2.length - j);
			return buf.toString();
		} else {
			return string;
		}
	}

	public static String replaceIgnoreCase(String string, String oldString, String newString) {
		if (string == null)
			return "";
		String lcString = string.toLowerCase();
		String lcOldString = oldString.toLowerCase();
		int i = 0;
		if ((i = lcString.indexOf(lcOldString, i)) >= 0) {
			char string2[] = string.toCharArray();
			char newString2[] = newString.toCharArray();
			StringBuilder buf = new StringBuilder(string2.length);
			buf.append(string2, 0, i).append(newString2);
			int oldStrLength = oldString.length();
			i += oldStrLength;
			int j;
			for (j = i; (i = lcString.indexOf(lcOldString, i)) > 0; j = i) {
				buf.append(string2, j, i - j).append(newString2);
				i += oldStrLength;
			}

			return buf.append(string2, j, string2.length - j).toString();
		} else {
			return string;
		}
	}

	public static String replaceIgnoreCase(String string, String oldString, String newString, int count[]) {
		if (string == null)
			return "";
		String lcString = string.toLowerCase();
		String lcOldString = oldString.toLowerCase();
		int i = 0;
		if ((i = lcString.indexOf(lcOldString, i)) >= 0) {
			char string2[] = string.toCharArray();
			char newString2[] = newString.toCharArray();
			StringBuilder buf = new StringBuilder(string2.length);
			buf.append(string2, 0, i).append(newString2);
			int counter = 1;
			int oldStrLength = oldString.length();
			i += oldStrLength;
			int j;
			for (j = i; (i = lcString.indexOf(lcOldString, i)) > 0; j = i) {
				counter++;
				buf.append(string2, j, i - j).append(newString2);
				i += oldStrLength;
			}

			count[0] = counter;
			buf.append(string2, j, string2.length - j);
			return buf.toString();
		} else {
			return string;
		}
	}

	public static String getRandomString(int size) {
		Random random = new Random();
		StringBuffer buf = new StringBuffer(size);
		for (int i = 0; i < size; i++)
			buf.append(RANDOM_STRING[Math.abs(random.nextInt()) % RANDOM_STRING.length]);

		return buf.toString();
	}

	public static String md5String(String s) {
		byte digests[] = (byte[]) null;
		MessageDigest messageDigest = null;
		try {
			messageDigest = MessageDigest.getInstance("MD5");
			messageDigest.update(s.getBytes());
			digests = messageDigest.digest();
		} catch (Exception exception) {
		}
		StringBuffer buf = new StringBuffer();
		for (int offset = 0; offset < digests.length; offset++) {
			int digest = digests[offset];
			if (digest < 0)
				digest += 256;
			if (digest < 16)
				buf.append("0");
			buf.append(Integer.toHexString(digest));
		}

		return buf.toString();
	}

	public static String md516String(String s) {
		return md5String(s).substring(8, 24);
	}

	public static String txt2html(String s) {
		if (isTrimEmpty(s))
			return "";
		StringBuilder sb = new StringBuilder((int) ((double) s.length() * 1.2D));
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			switch (c) {
			case 38: // '&'
				sb.append("&amp;");
				break;

			case 60: // '<'
				sb.append("&lt;");
				break;

			case 62: // '>'
				sb.append("&gt;");
				break;

			case 34: // '"'
				sb.append("&quot;");
				break;

			case 32: // ' '
				sb.append("&nbsp;");
				break;

			case 10: // '\n'
				sb.append("<br/>");
				break;

			default:
				sb.append(c);
				break;
			}
		}

		return sb.toString();
	}

	public static String html2txt(String s) {
		if (isTrimEmpty(s)) {
			return "";
		} else {
			s = replace(s, "&amp;", "&");
			s = replace(s, "&lt;", "<");
			s = replace(s, "&gt;", ">");
			s = replace(s, "&quot;", "\"");
			s = replace(s, "&nbsp;", " ");
			s = replace(s, "<br/>", "\n");
			return s;
		}
	}

	public static boolean hasChineseCharset(String s) {
		if (s != null) {
			for (int i = 0; i < s.length(); i++)
				if (s.codePointAt(i) >= 256)
					return true;

		}
		return false;
	}

	public static String getMD5(String sValue) {
		try {
			MessageDigest messageDigest = MessageDigest.getInstance("MD5");
			messageDigest.update(sValue.getBytes());
			return (new BigInteger(1, messageDigest.digest())).toString(16);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "";
	}

	public static final String EMPTY = "";
	private static final char RANDOM_STRING[] = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd',
			'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y',
			'z', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T',
			'U', 'V', 'W', 'X', 'Y', 'Z' };

	/**
	 * @MethodName ObjectToString
	 * @Description 过滤 null 空格
	 * @param str
	 * @return
	 */
	public static String ObjectToString(Object obj) {
		if (obj == null) {
			return "";
		}

		String str = obj.toString();

		return str.trim();
	}

	/**
	 * 过滤字符串前缀空格
	 * 
	 * @param str
	 * @return
	 */
	public static String trimPrefixSpaces(String str) {
		return filterSpaces(str, true, false, false);
	}

	/**
	 * 过滤字符串后缀空格
	 * 
	 * @param str
	 * @return
	 */
	public static String trimSuffixSpaces(String str) {
		return filterSpaces(str, false, false, true);
	}

	/**
	 * 过滤前后空格
	 * 
	 * @param str
	 * @return
	 */
	public static String trimSpaces(String str) {
		return filterSpaces(str, true, false, true);
	}

	/**
	 * 多空格转成一个空格
	 * 
	 * @param str
	 * @return
	 */
	public static String replaceSpaces(String str) {
		return filterSpaces(str, false, true, false);
	}

	/**
	 * 过滤字符串前后空格，多空格转成一个空格
	 * 
	 * @param str
	 * @return
	 */
	public static String formatSpaces(String str) {
		return filterSpaces(str, true, true, true);
	}

	/**
	 * 提供方法：过滤字符串前后空格，多空格
	 * 
	 * @param str
	 * @param prefix
	 *            过滤字符串前缀含有空格
	 * @param multiple
	 *            字符串多空格转成一个空格
	 * @param suffix
	 *            过滤字符串后缀含有空格
	 * @return
	 */
	private static String filterSpaces(String str, boolean prefix, boolean multiple, boolean suffix) {

		if (isTrimEmpty(str)) {
			return "";
		}

		if (Pattern.matches("^\\s+$", str)) {
			return "";
		}

		String ragex_P = "^\\s+";
		String ragex_M = "\\s+";
		String ragex_S = "\\s+$";

		String tmp = str;

		if (prefix && suffix) {
			tmp = tmp.trim();
		} else {
			if (prefix) {
				Pattern p = Pattern.compile(ragex_P);
				Matcher m = p.matcher(tmp);

				tmp = m.replaceAll("");
			}

			if (suffix) {
				Pattern p = Pattern.compile(ragex_S);
				Matcher m = p.matcher(tmp);

				tmp = m.replaceAll("");
			}
		}

		if (multiple) {
			Pattern p = Pattern.compile(ragex_M);
			Matcher m = p.matcher(tmp);

			tmp = m.replaceAll(" ");
		}

		return tmp;
	}

}
