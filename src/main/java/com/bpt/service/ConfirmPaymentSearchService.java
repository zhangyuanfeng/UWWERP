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
		String sql = "SELECT cp.id as paymentId, cp.payment_ref AS paymentRef,com.company_code AS counterParty,"
				+ "it.`name` AS paymentTerm,cp.amount ,ic.`name` AS currency,ir.`name` AS paymentRole,"
				+ "ba.account_no AS accountNo,bc.company_code AS bank,ct.contract_id AS contractRef,"
				+ "cp.payment_date AS paymentDate,cp.create_time AS creatDate,CONCAT(us.lastname,us.firstname) AS creatBy"
				+ " FROM contract_payment cp" + " LEFT JOIN company com ON cp.counterparty = com.id"
				+ " LEFT JOIN item it ON cp.payment_term = it.id" + " LEFT JOIN item ic ON cp.currency = ic.id"
				+ " LEFT JOIN item ir ON cp.payment_role_id = ir.id"
				+ " LEFT JOIN bank_account ba ON cp.bank_account = ba.id"
				+ " LEFT JOIN company bc ON ba.company = bc.id" + " LEFT JOIN contract ct ON cp.contract_id = ct.id"
				+ " LEFT JOIN `user` us ON cp.create_by = us.id" + " WHERE cp.payment_status = 246";

		// 添加搜索条件
		if (confirmPaymentRequest.getPaymentRef() != null)
			sql += " and cp.payment_ref like '%" + confirmPaymentRequest.getPaymentRef() + "%' ";
		if (confirmPaymentRequest.getCounterParty() != null)
			sql += " and com.company_code like '%" + confirmPaymentRequest.getCounterParty().getCompanyCode() + "%' ";
		if (confirmPaymentRequest.getPaymentTerm() != null)
			sql += " and it.`name` like '%" + confirmPaymentRequest.getPaymentTerm().getName() + "%' ";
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
			sql += " and bc.company_code like '%" + confirmPaymentRequest.getBank().getCompanyCode() + "%' ";
		if (confirmPaymentRequest.getContractRef() != null)
			sql += " and ct.contract_id like '%" + confirmPaymentRequest.getContractRef().getContractId() + "%' ";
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
