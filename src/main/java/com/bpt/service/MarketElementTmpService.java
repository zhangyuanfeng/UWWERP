package com.bpt.service;

import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.bpt.BPTSettings;
import com.bpt.entity.Item;
import com.bpt.entity.MarketElement;
import com.bpt.entity.MarketElementTmp;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.User;
import com.bpt.repositorySHARE.MarketElementRepository;
import com.bpt.repositorySHARE.MarketElementTmpRepository;
import com.bpt.ui.view.excel.market.MarketElementPdfHandler;
import com.bpt.util.FileUtil;
import com.bpt.util.ObjectUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;

@Service
public class MarketElementTmpService {

	@Autowired
	private MarketElementTmpRepository marketElementTmpRepository;
	@Autowired
	private MarketElementRepository marketElementRepository;
	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private MarketElementPdfHandler marketElementPdfHandler;
	@Autowired
	private MarketElementTmpService marketElementTmpService;
	@Autowired
	private UserService userService;
    @Autowired
    BPTSettings bptSettings;
	
	private final Logger logger = LoggerFactory.getLogger(MarketElementTmpService.class);

	public MarketElementTmp findById(int id) {
		return marketElementTmpRepository.findById(id);
	}

	public MarketElementTmp save(MarketElementTmp marketElementTmp) {
		return marketElementTmpRepository.save(marketElementTmp);
	}

	public void autoalculation(User user) {
		/*
		 * 1.要自动计算并存入数据库中历史数据 LP_W的值 2. 每次上传周三的LP_D的数值的时候自动计算 LP_W的值。并一起提交审批
		 * 3.LP_W 为每周四到下周三的 LP_D的平均值。
		 */
		Boolean ship = false;
		Boolean marketData = false;
		Calendar c = Calendar.getInstance();
		List<MarketElementTmp> marketElementTmpList = findAll();
		Date elementDate = new Date();
		for (MarketElementTmp marketElementTmp : marketElementTmpList) {
			c.setTime(marketElementTmp.getDate());
			elementDate = marketElementTmp.getDate();
			// 如果当前临时表中存在LP_D 且日期为周三，即 需要计算LP_W的值
			if(marketElementTmp.getElement().getShip()!=null){
				ship = true;
			}else{
				marketData = true;
			}
			
			if (marketElementTmp.getElement().getComponentCode().equals("LP_D") && c.get(Calendar.DAY_OF_WEEK) == 4) {
				SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
				MarketElementTmp tem = findByDateAndAlement(df.format(marketElementTmp.getDate()),
						priceComponentService.findById(ItemConstants.LP_W));
				// 如果此时临时表中上传了LP_W 则覆盖
				if (tem != null) {
					tem.setValue(marketElementTmp.getValue());
					save(tem);
				} else {
					// 将LP_W这条数据插入到临时表中
					MarketElementTmp market = new MarketElementTmp();
					market.setValue(marketElementTmp.getValue());
					market.setDate(marketElementTmp.getDate());
					market.setElement(priceComponentService.findById(27));
					save(market);
				}

			}
		}
		
		if(ship){
			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey("NoticeOfApproveShip").latestVersion().singleResult();
			Map<String, String> variables = new HashMap<String, String>();
			variables.put("eventType", "ShipIndex");
			variables.put("eventUser", user.getUserid());
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			variables.put("eventId", sdf.format(elementDate));
	
			formService.submitStartFormData(processDefintition.getId(), variables);
		}
		if(marketData){
			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey("NoticeOfApprove").latestVersion().singleResult();
			Map<String, String> variables = new HashMap<String, String>();
			variables.put("eventType", "MarketIndex");
			variables.put("eventUser", user.getUserid());
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			variables.put("eventId", sdf.format(elementDate));
	
			formService.submitStartFormData(processDefintition.getId(), variables);
		}
	}

