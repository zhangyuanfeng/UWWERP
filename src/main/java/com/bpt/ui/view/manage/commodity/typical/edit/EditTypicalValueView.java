package com.bpt.ui.view.manage.commodity.typical.edit;

import java.util.List;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceIndex;

public interface EditTypicalValueView {
	public void init(Integer id);
	
	public void setTypicalValue(CommodityTypicalValue typicalValue);

	public void showInfo(String info);

	public void goBack();

	public void initCommodity(List<Commodity> commodityList);
	public void initPriceComponent(List<PriceIndex> priceComponentList);

	public EditTypicalValuePresenter getPresenter();
	
	public void submitEnable();
}
