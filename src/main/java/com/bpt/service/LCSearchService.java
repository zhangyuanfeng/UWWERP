package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.User;
import com.bpt.ui.view.finance.LC.search.LCPendingUpdateRequest;
import com.bpt.ui.view.finance.LC.search.LCPendingUpdateResponse;
import com.vaadin.server.VaadinSession;

@Service
public class LCSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<LCPendingUpdateResponse> findLcPendingUpdateBysql(LCPendingUpdateRequest request) {
		RowMapper<LCPendingUpdateResponse> rowMappernew = new BeanPropertyRowMapper<LCPendingUpdateResponse>(
				LCPendingUpdateResponse.class);
		String sql = "SELECT lc.id AS lcId,lc.lc_reference AS lcRef,lcrm.resource_ref AS resourceRef,lc.lc_date AS lcDate,cp.company_code AS beneficiary, cpa.company_code AS applicant, "
				+ "lc.imported ,st.`name` AS statusName,st.id AS statusId,ib.company_code AS issuingBank,lc.lc_amount AS lcAmount,lc.settled_amt AS lcSettled,cy.`name` AS lcCurrency,"
				+ "ty.`name` AS lcType,lc.expiry_date AS expiryDate,us.userid  AS operator FROM letterofcredit lc"
				+ " LEFT JOIN (SELECT lrm.lc_id,GROUP_CONCAT("
				+ "case ctr.role_id when 1 THEN cr.resource_ref  else cont.resource_ref END separator '/')  AS resource_ref"
				+ " FROM lc_resource_mapping lrm " + " LEFT JOIN contractresource cr  ON lrm.resource_id = cr.id "
				+ "  LEFT JOIN contract ctr on ctr.id = cr.contract_id  "
				+ "  LEFT JOIN contractresource cont on cont.id=cr.counterparty_resource "
				+ " GROUP BY lrm.lc_id) AS lcrm"
				+ " ON lc.id = lcrm.lc_id LEFT JOIN company cp ON lc.counterparty_id = cp.id "
				+ " LEFT JOIN company cpa ON lc.applicant = cpa.id "
				+ " LEFT JOIN item st ON lc.status_id = st.id" + " LEFT JOIN company ib ON lc.issue_bank_id = ib.id"
				+ " LEFT JOIN item cy ON lc.lc_currency_id = cy.id" + " LEFT JOIN item ty ON lc.lc_type_id = ty.id"
				+ " LEFT JOIN `user` us ON lc.create_by = us.id where 1=1";
		
		sql += " AND ( ctr.id is null OR ctr.trader_id = '" + getCurrentUser().getId() + "' OR "
				+ getCurrentUser().getId() + " in (select um.user_id from user_memeber um WHERE "
				+ " um.team_id = 1 or um.team_id = 3 or um.team_id = ctr.profit_center_id or team_id = ctr.cost_center ) ) ";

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

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
