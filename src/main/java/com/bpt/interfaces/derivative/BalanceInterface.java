package com.bpt.interfaces.derivative;
 
import java.io.File;
import java.io.FileFilter;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
 
import com.bpt.BPTSettings;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.service.DerivativeAccountService;
import com.bpt.service.DerivativeBalanceService;
import com.bpt.util.ERPException;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.analysis.WordAnalysis;
 
@Component
public class BalanceInterface {
    
    @Autowired
    private DerivativeAccountService derivativeAccountService;
    @Autowired
    BPTSettings bptSettings;
    @Autowired
    private DerivativeBalanceService derivativeBalanceService;
    
    public void readData(String path) {
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		String date = format.format(new Date());
		
		File dir = new File(path+ "\\" + date);
		if (!dir.exists() || !dir.isDirectory()) {
			throw new ERPException(path+ "\\" + date + " 非有效路径.");
		}
                
        Map<String, DerivativeAccount> dirMap = new HashMap<>();
        
        // 获取路径下所有的 文件夹
        dir.listFiles(new FileFilter() {
            public boolean accept(File file) {
                if (file.isDirectory()) {
					File dirNext = new File(path + "\\" + date + "\\" + file.getName());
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
            throw new ERPException(path + " 没有有效二级目录(格式:\\(账号)\\"+  date +").");
        
        // 所有的字段信息
        HashMap<String, String> title = bptSettings.getExcelTitleConfigByClassName("DerivativeBalance");
        HashMap<String, HashMap<String, String>> property = bptSettings.getExcelColumnPropertyByClassName("DerivativeBalance");
        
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
    
	public void readAccountData(String path, DerivativeAccount initaccount) {
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		String date = format.format(new Date());
		
		File dir = new File(path+ "\\" + date);
		if (!dir.exists() || !dir.isDirectory()) {
			throw new ERPException(path+ "\\" + date + " 非有效路径.");
		}
                
        Map<String, DerivativeAccount> dirMap = new HashMap<>();
        
        // 获取路径下所有的 文件夹
        dir.listFiles(new FileFilter() {
            public boolean accept(File file) {
                if (file.isDirectory()) {
					File dirNext = new File(path + "\\" + date + "\\" + file.getName());
					if  (!dirNext.exists() || !dirNext.isDirectory())
						return false;
					
					DerivativeAccount account = derivativeAccountService.findByName(file.getName());
					if (account == null && account.getId().intValue()!=initaccount.getId())
						return false;
					
					dirMap.put(date + "\\" + file.getName(), account);
                    return true;
                }
                return false;
            }
        });
        
        if (ObjectUtils.isEmpty(dirMap))
            throw new ERPException(path + " 没有有效二级目录(格式:\\(账号)\\"+  date +").");
        
        // 所有的字段信息
        HashMap<String, String> title = bptSettings.getExcelTitleConfigByClassName("DerivativeBalance");
        HashMap<String, HashMap<String, String>> property = bptSettings.getExcelColumnPropertyByClassName("DerivativeBalance");
        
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
    
    private String analyzeFile(String path, DerivativeAccount account, 
            HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) throws Exception {
        SimpleDateFormat format = new SimpleDateFormat("yyMMdd");
        
        File directory = new File(path);
        // 获取路径下所有的Excel文件
        File[] fileArr = directory.listFiles(new FileFilter() {
            public boolean accept(File file) {
                if ((file.getName().endsWith(".doc")
                        || file.getName().endsWith(".docx")
                        ) && (file.getName().indexOf(format.format(new Date())) != -1 
                        || file.getName().indexOf("20" + format.format(new Date())) != -1)) {
                    return true;
                }
                return false;
            }
        });
        
        if (ObjectUtils.isEmpty(fileArr)) {
            throw new ERPException(path + " 中没有找到Word文件.");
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
            msg = analyzeWord(file, account, title, property);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        if (!StringUtils.isTrimEmpty(msg))
            msg = prefix + msg;
        
        if (StringUtils.isTrimEmpty(msg))
            return "";
 
        return prefix + msg;
    }
    
    private String analyzeWord(File word, DerivativeAccount account, 
            HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) throws Exception  {
        List<List<String>> list = new ArrayList<>();
        
        try {
            WordAnalysis analysis = new WordAnalysis();
            analysis.process(word);
            
            List<String> dataList = analysis.getList();
            
            listFormat(list, dataList, title, property);
 
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        if (ObjectUtils.isEmpty(list))
            return "解析失败.";
        
        return analyzeList(list, account, title, property);
    }
    
    private void listFormat(List<List<String>> list, List<String> dataList, 
            HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) {
        if (ObjectUtils.isEmpty(dataList))
            return ;
        
        Map<String, String> keySet = new HashMap<>();
        
        Iterator<Entry<String, String>> iterator = title.entrySet().iterator();
        while (iterator.hasNext()) {
            Entry<String, String> entry = iterator.next();
            
            if (property.containsKey(entry.getValue())) {
                keySet.put(entry.getKey(), property.get(entry.getValue()).get("type"));
            }
        }
        
        if (ObjectUtils.isEmpty(keySet))
            return ;
        
        List<String> tiltle = new ArrayList<>();
        List<String> value = new ArrayList<>();
        
        for (String tmp : dataList) {
            Map<String, String> map = dataFormat(tmp, keySet);
            
            if (map.containsKey("key") && map.containsKey("value")) {
                tiltle.add(map.get("key"));
                value.add(map.get("value"));
            }
        }
        
        if (tiltle.size() > 0) {
            list.add(tiltle);
            list.add(value);
        }
    }
    
    private Map<String, String> dataFormat(String tmp, Map<String, String> keySet) {
        Map<String, String> map = new HashMap<>();
        
        if (StringUtils.isTrimEmpty(tmp) || ObjectUtils.isEmpty(keySet))
            return map;
        
        Matcher m = Pattern.compile("^[\\+\\-\\*/\\=]\\s*").matcher(tmp.trim());
        String line = m.replaceAll("");
        
        Iterator<Entry<String, String>> iterator = keySet.entrySet().iterator();
        while (iterator.hasNext()) {
            Entry<String, String> entry = iterator.next();
            
            if (!StringUtils.isTrimEmpty(entry.getValue())) {
                boolean has = false;
                
                String ragex = "^" + entry.getKey() + "\\s*[\\=\\:：]?";
                Matcher matcher = Pattern.compile(ragex).matcher(line);
                while (matcher.find()) {
                    has = true;
                }
                
                String value = "";
                
                if (has) {
                    map.put("key", entry.getKey());
                    
                    if (entry.getValue().equals("NumberColumn")) {
                        int count = 0;
                        matcher = Pattern.compile("[+-]?(\\d{1,3}[,，]?)?(\\d{3}[,，]?)*\\d{3}(\\.\\d*)?").matcher(line);
                        while (matcher.find()) {
                            if (count == 0) {// 取第一个值
                                value = matcher.group();
                            } else 
                                break;
                            
                            count ++;
                        }
                        
                        if (count == 0) {
                            count = 0;
                            matcher = Pattern.compile("[-+]?\\d+(.\\d*)?").matcher(line);
                            while (matcher.find()) {
                                if (count == 0) {
                                    value = matcher.group();
                                } else 
                                    break;
                                
                                count ++;
                            }
                        }
                    }
                    
                    map.put("value", value.replaceAll("[,，]", ""));
                    
                    break;
                }
            }
        }
        
        return map;
    }
    
    private String analyzeList(List<List<String>> list, DerivativeAccount account, 
            HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) {
        int row = -1;
        // 所有的列信息,以列编号——列信息的形式保存
        Map<Integer, HashMap<String, String>> columnMap = null;
        
        for (int rowNum = 0; rowNum < list.size(); rowNum ++) {
            // 获取指定数据行
            List<String> datas = list.get(rowNum);
            // 允许为空
            if (ObjectUtils.isEmpty(datas))
                continue;
            
            if (columnMap == null) {
                columnMap = buildColumnMap(datas, title, property);
                if (columnMap != null) {
                    row = rowNum;
                    break;
                }
            }
        }
        
        if (row == -1)
            return "解析数据空.";
 
        StringBuffer msg = new StringBuffer();
        
        // 遍历每一行数据
        for (int i = row + 1; i < list.size(); i++) {
            // 获取指定数据行
            List<String> datas = list.get(i);
            // 允许为空
            if (ObjectUtils.isEmpty(datas))
                continue;
 
            DerivativeBalance tmp = buildDerivativeBalance(account, columnMap, datas);
            if (tmp != null) {
                derivativeBalanceService.save(tmp);
            }
        }
        
        return msg.toString();
    }
    
    private Map<Integer, HashMap<String, String>> buildColumnMap(List<String> datas, 
            HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) {
        if (ObjectUtils.isEmpty(datas)) {
            return null;
        }
        
        // 存放列信息的Map
        Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
        
        String name = null;
        HashMap<String, String> tmp = null;
        HashSet<String> has = new HashSet<String>();
        
        // 遍历列
        for (int i = 0; i < datas.size(); i++) {
            name = datas.get(i);
            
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
    
    private DerivativeBalance buildDerivativeBalance(DerivativeAccount account, 
            Map<Integer, HashMap<String, String>> columnMap, List<String> datas) {
        DerivativeBalance derivativeBalance = new DerivativeBalance();
        derivativeBalance.setTradeDate(new Date());
        derivativeBalance.setAccount(account);
        
        Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
        map.putAll(columnMap);
        
        for (int j = 0; j < datas.size(); j++) {
            // 非解析列
            if (!columnMap.containsKey(j))
                continue;
            
            // 获取单元各以及所在列的信息
            String data = datas.get(j);
            HashMap<String, String> excelColumn = columnMap.get(j);
            map.remove(j);
            
            String msg = "";
            
            // 根据数据类型分别处理
            switch (excelColumn.get("type")) {
            case "NumberColumn":
                msg = setNumberColumn(derivativeBalance, excelColumn, data);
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
            
        return derivativeBalance;
    }
    
    private String setNumberColumn(DerivativeBalance derivativeBalance, 
            HashMap<String, String> excelColumn, String data) {
        String prompt = "";
        String criteria = data;
        
        switch (excelColumn.get("name")) {
        case "balanceAmount":
            BigDecimal balanceAmount = null;
 
            if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
                balanceAmount = new BigDecimal(criteria);
 
                derivativeBalance.setBalanceAmount(balanceAmount);
            }
 
            if (excelColumn.get("isNeed").equals("Y") && balanceAmount == null) {
                prompt = excelColumn.get("name") + " can not be empty.";
                if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
                    prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
            }
            break;
        case "depositAmount":
            BigDecimal depositAmount = null;
 
            if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
                depositAmount = new BigDecimal(criteria);
 
                derivativeBalance.setDepositAmount(depositAmount);
            }
 
            if (excelColumn.get("isNeed").equals("Y") && depositAmount == null) {
                prompt = excelColumn.get("name") + " can not be empty.";
                if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
                    prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
            }
            break;
        case "tradeCost":
            BigDecimal tradeCost = null;
 
            if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
                tradeCost = new BigDecimal(criteria);
 
                derivativeBalance.setTradeCost(tradeCost);
            }
 
            if (excelColumn.get("isNeed").equals("Y") && tradeCost == null) {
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
}