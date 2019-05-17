package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.User;
import com.bpt.ui.view.physical.Contract.Payment.search.PaymentRequest;
import com.bpt.ui.view.physical.Contract.Payment.search.PaymentResponse;
import com.bpt.ui.view.physical.Contract.Payment.search.ResourceResponse;
import com.vaadin.server.VaadinSession;

@Service
public class PaymentSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public List<PaymentResponse> findPaymentBySql(PaymentRequest request) {
		RowMapper<PaymentResponse> rowMappernew = new BeanPropertyRowMapper<PaymentResponse>(PaymentResponse.class);
		String sql = "SELECT " +
				"	p.id AS paymentId, " +
				"	p.payment_ref AS paymentRef, " +
				"	si.id AS statusId, " +
				"	si.`name` AS statusName, " +
				"	cc.resourceRef, " +
				"	cc.contractRef, " +
				"	ri.`name` AS roleName, " +
				"	cp.company_name AS counterCompanyCode, " +
				"	sp.company_name AS settlementCompanyCode, " +
				"	pi.`name` AS paymentTermsName, " +
				"	fpi.`name` AS finacePaymentTermsName, " +
				"	p.amount AS amount, " +
				"	(pd.recorded - p.amount) AS bankCharge, " +
				"	concat(ru.lastname, ru.firstname) AS operationUserName, " +
				"	concat(cu.lastname, cu.firstname) AS inputUserName, " +
				"	ba.account_no AS account, " +
				"	b.company_name AS bankCompanyCode, " +
				"	p.payment_date AS paymentDate, " +
				"	p.update_time AS updateTime, " +
				"	p.create_time AS inputDate, " +
				"	p.payment_due_date AS paymentDueDate, " +
				"	p.payment_role_id AS paymentRoleId, " +
				"	CASE " +
				"WHEN mt.fileCount > 0 THEN " +
				"	'Y' " +
				"ELSE " +
				"	'' " +
				"END AS MT " +
				"FROM " +
				"	contract_payment AS p " +
				"LEFT JOIN item AS si ON si.id = p.payment_status " +
				"LEFT JOIN item AS pi ON pi.id = p.payment_term " +
				"LEFT JOIN item AS fpi ON fpi.id = p.finace_payment_term " +
				"LEFT JOIN company AS cp ON cp.id = p.counterparty " +
				"LEFT JOIN bank_account ba ON ba.id = p.bank_account " +
				"LEFT JOIN company b ON b.id = ba.bank " +
				"LEFT JOIN USER AS ru ON ru.id = p.request_user " +
				"LEFT JOIN USER AS cu ON cu.id = p.create_by " +
				"LEFT JOIN (	 " +
				"SELECT  " +
				"payment_id, ROUND(SUM(cpd.amount* CASE WHEN ci.payment_role = 191 THEN -1 ELSE 1 END ),2) as recorded  " +
				"FROM contract_payment_detail cpd " +
				"LEFT JOIN contract_invoice ci ON cpd.contract_invoice_id = ci.id " +
				"GROUP BY payment_id  " +
				")pd ON pd.payment_id = p.id " +
				"LEFT JOIN ( " +
				"	SELECT	 " +
				"		cp.id, " +
				"		c.id AS contract_id, " +
				"		c.contract_id AS contractRef, " +
				"		GROUP_CONCAT( " +
				"			CASE " +
				"			WHEN cr.resource_ref IS NULL THEN " +
				"				r.resource_ref " +
				"			ELSE " +
				"				cr.resource_ref " +
				"			END SEPARATOR ' / ' " +
				"		) AS resourceRef " +
				"	FROM " +
				"		contract_payment cp " +
				"	LEFT JOIN contract_payment_detail cpd ON cpd.payment_id = cp.id " +
				"	LEFT JOIN contract_invoice ci ON ci.id = cpd.contract_invoice_id " +
				"	LEFT JOIN contract_invoice_detail cid ON cid.invoice_id = ci.id " +
				"	LEFT JOIN contract_cost cc ON cc.id = cid.cost_id " +
				"	LEFT JOIN contractresource r ON r.id = cc.contractresource_id " +
				"	LEFT JOIN contractresource cr ON cr.id = r.counterparty_resource " +
				"	LEFT JOIN contract c ON c.id = CASE " +
				"	WHEN r.contract_id IS NOT NULL THEN r.contract_id " +
				"	WHEN cp.contract_id IS NOT NULL THEN cp.contract_id " +
				"	ELSE cc.contract_id " +
				"	END " +
				"	GROUP BY " +
				"		cp.id " +
				") cc ON cc.id = p.id " +
				"LEFT JOIN contract AS c ON c.id = cc.contract_id " +
				"LEFT JOIN item AS ri ON ri.id = c.role_id " +
				"LEFT JOIN company AS sp ON sp.id = c.ship_counterparty_id " +
				"LEFT JOIN ( " +
				"	SELECT " +
				"		COUNT(p.id) AS fileCount, " +
				"		p.id " +
				"	FROM " +
				"		contract_payment p " +
				"	LEFT JOIN contract_event_file f ON p.id = f.event_link_id " +
				"	AND f.event_link_type = 'Payment' " +
				"	LEFT JOIN item ti ON f.attachment_type = ti.id " +
				"	WHERE " +
				"		ti.`name` = 'MT' " +
				"	GROUP BY " +
				"		p.id " +
				") mt ON p.id = mt.id " +
				"WHERE 	1 = 1";

