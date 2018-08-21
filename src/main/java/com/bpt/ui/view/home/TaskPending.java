package com.bpt.ui.view.home;

import org.activiti.engine.task.Task;

public class TaskPending {
	
	private Task task;
	
	private Boolean action;

	TaskPending(Task task,Boolean action){
		this.task = task;
		this.action = action;
	}
	public Task getTask() {
		return task;
	}

	public void setTask(Task task) {
		this.task = task;
	}

	public Boolean getAction() {
		return action;
	}

	public void setAction(Boolean action) {
		this.action = action;
	}
	
	
}
