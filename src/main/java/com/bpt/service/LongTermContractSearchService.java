package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.physical.longTermContract.search.LongTermContractRequest;
import com.bpt.ui.view.physical.longTermContract.search.LongTermContractResponse;
import com.bpt.util.StringUtils;

@Service
public class LongTermContractSearchService {
	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	private static final Logger logger = LoggerFactory.getLogger(LongTermContractSearchService.class);
	
	private SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

	public List<LongTermContractResponse> findLongTermContractBySql(LongTermContractRequest request) {
		RowMapper<LongTermContractResponse> rowMappernew = new BeanPropertyRowMapper<LongTermContractResponse>(LongTermContractResponse.class);
		String sql = "SELECT ltc.id longTermContractId, ltc.lt_contract_ref ltContractRef, "
				+ "ib.team_name intBu, s.company_name counterparty, cs.status_name statusName, "
				+ "t.userid traderUser, o.userid operatorUser, b.company_code brokerCompany, "
				+ "ltc.contract_create_date contractCreateDate,  ltc.contract_date contractDate, "
				+ "ltc.contract_expired_date contractExpiredDate, ltc.quantity quantity, q.name quantityUnit, "
				+ "r.company_code regardAsCompany, ltc.counterparty_ref counterpartyRef, ltc. additional_remarks additionalRemarks "
				+ "FROM long_term_contract ltc " 
				+ "LEFT JOIN company_team ib ON ltc.int_bu = ib.id "
				+ "LEFT JOIN company cp ON ltc.counterparty = cp.id " 
				+ "LEFT JOIN contract_status cs ON ltc.status_id = cs.id "
				+ "LEFT JOIN user t ON ltc.trader_id = t.id "
				+ "LEFT JOIN user o ON ltc.operator_id = o.id " 
				+ "LEFT JOIN company b ON ltc.broker_id = b.id "
				+ "LEFT JOIN item q ON ltc.quantity_unit = q.id "
				+ "LEFT JOIN company r ON ltc.regard_as_id = r.id "
				+ "LEFT JOIN company s ON ltc.counterparty = s.id "
				+ "LEFT JOIN (SELECT r.long_term_contract_id, g.commodity_group_id FROM long_term_contract_commodity r "
				+ "LEFT JOIN commodity m ON m.id = r.commodity_id LEFT JOIN commodity_group_item_mapping g ON g.item_id= m.group_id " 
				+ "GROUP BY r.long_term_contract_id)cr ON cr.long_term_contract_id = ltc.id "
				+ "WHERE 1 = 1 ";

		//团队、品种
		sql += " AND ltc.int_bu = " + request.getCompanyTeamId();
		
		sql += " AND ( cr.commodity_group_id IS NULL OR  cr.commodity_group_id = " + request.getCommodityGroupId() + ") ";
		
		// 添加搜索条件
		if (!StringUtils.isTrimEmpty(request.getLtContractRef()))
			sql += "and ltc.lt_contract_ref = '%" + StringUtils.trimSpaces(request.getLtContractRef()) + "%' ";
		if (request.getIntBu() != null)
			sql += "and ltc.int_bu = " + request.getIntBu().getId() + " ";
		if (request.getCounterparty() != null)
			sql += "and ltc.counterparty = " + request.getCounterparty().getId() + " ";
		if (request.getStatus() != null)
			sql += "and ltc.status_id = " + request.getStatus().getId() + " ";
		if (request.getTrader() != null)
			sql += "and ltc.trader_id = " + request.getTrader().getId() + " ";
		if (request.getOperator() != null)
			sql += "and ltc.operator_id = " + request.getOperator().getId() + " ";
		if (request.getBroker() != null)
			sql += "and ltc.broker_id = " + request.getBroker().getId() + " ";
		if (request.getContractCreateDateFrom() != null) {
			sql += "and ltc.contract_create_date >= '" + format.format(request.getContractCreateDateFrom()) + "' ";
		}
		if (request.getContractCreateDateTo() != null) {
			sql += "and ltc.contract_create_date <= '" + format.format(request.getContractCreateDateTo()) + "' ";
		}
		if (request.getContractDateFrom() != null) {
			sql += "and ltc.contract_date >= '" + format.format(request.getContractDateFrom()) + "' ";
		}
		if (request.getContractDateTo() != null) {
			sql += "and ltc.contract_date <= '" + format.format(request.getContractDateTo()) + "' ";
		}
		if (request.getContractExpiredDateFrom() != null) {
			sql += "and ltc.contract_expired_date >= '" + format.format(request.getContractExpiredDateFrom()) + "' ";
		}
		if (request.getContractExpiredDateTo() != null) {
			sql += "and ltc.contract_expired_date <= '" + format.format(request.getContractExpiredDateTo()) + "' ";
		}
		if (request.getQuantityFrom() != null) {
			sql += "and ltc.quantity >= " + format.format(request.getQuantityFrom()) + " ";
		}
		if (request.getQuantityTo() != null) {
			sql += "and ltc.quantity <= " + format.format(request.getQuantityTo()) + " ";
		}
		if (request.getQuantityUnit() != null)
			sql += "and ltc.quantity_unit = " + request.getQuantityUnit().getId() + " ";
		if (request.getRegardAs() != null)
			sql += "and ltc.regard_as_id = " + request.getRegardAs().getId() + " ";
		if (!StringUtils.isTrimEmpty(request.getCounterpartyRef()))
			sql += "and ltc.counterparty_ref = '%" + StringUtils.trimSpaces(request.getCounterpartyRef()) + "%' ";
		if (!StringUtils.isTrimEmpty(request.getAdditionalRemarks()))
			sql += "and ltc.additional_remarks = '%" + StringUtils.trimSpaces(request.getAdditionalRemarks()) + "%' ";
		
		logger.debug(sql);
		return jdbcTemplate.query(sql, rowMappernew);
	}
}
