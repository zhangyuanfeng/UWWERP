package com.bpt.ui.view.manage.port.port.create;

import com.bpt.entity.Port;

public interface CreatePortPresenter {
	
	public void init();
	
	public void submit();
	
	public Port getPort();
}
