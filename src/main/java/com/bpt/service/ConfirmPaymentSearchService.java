package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import com.bpt.ui.view.physical.Contract.confirmpayment.search.ConfirmPaymentRequest;
import com.bpt.ui.view.physical.Contract.confirmpayment.search.ConfirmPaymentResponse;
import java.text.SimpleDateFormat;

@Service
public class ConfirmPaymentSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<ConfirmPaymentResponse> findContractPaymentBySql(ConfirmPaymentRequest confirmPaymentRequest) {
		RowMapper<ConfirmPaymentResponse> rowMappernew = new BeanPropertyRowMapper<ConfirmPaymentResponse>(
				ConfirmPaymentResponse.class);
		String sql = "SELECT cp.id AS paymentId,cp.payment_ref AS paymentRef,cpy.company_code AS counterParty,"
					+ "it.`name` AS paymentTerm,ie.`name` AS invoiceType,cp.amount,ic.`name` AS currency,"
					+ "ir.`name` AS paymentRole,bcp.company_code AS bank,ba.account_no AS accountNo,cr.resource_ref AS resourceRef,"
					+ "cp.payment_date AS paymentDate,cp.create_time AS creatDate,CONCAT(us.lastname, us.firstname) AS creatBy"
					+ " FROM contract_payment cp "
					+ " LEFT JOIN contract_payment_detail cpd ON cp.id= cpd.payment_id"
					+ " LEFT JOIN contract_invoice ci ON ci.id = cpd.contract_invoice_id "
					+ " LEFT JOIN company cpy ON ci.counterparty_id = cpy.id"
					+ " LEFT JOIN item it ON cp.payment_term = it.id"
					+ " LEFT JOIN item ie ON ie.id = ci.invoice_type_id"
					+ " LEFT JOIN item ic ON cp.currency = ic.id"
					+ " LEFT JOIN item ir ON cp.payment_role_id = ir.id"
					+ " LEFT JOIN bank_account ba ON cp.bank_account = ba.id"
					+ " LEFT JOIN company bcp ON ba.bank = bcp.id"
					+ " LEFT JOIN contract ct ON cp.contract_id = ct.id"
					+ " LEFT JOIN contractresource cr ON ct.id = cr.contract_id"
					+ " LEFT JOIN `user` us ON cp.create_by = us.id"
					+ " WHERE cp.payment_status = 246 ";
		
		

		// 添加搜索条件
		if (confirmPaymentRequest.getPaymentRef() != null)
			sql += " and cp.payment_ref like '%" + confirmPaymentRequest.getPaymentRef() + "%' ";
		if (confirmPaymentRequest.getCounterParty() != null)
			sql += " and cpy.company_code like '%" + confirmPaymentRequest.getCounterParty().getCompanyCode() + "%' ";
		if (confirmPaymentRequest.getPaymentTerm() != null)
			sql += " and it.`name` like '%" + confirmPaymentRequest.getPaymentTerm().getName() + "%' ";
		if (confirmPaymentRequest.getInvoiceType() != null )
			sql += " and ie.`name` like '%" + confirmPaymentRequest.getInvoiceType().getName() +"%' ";
		
		/*
		 * if (confirmPaymentRequest.getAmount() != null) sql +=
		 * " and cp.amount = " + confirmPaymentRequest.getAmount() + " ";
		 */
		if (confirmPaymentRequest.getCurrency() != null)
			sql += " and ic.`name` like '%" + confirmPaymentRequest.getCurrency().getName() + "%' ";
		if (confirmPaymentRequest.getPaymentRole() != null)
			sql += " and ir.`name` like '%" + confirmPaymentRequest.getPaymentRole().getName() + "%' ";
		if (confirmPaymentRequest.getAccountNo() != null)
			sql += " and ba.account_no like '%" + confirmPaymentRequest.getAccountNo().getAccountNo() + "%' ";
		if (confirmPaymentRequest.getBank() != null)
			sql += " and bcp.company_code like '%" + confirmPaymentRequest.getBank().getCompanyCode() + "%' ";
		if (confirmPaymentRequest.getResourceRef() != null)
			sql += " and cr.resource_ref like '%" + confirmPaymentRequest.getResourceRef().getResourceRef() + "%' ";
		if (confirmPaymentRequest.getPaymentDate() != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-DD");
			sql += " and cp.payment_date = '" + format.format(confirmPaymentRequest.getPaymentDate()) + "' ";
		}
		if (confirmPaymentRequest.getCreatDate() != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-DD");
			sql += " and cp.create_time = '" + format.format(confirmPaymentRequest.getCreatDate()) + "' ";
		}
		if (confirmPaymentRequest.getCreatBy() != null)
			sql += " and CONCAT(us.lastname,us.firstname) like '%" + confirmPaymentRequest.getCreatBy().getLastname()
					+ confirmPaymentRequest.getCreatBy().getFirstname() + "%'";
		
		return jdbcTemplate.query(sql, rowMappernew);
	}

}
