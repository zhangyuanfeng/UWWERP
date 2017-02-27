package com.bpt.ui.component;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configuration.FtpConfiguration;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.vaadin.server.StreamResource.StreamSource;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ExcelDownload implements StreamSource {
	@Autowired
	private FtpConfiguration ftpConfiguration;
	
	private String name;
	private Map<String, String> variableMap;
	
	public void init(String name, Map<String, String> variableMap) {
		this.name = name;
		this.variableMap = variableMap;
	}

	@Override
	public InputStream getStream() {
		if (StringUtils.isTrimEmpty(name)) {
			NotificationUtil.error("文件格式不支持");
			throw new RuntimeException("文件格式不支持");
		}

		String extensionName = name.substring(name.lastIndexOf(".") + 1);

		if (StringUtils.isTrimEmpty(extensionName)) {
			NotificationUtil.error("文件格式不支持");
			throw new RuntimeException("文件格式不支持");
		}

		extensionName = extensionName.toLowerCase();

		if (!extensionName.equals("xls") && !extensionName.equals("xlsx")) {
			NotificationUtil.error("文件格式不支持");
			throw new RuntimeException("文件格式不支持");
		}

		if (ObjectUtils.isEmpty(variableMap)) {
			NotificationUtil.error("模版变量配置错误");
			throw new RuntimeException("模版变量配置错误");
		}

		InputStream inputStream = null;
		FTPClient ftpClient = new FTPClient();

		try {
			// 连接FTP服务器
			ftpClient.connect(ftpConfiguration.getAddress(), ftpConfiguration.getPort());
			// 登录FTP服务器
			ftpClient.login(ftpConfiguration.getUsername(), ftpConfiguration.getPassword());
			// 获取FTP登录应答代码
			int replyCode = ftpClient.getReplyCode();
			// 验证是否登陆成功
			if (FTPReply.isPositiveCompletion(replyCode))
				// 切换目录
				ftpClient.changeWorkingDirectory("/ERP/template");

			inputStream = ftpClient.retrieveFileStream(name);
		} catch (IOException e) {
			e.printStackTrace();
			NotificationUtil.error("模版下载文件失败！请检查系统FTP设置,并确认FTP服务启动");
		} catch (Exception e) {
			e.getMessage();
			NotificationUtil.error("模版下载文件失败！请检查系统FTP设置,并确认FTP服务启动");
		}

		return download(extensionName, inputStream, ftpClient);
	}
		
	@SuppressWarnings("deprecation")
	private InputStream download (String extensionName, InputStream is, FTPClient ftpClient) {
		// 创建文档对象
		Workbook book = null;

		try {
			if (is == null) {
				NotificationUtil.error("模版解析失败");
				throw new RuntimeException("模版解析失败");
			}

			if (extensionName.equals("xls")) {
				// 针对2003格式文件，需要先创建POI文件系统，然后在读取文档
				POIFSFileSystem poifsFileSystem = new POIFSFileSystem(is);
				book = new HSSFWorkbook(poifsFileSystem);
			} else if (extensionName.equals("xlsx")) {
				// 针对2007格式文件
				book = new XSSFWorkbook(new BufferedInputStream(is));
			} else {
				NotificationUtil.error("文件格式不支持");
				throw new RuntimeException("文件格式不支持");
			}
			
			is.close();
			ftpClient.completePendingCommand();
		}catch (IOException e) {
			e.printStackTrace();
			NotificationUtil.error("模版解析失败");
		}

		// 获取文档的第一个工作表
		for (int s = 0; s < book.getNumberOfSheets(); s++) {
			Sheet sheet = book.getSheetAt(s);

			// 可用的最后一行
			int lastRowNum = sheet.getLastRowNum();
			// 遍历每一行数据
			for (int r = 0; r <= lastRowNum; r++) {
				// 获取指定数据行
				Row row = sheet.getRow(r);
				// 允许为空
				if (null == row)
					continue;

				// 可用的第一个单元格的序号
				int firstDataNum = row.getFirstCellNum();
				// 可用的最后一个单元格的序号
				int lastDataNum = row.getLastCellNum();
				// 遍历当前行中的每一个（可用）的单元格
				for (int c = firstDataNum; c < lastDataNum; c++) {
					// 获取单元各以及所在列的信息
					Cell cell = row.getCell(c);
					// 允许为空
					if (cell == null || cell.getCellType() != Cell.CELL_TYPE_STRING
							|| StringUtils.isTrimEmpty(cell.getStringCellValue())) {
						continue;
					}

					// 替换单元格内容
					String value = cell.getStringCellValue();

					Map<String, String> tmp = new HashMap<String, String>();
					Matcher matcher = Pattern.compile("\\$\\{[a-zA-Z0-9_]+!!\\}").matcher(value);
					while (matcher.find()) {
						tmp.put(matcher.group(), matcher.group().replaceAll("[^a-zA-Z0-9_]", ""));
					}

					if (ObjectUtils.isEmpty(tmp)) {
						continue;
					}

					for (String key : tmp.keySet()) {

						String variable = tmp.get(key);
						String replace = "";
						if (variableMap.containsKey(variable)) {
							replace = variableMap.get(variable);
						}

						Matcher m = Pattern.compile("\\$\\{" + variable + "!!\\}").matcher(value);
						value = m.replaceAll(replace);
					}

					// 写入单元格内容
					cell.setCellType(Cell.CELL_TYPE_STRING);
					cell.setCellValue(value);
				}
			}
		}

		ByteArrayOutputStream buffer = null;

		try {
			buffer = new ByteArrayOutputStream();
			book.write(buffer);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return new ByteArrayInputStream(buffer.toByteArray());
	}

}
