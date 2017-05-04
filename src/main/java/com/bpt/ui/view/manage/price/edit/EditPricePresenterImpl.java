package com.bpt.ui.view.manage.price.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.PriceComponentDetail;
import com.bpt.service.PriceComponentDetailService;

@Component
@Scope("prototype")
public class EditPricePresenterImpl implements EditPricePresenter{

	private EditPriceView editPriceView;
	
	private PriceComponentDetail priceComponentDetail;
	
	@Autowired
	private PriceComponentDetailService priceComponentDetialService;

	public EditPricePresenterImpl(EditPriceView editPriceView){
		this.editPriceView=editPriceView;		
	}
	
	@Override
	public void init(Integer id) {
		editPriceView.setItemList(priceComponentDetialService.find(34));
		editPriceView.setUomTypeList(priceComponentDetialService.find(36));
		priceComponentDetail=priceComponentDetialService.findOne(id);
		editPriceView.setPriceComponentDetail(priceComponentDetail);
	}

	@Override
	public void submit() {
		priceComponentDetialService.save(priceComponentDetail);
		editPriceView.back();
	}

	@Override
	public void delete() {
		priceComponentDetialService.delete(priceComponentDetail);
		
		editPriceView.back();
	}

	@Override
	public PriceComponentDetail getPriceComponentDetail() {
		return this.priceComponentDetail;
	}
	

}
