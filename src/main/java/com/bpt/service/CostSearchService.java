package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.User;
import com.bpt.ui.view.physical.Contract.Cost.search.CostRequest;
import com.bpt.ui.view.physical.Contract.Cost.search.CostResponse;
import com.vaadin.server.VaadinSession;

@Service
public class CostSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<CostResponse> findCostBySql(CostRequest request) {
		RowMapper<CostResponse> rowMappernew = new BeanPropertyRowMapper<CostResponse>(CostResponse.class);
		String sql = "SELECT cc.id AS costId,cc.date AS applyDate,cc.unit_price AS price,"
				+ " cc.amount AS amount,si.id AS statusId,si.`name` AS statusName,"
				+ " ti.id AS costTypeId, ti.group_id as costTypeGroupId, ti.`name` AS costTypeName,pi.`name` AS paymentRoleName,r.resource_ref AS resourceRef,"
				+ " c.contract_id AS contractRef,ri.id AS costRoleId,ri.`name` AS costRoleName,"
				+ " cp.company_name AS counterCompanyCode,sp.company_name AS settlementCompanyCode,"
				+ " vs.`name` AS vesselName,concat(us.lastname, us.firstname) AS operationUserName,pt.`name` AS dischargePort"
				+ " FROM contract_cost AS cc" + " LEFT JOIN item AS si ON cc.cost_status = si.id"
				+ " LEFT JOIN item AS ti ON cc.cost_type = ti.id" + " LEFT JOIN item AS pi ON cc.payment_role = pi.id"
				+ " LEFT JOIN contractresource AS r ON cc.contractresource_id = r.id"
				+ " LEFT JOIN commodity m ON m.id = r.commodity_id"
				+ " LEFT JOIN commodity_group_item_mapping g ON g.item_id = m.group_id"
				+ " LEFT JOIN contract AS c ON c.id = cc.contract_id" + " LEFT JOIN item AS ri ON ri.id = c.role_id"
				+ " LEFT JOIN company AS cp ON cp.id = cc.counterparty_id"
				+ " LEFT JOIN company AS sp ON sp.id = c.ship_counterparty_id"
				+ " LEFT JOIN contract_shipment_event AS cse ON cse.contractresource_id = r.id AND cse.event_id = 170"
				+ " LEFT JOIN ship AS vs ON vs.id = cse.vessel_id"
				+ " LEFT JOIN `port` AS pt ON pt.id = r.discharging_port_id"
				+ " LEFT JOIN `user` AS us ON us.id = cc.create_by " + "WHERE 1 = 1";
		
		sql += " AND ( c.trader_id = '" + getCurrentUser().getId() + "' OR "
				+ getCurrentUser().getId() + " in (select um.user_id from user_memeber um WHERE "
				+ " um.team_id = 1 or um.team_id = 3 or um.team_id = c.profit_center_id or team_id = c.cost_center ) ) ";

		//
		sql += " AND c.profit_center_id = " + request.getCompanyTeamId();
		
		sql += " AND ( g.commodity_group_id IS NULL OR g.commodity_group_id = "+request.getCommodityGroupId()+")";
		
		// 添加搜索条件
		if (request.getResourceRef() != null)
			sql += " and r.resource_ref = '" + request.getResourceRef() + "'";
		if (request.getConractRef() != null)
			sql += " and c.contract_id = '" + request.getConractRef() + "'";
		if (request.getSettleParty() != null)
			sql += " and sp.id = " + request.getSettleParty().getId();
		if (request.getStatus() != null)
			sql += " and cc.cost_status = " + request.getStatus().getId();
		if (request.getOperationUser() != null)
			sql += " and concat(us.lastname, us.firstname) = '" + request.getOperationUser().getLastname()
					+ request.getOperationUser().getFirstname() + "'";
		if (request.getCostType() != null)
			sql += " and cc.cost_type = " + request.getCostType().getId();
		if (request.getApplyFromDate() != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			sql += " and cc.date >= '" + format.format(request.getApplyFromDate()) + "'";
		}
		if (request.getApplyToDate() != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			sql += " and cc.date <= '" + format.format(request.getApplyToDate()) + "'";
		}
		
		if (request.getVesselName() != null)
			sql += " and vs.name = '" + request.getVesselName().getName() + "'";
		
		if (request.getCostRole() != null)
			sql += " and c.role_id = " + request.getCostRole().getId();


		if (request.getInvoiceRef() != null)
			sql += " and cc.id in (SELECT DISTINCT(cid.cost_id) FROM contract_invoice as ci"
					+ " LEFT JOIN contract_invoice_detail as cid ON cid.invoice_id=ci.id WHERE ci.invoice_ref = '"
					+ request.getInvoiceRef() + "')";
		System.out.println(sql);
		return jdbcTemplate.query(sql, rowMappernew);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
