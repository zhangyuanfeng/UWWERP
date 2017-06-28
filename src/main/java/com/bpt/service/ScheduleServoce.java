package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.bpt.activiti.delegate.ContractRemindServiceDelegate;

@Service
public class ScheduleServoce {

	@Autowired
	private ContractRemindServiceDelegate contractRemindServiceDelegate;

	@Scheduled(cron = "0 0 0 * * ?")
	public void contractRemind() throws Exception {
		System.out.println("ScheduleServoce...");
		contractRemindServiceDelegate.execute(null);
	}

}
