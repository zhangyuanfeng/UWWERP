package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.physical.Contract.Payment.search.PaymentRequest;
import com.bpt.ui.view.physical.Contract.Payment.search.PaymentResponse;
import com.bpt.ui.view.physical.Contract.Payment.search.ResourceResponse;

@Service
public class PaymentSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<PaymentResponse> findPaymentBySql(PaymentRequest request) {
		RowMapper<PaymentResponse> rowMappernew = new BeanPropertyRowMapper<PaymentResponse>(PaymentResponse.class);
		String sql = "SELECT DISTINCT p.id as paymentId, p.payment_ref as paymentRef, si.id as statusId, "
				+ " si.`name` as statusName, '' as resourceRef, '' as contractRef,"
				+ " ri.`name` as roleName,cp.company_code as counterCompanyCode,"
				+ " sp.company_code as settlementCompanyCode,	pi.`name` as paymentTermsName,"
				+ " p.amount as amount,concat(ru.lastname,ru.firstname) as operationUserName,"
				+ " concat(cu.lastname,cu.firstname) as inputUserName,ba.account_no as account,b.company_code as bankCompanyCode,"

				+ " p.payment_date as paymentDate,p.update_time as inputDate, p.payment_due_date as paymentDueDate, p.payment_role_id as paymentRoleId"
				+ "	FROM contract_payment as p "
				+ " LEFT JOIN item as si on si.id = p.payment_status"
				+ "	LEFT JOIN item as pi on pi.id = p.payment_term";
		
				if (request.getResourceRef() != null) {
					sql += " LEFT JOIN ("
							+ "select distinct cpd.payment_id payment_id "
							+ "from contract_payment_detail cpd "
							+ "left join contract_invoice ci on ci.id = cpd.contract_invoice_id "
							+ "left join contract_invoice_detail cid on cid.invoice_id = ci.id "
							+ "left join contract_cost cc on cc.id = cid.cost_id "
							+ "left join contractresource cr on cr.id = cc.contractresource_id "
							+ "where cr.resource_ref like '%" + request.getResourceRef() + "%'"
							+ ") pd on pd.payment_id = p.id";
				}
				if (request.getConractRef() != null) {
					sql += " LEFT JOIN ("
							+ "select distinct cp.id payment_id "
							+ "from contract_payment cp "
							+ "left join contract_payment_detail cpd on cpd.payment_id = cp.id "
							+ "left join contract_invoice ci on ci.id = cpd.contract_invoice_id "
							+ "left join contract_invoice_detail cid on cid.invoice_id = ci.id "
							+ "left join contract_cost cc on cc.id = cid.cost_id "
							+ "left join contractresource cr on cr.id = cc.contractresource_id "
							+ "left join contract as c on CASE when cr.contract_id is NULL then c.id = cp.contract_id else c.id = cr.contract_id end "
							+ "where c.contract_id like '%" + request.getConractRef() + "%'"
							+ ") pd on pd.payment_id = p.id";
				}
				
				sql += " LEFT JOIN contract as c on c.id = p.contract_id"

				+ "	LEFT JOIN item as ri on ri.id = c.role_id"
				+ "	LEFT JOIN company as cp on cp.id = c.counterparty_id"
				+ "	LEFT JOIN company as sp on sp.id = c.ship_counterparty_id"
				+ "	LEFT JOIN bank_account ba on ba.id = p.bank_account"
				+ "	LEFT JOIN company b on b.id = ba.bank"
				+ "	LEFT JOIN user as ru on ru.id = p.request_user"
				+ "	LEFT JOIN user as cu on cu.id = p.create_by where 1=1";
		// 添加条件
		if (request.getResourceRef() != null || request.getConractRef() != null) {
			sql += " and pd.payment_id is not null";
		}
		if (request.getSettleParty() != null)
			sql += " and sp.id = " + request.getSettleParty().getId();
		if (request.getOperationUser() != null)
			sql += " and ru.id = " + request.getOperationUser().getId();
		if (request.getInputUser() != null)
			sql += " and cu.id = " + request.getInputUser().getId();
		if (request.getStatus() != null)
			sql += " and p.payment_status = " + request.getStatus().getId();
		if (request.getPaymentRole() != null)
			sql += " and p.payment_role_id = " + request.getPaymentRole().getId();
		if (request.getReceivingDate() != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			sql += " and p.payment_date = '" + format.format(request.getReceivingDate()) + "'";
		}

		return jdbcTemplate.query(sql, rowMappernew);
	}
	
	public List<ResourceResponse> findResourceBySql(Integer paymentId) {
		RowMapper<ResourceResponse> rowMappernew = new BeanPropertyRowMapper<ResourceResponse>(ResourceResponse.class);
		String sql = "select c.contract_id contractRef, cr.resource_ref resourceRef "
				+ "from contract_payment cp "
				+ "left join contract_payment_detail cpd on cpd.payment_id = cp.id "
				+ "left join contract_invoice ci on ci.id = cpd.contract_invoice_id "
				+ "left join contract_invoice_detail cid on cid.invoice_id = ci.id "
				+ "left join contract_cost cc on cc.id = cid.cost_id "
				+ "left join contractresource cr on cr.id = cc.contractresource_id "
				+ "left join contract c on case when cr.contract_id is NULL then c.id = cp.contract_id else c.id = cr.contract_id end "
				+ "where cpd.payment_id = " + paymentId;

		return jdbcTemplate.query(sql, rowMappernew);
	}
}
