package com.bpt.ui.view.manage.port.port.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Port;
import com.bpt.service.CountryService;
import com.bpt.service.PlaceService;
import com.bpt.service.PortService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreatePortPresenterImpl implements CreatePortPresenter {

	private CreatePortWindow view;

	@Autowired
	private CountryService placeService;
	@Autowired
	private PortService portService;

	private Port port;

	public CreatePortPresenterImpl(CreatePortWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		view.setPlaceList(placeService.findAll());
		port = new Port();
		view.setPort(port);
	}

	@Override
	public void submit() {
		if (portService.findByName(port.getName()) == null) {
			portService.save(port);
			view.submitAfter();
		} else {
			view.showError(StringConstants.PORT_NAME_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public Port getPort() {
		return this.port;
	}
}
