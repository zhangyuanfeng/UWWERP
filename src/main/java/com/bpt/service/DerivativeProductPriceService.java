package com.bpt.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeProductPrice;
import com.bpt.repository.DerivativeProductPriceRepository;

@Service
public class DerivativeProductPriceService {

	@Autowired
	private DerivativeProductPriceRepository derivativeProductPriceRepository;

	public DerivativeProductPrice save(DerivativeProductPrice derivativeProductPrice) {
		// 如果某种商品在某条存在该信息，则更新即可
		DerivativeProductPrice temDerivativeProductPrice = derivativeProductPriceRepository
				.findByProductAndTradeDate(derivativeProductPrice.getProduct(), derivativeProductPrice.getTradeDate());

		if (temDerivativeProductPrice != null) {
			derivativeProductPrice.setId(temDerivativeProductPrice.getId());
		}

		return derivativeProductPriceRepository.save(derivativeProductPrice);
	}
	
	public DerivativeProductPrice findByProductAndTradeDate(DerivativeProduct product, Date tradeDate){
		return derivativeProductPriceRepository.findByProductAndTradeDate(product, tradeDate);
	}

	public void save(List<DerivativeProductPrice> derivativeProductPrices) {

		for (DerivativeProductPrice derivativeProductPrice : derivativeProductPrices) {
			save(derivativeProductPrice);
		}

	}

	public List<DerivativeProductPrice> findAll() {
		return derivativeProductPriceRepository.findAll();
	}

}
