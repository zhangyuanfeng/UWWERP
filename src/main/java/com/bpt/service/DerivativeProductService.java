package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeProduct;
import com.bpt.repository.DerivativeProductRepository;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;

@Service
public class DerivativeProductService {

	@Autowired
	private DerivativeProductRepository derivativeProductRepository;

	public DerivativeProduct findById(int id) {
		return derivativeProductRepository.findById(id);
	}
	
	public DerivativeProduct findByCode(String productCode) {
		if (StringUtils.isEmpty(productCode)) {
			return null;
		}
		
		return derivativeProductRepository.findByCode(productCode);
	}
	
	public DerivativeProduct findByDateAndFutureGroup(String date, Integer futureGroup) {
		if (StringUtils.isTrimEmpty(date) || futureGroup == null) {
			return null;
		}
		
		if (!date.matches("^\\d{2}((0\\d)|(1[12]))$")) {
			return null;
		}
		
		List<DerivativeProduct> list = derivativeProductRepository.findByDateAndFutureGroup("%" + date, futureGroup);
		
		if (ObjectUtils.isEmpty(list)) {
			return null;
		}
		
		return list.get(0);
	}

	public DerivativeProduct save(DerivativeProduct derivativeProduct) {
		return derivativeProductRepository.save(derivativeProduct);
	}
	
	public List<DerivativeProduct> save(List<DerivativeProduct> derivativeProductList) {
		return (List<DerivativeProduct>) derivativeProductRepository.save(derivativeProductList);
	}

	public void delete(DerivativeProduct derivativeProduct) {
		derivativeProductRepository.delete(derivativeProduct);
	}

	public List<DerivativeProduct> findAll() {
		return derivativeProductRepository.findAll();
	}
	
	public List<DerivativeProduct> findByProductTypeId(Integer productType){
		return derivativeProductRepository.findByProductTypeId(productType);
	}
}
