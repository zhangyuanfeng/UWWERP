package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.excel.rmbHKD.search.RMBHKDRequest;
import com.bpt.ui.view.excel.rmbHKD.search.RMBHKDResponse;

@Service
public class RMBHKDSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<RMBHKDResponse> findRMBHKDBySql(RMBHKDRequest rmbHKDRequest) {
		RowMapper<RMBHKDResponse> rowMappernew =
				new BeanPropertyRowMapper<RMBHKDResponse>(RMBHKDResponse.class);

		String sql = "SELECT tmp.id id, tmp.date date, tmp.buying_rate buyingRate, tmp.selling_rate sellingRate, "
				+ "tmp.middle_rate middleRate, tmp.safe_middle_rate safeMiddleRate "
				+ "FROM rmb_hkd tmp "
				+ "WHERE 1=1 ";

		// 添加搜索条件
		if (rmbHKDRequest != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");

			if (rmbHKDRequest.getDateStart() != null)
				sql += "and tmp.date >= UNIX_TIMESTAMP("+ sdf.format(rmbHKDRequest.getDateStart()) +") ";

			if (rmbHKDRequest.getDateEnd() != null)
				sql += "and tmp.date <= UNIX_TIMESTAMP("+ sdf.format(rmbHKDRequest.getDateEnd()) +") ";
		}
		
		sql += "order by tmp.date asc ";

		return jdbcTemplate.query(sql, rowMappernew);
	}
}