	public void saveMarketElementTmp(List<MarketElementTmp> marketElementList) {
		PriceIndex priceDMTU = priceComponentService.findByCode("FOB_NB_DMTU");
		PriceIndex priceDMTAC = priceComponentService.findByCode("NB_AU_PMI");
		PriceIndex priceMB62DMTU = priceComponentService.findByCode("MB_62_DMTU");
		PriceIndex priceMB65DMTU = priceComponentService.findByCode("MB_65_DMTU");
		Calendar c = Calendar.getInstance();
		List<MarketElementTmp> marketElementTmps = new ArrayList<MarketElementTmp>();
		for (MarketElementTmp marketElementTmp : marketElementList) {
			if (marketElementTmp.getElement() == null || marketElementTmp.getValue() == null) {
				continue;
			}
			
			c.setTime(marketElementTmp.getDate());
			
			if (marketElementTmp.getElement().getComponentCode().equals("MO_CO") && c.get(Calendar.DAY_OF_WEEK) != 6) {
				continue;
			}
			
			if (marketElementTmp.getElement().getComponentCode().equals("MB_CO") && c.get(Calendar.DAY_OF_WEEK) != 6) {
				continue;
			}

			marketElementTmps.add(marketElementTmp);

			// 如果有特殊的指数还需要针对其生成额外的的指数
			if (marketElementTmp.getElement().getComponentCode().toUpperCase().equals("FOB_NB_62AU")) {
				BigDecimal priceValue = marketElementTmp.getValue();
				if (priceDMTU != null && priceValue.compareTo(new BigDecimal(0)) > 0) {
					MarketElementTmp fob = new MarketElementTmp();

					fob.setDate(marketElementTmp.getDate());
					fob.setElement(priceDMTU);
					fob.setValue(priceValue.divide(new BigDecimal(62), 4, BigDecimal.ROUND_HALF_UP));

					marketElementTmps.add(fob);
				}
			} else if (marketElementTmp.getElement().getComponentCode().toUpperCase().equals("NB_AU")) {
				BigDecimal priceValue = marketElementTmp.getValue();
				if (priceDMTAC != null && priceValue.compareTo(new BigDecimal(0)) > 0) {
					MarketElementTmp DMTAC = new MarketElementTmp();

					DMTAC.setDate(marketElementTmp.getDate());
					DMTAC.setElement(priceDMTAC);
					DMTAC.setValue(
							priceValue.divide(new BigDecimal(0.9197), 2, BigDecimal.ROUND_HALF_UP));

					marketElementTmps.add(DMTAC);
				}
			} else if (marketElementTmp.getElement().getComponentCode().toUpperCase().equals("MB_62")) {
				BigDecimal priceValue = marketElementTmp.getValue();
				if (priceMB62DMTU != null && priceValue.compareTo(new BigDecimal(0)) > 0) {
					MarketElementTmp MB62DMTU = new MarketElementTmp();

					MB62DMTU.setDate(marketElementTmp.getDate());
					MB62DMTU.setElement(priceMB62DMTU);
					MB62DMTU.setValue(
							priceValue.divide(new BigDecimal(62), priceMB62DMTU.getPrecision(), BigDecimal.ROUND_HALF_UP));

					marketElementTmps.add(MB62DMTU);
				}
			} else if (marketElementTmp.getElement().getComponentCode().toUpperCase().equals("MB_65")) {
				BigDecimal priceValue = marketElementTmp.getValue();
				if (priceMB65DMTU != null && priceValue.compareTo(new BigDecimal(0)) > 0) {
					MarketElementTmp MB65DMTU = new MarketElementTmp();

					MB65DMTU.setDate(marketElementTmp.getDate());
					MB65DMTU.setElement(priceMB65DMTU);
					MB65DMTU.setValue(
							priceValue.divide(new BigDecimal(65), priceMB65DMTU.getPrecision(), BigDecimal.ROUND_HALF_UP));

					marketElementTmps.add(MB65DMTU);
				}
			}
		}
		// 保存列表中的数据到临时表
		save(marketElementTmps);

	}

	public List<MarketElementTmp> save(List<MarketElementTmp> marketElementTmpList) {
		List<MarketElementTmp> tmpList = new ArrayList<MarketElementTmp>();

		if (ObjectUtils.isEmpty(marketElementTmpList))
			return tmpList;

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		for (MarketElementTmp element : marketElementTmpList) {
			if (element.getDate() == null && element.getElement() == null)
				continue;

			MarketElementTmp tmp = marketElementTmpRepository.findByDateAndAlement(sdf.format(element.getDate()),
					element.getElement());

			if (tmp != null) {
				element.setId(tmp.getId());
			}

			tmpList.add(element);
		}

		return (List<MarketElementTmp>) marketElementTmpRepository.save(tmpList);
	}

	public void delete(MarketElementTmp marketElementTmp) {
		marketElementTmpRepository.delete(marketElementTmp);
	}

	public void delete(List<MarketElementTmp> marketElementTmpList) {
		marketElementTmpRepository.delete(marketElementTmpList);
	}

	public MarketElement approved(MarketElementTmp marketElementTmp) {
		if (marketElementTmp == null || marketElementTmp.getId() == null)
			return null;

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		MarketElement marketElement = marketElementRepository
				.findByDateAndAlement(sdf.format(marketElementTmp.getDate()), marketElementTmp.getElement());
		
		if (marketElement == null) {
			marketElement = new MarketElement();

			marketElement.setDate(marketElementTmp.getDate());
			marketElement.setElement(marketElementTmp.getElement());
			marketElement.setValue(marketElementTmp.getValue());
		} else {
			marketElement.setValue(marketElementTmp.getValue());
		}
		
		marketElementTmpRepository.delete(marketElementTmp);

		
		return marketElementRepository.save(marketElement);
	}

