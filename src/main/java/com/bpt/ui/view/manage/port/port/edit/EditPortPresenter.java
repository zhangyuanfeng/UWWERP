package com.bpt.ui.view.manage.port.port.edit;

import com.bpt.entity.Port;

public interface EditPortPresenter {

	public void save();
	
	public void delete();
	
	public void findOne(Integer id);
	
	public Port getPort();
}
