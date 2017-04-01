package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.finance.creditusage.CreditUsageResponse;

@Service
public class CreditUsageService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<CreditUsageResponse> findCreditUsageBySql() {
		RowMapper<CreditUsageResponse> rowMappernew = new BeanPropertyRowMapper<CreditUsageResponse>(
				CreditUsageResponse.class);
		String sql = "SELECT bc.account_no AS accountNo,cp.company_code AS bank,ti.name AS creditType,"
				+ " tc.name AS currencyName,sum(t3.account) AS totalAmount,ts.amount AS utilizedAmount "
				+ " FROM ("
				+ " (SELECT bcl.amount AS account,bcl.bank_account_id AS accId,bcl.bank_credit_type_id AS typeId,"
				+ " bcl.currency_id AS cuurId FROM bank_credit_limit bcl) UNION (SELECT bcla.amount AS account,"
				+ " bcla.bank_account_id AS accId,bcla.bank_credit_type_id AS typeId,bcla.currency_id AS cuurId "
				+ " FROM bank_credit_limit_adjust bcla WHERE bcla.effective_end_time>=NOW() AND bcla.effective_start_time<=NOW())) t3 " 
				+ " LEFT JOIN bank_account bc ON t3.accId = bc.id"
				+ " LEFT JOIN company cp ON bc.bank = cp.id" 
				+ " LEFT JOIN item ti ON ti.id = t3.typeId"
				+ " LEFT JOIN item tc ON tc.id = t3.cuurId" 
				+ " LEFT JOIN ("
				+ " SELECT SUM(tr.amount) AS amount,tr.account_id,tr.bank_credit_type_id,tr.currency_id"
				+ " FROM trust_receipt tr WHERE tr.tr_status = 165 GROUP BY tr.account_id,tr.bank_credit_type_id,tr.currency_id"
				+ " ) ts ON t3.accId = ts.account_id AND t3.typeId = ts.bank_credit_type_id AND t3.cuurId = ts.currency_id"
				+ " GROUP BY accId,typeId,cuurId";

		return jdbcTemplate.query(sql, rowMappernew);
	}

}
