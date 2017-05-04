package com.bpt.ui.view.manage.price.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.PriceComponentDetail;
import com.bpt.service.PriceComponentDetailService;

@Component
@Scope("prototype")
public class CreatePricePresenterImpl implements CreatePricePresenter{
	
	private CreatePriceWindow createPriceWindow;
	
	@Autowired
	private PriceComponentDetailService priceComponentDetialService;
	
	private PriceComponentDetail priceComponentDetail;
	
	public CreatePricePresenterImpl(CreatePriceWindow createPriceWindow){
		this.createPriceWindow=createPriceWindow;
	}

	@Override
	public void init() {
		createPriceWindow.setPriceComponentTypeList(priceComponentDetialService.find(34));
		createPriceWindow.setUomTypeList(priceComponentDetialService.find(36));
		priceComponentDetail=new PriceComponentDetail();
		createPriceWindow.setPrice(priceComponentDetail);
	}

	@Override
	public void submit() {
		if(	isExist()){
		priceComponentDetialService.save(priceComponentDetail);
		createPriceWindow.submitAfter();
		}else{
			createPriceWindow.showError("Component Name already exists");
		}
	}

	@Override
	public PriceComponentDetail getPriceComponentDetail() {
		return this.priceComponentDetail;
	}

	public boolean isExist() {
		PriceComponentDetail temp = priceComponentDetialService.findByComponentNameAndType(priceComponentDetail.getComponentName(),priceComponentDetail.getComponentType());
		if (temp != null && temp.getId() != priceComponentDetail.getId())
			return false;
		return true;
	}

}
