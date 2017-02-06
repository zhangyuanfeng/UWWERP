package com.bpt.ui.view.manage.price.create;

import com.bpt.entity.PriceComponentDetail;

public interface CreatePricePresenter {
	public void init();
	
	public void submit();
	
    public PriceComponentDetail getPriceComponentDetail();
    
}
