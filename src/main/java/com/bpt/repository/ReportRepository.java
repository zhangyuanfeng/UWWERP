package com.bpt.repository;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.bpt.ui.view.report.Index.IndexReportRespond;
import com.bpt.ui.view.report.MonthIndex.MonthIndexReportRespond;

/**
 * @author xushuai
 *
 */
@Repository
public class ReportRepository {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public JdbcTemplate getJdbcTemplate() {
		return this.jdbcTemplate;
	}

	public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<Map<String, Object>> findMapObj(String sql) {
		return jdbcTemplate.queryForList(sql);
	}

	public List<Map<String, Object>> findIndexObj(String sql, IndexReportRespond indexReportRespond) {
		if(indexReportRespond!=null){
			if(indexReportRespond.getIndexDesc()!=null&&!"".equals(indexReportRespond.getIndexDesc())){
				sql=sql+" AND price_index.index_desc='"+indexReportRespond.getIndexDesc()+"' ";
			}
		}
		String sort=" ORDER BY market_element_data.element_date DESC ";
		return jdbcTemplate.queryForList(sql+sort);
	}
	
	public List<Map<String, Object>> findIndexObj(String sql, MonthIndexReportRespond indexReportRespond) {
		if(indexReportRespond!=null){
			if(indexReportRespond.getIndexDesc()!=null&&!"".equals(indexReportRespond.getIndexDesc())){
				sql=sql+" AND price_index.index_desc='"+indexReportRespond.getIndexDesc()+"' ";
			}
		}
		String sort=" ORDER BY market_element_data.element_date DESC ";
		return jdbcTemplate.queryForList(sql+sort);
	}

	public List<String> findIndexDesc(String sql) {
		return jdbcTemplate.queryForList(sql,String.class);
	}

}
