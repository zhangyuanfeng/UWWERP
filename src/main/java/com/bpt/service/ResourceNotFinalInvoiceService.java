package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.physical.Contract.resource.ResourceNotFinalInvoiceRequest;
import com.bpt.ui.view.physical.Contract.resource.ResourceNotFinalInvoiceResponse;

@Service
public class ResourceNotFinalInvoiceService {

	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	public List<ResourceNotFinalInvoiceResponse> findByRequest(ResourceNotFinalInvoiceRequest request){
		
		String sql ="SELECT " +
				"	c.id AS contractId, " +
				"	c.status_id AS statusId, " +
				"	c.contract_id AS contractRef, " +
				"	ri. NAME AS roleName, " +
				"	cs.status_name AS statusName, " +
				"	u.userid AS operationUser, " +
				"	bc.company_name AS broker, " +
				"	rc.company_name AS regardAs, " +
				"	co.company_name AS counterparty, " +
				"	c.offer_date AS offerDate, " +
				"	c.create_time AS createDate, " +
				"	ctp.team_name AS profitCenter, " +
				"	ct.team_name AS teamName, " +
				"	ie.`name` AS contractType, " +
				"	c.contract_date AS contractDate, " +
				"	c.update_time AS updateDate, " +
				"	s.shipCompanyCode, " +
				"	s.shipName, " +
				"	CASE WHEN c.role_id = 1 THEN r.resource_ref ELSE cr.resource_ref END AS contractResourceRef, " +
				"	r.rmb_sales  AS rmbSales, " +
				"	m.name AS commodity, " +
				"	m.cn_name AS commodityNameCn, " +
				"	r.quantity AS quantity, " +
				"	r.price_short_form  AS price, " +
				"	cu. NAME, " +
				"	CONCAT(DATE_FORMAT(r.laycan_start_date, '%m%d'), '-',	DATE_FORMAT(r.laycan_end_date, '%m%d'))	AS laycan, " +
				"	r.laycan_start_date AS laycanFromDate " +
				"FROM contractresource r " +
				"LEFT JOIN contractresource cr ON cr.id = r.counterparty_resource " +
				"LEFT JOIN contract c ON c.id = r.contract_id " +
				"LEFT JOIN contract_status cs ON cs.id = c.status_id " +
				"LEFT JOIN item ri ON ri.id = c.role_id " +
				"LEFT JOIN user u ON u.id = c.operation_user_id " +
				"LEFT JOIN company co ON co.id = c.counterparty_id " +
				"LEFT JOIN company bc ON bc.id = c.broker_id " +
				"LEFT JOIN company rc ON rc.id = c.regard_counterparty_id " +
				"LEFT JOIN company_team ct ON ct.id = c.cost_center " +
				"LEFT JOIN company_team ctp ON ctp.id = c.profit_center_id " +
				"LEFT JOIN item ie ON ie.id = c.contract_type_id " +
				"LEFT JOIN commodity m ON m.id = r.commodity_id " +
				"LEFT JOIN country cu ON cu.id = m.country_id " +
				"LEFT JOIN contract_resource_forcast f ON f.contract_resource_id = r.id " +
				"LEFT JOIN ( " +
				"	SELECT " +
				"		contractresource_id, " +
				"		count(*) AS cc " +
				"	FROM resource_component " +
				"	WHERE component_value_stage like '%Actual Results%' " +
				"	GROUP BY contractresource_id " +
				")cc ON cc.contractresource_id = r.id " +
				"LEFT JOIN ( " +
				"	SELECT " +
				"		c.contractresource_id, " +
				"		count(*) AS ic " +
				"	FROM contract_cost c " +
				"	LEFT JOIN contract_invoice_detail d ON d.cost_id = c.id " +
				"	LEFT JOIN contract_invoice i ON i.id = d.invoice_id " +
				"	WHERE i.invoice_type_id = 156 AND i.invoice_status_id <> 67 " +
				"	GROUP BY c.contractresource_id " +
				")ic ON ic.contractresource_id = r.id " +
				"LEFT JOIN( " +
				"	SELECT " +
				"		e.contractresource_id, " +
				"		s.`name` AS shipName, " +
				"		sc.company_code AS shipCompanyCode " +
				"	FROM contract_shipment_event e " +
				"	LEFT JOIN ship s ON s.id = e.vessel_id " +
				"	LEFT JOIN company sc ON sc.id = s.owner_id " +
				"	GROUP BY e.contractresource_id	 " +
				")s ON s.contractresource_id = r.id " +
				"WHERE (CASE f.has_qp 	WHEN 0 THEN TRUE 	ELSE CASE WHEN DATE(f.qp_end_time) < DATE(NOW()) THEN TRUE ELSE FALSE END END) " +
				"AND IFNULL(cc.cc,0) > 0 AND IFNULL(ic.ic,0) = 0";
		
		//团队
		sql += " AND ( " + request.getCurrentUserId() + " in (SELECT DISTINCT m.user_id  from user_memeber m LEFT JOIN company_team t ON t.id = m.team_id " 
				+ "LEFT JOIN company_department d ON d.id = t.department_id where d.is_special = TRUE) OR c.profit_center_id = " + request.getCompanyTeamId()+") ";
		
		RowMapper<ResourceNotFinalInvoiceResponse> rm = new BeanPropertyRowMapper<>(ResourceNotFinalInvoiceResponse.class);
		//System.out.println(sql);
		return jdbcTemplate.query(sql, rm);		
	}
}
