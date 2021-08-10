package com.bpt.service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.bpt.BPTSettings;
import com.bpt.activiti.delegate.ContractRemindServiceDelegate;
import com.bpt.activiti.listener.MarketValueListinerInterface;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.Notice;
import com.bpt.entity.NoticeType;
import com.bpt.fin.integration.InvPostingGenerator;
import com.bpt.fin.integration.PayRecPostingGenerator;
import com.bpt.interfaces.RMBHKDInterface;
import com.bpt.interfaces.RMBUSDInterface;
import com.bpt.interfaces.SinaInterface;
import com.bpt.interfaces.derivative.BalanceInterface;
import com.bpt.interfaces.derivative.FutureGroupBalanceInterface;
import com.bpt.interfaces.derivative.FutureTransactionInterface;
import com.bpt.interfaces.derivative.NewFutureBalanceInterface;
import com.bpt.interfaces.derivative.StockInterface;
import com.bpt.interfaces.derivative.TransactionInterface;
import com.bpt.interfaces.derivative.TrustDetailInterface;
import com.bpt.interfaces.derivative.UpdateFutureGroupBalanceInterface;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;

@Service
public class ScheduleService {

	@Autowired
	private ContractRemindServiceDelegate contractRemindServiceDelegate;
	@Autowired
	private SinaInterface sinaInterface;
	@Autowired
	private DerivativeBalanceService derivativeBalanceService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private StockInterface stockInterface;
	@Autowired
	private TransactionInterface transactionInterface;
	@Autowired
	private BalanceInterface balanceInterface;
	@Autowired
	private FutureTransactionInterface futureTransactionInterface;
	@Autowired
	private FutureGroupBalanceInterface futureGroupBalanceInterface;
	@Autowired
	private DerivativeStockBalanceService derivativeStockBalanceService;
	@Autowired
	private UpdateFutureGroupBalanceInterface updateFutureGroupBalanceInterface;
	@Autowired
	private MarketValueListinerInterface marketValueListinerInterface;
	@Autowired
	private TrustDetailInterface trustDetailInterface;
	@Autowired
	private NewFutureBalanceInterface newFutureBalanceInterface;
	@Autowired
	private RMBUSDInterface rmbUSDInterface;
	@Autowired
	private RMBHKDInterface rmbHKDInterface;
	@Autowired
	private BPTSettings bptSettings;
	@Autowired
	private DerivativeProductService derivativeProductService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private LCService lcService;
	@Autowired
	private MarketElementService marketElementService;
	@Autowired
	private IMOSFinaceDataService iMOSFinaceDataService;
	
	private final Logger logger = LoggerFactory.getLogger(ScheduleService.class);

	public void initDate() {
		logger.info("buildDerivativeProduct..init..start");
		// 生成，本年的期货数据，执行一次即可。
		Calendar calendar = Calendar.getInstance();
		calendar.set(Calendar.MONTH, 0);
		calendar.add(Calendar.YEAR, -1);

		for (int i = 0; i < 13; i++) {
			derivativeProductService.buildDerivativeProduct(calendar.getTime());
			calendar.add(Calendar.MONTH, 1);
		}
		logger.info("buildDerivativeProduct..init..end");
	}

	@Scheduled(cron = "0 0 0 01 * ?")
	public void buildDerivativeProduct() {
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			logger.info("buildDerivativeProduct...start");
			derivativeProductService.buildDerivativeProduct(new Date());
			logger.info("buildDerivativeProduct...end");
		} else {
			logger.info("cronJob turnoff");
		}
	}

	@Scheduled(cron = "0 0 0 * * ?")
	public void contractRemind() throws Exception {
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			logger.info("ScheduleServoce...");
			contractRemindServiceDelegate.execute(null);
			logger.info("ScheduleServoce...end");
		} else {
			logger.info("cronJob turnoff");
		}
	}

	// 新浪期货数据
