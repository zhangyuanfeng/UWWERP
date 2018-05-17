package com.bpt.ui.view.physical.intention.queryrespond;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

@Service
public class OfferService {

	@Autowired
	private JdbcTemplate query;
	
	private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

	public List<OfferResponse> queryOffer(OfferRequest offerRequest) {
		String sql = "SELECT  c.id AS contractId, c.contract_id AS contractRef," + "cs.status_name AS statusName,"
				+ "it.name AS roleName,"
				+ "co.company_name AS offerCounterparty, rr.resourceRef as contractResourceRef, "
				+ "cr.commodity, cr.commodityNameCn, cr.quantity, cu.userid AS createBy,"
				+ "cr.priceShortForm as price, c.offer_date AS offerDate,c.create_time AS createDate, "
				+ "u.userid AS operationUser ,	ro.company_code AS regardCounterparty,	ct.team_name AS profitCenter"
				+ " FROM contract c  LEFT JOIN item it ON it.id = c.role_id"
				+ " LEFT JOIN contract_status cs ON cs.id=c.status_id "
				+ " LEFT JOIN user u ON u.id=c.operation_user_id "
				+ " LEFT JOIN user cu ON cu.id=c.create_by "
				+ " LEFT JOIN company co ON co.id=c.offer_counterparty_id"
				+ " LEFT JOIN company ro ON ro.id = c.regard_counterparty_id "
				+ " LEFT JOIN company_team ct ON ct.id = c.profit_center_id" + "	LEFT JOIN ( "
				+ "  select r.contract_id, group_concat(case ctr.role_id when 1 THEN r.resource_ref  else cont.resource_ref END separator '/')  as resourceRef"
				+ "  from contractresource as r " + "  LEFT JOIN contract ctr on ctr.id = r.contract_id  "
				+ "  LEFT JOIN contractresource cont on cont.id=r.counterparty_resource  GROUP BY r.contract_id"
				+ " )AS rr ON  rr.contract_id = c.id LEFT JOIN  ( "
				+ " SELECT r.contract_id, group_concat(m.`name` separator '/') AS commodity ,"
				+ "group_concat(m.cn_name SEPARATOR '/') AS commodityNameCn, "
				+ " SUM(quantity) AS quantity, group_concat(r.price_short_form separator '/') AS priceShortForm ,r.id "
				+ "	from contractresource AS r  LEFT JOIN commodity m ON m.id= r.commodity_id "
				+ "  LEFT JOIN item i ON i.id=m.group_id GROUP BY r.contract_id "
				+ " )AS cr ON  cr.contract_id = c.id  ";

		sql += " WHERE cs.status_name like 'Offer%' ";

		//团队
		sql += " AND ( "+offerRequest.getCurrentUserId()+ " in (SELECT DISTINCT m.user_id  from user_memeber m LEFT JOIN company_team t ON t.id = m.team_id " 
				+ "LEFT JOIN company_department d ON d.id = t.department_id where d.is_special = TRUE) OR c.profit_center_id = " + offerRequest.getCompanyTeamId()+") ";
		
		if (offerRequest.getStatusName() != null && !offerRequest.getStatusName().isEmpty()) {
			sql = sql + " and cs.status_name='" + offerRequest.getStatusName() + "'";
		}

		if (offerRequest.getRoleName() != null && !offerRequest.getRoleName().isEmpty()) {
			sql += " and it.name like '%" + offerRequest.getRoleName() + "%' ";
		}

		if (offerRequest.getContractRef() != null && !offerRequest.getContractRef().isEmpty()) {
			sql = sql + " and c.contract_id like '%" + offerRequest.getContractRef() + "%'";
		}

		if (offerRequest.getContractResourceRef() != null && !offerRequest.getContractResourceRef().isEmpty()) {
			sql = sql + " and rr.resourceRef like '%" + offerRequest.getContractResourceRef() + "%'";
		}

		if (offerRequest.getOfferCounterparty() != null && !offerRequest.getOfferCounterparty().isEmpty()) {
			sql = sql + " and co.company_code='" + offerRequest.getOfferCounterparty() + "'";
		}

		if (offerRequest.getOperationUser() != null && !offerRequest.getOperationUser().isEmpty()) {
			sql = sql + " and u.userid ='" + offerRequest.getOperationUser() + "'";
		}
		if (offerRequest.getCommodity() != null && !offerRequest.getCommodity().isEmpty()) {
			sql = sql + " and cr.commodity like'%" + offerRequest.getCommodity() + "%'";
		}
		if (offerRequest.getCommodityNameCn() != null && !offerRequest.getCommodityNameCn().isEmpty()) {
			sql = sql + " and cr.commodityNameCn like'%" + offerRequest.getCommodityNameCn() + "%'";
		}
		
		if(offerRequest.getFromCreateTime()!=null) {
			sql += " and DATE(c.create_time) >= DATE('" + dateFormat.format(offerRequest.getFromCreateTime()) + "')";
		}
		
		if(offerRequest.getToCreateTime()!=null) {
			sql += " and DATE(c.create_time) <= DATE('" + dateFormat.format(offerRequest.getToCreateTime()) + "')";
		}

		if (offerRequest.getFromDate() != null) {
			sql = sql + " and DATE(c.offer_date) >= DATE('" + dateFormat.format(offerRequest.getFromDate()) + "')";
		}
		if (offerRequest.getToDate() != null) {
			sql = sql + " and DATE(c.offer_date) <= DATE('" + dateFormat.format(offerRequest.getToDate()) + "')";
		}
		
		sql = sql + " ORDER BY c.create_time DESC";

		RowMapper<OfferResponse> rm = new BeanPropertyRowMapper<>(OfferResponse.class);
		//System.out.println(sql);
		return query.query(sql, rm);
	}

	
	public List<OfferResponse> queryOfferSummary(OfferRequest offerRequest) {
		String sql = "SELECT  c.id AS contractId, c.contract_id AS contractRef," + "cs.status_name AS statusName,"
				+ "it.name AS roleName,"
				+ "co.company_name AS offerCounterparty, rr.resourceRef as contractResourceRef, "
				+ "cr.commodity, cr.commodityNameCn, cr.quantity, cu.userid AS createBy,"
				+ "cr.priceShortForm as price, c.offer_date AS offerDate,c.create_time AS createDate, "
				+ "u.userid AS operationUser ,	ro.company_code AS regardCounterparty,	ct.team_name AS profitCenter"
				+ " FROM contract c  LEFT JOIN item it ON it.id = c.role_id"
				+ " LEFT JOIN contract_status cs ON cs.id=c.status_id "
				+ " LEFT JOIN user u ON u.id=c.operation_user_id "
				+ " LEFT JOIN user cu ON cu.id=c.create_by "
				+ " LEFT JOIN company co ON co.id=c.offer_counterparty_id"
				+ " LEFT JOIN company ro ON ro.id = c.regard_counterparty_id "
				+ " LEFT JOIN company_team ct ON ct.id = c.profit_center_id" + "	LEFT JOIN ( "
				+ "  select r.contract_id, group_concat(case ctr.role_id when 1 THEN r.resource_ref  else cont.resource_ref END separator '/')  as resourceRef"
				+ "  from contractresource as r " + "  LEFT JOIN contract ctr on ctr.id = r.contract_id  "
				+ "  LEFT JOIN contractresource cont on cont.id=r.counterparty_resource  GROUP BY r.contract_id"
				+ " )AS rr ON  rr.contract_id = c.id LEFT JOIN  ( "
				+ " SELECT r.contract_id, group_concat(m.`name` separator '/') AS commodity ,"
				+ "group_concat(m.cn_name SEPARATOR '/') AS commodityNameCn, "
				+ " SUM(quantity) AS quantity, group_concat(r.price_short_form separator '/') AS priceShortForm ,r.id "
				+ "	from contractresource AS r  LEFT JOIN commodity m ON m.id= r.commodity_id "
				+ "  LEFT JOIN item i ON i.id=m.group_id GROUP BY r.contract_id "
				+ " )AS cr ON  cr.contract_id = c.id  ";

		sql += " WHERE cs.id in (1,3,4,5,6,7,11,14,15,16,17,18,24,25) ";

		//团队
		sql += " AND ( "+offerRequest.getCurrentUserId()+ " in (SELECT DISTINCT m.user_id  from user_memeber m LEFT JOIN company_team t ON t.id = m.team_id " 
				+ "LEFT JOIN company_department d ON d.id = t.department_id where d.is_special = TRUE) OR c.profit_center_id = " + offerRequest.getCompanyTeamId()+") ";
		
		if (offerRequest.getStatusName() != null && !offerRequest.getStatusName().isEmpty()) {
			sql = sql + " and cs.status_name='" + offerRequest.getStatusName() + "'";
		}

		if (offerRequest.getRoleName() != null && !offerRequest.getRoleName().isEmpty()) {
			sql += " and it.name like '%" + offerRequest.getRoleName() + "%' ";
		}
		
		if(offerRequest.getFromCreateTime()!=null) {
			sql += " and DATE(c.create_time) >= DATE('" + dateFormat.format(offerRequest.getFromCreateTime()) + "')";
		}
		
		if(offerRequest.getToCreateTime()!=null) {
			sql += " and DATE(c.create_time) <= DATE('" + dateFormat.format(offerRequest.getToCreateTime()) + "')";
		}
		
		sql = sql + " ORDER BY c.create_time DESC";

		RowMapper<OfferResponse> rm = new BeanPropertyRowMapper<>(OfferResponse.class);
		//System.out.println(sql);
		return query.query(sql, rm);
	}
}
