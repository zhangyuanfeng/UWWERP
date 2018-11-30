package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.finance.payment.search.MakePaymentRequest;
import com.bpt.ui.view.finance.payment.search.MakePaymentResponse;

@Service
public class MakePaymentSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<MakePaymentResponse> findMakePaymentBySql(MakePaymentRequest makePaymentRequest) {
		RowMapper<MakePaymentResponse> rowMappernew = new BeanPropertyRowMapper<MakePaymentResponse>(
				MakePaymentResponse.class);
		String sql = "SELECT cp.id AS paymentId, cp.payment_ref AS paymentRef,cpi.invoiceRef AS invoiceRef,cm.company_name AS counterParty,"
				+ "pt.`name` AS paymentTerm,cp.amount AS amount,cy.`name` AS currency,st.`name` AS paymentStatus,"
				+ "pr.`name` AS paymentRole,cp.payment_due_date AS paymentDueDate,cp.payment_date AS paymentDate,"
				+ "cp.create_time AS createDate,u.userid AS createBy,cp.detail AS detail FROM contract_payment cp "
				+ " LEFT JOIN company cm ON cp.counterparty = cm.id" + " LEFT JOIN item pt ON cp.payment_term = pt.id"
				+ " LEFT JOIN (SELECT cpd.payment_id,GROUP_CONCAT(ci.invoice_ref SEPARATOR '/') AS invoiceRef"
				+ " FROM contract_payment_detail cpd "
				+ " LEFT JOIN contract_invoice ci ON cpd.contract_invoice_id = ci.id GROUP BY cpd.payment_id)"
				+ " AS cpi ON cpi.payment_id = cp.id " + " LEFT JOIN item cy ON cp.currency = cy.id"
				+ " LEFT JOIN item st ON cp.payment_status = st.id" + " LEFT JOIN item pr ON cp.payment_role_id = pr.id"
				+ " LEFT JOIN `user` u ON cp.create_by = u.id"
				+ " WHERE 1=1 AND cp.payment_status = 37 AND cp.payment_role_id = 191";

		// 添加搜索条件
		if (makePaymentRequest.getPaymentRef() != null) {
			sql += " and cp.payment_ref ='" + makePaymentRequest.getPaymentRef() + "'";
		}
		if (makePaymentRequest.getInvoiceRef() != null) {
			sql += " and cpi.invoiceRef ='" + makePaymentRequest.getInvoiceRef() + "'";
		}
		if (makePaymentRequest.getCounterParty() != null) {
			sql += " and cm.company_name ='" + makePaymentRequest.getCounterParty().getCompanyCode() + "'";
		}
		if (makePaymentRequest.getPaymentTerm() != null) {
			sql += " and pt.`name` ='" + makePaymentRequest.getPaymentTerm().getName() + "'";
		}
		if (makePaymentRequest.getCurrency() != null) {
			sql += " and cy.`name` ='" + makePaymentRequest.getCurrency().getName() + "'";
		}
		if (makePaymentRequest.getPaymentStatus() != null) {
			sql += " and st.`name` ='" + makePaymentRequest.getPaymentStatus().getName() + "'";
		}
		if (makePaymentRequest.getPaymentRole() != null) {
			sql += " and pr.`name` ='" + makePaymentRequest.getPaymentRole().getName() + "'";
		}
		if (makePaymentRequest.getPaymentDueDate() != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-DD");
			sql += " and cp.payment_due_date ='" + sdf.format(makePaymentRequest.getPaymentDueDate()) + "'";
		}
		if (makePaymentRequest.getPaymentDate() != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-DD");
			sql += " and cp.payment_date ='" + sdf.format(makePaymentRequest.getPaymentDate()) + "'";
		}
		if (makePaymentRequest.getCreateDate() != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-DD");
			sql += " and cp.create_time ='" + sdf.format(makePaymentRequest.getCreateDate()) + "'";
		}
		if (makePaymentRequest.getDetail() != null) {
			sql += " and cp.detail ='" + makePaymentRequest.getDetail() + "'";
		}
		if (makePaymentRequest.getCreateBy() != null) {
			sql += " and u.userid like '%" + makePaymentRequest.getCreateBy().getUserid() + "%'";
		}
		
		sql +=" ORDER BY cp.create_time DESC";

		return jdbcTemplate.query(sql, rowMappernew);
	}

}