	public List<MarketElement> approved(List<MarketElementTmp> marketElementTmpList) {
		List<MarketElement> list = new ArrayList<MarketElement>();

		if (ObjectUtils.isEmpty(marketElementTmpList))
			return list;

		// SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		//
		// List<MarketElementTmp> tmpList = new ArrayList<MarketElementTmp>();

		for (MarketElementTmp element : marketElementTmpList) {
			if (element.getId() == null)
				continue;

			MarketElement marketElement = approved(element);
			/*
			 * marketElementRepository.findByDateAndAlement(sdf.format(element.
			 * getDate()), element.getElement());
			 * 
			 * if (marketElement == null) { marketElement = new MarketElement();
			 * 
			 * marketElement.setDate(element.getDate());
			 * marketElement.setElement(element.getElement());
			 * marketElement.setValue(element.getValue()); } else {
			 * marketElement.setValue(element.getValue()); }
			 */
			list.add(marketElement);
			// tmpList.add(element);
		}

		return list;

		// marketElementTmpRepository.delete(tmpList);
		//
		// return (List<MarketElement>) marketElementRepository.save(list);
	}

	public void Rejected(MarketElementTmp marketElementTmp) {
		delete(marketElementTmp);
	}

	public void Rejected(List<MarketElementTmp> marketElementTmpList) {
		if (ObjectUtils.isEmpty(marketElementTmpList))
			return;

		for (MarketElementTmp element : marketElementTmpList) {
			delete(element);
		}
		// delete(marketElementTmpList);
	}

	public List<MarketElementTmp> findAll() {
		return marketElementTmpRepository.findAll();
	}

	public List<MarketElementTmp> findByElement(PriceIndex element) {
		return marketElementTmpRepository.findByElement(element);
	}

	public MarketElementTmp findByDateAndAlement(String date, PriceIndex element) {
		return marketElementTmpRepository.findByDateAndAlement(date, element);
	}

	// 每天早上10点运行一次
	@Scheduled(cron = "0 0 10 * * ?")
	public void uploadTask() {
		
		if(bptSettings.getCronJob()!=null && bptSettings.getCronJob().equals("true")){
			logger.info("cronJob turnon");
		}else{
			logger.info("cronJob turnoff");
			return;
		}
		logger.info("MarketElementUploadService Start....");

		// 根据指定路径读取文件列表
		List<File> files = getFileList();
		if (files.size() == 0) {
			return;
		}

		// 解析文件到数据集合
		List<MarketElementTmp> allFileMarketElements = new ArrayList<>();
		for (File file : files) {
			try {
				allFileMarketElements.addAll(marketElementPdfHandler.decodePDFFile(new FileInputStream(file)));
			} catch (Exception e) {
				e.printStackTrace();
				// 如果某个文件出错了，继续读取剩余的文件
				continue;
			}
		}
		if (allFileMarketElements.size() == 0) {
			return;
		}

		// 保存集合数据到数据库
		marketElementTmpService.saveMarketElementTmp(allFileMarketElements);

		// 使用系统管理员
		User user = userService.findByUserid(StringConstants.SYSTEM);
		if (user != null) {
			marketElementTmpService.autoalculation(user);
		}else{
			User newUser = new User();
			newUser.setId(6);
			newUser.setUserid("System");
			marketElementTmpService.autoalculation(newUser);
		}
		logger.info("MarketElementUploadService End....");
	}

	private List<File> getFileList() {
		List<File> files = new ArrayList<>();

		// 路径
		Item folderPath = itemService.findById(ItemConstants.FOREDER_MARKET_ELEMENT);
		if (folderPath == null) {
			return files;
		}
		File directory = new File(folderPath.getDescription());
		// 判读路径是否存在
		if (!directory.exists()) {
			return files;
		}
		// 判断是否为文件夹
		if (!directory.isDirectory()) {
			return files;
		}

		FileFilter filter = new FileFilter() {

			@Override
			public boolean accept(File pathname) {
				String extensionName = FileUtil.getExtensionName(pathname.getName()).toUpperCase();
				if (extensionName.equals("PDF")) {
					return true;
				}
				return false;
			}
		};

		// 只过滤出PDF文件
		files.addAll(Arrays.asList(directory.listFiles(filter)));
		return files;
	}

}
