package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.excel.rmbUSD.search.RMBUSDRequest;
import com.bpt.ui.view.excel.rmbUSD.search.RMBUSDResponse;

@Service
public class RMBUSDSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<RMBUSDResponse> findRMBUSDBySql(RMBUSDRequest rmbUSDRequest) {
		RowMapper<RMBUSDResponse> rowMappernew =
				new BeanPropertyRowMapper<RMBUSDResponse>(RMBUSDResponse.class);

		String sql = "SELECT tmp.id id, tmp.date date, tmp.buying_rate buyingRate, tmp.selling_rate sellingRate, "
				+ "tmp.middle_rate middleRate, tmp.safe_middle_rate safeMiddleRate "
				+ "FROM rmb_usd tmp "
				+ "WHERE 1=1 ";

		// 添加搜索条件
		if (rmbUSDRequest != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");

			if (rmbUSDRequest.getDateStart() != null)
				sql += "and tmp.date >= UNIX_TIMESTAMP("+ sdf.format(rmbUSDRequest.getDateStart()) +") ";

			if (rmbUSDRequest.getDateEnd() != null)
				sql += "and tmp.date <= UNIX_TIMESTAMP("+ sdf.format(rmbUSDRequest.getDateEnd()) +") ";
		}
		
		sql += "order by tmp.date asc ";

		return jdbcTemplate.query(sql, rowMappernew);
	}
}
