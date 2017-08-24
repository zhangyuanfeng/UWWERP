package com.bpt.interfaces;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.BPTSettings;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.Item;
import com.bpt.service.DerivativeAccountService;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.DerivativeStockBalanceDetailService;
import com.bpt.service.DerivativeStockBalanceService;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;

@Component
public class StockInterface {
	
	@Autowired
	private DerivativeAccountService derivativeAccountService;
	@Autowired
	BPTSettings bptSettings;
	@Autowired
	private DerivativeProductService derivativeProductService;
	@Autowired
	private DerivativeStockBalanceService stockBalanceService;
	@Autowired
	private DerivativeStockBalanceDetailService stockBalanceDetailService;

	public void readData() {
		Item directory = ItemEnum.getInstance().STOCK_FOLDER.getItem();
		String path = directory.getDescription();
		
		File dir = new File(path);
		if (!dir.isDirectory()) {
			throw new RuntimeException("模版路径解析失败");
		}
		
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		
		String date = format.format(new Date());
				
		Map<String, DerivativeAccount> dirMap = new HashMap<>();
		
		// 获取路径下所有的 文件夹
		dir.listFiles(new FileFilter() {
			public boolean accept(File file) {
				if (file.isDirectory()) {
					File dirNext = new File(path + "/" + file.getName() + "/" + date);
					if  (!dirNext.exists() || !dirNext.isDirectory())
						return false;
					
					DerivativeAccount account = derivativeAccountService.findByName(file.getName());
					if (account == null)
						return false;
					
					dirMap.put(file.getName() + "/" + date, account);
					return true;
				}
				return false;
			}
		});
		
		Iterator<Entry<String, DerivativeAccount>> iterator = dirMap.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, DerivativeAccount> entry = iterator.next();
			
			analyzeFile(path + "/" + entry.getKey(), entry.getValue());
		}
	}
	
	private void analyzeFile(String path, DerivativeAccount account) {
		File directory = new File(path);
		// 获取路径下所有的Excel文件
		File[] fileArr = directory.listFiles(new FileFilter() {
			public boolean accept(File file) {
				if (file.getName().endsWith(".xls") 
						|| file.getName().endsWith(".xlsx") 
						|| file.getName().endsWith(".xlsm")
						|| file.getName().indexOf(StringConstants.Stock_File_Name) != -1) {
					return true;
				}
				return false;
			}
		});
		
		if (ObjectUtils.isEmpty(fileArr)) {
			return ;
		}
		
		// 获取最近Excel文件
		long lastModified = 0;
		File file = null;
		
		for (int i = 0; i < fileArr.length; i ++) {
			if (lastModified < fileArr[i].lastModified()) {
				lastModified = fileArr[i].lastModified();
				file = fileArr[i];
			}
		}
		
		// 创建文档对象
		Workbook book = null;
		
		try {
			FileInputStream fileInputStream = new FileInputStream(file);
			
			if (FileUtil.getExtensionName(file.getName()).equals("xls")) {
				// 针对2003格式文件，需要先创建POI文件系统，然后在读取文档
				book = new HSSFWorkbook(new BufferedInputStream(fileInputStream));
			} else if (FileUtil.getExtensionName(file.getName()).equals("xlsx")
					|| FileUtil.getExtensionName(file.getName()).equals("xlsm")) {
				// 针对2007格式文件
				book = new XSSFWorkbook(new BufferedInputStream(fileInputStream));
			} else {
				throw new RuntimeException("文件格式不支持");
			}
			
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} 

		analyzeWorkbook(book);
	}
	
	private void analyzeWorkbook(Workbook book) {
		
	}
}
