package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.physical.noticeofdebet.search.NoticeDebetRequest;
import com.bpt.ui.view.physical.noticeofdebet.search.NoticeDebetResponse;
import com.constant.ItemEnum;

@Service
public class NoticeDebetSearchService {
	
	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

	public List<NoticeDebetResponse> findNoticeDebetBySql(NoticeDebetRequest noticeDebetRequest){
		RowMapper<NoticeDebetResponse> rowMappernew = new BeanPropertyRowMapper<>(NoticeDebetResponse.class);
		String sql = "SELECT nd.id AS debetNoticeId,nd.debet_notice_ref AS debetNoticeRef,it.`name` AS noticeType,"
				+ "nd.amount AS amount,cp.company_name AS counterParty,"
				+ "CONCAT(us.lastname,us.firstname) AS creatBy,nd.notice_date AS noticeDate"
				+ " FROM notice_debet nd"
				+ " LEFT JOIN item it ON nd.notice_type = it.id"
				+ " LEFT JOIN company cp ON nd.counter_party =cp.id"
				+ " LEFT JOIN `user` us on nd.create_by =us.id"
				+ " LEFT JOIN ( " + 
				"	SELECT " + 
				"		d.dn_id, " + 
				"		GROUP_CONCAT(DISTINCT CONCAT('[',r.resource_ref,']') SEPARATOR '/') AS resource_ref, " + 
				"		GROUP_CONCAT(DISTINCT CONCAT('[',c.profit_center_id,']') SEPARATOR '/') AS company_team " + 
				"	FROM " + 
				"		notice_debet_detail d " + 
				"	LEFT JOIN contract_invoice i ON i.id = d.invoice_id " + 
				"	LEFT JOIN contract_invoice_detail id ON id.invoice_id = i.id " + 
				"	LEFT JOIN contract_cost cc ON cc.id = id.cost_id " + 
				"	LEFT JOIN contract c ON c.id = cc.contract_id " + 
				"	LEFT JOIN contractresource r ON r.id = cc.contractresource_id " + 
				"	GROUP BY d.dn_id " + 
				")dd ON dd.dn_id = nd.id"
				+ " WHERE nd.status_id <> "+ItemEnum.getInstance().NOTICE_DEBET_STATUS_DELETED.getId() ;		
		//团队
		sql += " AND  dd.company_team like '%[" + noticeDebetRequest.getCompanyTeamId()+"]%' ";
		
		
		if (!StringUtils.isEmpty(noticeDebetRequest.getDebetNoticeRef())) {
			sql += " and lower(nd.debet_notice_ref) like '%" + noticeDebetRequest.getDebetNoticeRef().trim().toLowerCase() + "%'";
		}
		
		if (!StringUtils.isEmpty(noticeDebetRequest.getContractResourceRef())) {
			sql = sql + " and lower(dd.resource_ref) like '%" + noticeDebetRequest.getContractResourceRef().trim().toLowerCase() + "%'";
		}
		
		if (noticeDebetRequest.getNoticeTypeId() != null) {
			sql += " and nd.notice_type = " + noticeDebetRequest.getNoticeTypeId();
		}
		
		if (noticeDebetRequest.getCounterPartyId() != null) {
			sql += " and cp.id = " + noticeDebetRequest.getCounterPartyId();
		}
		
		if(noticeDebetRequest.getStartNoticeDate() != null) {
			sql += " and DATE(nd.create_time) >= DATE('" + dateFormat.format(noticeDebetRequest.getStartNoticeDate()) + "')";
		}
		
		if(noticeDebetRequest.getEndNoticeDate() != null) {
			sql += " and DATE(nd.create_time) <= DATE('" + dateFormat.format(noticeDebetRequest.getEndNoticeDate()) + "')";
		}
		
		sql += " order by nd.notice_date desc";
		
		//System.out.println(sql);
		return jdbcTemplate.query(sql, rowMappernew);
	}
	
	
	
	

}
