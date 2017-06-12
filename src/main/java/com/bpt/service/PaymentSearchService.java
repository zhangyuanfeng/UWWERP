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

@Service
public class PaymentSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<PaymentResponse> findPaymentBySql(PaymentRequest request) {
		RowMapper<PaymentResponse> rowMappernew = new BeanPropertyRowMapper<PaymentResponse>(PaymentResponse.class);
		String sql = "SELECT DISTINCT p.id as paymentId, p.payment_ref as paymentRef, si.id as statusId, "
				+ " si.`name` as statusName, r.resource_ref as resourceRef,c.contract_id as contractRef,"
				+ " ri.`name` as roleName,cp.company_code as counterCompanyCode,"
				+ " sp.company_code as settlementCompanyCode,	pi.`name` as paymentTermsName,"
				+ " p.amount as amount,concat(ru.lastname,ru.firstname) as operationUserName,"
				+ " concat(cu.lastname,cu.firstname) as inputUserName,ba.account_no as account,b.company_code as bankCompanyCode,"
				+ " p.payment_date as paymentDate,p.create_time as inputDate, p.payment_due_date as paymentDueDate, p.payment_role_id as paymentRoleId"
				+ "	FROM contract_payment as p " + " LEFT JOIN item as si on si.id = p.payment_status"
				+ "	LEFT JOIN item as pi on pi.id = p.payment_term"
				+ "	LEFT JOIN contract_payment_detail as pd on pd.payment_id = p.id"
				+ "	LEFT JOIN contract_invoice as i on i.id = pd.contract_invoice_id"
				+ "	LEFT JOIN contract_invoice_detail as d on d.invoice_id = i.id"
				+ "	LEFT JOIN contract_cost as co on co.id = d.cost_id"
				+ "	LEFT JOIN contractresource as r on r.id = co.contractresource_id"
				+ "	LEFT JOIN contract as c on CASE when r.contract_id is NULL then c.id = p.contract_id else c.id = r.contract_id end"
				+ "	LEFT JOIN item as ri on ri.id = c.role_id"
				+ "	LEFT JOIN company as cp on cp.id = c.counterparty_id"
				+ "	LEFT JOIN company as sp on sp.id = c.ship_counterparty_id"
				+ "	LEFT JOIN bank_account ba on ba.id = p.bank_account" + "	LEFT JOIN company b on b.id = ba.bank"
				+ "	LEFT JOIN user as ru on ru.id = p.request_user"
				+ "	LEFT JOIN user as cu on cu.id = p.create_by where 1=1";
		// 添加条件
		if (request.getConractRef() != null)
			sql += " and c.contract_id = '" + request.getConractRef() + "'";
		if (request.getResourceRef() != null)
			sql += " and r.resource_ref = '" + request.getResourceRef() + "'";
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
}
