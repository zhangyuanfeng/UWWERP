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

import com.bpt.ui.view.physical.Contract.Parameter.search.ParameterRequest;
import com.bpt.ui.view.physical.Contract.Parameter.search.ParameterResponse;
import com.constant.ItemConstants;

@Service
public class ParameterSearchService {
	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	private static final Logger logger = LoggerFactory.getLogger(ParameterSearchService.class);
	
	private SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

	public List<ParameterResponse> findParameterBySql(ParameterRequest request) {
		RowMapper<ParameterResponse> rowMappernew = new BeanPropertyRowMapper<>(ParameterResponse.class);
		
		StringBuffer sql = new StringBuffer();
		
		sql.append("select c.id contractId, itm.name roleName, c.status_id statusId, c.update_time updateTime, c.contract_date contractDate, ")
		.append("c.contract_id contractRef, cs.status_name statusName, ")
		.append("cr.resource_ref contractResourceRef, cr.commodity_name commodity, cr.commodity_name_cn commodityNameCn, ")
		.append("cv.vessel_name as shipName, ict.name contractType,")
		.append("case when bl.component_count = 0 or bl.bl_count = 0 then '未录入' else (case when bl.bl_count > bl.component_count then '部分录入' else '录入' end) end blStatus, ")
		
		.append("case when dd.component_count = 0 or dd.dd_count = 0 then '未录入' else (case when dd.dd_count > dd.component_count then '部分录入' else '录入' end) end ddStatus, ")
		
		.append("case when stt.component_count = 0 or stt.dd_count = 0 then '未录入' else (case when stt.dd_count > stt.component_count then '部分录入' else '录入' end) end settleStatus ")
		
		.append("FROM contract c ")
		.append("LEFT JOIN contract_status cs ON cs.id = c.status_id ")
		.append("LEFT JOIN item itm on itm.id = c.role_id ")
		.append("left join item ict on ict.id = c.contract_type_id ")
		
		.append("LEFT OUTER JOIN (")
		.append("SELECT r.contract_id, GROUP_CONCAT(case ctr.role_id when 1 THEN r.resource_ref  else cp.resource_ref END SEPARATOR '/') resource_ref, ")
		.append("GROUP_CONCAT(cm.name SEPARATOR '/') commodity_name, GROUP_CONCAT(cm.cn_name SEPARATOR '/') commodity_name_cn ")
		.append("FROM contractresource r LEFT JOIN contract ctr on ctr.id = r.contract_id ")
		.append("LEFT OUTER JOIN commodity cm ON r.commodity_id = cm.id ")
		.append("LEFT JOIN contractresource cp on cp.id = r.counterparty_resource ")
		.append("GROUP BY r.contract_id ")
		.append(") cr ON c.id = cr.contract_id ")
		
		// 船
		.append("LEFT OUTER JOIN (")
		.append("SELECT cs.contract_id, GROUP_CONCAT(")
		.append("CASE WHEN s.NAME IS NOT NULL THEN CONCAT_WS('#', s.NAME, CASE WHEN sc.company_code='OLDENDORFF' THEN TRUE ELSE FALSE END) ELSE NULL END ")
		.append("SEPARATOR '/') vessel_name ")
		.append("FROM contract_shipment_event cs LEFT OUTER JOIN ship s ON cs.vessel_id = s.id LEFT JOIN company sc ON sc.id = s.owner_id ")
		.append("WHERE cs.event_name = 'Vessel Nomination' ")
		.append("GROUP BY cs.contract_id ")
		.append(") cv ON c.id = cv.contract_id ")
		
		// 装港状态
		.append("LEFT OUTER JOIN (")
		.append("SELECT t.contract_id, COUNT(t.bl_id) bl_count, SUM(CASE WHEN tt.component_count >= 1 THEN 1 ELSE 0 END) component_count ")
		.append("FROM (")
		
		.append("SELECT ctr.id contract_id, r.id resource_id, b.bl_id, ")
		.append("CONCAT(IFNULL(bl.bl_ref, 'null'), '|Load|', p.name) component_value_stage ")
		.append("FROM contract ctr ")
		.append("LEFT OUTER JOIN contractresource r ON ctr.id = r.contract_id LEFT OUTER JOIN bl_resource_mapping b ON b.resource_id = r.id ")
		.append("LEFT OUTER JOIN ladingbill bl ON bl.id = b.bl_id LEFT OUTER JOIN `PORT` p ON p.id = bl.loading_port ")
		.append(") t ")
		.append("LEFT OUTER JOIN (")
		
		.append("SELECT rc.contractresource_id resource_id,rc.component_value_stage, COUNT(rc.component_id) component_count ")
		.append("FROM resource_component rc ")
		.append("WHERE rc.component_id IN (SELECT p.id FROM price_index p WHERE p.index_name = 'WMT') ")// IN ('Fe', 'Moisture'))
		.append("AND rc.component_value_stage LIKE '%|Load|%' ")
		.append("GROUP BY rc.contractresource_id,rc.component_value_stage ")
		
		.append(") tt ON tt.resource_id= t.resource_id AND tt.component_value_stage = t.component_value_stage ")
		.append("GROUP BY t.contract_id ")
		.append(") bl ON c.id = bl.contract_id ")
		
		// 卸港状态
		.append("LEFT OUTER JOIN (")
		.append("SELECT t.contract_id, COUNT(t.dd_id) dd_count, SUM(CASE WHEN tt.component_count >= 1 THEN 1 ELSE 0 END) component_count ")
		.append("FROM (")
		
		.append("SELECT ctr.id contract_id, r.id resource_id, CASE ctr.role_id WHEN 2 THEN b.bl_id ELSE m.c_bl_id END bl_id, ")
		.append("CASE ctr.role_id WHEN 2 THEN d.dd_id ELSE pd.dd_id END dd_id, ")
		.append("CONCAT(")
		.append("CASE ctr.role_id WHEN 2 THEN IFNULL(bl.bl_ref, 'null') ELSE IFNULL(pbl.bl_ref, 'null') END, ")
		.append("'|Disport|', CASE ctr.role_id WHEN 2 THEN d.port_name ELSE pd.port_name END")
		.append(") component_value_stage ")
		
		.append("FROM contract ctr ")
		.append("LEFT OUTER JOIN contractresource r ON ctr.id = r.contract_id ")
		.append("LEFT OUTER JOIN bl_resource_mapping b ON b.resource_id = r.id ")
		// Sell Bl
		.append("LEFT OUTER JOIN ladingbill bl ON bl.id = b.bl_id ")
		// Sell disport
		.append("LEFT OUTER JOIN (")
		.append("SELECT t.bl_id, t.dd_id, IFNULL(p.name, '') port_name ")
		.append("FROM bl_disport_mapping t LEFT OUTER JOIN disport_declaration d ON d.id = t.dd_id LEFT OUTER JOIN `PORT` p ON p.id = d.port_id ")
		.append("WHERE p.name IS NOT NULL")
		.append(") d ON b.bl_id = d.bl_id ")
		
		.append("LEFT OUTER JOIN bl_mapping m ON m.p_bl_id = b.bl_id ")
		// Buy Bl
		.append("LEFT OUTER JOIN ladingbill pbl ON pbl.id = m.c_bl_id ")
		// Buy disport
		.append("LEFT OUTER JOIN (")
		.append("SELECT t.bl_id, t.dd_id, IFNULL(p.name, '') port_name ")
		.append("FROM bl_disport_mapping t LEFT OUTER JOIN disport_declaration d ON d.id = t.dd_id LEFT OUTER JOIN `PORT` p ON p.id = d.port_id ")
		.append("WHERE p.name IS NOT NULL")
		.append(") pd ON pd.bl_id = m.c_bl_id ")
		
		.append(") t ")
		.append("LEFT OUTER JOIN (")
		
		.append("SELECT rc.contractresource_id resource_id,rc.component_value_stage, COUNT(rc.component_id) component_count ")
		.append("FROM resource_component rc ")
		.append("WHERE rc.component_id IN (SELECT p.id FROM price_index p WHERE p.index_name = 'WMT') ")// IN ('Fe', 'Moisture'))
		.append("AND rc.component_value_stage LIKE '%|Disport|%' ")
		.append("GROUP BY rc.contractresource_id,rc.component_value_stage ")
		
		.append(") tt ON tt.resource_id= t.resource_id AND tt.component_value_stage = t.component_value_stage ")
		.append("GROUP BY t.contract_id ")
		.append(") dd ON c.id = dd.contract_id ")
		
		// 结算状态
		.append("LEFT OUTER JOIN (")
		.append("SELECT t.contract_id, COUNT(t.dd_id) dd_count, SUM(CASE WHEN tt.component_count >= 1 THEN 1 ELSE 0 END) component_count ")
		.append("FROM (")
		
		.append("SELECT ctr.id contract_id, r.id resource_id, CASE ctr.role_id WHEN 2 THEN b.bl_id ELSE m.c_bl_id END bl_id, ")
		.append("CASE ctr.role_id WHEN 2 THEN d.dd_id ELSE pd.dd_id END dd_id, ")
		.append("CONCAT(")
		.append("CASE ctr.role_id WHEN 2 THEN IFNULL(bl.bl_ref, 'null') ELSE IFNULL(pbl.bl_ref, 'null') END, ")
		.append("'|Actual Results|', CASE ctr.role_id WHEN 2 THEN d.port_name ELSE pd.port_name END")
		.append(") component_value_stage ")
		
		.append("FROM contract ctr ")
		.append("LEFT OUTER JOIN contractresource r ON ctr.id = r.contract_id ")
		.append("LEFT OUTER JOIN bl_resource_mapping b ON b.resource_id = r.id ")
		// Sell Bl
		.append("LEFT OUTER JOIN ladingbill bl ON bl.id = b.bl_id ")
		// Sell disport
		.append("LEFT OUTER JOIN (")
		.append("SELECT t.bl_id, t.dd_id, IFNULL(p.name, '') port_name ")
		.append("FROM bl_disport_mapping t LEFT OUTER JOIN disport_declaration d ON d.id = t.dd_id LEFT OUTER JOIN `PORT` p ON p.id = d.port_id ")
		.append("WHERE p.name IS NOT NULL")
		.append(") d ON b.bl_id = d.bl_id ")
		
		.append("LEFT OUTER JOIN bl_mapping m ON m.p_bl_id = b.bl_id ")
		// Buy Bl
		.append("LEFT OUTER JOIN ladingbill pbl ON pbl.id = m.c_bl_id ")
		// Buy disport
		.append("LEFT OUTER JOIN (")
		.append("SELECT t.bl_id, t.dd_id, IFNULL(p.name, '') port_name ")
		.append("FROM bl_disport_mapping t LEFT OUTER JOIN disport_declaration d ON d.id = t.dd_id LEFT OUTER JOIN `PORT` p ON p.id = d.port_id ")
		.append("WHERE p.name IS NOT NULL")
		.append(") pd ON pd.bl_id = m.c_bl_id ")
		
		.append(") t ")
		.append("LEFT OUTER JOIN (")
		
		.append("SELECT rc.contractresource_id resource_id,rc.component_value_stage, COUNT(rc.component_id) component_count ")
		.append("FROM resource_component rc ")
		.append("WHERE rc.component_id IN (SELECT p.id FROM price_index p WHERE p.index_name = 'WMT') ")// IN ('Fe', 'Moisture'))
		.append("AND rc.component_value_stage LIKE '%|Actual Results|%' ")
		.append("GROUP BY rc.contractresource_id,rc.component_value_stage ")
		
		.append(") tt ON tt.resource_id= t.resource_id AND tt.component_value_stage = t.component_value_stage ")
		.append("GROUP BY t.contract_id ")
		.append(") stt ON c.id = stt.contract_id ")
				
		.append("WHERE (cs.status_name like 'Contract%') ")
		// 如果三个阶段都录入以后从列表消失
		.append("AND ( ")
		.append("bl.component_count < bl.bl_count OR bl.bl_count = 0 ")
		.append("OR dd.component_count < dd.dd_count OR dd.dd_count = 0 ")
		.append("OR stt.component_count < stt.dd_count OR stt.dd_count = 0 ")
		.append(") ")
		//团队
		.append("AND c.profit_center_id = ")
		.append(request.getCompanyTeamId())
		.append(" ");
		
		// 查装期from（有的合同没有资源，需要限制合同为有资源的合同）
		if (request.getLaycanFromDate() != null) {
			sql.append("and c.id in (")
			.append("SELECT r.contract_id FROM contractresource as r ")
			.append("where r.laycan_start_date>='"+ format.format(request.getLaycanFromDate()) + "' ")
			.append("GROUP BY r.contract_id ) ");			
		}
		// 查装期to
		if (request.getLaycanToDate() != null) {
			sql.append("and c.id in (")
			.append("SELECT r.contract_id FROM contractresource as r ")
			.append("where r.laycan_end_date<='"+ format.format(request.getLaycanToDate()) + "' ")
			.append("GROUP BY r.contract_id ) ");
		}
		// 按月份查询
		if (request.getLaycanMonth() != null) {
			SimpleDateFormat sdfMonth = new SimpleDateFormat("yyMM");
			String date = sdfMonth.format(request.getLaycanMonth());
			sql.append("and SUBSTRING(rr.resourceRef FROM 2 FOR 4) ='" + date + "' ");
		}
		if (request.getStatusName() != null) {
			sql.append("and cs.status_name='" + request.getStatusName() + "' ");
		}

		if (request.getRoleName() != null) {
			sql.append("and itm.name like '%" + request.getRoleName() + "%' ");
		}

		if (request.getContractRef() != null) {
			sql.append("and c.contract_id like '%" + request.getContractRef() + "%' ");
		}

		if (request.getContractResourceRef() != null) {
			sql.append("and rr.resourceRef like '%" + request.getContractResourceRef() + "%' ");
		}

		if (request.getCounterParty() != null) {
			sql.append("and co.company_code='" + request.getCounterParty() + "' ");
		}

		if (request.getOperationUser() != null) {
			sql.append("and u.userid ='" + request.getOperationUser() + "' ");
		}
		if (request.getCommodity() != null) {
			sql.append("and cr.commodityName  like '%" + request.getCommodity() + "%' ");
		}
		if (request.getCommodityNameCn() != null) {
			sql.append("and cr.commodityNameCn  like '%" + request.getCommodityNameCn() + "%' ");
		}
		if (request.getOrigin() != null) {
			sql.append("and cu.name ='" + request.getOrigin() + "' ");
		}
		if (request.getTeamName() != null) {
			sql.append("and ct.team_name ='" + request.getTeamName() + "' ");
		}
		if (request.getCreateFromDate() != null) {
			sql.append("and DATE(c.create_time) >= DATE(" + format.format(request.getCreateFromDate()) + ") ");
		}
		if (request.getCreateToDate() != null) {
			sql.append("and DATE(c.create_time) <= DATE(" + format.format(request.getCreateToDate()) + ") ");
		}
		if (request.getOfferFromDate() != null) {
			sql.append("and DATE(c.offer_date) >= DATE(" + format.format(request.getOfferFromDate()) + ") ");
		}
		if (request.getOfferToDate() != null) {
			sql.append("and DATE(c.offer_date) <= DATE(" + format.format(request.getOfferToDate()) + ") ");
		}
		
//		sql.append("order by c.update_time desc");

		//logger.debug(sql.toString());
		return jdbcTemplate.query(sql.toString(), rowMappernew);
	}
}
