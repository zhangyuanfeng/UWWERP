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
	@Autowired
	private PlattsFinaceDataService plattsFinaceDataService;
	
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

	@Scheduled(cron = "0 00 9 * * ?")
	public void getSKSPlattsData() throws Exception {
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			logger.info("SKSPlattsData...start");
			//plattsFinaceDataService.getPlattsDate();
			logger.info("SKSPlattsData...end");
		} else {
			logger.info("cronJob turnoff");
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
}
