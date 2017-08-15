package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.bpt.activiti.delegate.ContractRemindServiceDelegate;
import com.bpt.interfaces.SinaInterface;

@Service
public class ScheduleServoce {

	@Autowired
	private ContractRemindServiceDelegate contractRemindServiceDelegate;
	@Autowired
	private SinaInterface sinaInterface;
	@Autowired
	private DerivativeBalanceService derivativeBalanceService;

	// 合同通知
	@Scheduled(cron = "0 0 0 * * ?")
	public void contractRemind() throws Exception {
		System.out.println("ScheduleServoce...start");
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
	
	// 新浪期货数据
	@Scheduled(cron = "0 30 17 * * ?")
	public void derivativeBalance() throws Exception {
		System.out.println("DerivativeBalance...start");
		derivativeBalanceService.dailyBalance();
		System.out.println("DerivativeBalance...end");
	}
}
