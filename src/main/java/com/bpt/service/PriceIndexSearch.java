package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.GlobalDataConfiguration;
import com.bpt.entity.PriceIndex;
import com.bpt.ui.view.excel.market.search.MarketElementTmpResponse;
import com.bpt.ui.view.excel.market.summary.PriceIndexResponse;

@Service
public class PriceIndexSearch {
	@Autowired
	private JdbcTemplate jdbcTemplate;
	@Autowired
	private GlobalDataConfiguration globalDataConfiguration;
	
	private final Logger logger = LoggerFactory.getLogger(PriceIndexSearch.class);

	public List<PriceIndexResponse> findPriceIndexAndDate(PriceIndex priceIndex, Date date) {
		RowMapper<PriceIndexResponse> rowMappernew = new BeanPropertyRowMapper<PriceIndexResponse>(
				PriceIndexResponse.class);

		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		int firstDay = calendar.getActualMinimum(Calendar.DATE);
		int lastDay = calendar.getActualMaximum(Calendar.DATE);

		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM");
		String str = format.format(date);

		List<String> dates = new ArrayList<>();
		for (; firstDay <= lastDay; firstDay++) {
			if (firstDay < 10)
				dates.add(str + "-0" + firstDay);
			else
				dates.add(str + "-" + firstDay);
		}

		Integer id = priceIndex.getId();
		StringBuffer sql = new StringBuffer();
		sql.append(buildSql(dates.get(0), id));
		for (int i = 1; i < dates.size(); i++) {
			sql.append(" UNION ALL ");
			sql.append(buildSql(dates.get(i), id));
		}
		logger.debug(sql.toString());
		jdbcTemplate.setDataSource(globalDataConfiguration.secondDataSource());
		List<PriceIndexResponse> data = jdbcTemplate.query(sql.toString(), rowMappernew);
		jdbcTemplate.setDataSource(globalDataConfiguration.primaryDataSource());
		return data;
	}

	private static String buildSql(String date, Integer id) {
		String sql = " SELECT p.id as id , p.index_name as name , p.index_code as code, '" + date + "' as date,"
				+ " CASE WHEN t.element_value IS NOT NULL THEN 1 WHEN d.element_value IS NOT NULL THEN 2 ELSE 0 END AS type, "
				+ " CASE WHEN t.element_value IS NOT NULL THEN t.element_value WHEN d.element_value IS NOT NULL THEN d.element_value ELSE NULL END AS value "
				+ " FROM price_index p "
				+ " LEFT JOIN market_element_tmp t ON p.id = t.element_id AND date(t.element_date) = '" + date + "'"
				+ " LEFT JOIN market_element_data d ON p.id = d.element_id  AND date(d.element_date) = '" + date + "'"
				+ " WHERE p.id =" + id;
		return sql;
	}
}
