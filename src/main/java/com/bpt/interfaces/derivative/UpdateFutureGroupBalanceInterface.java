package com.bpt.interfaces.derivative;

import java.io.File;
import java.io.FileFilter;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

import org.springframework.stereotype.Component;

import com.bpt.entity.DerivativeAccount;
import com.bpt.util.ERPException;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;

@Component
public class UpdateFutureGroupBalanceInterface extends FutureGroupBalanceInterface {
	
	public UpdateFutureGroupBalanceInterface() {
		super();
	}
	
	protected String analyzeFile(String path, DerivativeAccount account, 
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) throws Exception {
		File directory = new File(path);

		// 获取路径下所有的Excel文件
		File[] fileArr = directory.listFiles(new FileFilter() {
			public boolean accept(File file) {
				if (file.getName().endsWith(".txt") 
						&& file.getName().indexOf(StringConstants.Transaction_Future_Group_Update) != -1) {
					return true;
				}
				return false;
			}
		});
		
		if (ObjectUtils.isEmpty(fileArr)) {
			throw new ERPException(path + " 中没有找到扩展名为csv的文件.");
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
		
		String prefix = path + "\\" + file.getName() + " ";
		
		String msg = "";
		try {
			if (file.getName().endsWith(".txt")) {
				int year = file.getName().indexOf("20");
				String fileDate = file.getName().substring(year,year+8);
				SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
				Date yesterday = format.parse(fileDate);
				
				msg = super.analyzeCSV(file, yesterday, title, property,account);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		if (StringUtils.isTrimEmpty(msg))
			return "";

		return prefix + msg;
	}
}
