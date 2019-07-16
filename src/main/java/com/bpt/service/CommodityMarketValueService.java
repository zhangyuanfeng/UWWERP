package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityMarketValue;
import com.bpt.repository.CommodityMarketValueRepository;
import com.bpt.ui.view.derivative.commoditymarketvalue.CommodityMarketValueRequest;
import com.bpt.ui.view.derivative.commoditymarketvalue.CommodityMarketValueResponse;

@Service
public class CommodityMarketValueService {

	@Autowired
	private CommodityMarketValueRepository commodityMarketValueRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public CommodityMarketValue save(CommodityMarketValue commodityMarketValue) {
		return commodityMarketValueRepository.save(commodityMarketValue);
	}

	private RowMapper<CommodityMarketValueResponse> rowMapper = new BeanPropertyRowMapper<>(
			CommodityMarketValueResponse.class);

	public CommodityMarketValue findById(int id) {
		return commodityMarketValueRepository.findById(id);
	}

	public CommodityMarketValue findByCommodity(Commodity commodity) {
		List<CommodityMarketValue> list = commodityMarketValueRepository.findByCommodityId(commodity.getId());
		if(list.size() > 0)
			return list.get(0);
		else
			return null;
	}
	
	public CommodityMarketValue findByCommodityId(Integer commodity) {
		List<CommodityMarketValue> list = commodityMarketValueRepository.findByCommodityId(commodity);
		if(list.size() > 0)
			return list.get(0);
		else
			return null;
	}

	public List<CommodityMarketValue> findAll() {
		return commodityMarketValueRepository.findAll();
	}
	
	public List<CommodityMarketValue> findByMainQP(String mainQP){
		return commodityMarketValueRepository.findByMainQP(mainQP);
	}

	public List<CommodityMarketValueResponse> findByCommodityMarketValueRequest(CommodityMarketValueRequest request) {
		String sql = "SELECT cmv.id, cmv.discount,	cmv.lp_discount AS lpDiscount, cmv.lp_qp lpQP,	cmv.main_qp AS mainQP, cmv.premium,"
				+ "cmv.price_formule AS priceFormule, c.`name` AS commodityName, c.cn_name AS commodityCNName, cmv.rmb_price AS rmbPrice FROM commodity_market_value cmv "
				+ "LEFT JOIN commodity c ON c.id = cmv.commodity_id WHERE 1=1 ";
		if (request.getCommodity() != null)
			sql += " AND cmv.commodity_id = " + request.getCommodity().getId().toString();

		return jdbcTemplate.query(sql, rowMapper);
	}
}
