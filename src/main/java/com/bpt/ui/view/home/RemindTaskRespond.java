package com.bpt.ui.view.home;

import java.util.Date;

import org.activiti.engine.task.Task;

public class RemindTaskRespond {
	private String taskId;

	private String processName;

	private String taskName;

	private String taskRef;

	private Task task;

	private Date taskTime;

	private boolean needIssuedLC;

	private boolean needUpdateCIQ;

	public String getTaskId() {
		return taskId;
	}

	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}

	public String getProcessName() {
		return processName;
	}

	public void setProcessName(String processName) {
		this.processName = processName;
	}

	public String getTaskName() {
		return taskName;
	}

	public void setTaskName(String taskName) {
		this.taskName = taskName;
	}

	public String getTaskRef() {
		return taskRef;
	}

	public void setTaskRef(String taskRef) {
		this.taskRef = taskRef;
	}

	public Task getTask() {
		return task;
	}

	public void setTask(Task task) {
		this.task = task;
	}

	public boolean isNeedIssuedLC() {
		return needIssuedLC;
	}

	public void setNeedIssuedLC(boolean needIssuedLC) {
		this.needIssuedLC = needIssuedLC;
	}

	public boolean isNeedUpdateCIQ() {
		return needUpdateCIQ;
	}

	public void setNeedUpdateCIQ(boolean needUpdateCIQ) {
		this.needUpdateCIQ = needUpdateCIQ;
	}

	public Date getTaskTime() {
		return taskTime;
	}

	public void setTaskTime(Date taskTime) {
		this.taskTime = taskTime;
	}

}
