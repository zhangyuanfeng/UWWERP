package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.User;
import com.bpt.ui.view.physical.Contract.Invoice.search.InvoiceRequest;
import com.bpt.ui.view.physical.Contract.Invoice.search.InvoiceResponse;
import com.vaadin.server.VaadinSession;

@Service
public class InvoiceSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<InvoiceResponse> findInvoiceBySql(InvoiceRequest request) {
		SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");
		RowMapper<InvoiceResponse> rowMappernew = new BeanPropertyRowMapper<InvoiceResponse>(InvoiceResponse.class);

		String sql = "SELECT si.id as statusId, si.`name` as statusName, c.role_id as roleId,pi.`name` as paymentRole,"
				+ " ci.invoice_ref as invoiceRef, ci.id as invoiceId, ic.company_name as invoicePartyCode,"
				+ " ti.`name` as typeName, cp.company_name as counterPartyCode, c.contract_id as contractRef,"
				+ " GROUP_CONCAT(CASE WHEN c.role_id = 1 THEN r.resource_ref ELSE cr.resource_ref END SEPARATOR ' / ') as resourceRef,"
				+ " GROUP_CONCAT(cm.`name` SEPARATOR ' / ') as commodityName,"
				+ " GROUP_CONCAT(cc.quantity SEPARATOR ' / ') AS quantity, GROUP_CONCAT(cc.unit_price SEPARATOR ' / ') as price,"
				+ " ci.amount, ci.create_date as createDate,"
				+ " concat(cu.lastname,cu.firstname) as operationUserName, s.`name` as vesselName,"
				+ " CASE WHEN ps.settlementAmount IS NULL THEN 'Unsettle' "
				+ " WHEN ci.amount = ps.settlementAmount THEN 'Settled'	ELSE 'PartialSettled' END settlementStatus"
				+ " FROM contract_invoice as ci" + " LEFT JOIN item as si on si.id = ci.invoice_status_id"
				+ " LEFT JOIN item as ti on ti.id = ci.invoice_type_id"
				+ " LEFT JOIN company as ic on ic.id = ci.counterparty_id"
				+ " LEFT JOIN contract_invoice_detail as cid on cid.invoice_id = ci.id"
				+ " LEFT JOIN contract_cost cc on cc.id =cid.cost_id"
				+ " LEFT JOIN contractresource as r on r.id = cc.contractresource_id"
				+ " LEFT JOIN contractresource as cr on cr.id = r.counterparty_resource"
				+ " LEFT JOIN contract as c on c.id = r.contract_id"
				+ "	LEFT JOIN company as cp on cp.id = c.counterparty_id"
				+ " LEFT JOIN commodity cm on cm.id = r.commodity_id"
				+ "	LEFT JOIN `user` cu on cu.id = c.operation_user_id "
				+ " LEFT JOIN item as pi on pi.id = ci.payment_role"
				+ "	LEFT JOIN contract_shipment_event e on e.contractresource_id= r.id and e.event_id = 170"
				+ "	LEFT JOIN ship s on s.id = e.vessel_id"
				+ " LEFT JOIN (SELECT pd.contract_invoice_id, SUM(pd.amount) as settlementAmount "
				+ " FROM contract_payment p	LEFT JOIN contract_payment_detail pd ON pd.payment_id = p.id"
				+ " LEFT JOIN item s ON s.id = p.payment_status	WHERE s.`name` = 'Completed'"
				+ " GROUP BY pd.contract_invoice_id)ps on ps.contract_invoice_id = ci.id" + " where 1= 1 ";
		
		sql += " AND ( c.trader_id = '" + getCurrentUser().getId() + "' OR "
				+ getCurrentUser().getId() + " in (select um.user_id from user_memeber um WHERE "
				+ " um.team_id = 1 or um.team_id = 3 or um.team_id = c.profit_center_id or team_id = c.cost_center ) ) ";

		//团队
		sql += " AND c.profit_center_id = " + request.getCompanyTeamId();		
		
		// 根据参数来添加查询条件
		if (request.getRole() != null)
			sql += " and c.role_id = " + request.getRole().getId();
		if (request.getStatus() != null)
			sql += " and ci.invoice_status_id = " + request.getStatus().getId();
		if (request.getResourceRef() != null)
			sql += " and r.resource_ref like '%" + request.getResourceRef() + "%'";
		if (request.getContractRef() != null)
			sql += " and c.contract_id like '%" + request.getContractRef() + "%'";
		if (request.getInvoiceRef() != null)
			sql += " and ci.invoice_ref like '%" + request.getInvoiceRef() + "%'";
		if (request.getOperationUser() != null)
			sql += " and c.operation_user_id = " + request.getOperationUser().getId();
		if (request.getApplyDateFrom() != null)
			sql += " and ci.create_time >= '" + formater.format(request.getApplyDateFrom()) + "'";
		if (request.getApplyDateTo() != null)
			sql += " and ci.create_time <= '" + formater.format(request.getApplyDateTo()) + "'";
		if (request.getEffectiveDateFrom() != null)
			sql += " and ci.create_date >= '" + formater.format(request.getEffectiveDateFrom()) + "'";
		if (request.getEffectiveDateTo() != null)
			sql += " and ci.create_date <= '" + formater.format(request.getEffectiveDateTo()) + "'";

		if (request.getCounterParty() != null)
			sql += " and ic.id = " + request.getCounterParty().getId();
		sql += "  GROUP BY ci.id  order by ci.create_time desc";
		//System.out.println(sql);
		return jdbcTemplate.query(sql, rowMappernew);
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
