package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.physical.noticeofdebet.search.NoticeDebetResponse;
import com.constant.ItemEnum;

@Service
public class NoticeDebetSearchService {
	
	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<NoticeDebetResponse> findNoticeDebetBySql(){
		RowMapper<NoticeDebetResponse> rowMappernew = new BeanPropertyRowMapper<>(NoticeDebetResponse.class);
		String sql = "SELECT nd.id AS debetNoticeId,nd.debet_notice_ref AS debetNoticeRef,it.`name` AS noticeType,"
				+ "nd.amount AS amount,cp.company_name AS counterParty,"
				+ "CONCAT(us.lastname,us.firstname) AS creatBy,nd.notice_date AS noticeDate"
				+ " FROM notice_debet nd"
				+ " LEFT JOIN item it ON nd.notice_type = it.id"
				+ " LEFT JOIN company cp ON nd.counter_party =cp.id"
				+ " LEFT JOIN `user` us on nd.create_by =us.id"
				+ " WHERE nd.status_id <> "+ItemEnum.getInstance().NOTICE_DEBET_STATUS_DELETED.getId() +" order by nd.notice_date desc";		
		
		return jdbcTemplate.query(sql, rowMappernew);
	}
	
	
	
	

}
