package com.bpt.repository;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.bpt.GlobalDataConfiguration;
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
	
	@Autowired
	private JdbcTemplate jdbcSecondTemplate;
	
	@Autowired
	private GlobalDataConfiguration globalDataConfiguration;

	public JdbcTemplate getJdbcTemplate() {
		return this.jdbcTemplate;
	}

	public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	
	public JdbcTemplate getJdbcSecondTemplate() {
		return jdbcSecondTemplate;
	}

	public void setJdbcSecondTemplate(JdbcTemplate jdbcSecondTemplate) {
		this.jdbcSecondTemplate = jdbcSecondTemplate;
	}

	public List<Map<String, Object>> findMapObj(String sql) {
		return jdbcTemplate.queryForList(sql);
	}

	public List<Map<String, Object>> findIndexObj(String sql, IndexReportRespond indexReportRespond) {
		jdbcSecondTemplate.setDataSource(globalDataConfiguration.secondDataSource());
//		if(indexReportRespond!=null){
//			if(indexReportRespond.getIndexDesc()!=null&&!"".equals(indexReportRespond.getIndexDesc())&&!"All".equals(indexReportRespond.getIndexDesc())){
//				sql=sql+" AND price_index.index_desc='"+indexReportRespond.getIndexDesc()+"' ";
//			}
//		}
		String sort=" ORDER BY market_element_data.element_date DESC ";
		List<Map<String, Object>>  data = jdbcSecondTemplate.queryForList(sql+sort);
		jdbcSecondTemplate.setDataSource(globalDataConfiguration.primaryDataSource());
		return data;
	}
	
	public List<Map<String, Object>> findIndexObj(String sql, MonthIndexReportRespond indexReportRespond) {
		jdbcSecondTemplate.setDataSource(globalDataConfiguration.secondDataSource());
		if(indexReportRespond!=null){
			if(indexReportRespond.getIndexDesc()!=null&&!"".equals(indexReportRespond.getIndexDesc())){
				sql=sql+" AND price_index.index_desc='"+indexReportRespond.getIndexDesc()+"' ";
			}
		}
		String sort=" ORDER BY market_element_data.element_date DESC ";
		List<Map<String, Object>>  data = jdbcSecondTemplate.queryForList(sql+sort);
		jdbcSecondTemplate.setDataSource(globalDataConfiguration.primaryDataSource());
		return data;
	}

	public List<String> findIndexDesc(String sql) {
		jdbcSecondTemplate.setDataSource(globalDataConfiguration.secondDataSource());
		List<String> data = jdbcSecondTemplate.queryForList(sql,String.class);
		jdbcSecondTemplate.setDataSource(globalDataConfiguration.primaryDataSource());
		return data;
	}

}
