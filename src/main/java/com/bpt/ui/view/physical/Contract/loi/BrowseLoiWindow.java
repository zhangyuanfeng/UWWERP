package com.bpt.ui.view.physical.Contract.loi;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.activiti.view.ConfirmLoiView;
import com.bpt.entity.Loi;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseLoiWindow extends Window {
	@Autowired
	private ConfirmLoiView loiv;

	@PostConstruct
	private void init() {
		initUI();
	}
	public void initData(Loi loi) {
		loiv.initData(loi);
	}
	private void initUI() {
		setModal(true);
		center();
		
		setContent(loiv);
	}
}
