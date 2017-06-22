package com.bpt.activiti.delegate;

import java.io.Serializable;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RemindDelegate implements Serializable, JavaDelegate {

	/**
	 * 
	 */
	private static final long serialVersionUID = 7929950798036878530L;

	@Override
	public void execute(DelegateExecution execution) throws Exception {
		System.out.println("RemindDelegate");

	}

}
