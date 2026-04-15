package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.physical.Contract.returnbl.ReturnBLRequest;
import com.bpt.ui.view.physical.Contract.returnbl.ReturnBLResponse;

@Service
public class ReturnBLService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<ReturnBLResponse> findReturnBLRequest(ReturnBLRequest request) {
		String sql = "SELECT DISTINCT" +
				"	d.id as disportDeclarationId, ct.team_name profitTeam ,ct.team_name profitCenter , cti.name AS 'contractType' ," +
				"	cr.resource_ref,com.description commodityGrop, cr.ship as vesselName, m.bl_date as blDate," +
				"	CASE WHEN ic.obl_return_date is not null AND ic.obl_return_date > 0 THEN " +
				"	CASE WHEN nor_now_days <= ic.obl_return_date - 12 OR nor_now_days is null THEN 'Pending' WHEN nor_now_days <= ic.obl_return_date THEN 'Due Soon' ELSE 'Expired' END " +
				"	ELSE " +
				"	CASE WHEN nor_now_days <= 28 OR nor_now_days is null THEN 'Pending' WHEN nor_now_days <= 40 THEN 'Due Soon' ELSE 'Expired' END END AS oblStatus, " +
				"	cc.company_name AS counterparty, ROUND(nor_now_days,0) as pendingDay, " +
				"	icc.company_name AS import_counterparty, " +
				"	ve.nor_date AS norDate, " +
				"	p.`name` AS disport, " +
				"	da.company_name AS disportAgent, " +
				"	d.quantity AS loadingQuantity, " +
				"	d.memo AS disportDeclarationMemo, ur.userid operator, " +
				"	loii.`name` AS loiStatus, ic.obl_return_date AS dueAfterNor,"+
				"   CASE WHEN com.description = 'BHP澳洲' then 	DATE_ADD(m.bl_date, INTERVAL 90 DAY) else " +
				"	CASE WHEN ve.nor_date is not null AND ic.obl_return_date is not null AND ic.obl_return_date > 0 THEN DATE_ADD(ve.nor_date, INTERVAL ic.obl_return_date DAY) END END AS oblDueDay "+
				"FROM disport_declaration d " +
				"LEFT JOIN contractresource r ON r.id =  d.resource_id " +
				"LEFT JOIN commodity com ON com.id = r.commodity_id " +
				"LEFT JOIN contract c ON c.id = r.contract_id " +
				"LEFT JOIN `user` ur ON ur.id = c.operation_user_id " +
				"LEFT JOIN item cti ON cti.id = c.contract_type_id " +
				"LEFT JOIN company_team ct ON ct.id = c.profit_center_id " +
				"LEFT JOIN company cc ON cc.id = c.counterparty_id " +
				"LEFT JOIN contractresource cr ON cr.id = r.counterparty_resource " +
				"LEFT JOIN loi_detail loid on loid.resource_id = cr.id "+
				"LEFT JOIN loi on loi.id = loid.loi_id and loi.loi_status not in (346,347)"+
				"LEFT JOIN item loii on loii.id = loi.loi_status "+
				"LEFT JOIN contract ic ON ic.id = cr.contract_id " +
				"LEFT JOIN company icc ON icc.id = ic.counterparty_id " +
				"LEFT JOIN `port` p ON p.id = d.port_id " +
				"LEFT JOIN company da ON da.id = d.disport_agent " +
				"LEFT JOIN ( " +
				"select cr.id as contractresource_id,MIN(event_time) nor_date, " +
				"TO_DAYS(NOW()) - TO_DAYS( CASE WHEN event_time is not null then MIN(event_time) else DATE_ADD(bl.issue_date,INTERVAL c.shipday DAY) end ) AS nor_now_days " +
				"from contractresource cr  " +
				"LEFT JOIN contract_shipment_event cse on  cse.contractresource_id = cr.id AND cse.subevent_type = 211  " +
				"LEFT JOIN bl_resource_mapping brm on brm.resource_id = cr.id  " +
				"LEFT JOIN ladingbill bl on bl.id = brm.bl_id " +
				"LEFT JOIN `port` p on p.id = bl.loading_port " +
				"LEFT JOIN country c on p.country_id = c.id GROUP BY cr.id " +
				")ve ON ve.contractresource_id = cr.id " +
				"LEFT JOIN ( " +
				"	SELECT " +
				"		m.dd_id, " +
				"		min(bl.issue_date) as bl_date, "+		
				"		count(m.id) AS bl_count, " +
				"		sum(CASE WHEN e.id IS NULL THEN 0 ELSE 1 END) AS df_count " +
				"	FROM bl_disport_mapping m " +
				"	LEFT JOIN ladingbill bl on bl.id = m.bl_id "+
				"	LEFT JOIN contract_shipment_event e ON e.bdm_id = m.id AND e.event_id = 184 " +
				"	GROUP BY m.dd_id " +
				")m ON m.dd_id = d.id " +
				"where m.bl_count > m.df_count and loi.loi_status is not null ";		
		
