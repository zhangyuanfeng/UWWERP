package com.bpt.ui.view.manage.pricetemplate.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.PriceTemplate;
import com.bpt.service.PriceComponentDetailService;
import com.bpt.service.PriceTemplateService;

@Component
@Scope("prototype")
public class EditPriceTemplatePresenterImpl implements EditPriceTemplatePresenter {

	private EditPriceTemplateView view;

	@Autowired
	private com.bpt.service.ItemService ItemService;

	private PriceTemplate priceTemplate;

	@Autowired
	private PriceTemplateService priceTemplateService;

	@Autowired
	private PriceComponentDetailService priceComponentDetailService;

	public EditPriceTemplatePresenterImpl(EditPriceTemplateView view) {
		this.view = view;
	}

	public PriceTemplate getPriceTemplate() {
		return this.priceTemplate;

	}

	@Override
	public void init(Integer id) {
		view.setPriceList(ItemService.findByGroup(34));
		view.setUomTypeList(ItemService.findByGroup(36));
		priceTemplate = priceTemplateService.findOne(id);
		view.setPriceTemplate(priceTemplate);
	}

	@Override
	public void commit() {
		if(priceTemplate.getTemplateName()==null||priceTemplate.getTemplateName().equals("")){
			view.showError("Template Name can not be null");
			return;
		}

		if(priceTemplate.getPriceType()==null){
			view.showError("Price Type can not be null");
			return;			
		}

		if(priceTemplate.getComponentName()==null||priceTemplate.getComponentName().equals("")){
			view.showError("Component Name can not be null");
			return;				
		}

		if(priceTemplate.getComponentDetail()==null||priceTemplate.getComponentDetail().equals("")){
			view.showError("Component Detail can not be null");
			return;				
		}
		
		// 是否有该模版名的记录，无则直接保存
		if (priceTemplateService.findByTtemplateName(priceTemplate.getTemplateName()).size() == 0) {
			priceTemplateService.submit(priceTemplate);
		} else { // 有该模版名且只有一条记录，保存时分两种情况
					// 1.模版名没变，price type改变，
					// 2.模版名改变，改变后的模版名只有一条记录，需判断price type是否一致 
			if (priceTemplateService.findByTtemplateName(priceTemplate.getTemplateName()).size() == 1) {
				List<PriceTemplate> list = priceTemplateService.findByTtemplateName(priceTemplate.getTemplateName());
				PriceTemplate temp = null;
				for (PriceTemplate temppriceTemplate : list) {
					temp = temppriceTemplate;
				} //03-14该，模版名没变，price type改变，如果是当前记录，保存，不是当前记录，price type不一样，保存，一样的就报错								
				if (!temp.getId().equals(priceTemplate.getId())) {
					if(temp.getTemplateName().equals(priceTemplate.getTemplateName())){
						if (!temp.getPriceType().getName().equals(priceTemplate.getPriceType().getName()))
							priceTemplateService.submit(priceTemplate);
							else{
							view.showError("Template name has exists");
							return;
						} 
					}										
				} else {
					if(temp.getTemplateName().equals(priceTemplate.getTemplateName())){
						if (!temp.getPriceType().getName().equals(priceTemplate.getPriceType().getName()))
							priceTemplateService.submit(priceTemplate);
							else{
							view.showError("Template name has exists");
							return;
						} 
					}
				}
			} else {//03-14该,通过模版名和price Type查询有无记录，无则保存，有则报错
				List<PriceTemplate> list = priceTemplateService.findByTtemplateNameAndPriceType(priceTemplate.getTemplateName(),priceTemplate.getPriceType());
				if(list.size()>=1){
					view.showError("Template name has exists");
					return;
				}else{
					priceTemplateService.submit(priceTemplate);	
				}
					
				
				/*PriceTemplate temp = null;
				for (PriceTemplate temppriceTemplate : list) { 
					if (!temppriceTemplate.getId().equals(priceTemplate.getId())) {
						temp = temppriceTemplate;
					}
				}
				if (!temp.getPriceType().getName().equals(priceTemplate.getPriceType().getName())) {
					priceTemplateService.submit(priceTemplate);					
				} else {
					view.showError("Template name has exists");
					return;
				}*/
			}
		}
	}

	@Override
	public void delete() {
		priceTemplateService.delete(priceTemplate);
		view.back();
	}

	public void initpriceComponentDetail(Item item) {
		view.setPriceComponentDetailList(priceComponentDetailService.findByPriceType(item));
	}

}
