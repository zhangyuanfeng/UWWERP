package com.bpt.ui.view.manage.price.edit;

import com.bpt.entity.PriceComponentDetail;

public interface EditPricePresenter {
	public void init(Integer id);

	public void submit();
	
	public void delete();

	public PriceComponentDetail getPriceComponentDetail();

}
