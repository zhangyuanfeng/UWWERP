package com.bpt.service;

import java.io.ByteArrayInputStream;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.bpt.activiti.delegate.ContractRemindServiceDelegate;
import com.bpt.entity.Item;
import com.bpt.entity.TSISwap;
import com.bpt.ui.view.excel.tsiSwap.analyze.TsiSwapLocalExcel;
import com.bpt.ui.view.excel.tsiSwap.analyze.TsiSwapRemoteExcel;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;

@Service
public class ScheduleServoce {

	@Autowired
	private ContractRemindServiceDelegate contractRemindServiceDelegate;
	@Autowired
	private TSISwapService tsiSwapTmpService;

	@Scheduled(cron = "0 0 0 * * ?")
	public void contractRemind() throws Exception {
		System.out.println("ScheduleServoce...");
		contractRemindServiceDelegate.execute(null);
	}

	/**
	 * 读取远程Swap数据
	 * @throws Exception
	 */
//	@Scheduled(cron = "0 */5 * * * ?")// (cron = "0 0 22 * * ?")
//	public void ReadSwapRemoteData() throws Exception {
//		TsiSwapRemoteExcel tsiSwapRemoteExcel = new TsiSwapRemoteExcel();
//		ByteArrayInputStream inputStream = (ByteArrayInputStream) tsiSwapRemoteExcel.getStream();
//		
//		List<TSISwap> list = tsiSwapRemoteExcel.readData(inputStream, 2, 6);
//		
//		tsiSwapTmpService.save(list);
//	}
	
	/**
	 * 读取本地Swap数据
	 * @throws Exception
	 */
	@Scheduled(cron = "0 */3 * * * ?")// (cron = "0 0 22 * * ?")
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