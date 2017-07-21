package com.bpt.service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.excel.tsiSwap.search.TsiSwapRequest;
import com.bpt.ui.view.excel.tsiSwap.search.TsiSwapResponse;

@Service
public class TsiSwapSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<TsiSwapResponse> findTsiSwapBySql(TsiSwapRequest tsiSwapRequest) {
		RowMapper<TsiSwapResponse> rowMappernew =
				new BeanPropertyRowMapper<TsiSwapResponse>(TsiSwapResponse.class);

		String sql = "SELECT tmp.id tsiSwapId, tmp.swap_value tsiSwapValue, tmp.swap_date tsiSwapDate "
				+ " FROM tsi_swap tmp"
				+ " WHERE 1=1 ";

		// 添加搜索条件
		if (tsiSwapRequest != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");

			if (tsiSwapRequest.getTsiSwapValueMax() != null)
				sql += "and tmp.swap_value <= "+ tsiSwapRequest.getTsiSwapValueMax() +" ";

			if (tsiSwapRequest.getTsiSwapValueMin() != null)
				sql += "and tmp.swap_value >= "+ tsiSwapRequest.getTsiSwapValueMin() +" ";

			if (tsiSwapRequest.getTsiSwapDateStart() != null)
				sql += "and DATE_FORMAT(tmp.swap_date, '%Y-%m') >= "+ sdf.format(tsiSwapRequest.getTsiSwapDateStart()) +" ";

			if (tsiSwapRequest.getTsiSwapDateEnd() != null)
				sql += "and DATE_FORMAT(tmp.swap_date, '%Y-%m') <= "+ sdf.format(tsiSwapRequest.getTsiSwapDateEnd()) +" ";
		}

		return jdbcTemplate.query(sql, rowMappernew);
	}

	public BigDecimal avgTsiSwapBySql(TsiSwapRequest tsiSwapRequest) {
		String sql = "SELECT AVG(tmp.swap_value) "
				+ " FROM tsi_swap tmp"
				+ " WHERE 1=1 ";

		// 添加搜索条件
		if (tsiSwapRequest != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");

			if (tsiSwapRequest.getTsiSwapValueMax() != null)
				sql += "and tmp.swap_value <= "+ tsiSwapRequest.getTsiSwapValueMax() +" ";

			if (tsiSwapRequest.getTsiSwapValueMin() != null)
				sql += "and tmp.swap_value >= "+ tsiSwapRequest.getTsiSwapValueMin() +" ";

			if (tsiSwapRequest.getTsiSwapDateStart() != null)
				sql += "and DATE_FORMAT(tmp.swap_date, '%Y-%m') >= "+ sdf.format(tsiSwapRequest.getTsiSwapDateStart()) +" ";

			if (tsiSwapRequest.getTsiSwapDateEnd() != null)
				sql += "and DATE_FORMAT(tmp.swap_date, '%Y-%m') <= "+ sdf.format(tsiSwapRequest.getTsiSwapDateEnd()) +" ";
		}

		return jdbcTemplate.queryForObject(sql, BigDecimal.class);
	}
}