//	@Scheduled(cron = "0 30 15 * * ?")
	public void sinaData() throws Exception {
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			logger.info("SinaInterface...start");
			sinaInterface.synchronousData();
			logger.info("SinaInterface...end");
		} else {
			// sinaInterface.synchronousData();
			logger.info("cronJob turnoff");
		}
	}

	/**
	 * 读取本地Swap数据
	 * 
	 * @throws Exception
	 */
	// @Scheduled(cron = "0 */3 * * * ?")
	@Scheduled(cron = "0 55 15 * * ?")
	public void ReadSwapLocalData() throws Exception {
		// 文件默认在本地
		// Item directory = ItemEnum.getInstance().SWAP_FOLDER.getItem();
		// if (directory != null &&
		// !StringUtils.isTrimEmpty(directory.getDescription())) {
		// TsiSwapLocalExcel tsiSwapLocalExcel = new
		// TsiSwapLocalExcel(directory.getDescription());
		//
		// List<TSISwap> list =
		// tsiSwapLocalExcel.readData(StringConstants.TSI_Swap_Data_Column_Start,
		// StringConstants.TSI_Swap_Data_Column_End);
		//
		// tsiSwapTmpService.save(list);
		// }
		//marketValueListinerInterface.savefutureValue();
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			marketValueListinerInterface.savefutureValue();
		} else {
			logger.info("cronJob turnoff");
		}
	}

	@Scheduled(cron = "0 0 4 * * ?")
	public void AMReadSwapLocalData() throws Exception {
		// 文件默认在本地
		// Item directory = ItemEnum.getInstance().SWAP_FOLDER.getItem();
		// if (directory != null &&
		// !StringUtils.isTrimEmpty(directory.getDescription())) {
		// TsiSwapLocalExcel tsiSwapLocalExcel = new
		// TsiSwapLocalExcel(directory.getDescription());
		//
		// List<TSISwap> list =
		// tsiSwapLocalExcel.readData(StringConstants.TSI_Swap_Data_Column_Start,
		// StringConstants.TSI_Swap_Data_Column_End);
		//
		// tsiSwapTmpService.save(list);
		// }
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			marketValueListinerInterface.savefutureValue();
			logger.info("Future End");
		} else {
			logger.info("cronJob turnoff");
		}
	}

	// 读取美元外汇数据
	// @Scheduled(cron = "0 0 16 * * ?")
	public void RMBUSDData() throws Exception {
		// 文件默认在本地
		Item directory = ItemEnum.getInstance().RMB_USD_FOLDER.getItem();
		if (directory != null && !StringUtils.isTrimEmpty(directory.getDescription())) {
			logger.info("RMBUSDInterface...start");
			rmbUSDInterface.readData(directory.getDescription(), StringConstants.RMB_USD_Data_Row_Header);
			logger.info("RMBUSDInterface...end");
		}
	}

	// 读取港元外汇数据
	// @Scheduled(cron = "0 0 16 * * ?")
	public void RMBHKDData() throws Exception {
		// 文件默认在本地
		Item directory = ItemEnum.getInstance().RMB_HKD_FOLDER.getItem();
		if (directory != null && !StringUtils.isTrimEmpty(directory.getDescription())) {
			logger.info("RMBHKDInterface...start");
			rmbHKDInterface.readData(directory.getDescription(), StringConstants.RMB_HKD_Data_Row_Header);
			logger.info("RMBHKDInterface...end");
		}
	}

	// 期货数据
	// @Scheduled(cron = "0 30 17 * * ?")
	public void derivativeBalance() throws Exception {
		logger.info("DerivativeBalance...start");
		derivativeBalanceService.dailyBalance();
		logger.info("DerivativeBalance...end");
	}

	@Scheduled(cron = "0 00 05 * * ?")
	public void resouceCheck() throws Exception {
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			logger.info("ResourceBalance...start");
			contractresourceService.resourceBalance();
			logger.info("ResourceBalance...end");
			
			//check LC Expird
			List<Letterofcredit> lcList = lcService.findByStatus(ItemEnum.getInstance().LC_BANK_ISSUED.getItem());
			for(Letterofcredit lc:lcList) {
				if(lc.getActualLCExpiryDate()!=null && lc.getActualLCExpiryDate().before(new Date())) {
					lc.setStatus(ItemEnum.getInstance().LC_BANK_EXPIRED.getItem());
					lc.setUpdateTime(new Date());
					lcService.save(lc);
				}
			}
		} else {
			logger.info("cronJob turnoff");
		}
	}

	@Scheduled(cron = "0 00 12 * * ?")
	public void resouceCheckIntraDay() throws Exception {
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			logger.info("ResourceBalance...start");
			contractresourceService.resourceBalance();
			logger.info("ResourceBalance...end");
		} else {
			logger.info("cronJob turnoff");
		}
	}

	// 股票资金
	// @Scheduled(cron = "0 */2 * * * ?")
	// @Scheduled(cron = "0 0 17 * * ?")
	public void derivativeStockBalance() throws Exception {
		Item directory = ItemEnum.getInstance().STOCK_FOLDER.getItem();
		String path = directory.getDescription();

//		logger.info("FutureGroupBalanceInterface...start");
//		updateFutureGroupBalanceInterface.readData(path);
//		logger.info("FutureGroupBalanceInterface...end");

		newFutureBalanceInterface.readData(path);

		logger.info("trustDetailInterface...start");
		trustDetailInterface.readData(path);
		logger.info("trustDetailInterface...end");

		logger.info("BalanceInterface...start");
		balanceInterface.readData(path);
		logger.info("BalanceInterface...end");

		logger.info("FutureTransactionInterface...start");
		futureTransactionInterface.readData(path);
		logger.info("FutureTransactionInterface...end");

		logger.info("FutureGroupBalanceInterface...start");
		futureGroupBalanceInterface.readData(path);
		logger.info("FutureGroupBalanceInterface...end");

		logger.info("DerivativeBalance...start");
		derivativeBalanceService.dailyFutureBalance();
		logger.info("DerivativeBalance...end");

		logger.info("StockInterface...start");
		stockInterface.readData(path);
		logger.info("StockInterface...end");

		logger.info("TransactionInterface...start");
		transactionInterface.readData(path);
		logger.info("TransactionInterface...end");

		logger.info("StockSetteface...start");
		derivativeStockBalanceService.SetDerivativeStockBalance();
		logger.info("StockSetteface...end");

	}

	/**
	 * 每日导入期货交易种类手续费 第二天上午10点读 txt文件，重新计算后覆盖前一天的值
	 * 
	 * @throws Exception
	 */
	// @Scheduled(cron = "0 0 10 * * ?")
	public void derivativeFutureGroupBalance() throws Exception {
		Item directory = ItemEnum.getInstance().STOCK_FOLDER.getItem();
		String path = directory.getDescription();

		logger.info("FutureGroupBalanceInterface...start");
		updateFutureGroupBalanceInterface.readData(path);
		logger.info("FutureGroupBalanceInterface...end");

	}

	@Autowired
	private NoticeService noticeService;

	// 发票通知
	@Scheduled(cron = "0 0 1 * * ?")
	public void invoiceNotice() {
		List<Notice> notices = new ArrayList<>();
		Date date = new Date();
		NoticeType noticeType = new NoticeType();
		noticeType.setId(1);
		// 需要生成通知的发票信息
		List<Map<String, Object>> maps = contractInvoiceService.findNeedCompleteInvoice();
		for (Map<String, Object> map : maps) {
			Notice notice = new Notice();
			notice.setCreateTime(date);
			notice.setNoticeType(noticeType);
			notice.setTargetUserId((Integer) map.get("create_by"));
			notice.setNoticeDataId((Integer) map.get("id"));
			notice.setNoticeDataRef((String) map.get("invoice_ref"));
			notice.setStatus(1);
			notices.add(notice);
		}
		noticeService.save(notices);
		List<Map<String, Object>> maps2 = contractInvoiceService.findCompletedInvoice();
		for (Map<String, Object> map : maps2) {
			 List<Notice> noticeList = noticeService.findByNoticeDataIdAndStatus((Integer) map.get("id"), 1);
			 for(Notice notice:noticeList) {
				 notice.setStatus(0);
				noticeService.save(notice);
			 }
		}
		
	}

	//合同状态更新- 从Contract_Confirmed,Contract_Signed 到 Delivered
	// 合同状态更新- 从Delivered 到 Close
	@Scheduled(cron = "0 0 6 * * ?")
	public void closeContractSchedule() {
		logger.info("StatusUpdate...start");
		
		contractService.signedContract();
		
		contractService.deliverdContract();
		
		contractService.closeContract();
		
		logger.info("StatusUpdate...End");
	}
	
	//更新PRICE QP
	@Scheduled(cron = "0 0 23 * * ?")
	public void updateResourcePriceQP() {
		contractresourceService.updatePriceQP();
	}
	
	@Autowired
	private InvPostingGenerator arapGen;
	@Autowired
	private PayRecPostingGenerator payRecGen;
	
	@Scheduled(cron = "0 30 12 * * ?")
	public void combineIndexGenerator() {
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			logger.info("CombineIndex...start");
			marketElementService.combineIndexGen();
			logger.info("CombineIndex...end");
		} else {
			logger.info("cronJob turnoff");
		}
	}
	
	
	@Scheduled(cron = "0 30 23 * * ?")
	public void finGenerator() {
		Date date = new Date(System.currentTimeMillis());
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);

		Date endDate = cal.getTime();
		
		cal.add(Calendar.DATE, -1);
		Date startDate = cal.getTime();
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			try{
				logger.info("------------------ Activit Timer Task Called ------------------------");
				arapGen.process(startDate, endDate);
				payRecGen.process(startDate, endDate);
				
				logger.info("------------------ Activit Timer Task Succeed ------------------------");
			}catch(Exception e){
				e.printStackTrace();
				logger.info("------------------ Activit Timer Task Failed ------------------------");
			}
		}else {
			logger.info("cronJob turnoff");
		}
	}
	
	@Scheduled(cron = "0 30 22 * * ?")
	public void imosGenerator() {
		Date date = new Date(System.currentTimeMillis());
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);

		Date endDate = cal.getTime();
		
		cal.add(Calendar.DATE, -1);
		Date startDate = cal.getTime();
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			try{
				logger.info("------------------IMOS Data Output ------------------------");
				iMOSFinaceDataService.exportIMOSData(startDate, endDate);
				logger.info("------------------ IMOS Data Output Succeed ------------------------");
			}catch(Exception e){
				e.printStackTrace();
				logger.info("------------------IMOS Data Output Failed ------------------------");
			}
		}else {
			logger.info("cronJob turnoff");
		}
	}
}
