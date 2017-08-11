package com.bpt.service;

import java.io.ByteArrayInputStream;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.bpt.activiti.delegate.ContractRemindServiceDelegate;
import com.bpt.entity.TSISwap;
import com.bpt.ui.view.excel.tsiSwap.TsiSwapRemoteExcel;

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

	@Scheduled(cron = "0 0 22 * * ?")
	public void ReadSwapRemoteData() throws Exception {
		
		TsiSwapRemoteExcel tsiSwapRemoteExcel = new TsiSwapRemoteExcel("Data.xlsm");
		ByteArrayInputStream inputStream = (ByteArrayInputStream) tsiSwapRemoteExcel.getStream();
		
		List<TSISwap> list = tsiSwapRemoteExcel.readData(inputStream, 2, 6);
		
		tsiSwapTmpService.save(list);
	}
}