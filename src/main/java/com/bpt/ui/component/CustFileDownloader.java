package com.bpt.ui.component;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.activiti.delegate.ContractRemindServiceDelegate;
import com.bpt.entity.User;
import com.bpt.listener.AutowireHelper;
import com.bpt.service.UserControlGroupMapService;
import com.constant.ControlGroupEnum;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.Resource;
import com.vaadin.server.VaadinRequest;
import com.vaadin.server.VaadinResponse;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.AbstractComponent;

public class CustFileDownloader extends FileDownloader {
	@Autowired
	private UserControlGroupMapService ucmgSvc;
	
	final Logger logger = LoggerFactory.getLogger(ContractRemindServiceDelegate.class);
	public CustFileDownloader(Resource resource) {
		super(resource);
		AutowireHelper.autowire(this, ucmgSvc);
	}

	@Override
	public void extend(AbstractComponent target) {
		super.extend(target);
		User user = (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
		boolean en = ucmgSvc.isEnabled(user,ControlGroupEnum.getInstance().EXCEL_EXPORT.getItem());
		target.setVisible(en);
	}
	
	@Override
	public boolean handleConnectorRequest(VaadinRequest request, VaadinResponse response, String path)
			throws IOException {
		User user = (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
		System.out.println("Handling Connector - Attempting to Download "+path+" By User : "+user.getId()+"|"+user.getName());
		logger.info("Handling Connector - Attempting to Download "+path+" By User : "+user.getId()+"|"+user.getName());
		return super.handleConnectorRequest(request, response, path);
	}
}
