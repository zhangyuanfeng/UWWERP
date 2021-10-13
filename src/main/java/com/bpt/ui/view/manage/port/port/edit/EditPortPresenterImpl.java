package com.bpt.ui.view.manage.port.port.edit;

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
public class EditPortPresenterImpl implements EditPortPresenter {

	private Port port;
	private EditPortView editPortView;

	@Autowired
	private PortService portService;
	@Autowired
	private CountryService placeService;

	public EditPortPresenterImpl(EditPortView editPortView) {
		this.editPortView = editPortView;
	}

	public void findOne(Integer id) {
		editPortView.initPlaceCombox(placeService.findAll());
		
		port = portService.findById(id);
		editPortView.initPort(port);
	}

	public boolean isExist() {
		Port temp = portService.findByName(port.getName());
		
		if (temp != null && temp.getId() != temp.getId()) {
			return false;
		}
		
		return true;
	}

	@Override
	public void save() {
		if (isExist()) {
			portService.save(port);
			editPortView.showInfo(StringConstants.EDIT_SUCESSFUL);
		} else {
			editPortView.showInfo(StringConstants.PORT_NAME_ALREADY_EXISTS);
			editPortView.submitEnable();
		}
	}

	@Override
	public void delete() {
	}

	@Override
	public Port getPort() {
		return port;
	}
}
