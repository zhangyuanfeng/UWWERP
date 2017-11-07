package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeProductPrice;
import com.bpt.repository.DerivativeProductPriceRepository;
import com.bpt.ui.view.derivative.derivativeProductPrice.search.DerivativeProductPriceRequest;
import com.bpt.ui.view.derivative.derivativeProductPrice.search.DerivativeProductPriceResponse;

@Service
public class DerivativeProductPriceService {
	
	@Autowired
	private DerivativeProductPriceRepository derivativeProductPriceRepository;
	
	@Autowired
	private JdbcTemplate jdbcTemplate;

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

	public List<DerivativeProductPriceResponse> findDerivativeProductPriceBySql(DerivativeProductPriceRequest productPriceRequest) {
		RowMapper<DerivativeProductPriceResponse> rowMappernew =
				new BeanPropertyRowMapper<DerivativeProductPriceResponse>(DerivativeProductPriceResponse.class);

		String sql = "SELECT tmp.id id, tmp.trade_date tradeDate, dp.product_code productCode, dp.product_name productName, "
				+ "tmp.close_price closePrice, tmp.settlement_price settlementPrice "
				+ "FROM derivative_product_price tmp "
				+ "left outer join derivative_product dp on dp.id=tmp.product_id "
				+ "WHERE 1=1 ";

		// 添加搜索条件
		if (productPriceRequest != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");

			if (productPriceRequest.getTradeDateStart() != null)
				sql += "and tmp.trade_date >= UNIX_TIMESTAMP("+ sdf.format(productPriceRequest.getTradeDateStart()) +") ";

			if (productPriceRequest.getTradeDateEnd() != null)
				sql += "and tmp.trade_date <= UNIX_TIMESTAMP("+ sdf.format(productPriceRequest.getTradeDateEnd()) +") ";
			
			if (productPriceRequest.getProduct() != null && productPriceRequest.getProduct().getId() != null) 
				sql += "and tmp.product_id = "+ productPriceRequest.getProduct().getId() +" ";
		}

		return jdbcTemplate.query(sql, rowMappernew);
	}
}
