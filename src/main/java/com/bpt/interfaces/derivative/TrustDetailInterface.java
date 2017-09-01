package com.bpt.interfaces.derivative;

import java.io.File;
import java.io.FileFilter;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.BPTSettings;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeFutureGroupBalance;
import com.bpt.entity.DerivativePosition;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeProductPrice;
import com.bpt.entity.DerivativeStockBalance;
import com.bpt.entity.DerivativeTrust;
import com.bpt.entity.DerivativeTrustDetail;
import com.bpt.entity.Item;
import com.bpt.service.DerivativeAccountService;
import com.bpt.service.DerivativeBalanceService;
import com.bpt.service.DerivativeFutureGroupBalanceService;
import com.bpt.service.DerivativePositionService;
import com.bpt.service.DerivativeProductPriceService;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.DerivativeStockBalanceService;
import com.bpt.service.DerivativeTrustDetailService;
import com.bpt.service.DerivativeTrustService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.util.ERPException;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.analysis.CSVAnalysis;
import com.bpt.util.analysis.ComCSVAnalysis;
import com.constant.ItemGroupConst;
import com.constant.StringConstants;

@Component
public class TrustDetailInterface {
	
	@Autowired
	private DerivativeAccountService derivativeAccountService;
	@Autowired
	BPTSettings bptSettings;
	@Autowired
	private DerivativeTrustService derivativeTrustService;
	@Autowired
	private DerivativeTrustDetailService derivativeTrustDetailService;
	@Autowired
	private DerivativeStockBalanceService derivativeStockBalanceService;
	@Autowired
	private DerivativeBalanceService derivativeBalanceService;
	@Autowired
	private DerivativePositionService derivativePositionService;
	@Autowired
	private DerivativeProductPriceService derivativeProductPriceService;
	@Autowired
	private ItemService itemService;
    @Autowired
    private ItemGroupService itemGrpSvc;
	@Autowired
	private DerivativeFutureGroupBalanceService derivativeFutureGroupBalanceService;
	
