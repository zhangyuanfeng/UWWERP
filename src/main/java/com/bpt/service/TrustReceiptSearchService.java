package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.finance.tr.search.TrustReceiptRequest;
import com.bpt.ui.view.finance.tr.search.TrustReceiptResponse;

@Service
public class TrustReceiptSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<TrustReceiptResponse> findTRBySql(TrustReceiptRequest request) {
		RowMapper<TrustReceiptResponse> rowMappernew = new BeanPropertyRowMapper<TrustReceiptResponse>(
				TrustReceiptResponse.class);
		String sql = "SELECT tr.id AS jobNo,lc.lc_reference AS lcRef,rr.resource_ref AS resourceRef,"
				+ "st.`name` AS statusName,ba.account_no AS account,cp.company_code AS bankName,"
				+ "tr.amount AS amount,cyit.`name` AS currency,tr.usage_date AS usageDate,"
				+ "tr.expire_date AS expireDate,tr.settled_amt AS settledAmt, "
				+ "ci.invoice_ref As invRef "
				
				+ "FROM trust_receipt tr "
				+ " LEFT JOIN letterofcredit lc ON tr.lc_id = lc.id"
				
				+" LEFT JOIN (SELECT DISTINCT lrm.lc_id,cr.resource_ref AS resource_ref,cid.invoice_id FROM "
				+"		lc_resource_mapping lrm LEFT JOIN contractresource cr ON lrm.resource_id = cr.id "
				+"		join contract_cost cc on cc.contractresource_id = cr.id and cc.cost_type in (29,142,144) "
				+"		join contract_invoice_detail cid on cid.cost_id = cc.id) AS rr ON lc.id = rr.lc_id and tr.contract_invoice_id = rr.invoice_id"
						
				+ " LEFT JOIN contract_invoice ci on ci.id = tr.contract_invoice_id "
				+ " "
				+ " LEFT JOIN item st ON tr.tr_status = st.id"
				+ " LEFT JOIN bank_account ba ON tr.account_id = ba.id" + " LEFT JOIN company cp ON ba.bank = cp.id"
				+ " LEFT JOIN item cyit ON tr.currency_id = cyit.id" + " WHERE 1 = 1";

		// 添加搜索条件
		if (request.getJobNo() != null) {
			sql += " and tr.id =" + request.getJobNo();
		}
		if (request.getLcRef() != null) {
			sql += " and lc.lc_reference ='" + request.getLcRef() + "'";
		}
		if (request.getResourceRef() != null) {
			sql += " and cr.resource_ref ='" + request.getResourceRef() + "'";
		}
		if (request.getStatus() != null) {
			sql += " and tr.tr_status =" + request.getStatus().getId();
		}
		if (request.getAccount() != null) {
			sql += " and ba.account_no ='" + request.getAccount() + "'";
		}
		if (request.getBankName() != null) {
			sql += " and cp.company_code ='" + request.getBankName().getCompanyCode() + "'";
		}
		if (request.getCurrency() != null) {
			sql += " and cyit.`name` ='" + request.getCurrency().getName() + "'";
		}
		if (request.getUsageDate() != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			sql += " and tr.usage_date <='" + format.format(request.getUsageDate()) + "'";
		}
		if (request.getExpireDate() != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			sql += " and tr.expire_date <='" + format.format(request.getExpireDate()) + "'";
		}
		if (request.getInvRef() != null) {
			sql += " and ci.invoice_ref ='" + request.getInvRef() + "'";
		}
		

		return jdbcTemplate.query(sql, rowMappernew);
	}

}
