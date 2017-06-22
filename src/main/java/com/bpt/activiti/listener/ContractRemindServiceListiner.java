package com.bpt.activiti.listener;

import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@SuppressWarnings("serial")
@Component
public class ContractRemindServiceListiner implements TaskListener {

	@Autowired
	private TaskService TaskService;

	@Override
	public void notify(DelegateTask delegateTask) {
		System.out.println("ContractRemindService..."+delegateTask.getTenantId());
		// 关闭昨天未完成的任务，因为要重头再来

		// 查询符合条件的合同

		// 开启新的任务

		// 结束自己
		TaskService.complete(delegateTask.getTenantId());
	}

}
