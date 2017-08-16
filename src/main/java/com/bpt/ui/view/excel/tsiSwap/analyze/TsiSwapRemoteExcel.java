package com.bpt.ui.view.excel.tsiSwap.analyze;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import java.util.List;

import org.apache.commons.net.ftp.FTPFile;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.configure.FtpHelper;
import com.bpt.entity.TSISwap;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;
import com.vaadin.server.StreamResource.StreamSource;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class TsiSwapRemoteExcel extends TsiSwapLocalExcel implements StreamSource {
	private String templateName;
	private TsiSwapBigExcel bigExcel;
	
	public TsiSwapRemoteExcel() {
		super();
	}
	
	@Override
	public InputStream getStream() {
		ByteArrayOutputStream source = new ByteArrayOutputStream();
		
		try {
			// 从FTP服务器读取模板文件
			FtpHelper ftpHelper = new FtpHelper("/ERP/Swap/");
			
			// 获取路径下所有的Excel文件
			FTPFile[] fileArr = ftpHelper.getFiles();
			
			if (ObjectUtils.isEmpty(fileArr))
				return new ByteArrayInputStream(source.toByteArray());
			
			// 获取最近Excel文件
			long lastModified = 0;
			FTPFile file = null;
			
			for (int i = 0; i < fileArr.length; i ++) {
				Calendar calendar = fileArr[i].getTimestamp();
				
				if (lastModified < calendar.getTimeInMillis()) {
					lastModified = calendar.getTimeInMillis();
					file = fileArr[i];
				}
			}
			
			this.templateName = file.getName();
			ftpHelper.retrieveFile(file.getName(), source);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		if (source.size() > 1024 * 1024) {
			bigExcel = new TsiSwapBigExcel();
			
			try {
				bigExcel.processOneSheet(source , "市场价格");
			} catch (Exception e) {
				e.printStackTrace();
				NotificationUtil.error("模版解析失败");
			}
		}
		
		return new ByteArrayInputStream(source.toByteArray());
	}

	public List<TSISwap> readData(ByteArrayInputStream source, int colStart, int colEnd) {
		if (bigExcel != null) {
			return getTSISwapList(bigExcel.getList(), colStart, colEnd);
		}
		
		// 创建文档对象
		Workbook book = null;

		try {
			if (source == null) {
				NotificationUtil.error("模版解析失败");
				throw new RuntimeException("模版解析失败");
			}

			if (FileUtil.getExtensionName(templateName).equals("xls")) {
				// 针对2003格式文件，需要先创建POI文件系统，然后在读取文档
				POIFSFileSystem poifsFileSystem = new POIFSFileSystem(source);
				book = new HSSFWorkbook(poifsFileSystem);
			} else if (FileUtil.getExtensionName(templateName).equals("xlsx")
					|| FileUtil.getExtensionName("").equals("xlsm")) {
				// 针对2007格式文件
				book = new XSSFWorkbook(new BufferedInputStream(source));
			} else {
				NotificationUtil.error("文件格式不支持");
				throw new RuntimeException("文件格式不支持");
			}

		} catch (IOException e) {
			e.printStackTrace();
			NotificationUtil.error("模版解析失败");
		}
		
		return analyzeWorkbook(book, colStart, colEnd);
	}
}
