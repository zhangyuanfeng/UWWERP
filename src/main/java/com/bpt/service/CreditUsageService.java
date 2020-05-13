package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.finance.creditusage.CreditUsageResponse;
import com.constant.ItemConstants;

@Service
public class CreditUsageService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<CreditUsageResponse> findCreditUsageBySql() {
		RowMapper<CreditUsageResponse> rowMappernew = new BeanPropertyRowMapper<CreditUsageResponse>(
				CreditUsageResponse.class);
		String sql = "SELECT bc.account_no AS accountNo,cp.company_code AS bank,ti.name AS creditType,"
				 +" tc.name AS currencyName,t3.account AS totalAmount,ts.amount AS utilizedAmount,"
				 +" CASE WHEN t3.account > IF(ISNULL(ts.amount),0,ts.amount) THEN t3.account - IF(ISNULL(ts.amount),0,ts.amount) ELSE 0 END AS remainingAmout" 
				 +" FROM ("
				 +" select accId,typeId,cuurId, sum(amt) as account"
				 +" FROM"
				 +" ("
				 +" SELECT bcl.amount AS amt,bcl.bank_account_id AS accId,bcl.bank_credit_type_id AS typeId,"
				 +" bcl.currency_id AS cuurId FROM bank_credit_limit bcl" 
				 +" UNION" 
				 +" SELECT bcla.amount AS amt,"
				 +" bcla.bank_account_id AS accId,bcla.bank_credit_type_id AS typeId,bcla.currency_id AS cuurId" 
				 +" FROM bank_credit_limit_adjust bcla WHERE bcla.effective_end_time>=NOW() AND bcla.effective_start_time<=NOW()"
				 +" ) t4"
				 +" GROUP BY accId,typeId,cuurId) t3"  
				 +" LEFT JOIN bank_account bc ON t3.accId = bc.id"
				 +" LEFT JOIN company cp ON bc.bank = cp.id "
				 +" LEFT JOIN item ti ON ti.id = t3.typeId"
				 +" LEFT JOIN item tc ON tc.id = t3.cuurId" 
				 +" LEFT JOIN ("
				 +" select sum(lc_amount+ lc_amount*positive_tolerance/100) as amount,issue_bank_id,lc_currency_id,lc_type_id from letterofcredit"
				 +" where status_id in ("
				 + ItemConstants.ITEM_LC_Approved+","
				 + ItemConstants.ITEM_Bank_Issued +","
				 + ItemConstants.ITEM_LC_Submited +","
				 + ItemConstants.ITEM_LC_SENT+","
				 + ItemConstants.ITEM_LC_AMEND+","
				 + ItemConstants.ITEM_LC_AMEND_SUBMIT+","
				 + ItemConstants.ITEM_LC_AMEND_REJECT
				 + ") "
				 + "and imported = '"+ItemConstants.ITEM_LC_IMPORT_STR+"' "
				 +" group by issue_bank_id,lc_currency_id,lc_type_id"
				 	+" ) ts ON bc.bank = ts.issue_bank_id AND t3.cuurId = ts.lc_currency_id and typeId = ts.lc_type_id";

		return jdbcTemplate.query(sql, rowMappernew);
	}
}
