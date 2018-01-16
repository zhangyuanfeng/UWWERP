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

	private String lcStatus;

	private String lcDueDate;

	private String ciqStatus;

	private String ciqDueDate;

	private String ivStatus;

	private String ivDueDate;

	private String vessel;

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

	public String getLcStatus() {
		return lcStatus;
	}

	public void setLcStatus(String lcStatus) {
		this.lcStatus = lcStatus;
	}

	public String getCiqStatus() {
		return ciqStatus;
	}

	public void setCiqStatus(String ciqStatus) {
		this.ciqStatus = ciqStatus;
	}

	public Date getTaskTime() {
		return taskTime;
	}

	public void setTaskTime(Date taskTime) {
		this.taskTime = taskTime;
	}

	public String getLcDueDate() {
		return lcDueDate;
	}

	public void setLcDueDate(String lcDueDate) {
		this.lcDueDate = lcDueDate;
	}

	public String getCiqDueDate() {
		return ciqDueDate;
	}

	public void setCiqDueDate(String ciqDueDate) {
		this.ciqDueDate = ciqDueDate;
	}

	public String getIvStatus() {
		return ivStatus;
	}

	public void setIvStatus(String ivStatus) {
		this.ivStatus = ivStatus;
	}

	public String getIvDueDate() {
		return ivDueDate;
	}

	public void setIvDueDate(String ivDueDate) {
		this.ivDueDate = ivDueDate;
	}

	public String getVessel() {
		return vessel;
	}

	public void setVessel(String vessel) {
		this.vessel = vessel;
	}

}
