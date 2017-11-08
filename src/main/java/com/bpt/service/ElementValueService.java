package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.report.elementvalue.ElementValue;

@Service
public class ElementValueService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<ElementValue> findElementValueListBySQL() {
		RowMapper<ElementValue> rowMapper = new BeanPropertyRowMapper<>(ElementValue.class);

		String sql = "SELECT t.element_month AS tMonth,	t.element_value AS tValue,	l.element_value AS lValue,"
				+ " c.element_value AS cValue, n.element_value AS nValue FROM ("
				+ " SELECT DATE_FORMAT(t.swap_date,'%Y-%m') AS element_month, t.swap_value AS element_value"
				+ "	FROM tsi_swap t	)t LEFT JOIN (SELECT m.element_month, m.element_value FROM ("
				+ "	SELECT	DATE_FORMAT(m.element_date,'%Y-%m') AS element_month, m.element_value AS element_value"
				+ "	FROM market_element_data m	LEFT JOIN price_index p ON p.id = m.element_id"
				+ "	WHERE p.index_code = 'LP_D'	ORDER BY m.element_date DESC)m	GROUP BY m.element_month)l"
				+ " ON l.element_month = t.element_month LEFT JOIN (SELECT m.element_month,	m.element_value"
				+ "	FROM (SELECT DATE_FORMAT(m.element_date,'%Y-%m') AS element_month, m.element_value AS element_value"
				+ "	FROM market_element_data m	LEFT JOIN price_index p ON p.id = m.element_id WHERE p.index_code = 'C5'"
				+ "	ORDER BY m.element_date DESC)m	GROUP BY m.element_month)c ON c.element_month = t.element_month"
				+ "	LEFT JOIN (	SELECT m.element_month,	m.element_value	FROM "
				+ " (SELECT DATE_FORMAT(m.element_date,'%Y-%m') AS element_month, m.element_value AS element_value "
				+ " FROM market_element_data m LEFT JOIN price_index p ON p.id = m.element_id WHERE p.index_code = 'NB_AU'"
				+ "	ORDER BY m.element_date DESC)m	GROUP BY m.element_month)n ON n.element_month = t.element_month"
				+ "	WHERE t.element_month >= DATE_FORMAT(NOW(),'%Y-%m')";

		return jdbcTemplate.query(sql, rowMapper);
	}
}
