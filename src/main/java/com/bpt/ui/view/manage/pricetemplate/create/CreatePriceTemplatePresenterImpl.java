package com.bpt.ui.view.manage.pricetemplate.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.PriceTemplate;
import com.bpt.service.PriceComponentDetailService;
import com.bpt.service.PriceTemplateService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreatePriceTemplatePresenterImpl implements CreatePriceTemplatePresenter{

	private CreatePriceTemplateWindow window;
	private PriceTemplate priceTemplate;
	
	@Autowired
	private com.bpt.service.ItemService ItemService;
	
	@Autowired
	private PriceTemplateService priceTemplateService;
	
	@Autowired
	private PriceComponentDetailService priceComponentDetailService;
	
	public CreatePriceTemplatePresenterImpl(CreatePriceTemplateWindow window){
		this.window=window;
	}
	
	@Override
	public void init(){
		window.setPriceList(ItemService.findByGroup(34));
		window.setUomTypeList(ItemService.findByGroup(36));
		priceTemplate=new PriceTemplate();
		window.setPriceTemplate(priceTemplate);
	}
	
	@Override
	public void submit(){
		if(priceTemplate.getTemplateName()==null||priceTemplate.getTemplateName().equals("")){
			window.showError(StringConstants.TEMPLATE_NAME_CAN_NOT_BE_NULL);
			return;
		}
		
		if(priceTemplate.getPriceType()==null){
			window.showError(StringConstants.PRICE_TYPE_CAN_NOT_BE_NULL);
			return;			
		}
		
		if(priceTemplate.getComponentName()==null||priceTemplate.getComponentName().equals("")){
			window.showError(StringConstants.COMPONENT_NAME_CAN_NOT_BE_NULL);
			return;				
		}
		
		if(priceTemplate.getComponentDetail()==null||priceTemplate.getComponentDetail().equals("")){
			window.showError(StringConstants.COMPONENT_DETAIL_CAN_NOT_BE_NULL);
			return;				
		}
		
		if(priceTemplateService.findBytemplateName(priceTemplate.getTemplateName())==null){
			priceTemplateService.submit(priceTemplate);  //模版名不存在保存
			window.submitAfter();
		}else{ 
          if(!priceTemplateService.findBytemplateName(priceTemplate.getTemplateName()).getPriceType()
        		  .getName().equals(priceTemplate.getPriceType().getName())){
        	//window.showError("PriceType is not right");  //模版名存在但price Type 不同 可以保存
        	//return;
  			priceTemplateService.submit(priceTemplate);       	         	  
  			window.submitAfter();   
          }else {                              // 模版名存在,price Type相同  不可以保存        
        	  window.showError(StringConstants.TEMPLATE_NAME_ALREADY_EXISTS); 
        	  return;
           }          
 /*           else{
        	  priceTemplateService.submit(priceTemplate);
        	  window.submitAfter();           
          }         
*/		}			
				
	}
	
	@Override
	public PriceTemplate getPriceTemplate(){
		return this.priceTemplate;				
	}
	
	@Override
	public void initpriceComponentDetail(Item item){
		window.setPriceComponentDetailList(priceComponentDetailService.findByPriceType(item));
	}
}