	public void readData(String path) {
		
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		String date = format.format(new Date());
		File dir = new File(path+"\\"+date);
		Map<String, DerivativeAccount> dirMap = new HashMap<>();
		
		if (!dir.exists() || !dir.isDirectory()) {
			throw new ERPException(path + " 非有效路径.");
		}
		// 获取路径下所有的 文件夹
		dir.listFiles(new FileFilter() {
			public boolean accept(File file) {
				if (file.isDirectory()) {
					File dirNext = new File(path+"\\"+date +"\\" + file.getName());
					if  (!dirNext.exists() || !dirNext.isDirectory())
						return false;
					
					DerivativeAccount account = derivativeAccountService.findByName(file.getName());
					if (account == null)
						return false;
			
					
					dirMap.put(date + "\\" + file.getName(), account);
					return true;
				}
				return false;
			}
		});
		
		if (ObjectUtils.isEmpty(dirMap))
			throw new ERPException(path +"\\"+date +" 没有有效二级目录(格式:\\(账号)\\");
		
		// 所有的字段信息
		HashMap<String, String> title = bptSettings.getExcelTitleConfigByClassName("DerivativeTrustDetail");
		HashMap<String, HashMap<String, String>> property = bptSettings.getExcelColumnPropertyByClassName("DerivativeTrustDetail");
		
		StringBuffer msg = new StringBuffer();
		
		Iterator<Entry<String, DerivativeAccount>> iterator = dirMap.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, DerivativeAccount> entry = iterator.next();
			
			try {
				String tmp = analyzeFile(path + "\\" + entry.getKey(), entry.getValue(), title, property);
				if (!StringUtils.isTrimEmpty(tmp))
					msg.append(tmp);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		if (msg.length() > 0)
			throw new ERPException(msg.toString());
	}
	
	protected String analyzeFile(String path, DerivativeAccount account, 
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) throws Exception {
		File directory = new File(path);

		// 获取路径下所有的Excel文件
		File[] fileArr = directory.listFiles(new FileFilter() {
			public boolean accept(File file) {
				if ((file.getName().endsWith(".xls")
						||file.getName().endsWith(".csv") )
						&& file.getName().indexOf(StringConstants.Trust_Detail) != -1) {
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
		
		String fileName = file.getName();
		
		File csv = null;
		if (fileName.endsWith(".xls")) {
			String csvName = fileName.substring(0, fileName.lastIndexOf("xls")) + "csv";
			csv = new File(path + "\\" + csvName);
			if (csv.exists())
				csv.delete(); 
			
			// 转化成csv文件
			if (!file.renameTo(csv)) 
				throw new ERPException(prefix + "转csv文件失败.");
		} else {
			csv = file;
		}
		
		String msg = "";
		try {
			msg = analyzeCSV(csv, title, property,account);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		if (StringUtils.isTrimEmpty(msg))
			return "";

		return prefix + msg;
	}
	
	protected String analyzeCSV(File csv,
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property,DerivativeAccount account) throws Exception {
		List<String[]> list = new ArrayList<>();
		
		try {
			CSVAnalysis analysis = new CSVAnalysis();
			analysis.process(csv);
			
			list = analysis.getList();

		} catch (Exception e) {
			e.printStackTrace();
		}
		
		if (ObjectUtils.isEmpty(list))
			return "解析失败.";
		
		return analyzeList(list,title, property,account);
	}
	
	private String analyzeList(List<String[]> list,
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property, DerivativeAccount account) throws Exception {
		int row = -1;
		// 所有的列信息,以列编号——列信息的形式保存
		Map<Integer, HashMap<String, String>> columnMap = null;
		
		for (int rowNum = 0; rowNum < list.size(); rowNum ++) {
			// 获取指定数据行
			String[] arr = list.get(rowNum);
			// 允许为空
			if (ObjectUtils.isEmpty(arr))
				continue;
			
			if (columnMap == null) {
				columnMap = buildColumnMap(arr, title, property);
				if (columnMap != null) {
					row = rowNum;
					break;
				}
			}
		}
		
		if (row == -1)
			return "解析标题数据空.";

		List<DerivativeTrustDetail> tmpList = new ArrayList<>();
		
		// 遍历每一行数据
		for (int i = row + 1; i < list.size(); i++) {
			// 获取指定数据行
			String[] arr = list.get(i);
			// 允许为空
			if (ObjectUtils.isEmpty(arr))
				continue;

			DerivativeTrustDetail tmp = buildDerivativeFutureGroupBalance(columnMap, arr);
			if (tmp != null) {
				tmpList.add(tmp);
			}
		}
		
		if (ObjectUtils.isEmpty(tmpList))
			return "解析数据空.";

		try {		
				for (DerivativeTrustDetail data : tmpList) {
					DerivativeTrustDetail has = derivativeTrustDetailService.findByTradeDateAndDerivativeTrust(data.getTradeDate(),data.getDerivativeTrust());
					if(has == null){
						DerivativeTrust trust = data.getDerivativeTrust();
						
						BigDecimal totalMagFee = derivativeTrustDetailService.findSumManageFeeByTrust(trust.getId());
						BigDecimal totalTrustFee = derivativeTrustDetailService.findSumTrustFeeByTrust(trust.getId());
						BigDecimal totalOSFee = derivativeTrustDetailService.findSumOutsourcingFeeByTrust(trust.getId());
						
						DerivativeStockBalance stockBalance = derivativeStockBalanceService.findByLastTradeDateAndAccount(trust.getDerivativeAccount().getId());
						
						DerivativeBalance futureBalance = derivativeBalanceService.findLatestSetByAccount(trust.getDerivativeAccount().getId());
						
						DerivativeTrustDetail trustDetail = derivativeTrustDetailService.findLastTradeDateByTrust(trust.getId());
						
						data.setManageFee(data.getTrustTotalAmount().multiply(trust.getManageFeeRate()).divide(new BigDecimal("365"),2,BigDecimal.ROUND_HALF_UP));
						data.setTrustFee(data.getTrustTotalAmount().multiply(trust.getTrustFeeRate()).divide(new BigDecimal("365"),2,BigDecimal.ROUND_HALF_UP));
						data.setOutsourcingFee(data.getTrustTotalAmount().multiply(trust.getOutsourcingFeeRate()).divide(new BigDecimal("365"),2,BigDecimal.ROUND_HALF_UP));
						BigDecimal gcAmount = 
								data.getTrustTotalAmount().subtract(trust.getInitialAmount()).add(totalMagFee).add(totalTrustFee)
								.add(totalOSFee).subtract(futureBalance.getBalanceAmount().subtract(trust.getInitialFutureAmount()))
										.subtract(stockBalance.getRealProfitAmount().add(stockBalance.getUnrealProfitAmount()));
						
						data.setGcAmount(gcAmount.setScale(2, BigDecimal.ROUND_HALF_UP));
						
						BigDecimal leverageAmount = new BigDecimal("0");
						
						List<DerivativePosition> positionGroupList = 
								derivativePositionService.findProductGroupByAccountAndTradeDate(trust.getDerivativeAccount(), data.getTradeDate());
						BigDecimal plus = new BigDecimal("0");
						BigDecimal minus = new BigDecimal("0");
						List<Integer> futureGroupList = new Vector();
						for(DerivativePosition positionGroup:positionGroupList){
							if(futureGroupList.contains(positionGroup.getProduct().getFutureGroup())){
								continue;
							}else{
								futureGroupList.add(positionGroup.getProduct().getFutureGroup());
							}
							List<DerivativePosition> positionList =
							derivativePositionService.findByAccountAndTradeDateAndFutureType(trust.getDerivativeAccount(), data.getTradeDate(),positionGroup.getProduct().getFutureGroup());
							BigDecimal total = new BigDecimal("0");
							BigDecimal totalPlus = new BigDecimal("0");
							BigDecimal totalMins= new BigDecimal("0");
							for(DerivativePosition position:positionList){
								DerivativeProductPrice price = derivativeProductPriceService.findByProductAndTradeDate(position.getProduct(), position.getTradeDate());
								if(position.getLot()>0){
									totalPlus = totalPlus.add(price.getClosePrice().multiply(new BigDecimal(position.getProduct().getLotVolume())).multiply(new BigDecimal(position.getLot())));
								}else{
									totalMins = totalMins.add(price.getClosePrice().multiply(new BigDecimal(position.getProduct().getLotVolume())).multiply(new BigDecimal(position.getLot())));
								}
							}
							total = totalPlus.add(totalMins);
							if(total.compareTo(new BigDecimal("0"))>0){
								total = total.add(totalMins.multiply(new BigDecimal("-0.2")));
								plus = plus.add(total);
							}else{
								total = total.add(totalPlus.multiply(new BigDecimal("-0.2")));
								minus = minus.add(total);
							}
						}
						
						leverageAmount = plus.add(minus);
						if(leverageAmount.compareTo(new BigDecimal("0"))>0){
							leverageAmount = leverageAmount.add(minus.multiply(new BigDecimal("-0.2")));
						}else{
							leverageAmount = leverageAmount.add(plus.multiply(new BigDecimal("-0.2")));
						}
						
						data.setLeverage(leverageAmount.divide(trust.getInitialAmount(), 6, BigDecimal.ROUND_HALF_UP));
						data.setDeposit(futureBalance.getDepositAmount().divide(trustDetail.getTrustTotalAmount(),8,BigDecimal.ROUND_HALF_UP));
						derivativeTrustDetailService.save(data);
					}
				}

		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return "";
	}
	
	private Map<Integer, HashMap<String, String>> buildColumnMap(String[] arr, 
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) {
		if (ObjectUtils.isEmpty(arr)) {
			return null;
		}
		
		// 存放列信息的Map
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
		
		String name = null;
		HashMap<String, String> tmp = null;
		HashSet<String> has = new HashSet<String>();
		
		// 遍历列
		for (int i = 0; i < arr.length; i++) {
			name = arr[i];
			if (!title.containsKey(name)) {
				continue;
			}
				
			// 将每一列的字段存起来
			tmp = new HashMap<String, String>();
			tmp.put("name", title.get(name));
			tmp.putAll(property.get(title.get(name)));
			
			map.put(i, tmp);
			
			// 记录获得列
			has.add(title.get(name));
		}
		
		// 判断数据是否齐全
		Iterator<Entry<String, HashMap<String, String>>> iterator = property.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, HashMap<String, String>> entry = iterator.next();
			
			tmp = entry.getValue();
			
			if (tmp.get("isNeed").equals("Y") && !has.contains(entry.getKey())) {
				return null;
			}
		}
		
		return map;
	}
	
	private DerivativeTrustDetail buildDerivativeFutureGroupBalance( 
			Map<Integer, HashMap<String, String>> columnMap, String[] arr) {
		DerivativeTrustDetail derivativeTrsutDetail = new DerivativeTrustDetail();
		
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
		map.putAll(columnMap);
		
		for (int j = 0; j < arr.length; j++) {
			// 非解析列
			if (!columnMap.containsKey(j))
				continue;
			
			// 获取单元各以及所在列的信息
			String data = arr[j];
			HashMap<String, String> excelColumn = columnMap.get(j);
			map.remove(j);
			
			String msg = "";
			
			// 根据数据类型分别处理
			switch (excelColumn.get("type")) {
			case "NumberColumn":
				msg = setNumberColumn(derivativeTrsutDetail, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "ForeignColumn":
				msg = setForeignColumn(derivativeTrsutDetail, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "DateColumn":
				msg = setDateColumn(derivativeTrsutDetail, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			default:
				break;
			}
		}
			
		for (HashMap<String, String> tmp : map.values()) {
			if (!tmp.get("name").equals("positionType") && tmp.get("isNeed").equals("Y")) {
				return null;
			}
		}
			
		return derivativeTrsutDetail;
	}
	
	private String setDateColumn(DerivativeTrustDetail trustDetail, HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;
		switch (excelColumn.get("name")) {
		case "tradeDate":
			Date totalCost = null;
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				try {
					totalCost = sdf.parse(criteria);
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				trustDetail.setTradeDate(totalCost);
			}

			if (excelColumn.get("isNeed").equals("Y") && totalCost == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		default:
			break;
		}
		
		return prompt;
	}
	
	private String setNumberColumn(DerivativeTrustDetail trustDetail, HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;
		switch (excelColumn.get("name")) {
		case "totalAmount":
			BigDecimal totalCost = null;
			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				totalCost = new BigDecimal(criteria);

				trustDetail.setTrustTotalAmount(totalCost);;
			}

			if (excelColumn.get("isNeed").equals("Y") && totalCost == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		default:
			break;
		}
		
		return prompt;
	}
	
	private String setForeignColumn(DerivativeTrustDetail trustDetail, 
			HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;
		switch (excelColumn.get("name")) {
		case "trustCode":
			DerivativeTrust trust = derivativeTrustService.findByTrustCode(data);
			
			if (trust != null){
				trustDetail.setDerivativeTrust(trust);
			}
			if (excelColumn.get("isNeed").equals("Y")&&trust==null) {
				prompt = excelColumn.get("name") + "[" + criteria + "]'s FutureGroup does not exist.";
			}
			break;
		default:
			break;
		}
		
		return prompt;
	}
}