		if(request.getCompanyTeamId()!=null) {
			//团队
			sql += " AND  c.profit_center_id = " + request.getCompanyTeamId()+" ";
		}else {
			//除镍矿所有团队
			sql += " AND  c.profit_center_id NOT IN (27,34) ";
		}
								
		RowMapper<ReturnBLResponse> rowMapper = new BeanPropertyRowMapper<>(ReturnBLResponse.class);
		//System.out.println(sql);
		return jdbcTemplate.query(sql, rowMapper);
	}
	
	public List<ReturnBLResponse> findReturnedBLRequest(ReturnBLRequest request) {
		String sql = "SELECT DISTINCT" +
				"	d.id as disportDeclarationId, " +
				"	cr.resource_ref, ct.team_name as profitCenter, cr.ship as vesselName, m.bl_date as blDate," +
				"	'Returned' as oblStatus, " +
				"	cc.company_name AS counterparty, ROUND(nor_now_days,0) as pendingDay, " +
				"	icc.company_name AS import_counterparty, " +
				"	ve.nor_date AS norDate, " +
				"	p.`name` AS disport, " +
				"	da.company_name AS disportAgent, " +
				"	d.quantity AS loadingQuantity, " +
				"	d.memo AS disportDeclarationMemo, " +
				"	loii.`name` AS loiStatus, ic.obl_return_date AS dueAfterNor,"+
				"	CASE WHEN ve.nor_date is not null AND ic.obl_return_date is not null AND ic.obl_return_date > 0 THEN DATE_ADD(ve.nor_date, INTERVAL ic.obl_return_date DAY) END AS oblDueDay "+
				"FROM disport_declaration d " +
				"LEFT JOIN contractresource r ON r.id =  d.resource_id " +
				"LEFT JOIN contract c ON c.id = r.contract_id " +
				"LEFT JOIN company_team ct ON ct.id = c.profit_center_id " +
				"LEFT JOIN company cc ON cc.id = c.counterparty_id " +
				"LEFT JOIN contractresource cr ON cr.id = r.counterparty_resource " +
				"LEFT JOIN loi_detail loid on loid.resource_id = cr.id "+
				"LEFT JOIN loi on loi.id = loid.loi_id and loi.loi_status not in (346,347)  "+
				"LEFT JOIN item loii on loii.id = loi.loi_status "+
				"LEFT JOIN contract ic ON ic.id = cr.contract_id " +
				"LEFT JOIN company icc ON icc.id = ic.counterparty_id " +
				"LEFT JOIN `port` p ON p.id = d.port_id " +
				"LEFT JOIN company da ON da.id = d.disport_agent " +
				"LEFT JOIN ( " +
				"	SELECT " +
				"		contractresource_id, " +
				"		MIN(event_time) nor_date, " +
				"		TO_DAYS(NOW()) - TO_DAYS(MIN(event_time)) AS nor_now_days " +
				"	FROM contract_shipment_event " +
				"	WHERE subevent_type = 211  " +
				"	GROUP BY contractresource_id " +
				")ve ON ve.contractresource_id = cr.id " +
				"LEFT JOIN ( " +
				"	SELECT " +
				"		m.dd_id, " +
				"		min(bl.issue_date) as bl_date, "+		
				"		count(m.id) AS bl_count, " +
				"		sum(CASE WHEN e.id IS NULL THEN 0 ELSE 1 END) AS df_count " +
				"	FROM bl_disport_mapping m " +
				"	LEFT JOIN ladingbill bl on bl.id = m.bl_id "+
				"	LEFT JOIN contract_shipment_event e ON e.bdm_id = m.id AND e.event_id = 184 " +
				"	GROUP BY m.dd_id " +
				")m ON m.dd_id = d.id " +
				"where m.bl_count <= m.df_count ";		
		
		if(request.getCompanyTeamId()!=null) {
			//团队
			sql += " AND  c.profit_center_id = " + request.getCompanyTeamId()+" ";
		}else {
			//除镍矿所有团队
			sql += " AND  c.profit_center_id NOT IN (27,34) ";
		}
								
		RowMapper<ReturnBLResponse> rowMapper = new BeanPropertyRowMapper<>(ReturnBLResponse.class);
		//System.out.println(sql);
		return jdbcTemplate.query(sql, rowMapper);
	}
}
