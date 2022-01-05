package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.finance.LC.search.LCPendingUpdateRequest;
import com.bpt.ui.view.finance.LC.search.LCPendingUpdateResponse;

@Service
public class LCSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<LCPendingUpdateResponse> findLcPendingUpdateBysql(LCPendingUpdateRequest request) {
		RowMapper<LCPendingUpdateResponse> rowMappernew = new BeanPropertyRowMapper<LCPendingUpdateResponse>(
				LCPendingUpdateResponse.class);
		String sql = "SELECT lc.id AS lcId,lc.lc_reference AS lcRef,lcrm.resource_ref AS resourceRef, lcrm.ship vesselName, lc.lc_date AS lcDate,"
				+ " lc.create_time AS createTime, case when lc.imported = 'Import' then cp.company_code else cpa.company_code end as beneficiary, cpa.company_code AS applicant, "
				+ " lc.imported ,st.`name` AS statusName,st.id AS statusId,ib.company_code AS issuingBank,"
				+ " CONCAT(lc.positive_tolerance,'%') lcTol, ROUND(lc_amount*(100+lc.positive_tolerance)/100,2) lcMaxAmount,"
				+ " lc.lc_amount AS lcAmount,lc.settled_amt AS lcSettled,cy.`name` AS lcCurrency,"
				+ "ty.`name` AS lcType,lc.actual_lc_expiry_date AS expiryDate,us.userid  AS operator, ab.company_code AS advisingBank, lcrm.blQty FROM letterofcredit lc"
				+ " LEFT JOIN (SELECT lrm.lc_id,cr.ship,GROUP_CONCAT("
				+ "case ctr.role_id when 1 THEN cr.resource_ref  else cont.resource_ref END separator '/')  AS resource_ref ,SUM(bl.weight) blQty"
				+ " FROM lc_resource_mapping lrm " + " LEFT JOIN contractresource cr  ON lrm.resource_id = cr.id "
				+ "  LEFT JOIN contract ctr on ctr.id = cr.contract_id  "
				+ "  LEFT JOIN contractresource cont on cont.id=cr.counterparty_resource "
				+ "   LEFT JOIN bl_resource_mapping blm on blm.resource_id = cr.id  "
				+ "   LEFT JOIN ladingbill bl on bl.id = blm.bl_id "
				+ " GROUP BY lrm.lc_id) AS lcrm"
				+ " ON lc.id = lcrm.lc_id LEFT JOIN company cp ON lc.counterparty_id = cp.id "
				+ " LEFT JOIN company cpa ON lc.applicant = cpa.id " + " LEFT JOIN item st ON lc.status_id = st.id"
				+ " LEFT JOIN company ib ON lc.issue_bank_id = ib.id"
				+ " LEFT JOIN company ab ON lc.advising_bank = ab.id"
				+ " LEFT JOIN item cy ON lc.lc_currency_id = cy.id" + " LEFT JOIN item ty ON lc.lc_type_id = ty.id"
				+ " LEFT JOIN `user` us ON lc.create_by = us.id where 1=1";

		if (request.getLcRef() != null) {
			sql += " and lc.lc_reference = '" + request.getLcRef() + "'";
		}
		if (request.getResourceRef() != null) {
			sql += " and lcrm.resource_ref ='" + request.getResourceRef() + "'";
		}
		if (request.getLcDate() != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-DD");
			sql += " and lc.lc_date ='" + sdf.format(request.getLcDate()) + "'";
		}
		if (request.getBeneficiary() != null) {
			sql += " and cp.company_code ='" + request.getBeneficiary().getCompanyCode() + "'";
		}
		if (request.getStatus() != null) {
			sql += " and st.id =" + request.getStatus().getId();
		}
		if (request.getIssuingBank() != null) {
			sql += " and ib.company_code  ='" + request.getIssuingBank().getCompanyCode() + "'";
		}
		if (request.getImported() != null && !request.getImported().equals("")) {
			sql += " AND lc.imported = '" + request.getImported() + "'";
		}

		return jdbcTemplate.query(sql, rowMappernew);
	}


}
