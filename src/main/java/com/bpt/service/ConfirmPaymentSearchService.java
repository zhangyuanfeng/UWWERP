package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import com.bpt.ui.view.physical.Contract.confirmpayment.search.ConfirmPaymentRequest;
import com.bpt.ui.view.physical.Contract.confirmpayment.search.ConfirmPaymentResponse;
import com.constant.ItemEnum;

import java.text.SimpleDateFormat;

@Service
public class ConfirmPaymentSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<ConfirmPaymentResponse> findContractPaymentBySql(ConfirmPaymentRequest confirmPaymentRequest) {
		RowMapper<ConfirmPaymentResponse> rowMappernew = new BeanPropertyRowMapper<ConfirmPaymentResponse>(
				ConfirmPaymentResponse.class);
		String sql = "SELECT cp.id AS paymentId,cp.payment_ref AS paymentRef,cpy.company_name AS counterParty,"
					+ "it.`name` AS paymentTerm,cpi.invoiceType AS invoiceType,cp.amount,ic.`name` AS currency,"
					+ "ir.`name` AS paymentRole,bcp.company_code AS bank,ba.account_no AS accountNo,"
					+ "rr.resourceRef AS resourceRef,cp.payment_date AS paymentDate,cp.create_time AS creatDate,"
					+ "CONCAT(us.lastname, us.firstname) AS creatBy, cp.payment_party as paymentParty ,ct.contract_id AS contractNo, lc.lc_reference AS lcRef"
					+ " FROM contract_payment cp"
					+ " LEFT JOIN ("
					+ "SELECT cpm.payment_id,GROUP_CONCAT(ci.invoice_ref SEPARATOR '/') AS invoiceRef,"
					+ "GROUP_CONCAT(ie.`name` SEPARATOR '/') AS invoiceType "
					+ " FROM contract_payment_detail cpm "
					+ " LEFT JOIN contract_invoice AS ci ON cpm.contract_invoice_id = ci.id"
					+ " LEFT JOIN item ie ON ie.id = ci.invoice_type_id GROUP BY cpm.payment_id) AS cpi ON cp.id = cpi.payment_id"
					+ " LEFT JOIN company AS cpy ON cp.counterparty = cpy.id"
					+ " LEFT JOIN item it ON cp.payment_term = it.id"
					+ " LEFT JOIN letterofcredit lc ON cp.lc = lc.id"
					+ " LEFT JOIN item ic ON cp.currency = ic.id"
					+ " LEFT JOIN item ir ON cp.payment_role_id = ir.id"
					+ " LEFT JOIN bank_account ba ON cp.bank_account = ba.id"
					+ " LEFT JOIN company bcp ON ba.bank = bcp.id"
					+ " LEFT JOIN contract ct ON cp.contract_id = ct.id"
					+ " LEFT JOIN (SELECT r.contract_id,group_concat(r.resource_ref SEPARATOR '/') AS resourceRef"
					+ " FROM contractresource AS r GROUP BY r.contract_id) AS rr ON rr.contract_id = ct.id"
					+ " LEFT JOIN `user` us ON cp.create_by = us.id"
					+ " WHERE cp.payment_status = " + ItemEnum.getInstance().PAYMENT_STATUS_RECEIVED.getId();

		// 添加搜索条件
		if (confirmPaymentRequest.getPaymentRef() != null)
			sql += " and cp.payment_ref like '%" + confirmPaymentRequest.getPaymentRef() + "%' ";
		if (confirmPaymentRequest.getCounterParty() != null)
			sql += " and cpi.counterParty like '%" + confirmPaymentRequest.getCounterParty().getCompanyCode() + "%' ";
		if (confirmPaymentRequest.getPaymentTerm() != null)
			sql += " and it.`name` like '%" + confirmPaymentRequest.getPaymentTerm().getName() + "%' ";
		if (confirmPaymentRequest.getInvoiceType() != null )
			sql += " and cpi.invoiceType like '%" + confirmPaymentRequest.getInvoiceType().getName() +"%' ";
		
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
			sql += " and rr.resourceRef like '%" + confirmPaymentRequest.getResourceRef().getResourceRef() + "%' ";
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
		
		sql += " order By cp.payment_date desc";
		System.out.println(sql);
		return jdbcTemplate.query(sql, rowMappernew);
	}

}
