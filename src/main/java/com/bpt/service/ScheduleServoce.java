package com.bpt.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.bpt.activiti.delegate.ContractRemindServiceDelegate;
import com.bpt.interfaces.SinaInterface;
import com.bpt.entity.Item;
import com.bpt.entity.TSISwap;
import com.bpt.ui.view.excel.tsiSwap.analyze.TsiSwapLocalExcel;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;

@Service
public class ScheduleServoce {

	@Autowired
	private ContractRemindServiceDelegate contractRemindServiceDelegate;
	@Autowired
	private SinaInterface sinaInterface;

	private final Logger logger = LoggerFactory.getLogger(ScheduleServoce.class);
	private TSISwapService tsiSwapTmpService;

	@Scheduled(cron = "0 0 0 * * ?")
	public void contractRemind() throws Exception {

		logger.info("ScheduleServoce...");
		contractRemindServiceDelegate.execute(null);
		System.out.println("ScheduleServoce...end");
	}

	// 新浪期货数据
	@Scheduled(cron = "0 0 17 * * ?")
	public void sinaData() throws Exception {
		System.out.println("SinaInterface...start");
		sinaInterface.synchronousData();
		System.out.println("SinaInterface...end");
	}

	/**
	 * 读取远程Swap数据
	 * 
	 * @throws Exception
	 */
	// @Scheduled(cron = "0 */5 * * * ?")// (cron = "0 0 22 * * ?")
	// public void ReadSwapRemoteData() throws Exception {
	// TsiSwapRemoteExcel tsiSwapRemoteExcel = new TsiSwapRemoteExcel();
	// ByteArrayInputStream inputStream = (ByteArrayInputStream)
	// tsiSwapRemoteExcel.getStream();
	//
	// List<TSISwap> list = tsiSwapRemoteExcel.readData(inputStream, 2, 6);
	//
	// tsiSwapTmpService.save(list);
	// }

	/**
	 * 读取本地Swap数据
	 * 
	 * @throws Exception
	 */
	// @Scheduled(cron = "0 */3 * * * ?")
	@Scheduled(cron = "0 0 22 * * ?")
	public void ReadSwapLocalData() throws Exception {
		// 文件默认在本地
		Item directory = ItemEnum.getInstance().SWAP_FOLDER.getItem();
		if (directory != null && !StringUtils.isTrimEmpty(directory.getDescription())) {
			TsiSwapLocalExcel tsiSwapLocalExcel = new TsiSwapLocalExcel(directory.getDescription());

			List<TSISwap> list = tsiSwapLocalExcel.readData(2, 6);

			tsiSwapTmpService.save(list);
		}
	}
}
