package com.bpt.ui.view.physical.Contract.MainDetail.template;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ContractExcelTemplate implements ContractTemplate {

	private Contract contract;
	private String templateName;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private FtpService ftpService;	
	@Autowired
	private CommodityService commodityService;
	
	private final Logger logger = LoggerFactory.getLogger(ContractExcelTemplate.class);

	public void initData(Contract contract, String templateName) {
		this.templateName = templateName;
		this.contract = contract;
	}

	private Map<String, Object> buildData() {
		// 查询出合同主项的子项信息
		List<Contractresource> contractResources = contractresourceService.findByContract(contract);

		// 将信息转换称Map
		Map<String, Object> contractMap = new HashMap<>();

		// 主项
		Map<String, String> contractMain = new HashMap<>();
		contractMap.put("contractMain", contractMain);
		contractMain.put("${ContractNo}", contract.getContractId());
		contractMain.put("${Role}", contract.getRoleId().getName());
		contractMain.put("${CounterParty}", contract.getCounterpartyId().getCompanyName());
		contractMain.put("${Operator}",
				contract.getOperationUserId().getLastname() + contract.getOperationUserId().getFirstname());

		// 资源
		List<Map<String, String>> commodityList = new ArrayList<>();
		contractMap.put("commodityList", commodityList);

		for (Contractresource resource : contractResources) {
			Map<String, String> commodity = new HashMap<>();
			commodityList.add(commodity);
			commodity.put("${ResourceNo}", resource.getResourceRef());
			commodity.put("${Commodity}", commodityService.findById(resource.getCommodityId()).getName());
			commodity.put("${Quantity}", resource.getQuantity().toString());
		}

		return contractMap;
	}

	@Override
	public InputStream getStream() {

		Map<String, Object> map = buildData();
		ByteArrayOutputStream source = new ByteArrayOutputStream();
		ByteArrayOutputStream target = new ByteArrayOutputStream();
		try {
			// 从FTP服务器读取模板文件
			ftpService.retrieveFile("Template", templateName, source);
			// 将文件与数据整合
			fillDoc(new ByteArrayInputStream(source.toByteArray()), target, map);
			return new ByteArrayInputStream(target.toByteArray());
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
			return null;
		}
		

	}

	@SuppressWarnings("unchecked")
	private void fillDoc(ByteArrayInputStream source, ByteArrayOutputStream target, Map<String, Object> map) {
		Map<String, String> contractMain = (Map<String, String>) map.get("contractMain");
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
			} else if (FileUtil.getExtensionName(templateName).equals("xlsx")) {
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
					Matcher matcher = Pattern.compile("\\$\\{[a-zA-Z0-9_]+\\}").matcher(value);
					while (matcher.find()) {
						tmp.put(matcher.group(), matcher.group().replaceAll("[^a-zA-Z0-9_]", ""));
					}

					if (ObjectUtils.isEmpty(tmp)) {
						continue;
					}

					for (String key : tmp.keySet()) {
						String variable = tmp.get(key);
						String replace = "";
						// if (contractMain.containsKey(variable)) {
						// replace = contractMain.get(variable);
						// }
						if (contractMain.containsKey(key)) {
							replace = contractMain.get(key);
						}
						Matcher m = Pattern.compile("\\$\\{" + variable + "\\}").matcher(value);
						value = m.replaceAll(replace);
					}

					// 写入单元格内容
					cell.setCellType(Cell.CELL_TYPE_STRING);
					cell.setCellValue(value);
				}
			}
		}

		try {
			book.write(target);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

}
