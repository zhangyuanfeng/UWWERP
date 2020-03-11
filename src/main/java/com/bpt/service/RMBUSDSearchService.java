package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.GlobalDataConfiguration;
import com.bpt.ui.view.excel.rmbUSD.search.RMBUSDRequest;
import com.bpt.ui.view.excel.rmbUSD.search.RMBUSDResponse;

@Service
public class RMBUSDSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private GlobalDataConfiguration globalDataConfiguration;
	
	public List<RMBUSDResponse> findRMBUSDBySql(RMBUSDRequest rmbUSDRequest) {
		RowMapper<RMBUSDResponse> rowMappernew =
				new BeanPropertyRowMapper<RMBUSDResponse>(RMBUSDResponse.class);

		jdbcTemplate.setDataSource(globalDataConfiguration.secondDataSource());
		
		String sql = "SELECT tmp.id id, tmp.date date, tmp.buying_rate buyingRate, tmp.selling_rate sellingRate, "
				+ "tmp.middle_rate middleRate, tmp.safe_middle_rate safeMiddleRate "
				+ "FROM rmb_usd tmp "
				+ "WHERE 1=1 ";

		// 添加搜索条件
		if (rmbUSDRequest != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

			if (rmbUSDRequest.getDateStart() != null)
				sql += "and tmp.date >= '"+ sdf.format(rmbUSDRequest.getDateStart()) +" 00:00:00' ";

			if (rmbUSDRequest.getDateEnd() != null) {
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(rmbUSDRequest.getDateEnd());
				calendar.add(Calendar.MONTH, 1);
				calendar.set(Calendar.DAY_OF_MONTH, 1);
				
				sql += "and tmp.date < '"+ sdf.format(calendar.getTime()) +" 00:00:00' ";
			}
		}
		
		sql += "order by tmp.date asc ";

		List<RMBUSDResponse> list = jdbcTemplate.query(sql, rowMappernew);
		
		jdbcTemplate.setDataSource(globalDataConfiguration.primaryDataSource());
		
		return list;
	}
}
