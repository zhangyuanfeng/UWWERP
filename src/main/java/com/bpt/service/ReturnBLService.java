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
		String sql = "SELECT " +
				"	d.id as disportDeclarationId, " +
				"	cr.resource_ref, cr.ship as vesselName, m.bl_date as blDate," +
				"	CASE WHEN nor_now_days <= 28 OR nor_now_days is null THEN 'Pending' WHEN nor_now_days <= 40 THEN 'Due Soon' ELSE 'Expired' END AS oblStatus, " +
				"	cc.company_name AS counterparty, ROUND(nor_now_days,0) as pendingDay, " +
				"	icc.company_name AS import_counterparty, " +
				"	ve.nor_date AS norDate, " +
				"	p.`name` AS disport, " +
				"	da.company_name AS disportAgent, " +
				"	d.quantity AS loadingQuantity, " +
				"	d.memo AS disportDeclarationMemo " +
				"FROM disport_declaration d " +
				"LEFT JOIN contractresource r ON r.id =  d.resource_id " +
				"LEFT JOIN contract c ON c.id = r.contract_id " +
				"LEFT JOIN company cc ON cc.id = c.counterparty_id " +
				"LEFT JOIN contractresource cr ON cr.id = r.counterparty_resource " +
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
				"where m.bl_count > m.df_count ";		
		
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
