package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.excel.market.search.MarketElementTmpRequest;
import com.bpt.ui.view.excel.market.search.MarketElementTmpResponse;
import com.bpt.util.StringUtils;

@Service
public class MarketElementTmpSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<MarketElementTmpResponse> findMarketElementTmpBySql(MarketElementTmpRequest marketElementTmpRequest) {
		RowMapper<MarketElementTmpResponse> rowMappernew = 
				new BeanPropertyRowMapper<MarketElementTmpResponse>(MarketElementTmpResponse.class);
		
		String sql = "SELECT tmp.element_id elementId, tmp.element_value elementValue, tmp.element_date elementDate, "
				+ "p.index_code componentCode, p.index_name componentName "
				+ " FROM market_element_tmp tmp"
				+ " LEFT JOIN price_index p ON p.id=tmp.element_id "
				+ " WHERE 1=1 ";

		// 添加搜索条件
		if (marketElementTmpRequest != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-DD");
			
			if (marketElementTmpRequest.getComponentCode() != null)
				sql += "and lower(p.index_code) like '%"+ StringUtils.trimSpaces(marketElementTmpRequest.getComponentCode()).toLowerCase() +"%' ";
			
			if (marketElementTmpRequest.getComponentName() != null)
				sql += "and lower(p.index_name) like '%"+ StringUtils.trimSpaces(marketElementTmpRequest.getComponentName()).toLowerCase() +"%' ";
		
			if (marketElementTmpRequest.getElementValueMax() != null)
				sql += "and tmp.element_value <= "+ marketElementTmpRequest.getElementValueMax() +" ";

			if (marketElementTmpRequest.getElementValueMin() != null)
				sql += "and tmp.element_value >= "+ marketElementTmpRequest.getElementValueMin() +" ";
			
			if (marketElementTmpRequest.getElementDateStart() != null)
				sql += "and DATE_FORMAT(tmp.element_value, '%Y-%m-%d') >= "+ sdf.format(marketElementTmpRequest.getElementDateStart()) +" ";

			if (marketElementTmpRequest.getElementDateEnd() != null)
				sql += "and DATE_FORMAT(tmp.element_value, '%Y-%m-%d') <= "+ sdf.format(marketElementTmpRequest.getElementDateEnd()) +" ";
		}
		
		return jdbcTemplate.query(sql, rowMappernew);
	}

}
