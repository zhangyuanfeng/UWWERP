package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeProduct;
import com.bpt.repository.DerivativeProductRepository;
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
