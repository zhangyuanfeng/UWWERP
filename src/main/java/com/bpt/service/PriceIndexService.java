package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Item;
import com.bpt.entity.PriceIndex;
import com.bpt.repository.PriceIndexLocalRepository;
import com.bpt.repositorySHARE.PriceIndexRepository;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Service
public class PriceIndexService {

	@Autowired
	private PriceIndexRepository priceIndexRepository;
	
	@Autowired
	private PriceIndexLocalRepository priceIndexLoacalRepository;

	public List<PriceIndex> findByComponentDesc(String componentDesc) {
		return priceIndexRepository.findByComponentDesc(componentDesc);
	}

	public PriceIndex findById(int id) {
		PriceIndex index = priceIndexLoacalRepository.findById(id);
		if(index!=null) {
			return index;
		}else {
			return priceIndexLoacalRepository.findById(id);
		}
	}

	public List<PriceIndex> findByComponentType(Item gourpid) {
		return priceIndexLoacalRepository.findByComponentType(gourpid);
	}
	
	public List<PriceIndex> findByComponentTypes(List<Item> gourpids) {
		return priceIndexRepository.findByComponentTypes(gourpids);
	}

	public PriceIndex save(PriceIndex contract) {
		priceIndexLoacalRepository.save(contract);
		return priceIndexRepository.save(contract);
	}

	public void delete(PriceIndex contract) {
		priceIndexLoacalRepository.delete(contract);
		priceIndexRepository.delete(contract);
	}

	public List<PriceIndex> findAll() {
		return priceIndexLoacalRepository.findAllOrderByComponentCode();
	}

	public PriceIndex findByComponentCode(String componentCode) {
		return priceIndexLoacalRepository.findByComponentCode(componentCode);
	}

	public PriceIndex findByCode(String code) {
		if (StringUtils.isTrimEmpty(code)) {
			return null;
		}

		code = code.toLowerCase();
		
		return priceIndexRepository.findByCode(code);
	}

	public List<PriceIndex> findAllExcludePhysics() {
		Item physics = new Item();
		physics.setId(ItemConstants.ITEM_PHYSICAL_COMPONENT);

		return priceIndexRepository.findAllExcludePhysicsOrderByComponentCode(physics);
	}

	public List<PriceIndex> findByComponentCodeExcludePhysics(String componentCode) {
		Item physics = new Item();
		physics.setId(ItemConstants.ITEM_PHYSICAL_COMPONENT);

		if (StringUtils.isTrimEmpty(componentCode))
			return priceIndexRepository.findAllExcludePhysicsOrderByComponentCode(physics);

		componentCode = StringUtils.trimSpaces(componentCode.toLowerCase());

		return priceIndexRepository.findByComponentCodeExcludePhysicsOrderByComponentCode(componentCode, physics);
	}

	public List<PriceIndex> findByPdfFileName(String pdfFileName) {
		return priceIndexRepository.findByPdfFileName(pdfFileName);
	}
	
	public PriceIndex findByPdfFileNameAndPdfPathDescription(String pdfFileName,String pdfPathDescription) {
		return priceIndexRepository.findByPdfFileNameAndPdfPathDescription(pdfFileName, pdfPathDescription);
	}
	
	public PriceIndex findByComponentNameAndComponentType(String componentName, Item componentType){
		return priceIndexRepository.findByComponentNameAndComponentType(componentName, componentType);
	}

	public List<PriceIndex> findByComponentTypeAndComponentDesc(Item gourpid, String indexDesc) {
		return priceIndexRepository.findByComponentTypeAndComponentDesc(gourpid, indexDesc);
	}
}
