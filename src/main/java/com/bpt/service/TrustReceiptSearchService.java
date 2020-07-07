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
		String sql = " SELECT tr.id AS jobNo,lc.lc_reference AS lcRef,rr.resource_ref AS resourceRef, rr.team_name AS profitCenter, " +
				"st.`name` AS statusName,ba.account_no AS account,cp.company_code AS bankName, "+
				"tr.amount AS amount,cyit.`name` AS currency,tr.usage_date AS usageDate, "+
				"tr.expire_date AS expireDate,tr.settled_amt AS settledAmt, tr.settle_date AS settleDate FROM trust_receipt tr "+
				" LEFT JOIN letterofcredit lc ON tr.lc_id = lc.id "+
				" LEFT JOIN (select cid.invoice_id,ct.team_name,GROUP_CONCAT(cr.resource_ref SEPARATOR '/') AS resource_ref FROM "+
				 "contract_invoice_detail cid "+
				 "LEFT JOIN contract_cost cct ON cid.cost_id = cct.id "+
				 "LEFT JOIN contractresource cr ON cct.contractresource_id = cr.id "+
				 "LEFT JOIN contract c ON c.id = cr.contract_id LEFT JOIN company_team ct ON ct.id = c.profit_center_id  "+
				 "GROUP BY cid.invoice_id) AS rr ON tr.contract_invoice_id = rr.invoice_id "+
				"	LEFT JOIN item st ON tr.tr_status = st.id "+
				 "LEFT JOIN bank_account ba ON tr.account_id = ba.id LEFT JOIN company cp ON ba.bank = cp.id "+
				 "LEFT JOIN item cyit ON tr.currency_id = cyit.id WHERE 1 = 1";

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