		// 团队
		if(request.getCompanyTeamId()!=null)
			sql += " AND c.profit_center_id = " + request.getCompanyTeamId() + " ";

		// 添加条件
		if (request.getResourceRef() != null && !request.getResourceRef().isEmpty())
			sql += " and cc.resourceRef like '%" + request.getResourceRef() + "%'";

		if (request.getConractRef() != null && !request.getConractRef().isEmpty())
			sql += " and cc.contractRef like '%" + request.getConractRef() + "%'";

		if (request.getSettleParty() != null)
			sql += " and sp.id = " + request.getSettleParty().getId();

		if (request.getOperationUser() != null)
			sql += " and ru.id = " + request.getOperationUser().getId();

		if (request.getInputUser() != null)
			sql += " and cu.id = " + request.getInputUser().getId();

		if (request.getStatus() != null)
			sql += " and p.payment_status = " + request.getStatus().getId();

		if (request.getPaymentRole() != null)
			sql += " and p.payment_role_id = " + request.getPaymentRole().getId();

		if (request.getReceivingDate() != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			sql += " and p.payment_date = '" + format.format(request.getReceivingDate()) + "'";
		}

		sql += " ORDER BY p.create_time DESC";

		//System.out.println(sql);
		return jdbcTemplate.query(sql, rowMappernew);
	}

	public List<ResourceResponse> findResourceBySql(Integer paymentId) {
		RowMapper<ResourceResponse> rowMappernew = new BeanPropertyRowMapper<ResourceResponse>(ResourceResponse.class);
		String sql = "select c.contract_id contractRef, cr.resource_ref resourceRef from contract_payment cp "
				+ "left join contract_payment_detail cpd on cpd.payment_id = cp.id "
				+ "left join contract_invoice ci on ci.id = cpd.contract_invoice_id "
				+ "left join contract_invoice_detail cid on cid.invoice_id = ci.id "
				+ "left join contract_cost cc on cc.id = cid.cost_id "
				+ "left join contractresource cr on cr.id = cc.contractresource_id "
				+ "left join contract c on case when cr.contract_id is NULL then c.id = cp.contract_id else c.id = cr.contract_id end "
				+ "where cpd.payment_id = " + paymentId;

		return jdbcTemplate.query(sql, rowMappernew);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
