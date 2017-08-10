package com.bpt.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.bpt.activiti.delegate.ContractRemindServiceDelegate;

@Service
public class ScheduleServoce {

	@Autowired
	private ContractRemindServiceDelegate contractRemindServiceDelegate;

	private final Logger logger = LoggerFactory.getLogger(ScheduleServoce.class);
	
	@Scheduled(cron = "0 0 0 * * ?")
	public void contractRemind() throws Exception {
		logger.info("ScheduleServoce...");
		contractRemindServiceDelegate.execute(null);
	}

}
