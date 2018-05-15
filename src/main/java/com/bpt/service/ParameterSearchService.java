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
		.append("case when IFNULL(bl.component_count, 0) = 0 or IFNULL(bl.bl_count = 0, 0) then '未录入' else (case when bl.bl_count > bl.component_count then '部分录入' else '录入' end) end blStatus, ")
		
		.append("case when c.role_id = ").append(ItemConstants.ITEM_ROLE_SELLER).append(" then ")
		.append("(case when IFNULL(dd.component_count, 0) = 0 or IFNULL(dd.dd_count, 0) = 0 then '未录入' else (case when dd.dd_count > dd.component_count then '部分录入' else '录入' end) end) ")
		.append("else (case when IFNULL(pd.component_count, 0) = 0 or IFNULL(pd.dd_count, 0) = 0 then '未录入' else (case when pd.dd_count > pd.component_count then '部分录入' else '录入' end) end) ")
		.append("end ddStatus ")
		
		.append("FROM contract c ")
		.append("LEFT JOIN contract_status cs ON cs.id = c.status_id ")
		.append("LEFT JOIN item itm on itm.id = c.role_id ")
		.append("left join item ict on ict.id = c.contract_type_id ")
		
		.append("LEFT OUTER JOIN (")
		.append("SELECT r.contract_id, GROUP_CONCAT(r.resource_ref SEPARATOR '/') resource_ref, GROUP_CONCAT(cm.name SEPARATOR '/') commodity_name, ")
		.append("GROUP_CONCAT(cm.cn_name SEPARATOR '/') commodity_name_cn ")
		.append("FROM contractresource r LEFT OUTER JOIN commodity cm ON r.commodity_id = cm.id ")
		.append("GROUP BY r.contract_id ")
		.append(") cr ON c.id = cr.contract_id ")
		
		.append("LEFT OUTER JOIN (")
		.append("SELECT cs.contract_id, GROUP_CONCAT(s.name SEPARATOR '/') vessel_name ")
		.append("FROM contract_shipment_event cs LEFT OUTER JOIN ship s ON cs.vessel_id = s.id ")
		.append("WHERE cs.event_name = 'Vessel Nomination' ")
		.append("GROUP BY cs.contract_id ")
		.append(") cv ON c.id = cv.contract_id ")
		
		.append("LEFT OUTER JOIN (")
		.append("SELECT r.contract_id, COUNT(b.bl_id) bl_count, SUM(CASE crc.component_count WHEN 2 THEN 1 ELSE 0 END) component_count ")
		.append("FROM bl_resource_mapping b ")
		.append("LEFT OUTER JOIN contractresource r ON r.id = b.resource_id ")
		.append("LEFT OUTER JOIN (")
		.append("SELECT rc.contractresource_id, rc.bl_id, COUNT(rc.component_id) component_count ")
		.append("FROM resource_component rc ")
		.append("WHERE rc.component_id IN (SELECT p.id FROM price_index p WHERE p.index_name IN ('Fe', 'Moisture')) ")
		.append("AND rc.component_value_stage LIKE '%|Load|%' AND rc.bl_id IS NOT NULL ")
		.append("GROUP BY rc.contractresource_id,rc.bl_id ")
		.append(")crc ON crc.contractresource_id= b.resource_id AND crc.bl_id = b.bl_id ")
		.append("GROUP BY r.contract_id ")
		.append(") bl ON c.id = bl.contract_id ")
		
		.append("LEFT OUTER JOIN (")
		.append("SELECT r.contract_id, COUNT(d.dd_id) dd_count, SUM(CASE crc.component_count WHEN 2 THEN 1 ELSE 0 END) component_count ")
		.append("FROM bl_disport_mapping d ")
		.append("LEFT OUTER JOIN bl_resource_mapping b ON b.bl_id = d.bl_id ")
		.append("LEFT OUTER JOIN contractresource r ON r.id = b.resource_id ")
		.append("LEFT OUTER JOIN (")
		.append("SELECT rc.contractresource_id,rc.bl_id, rc.dd_id, COUNT(rc.component_id) component_count ")
		.append("FROM resource_component rc ")
		.append("WHERE rc.component_id IN (SELECT p.id FROM price_index p WHERE p.index_name IN ('Fe', 'Moisture')) ")
		.append("AND rc.component_value_stage LIKE '%|Disport|%' AND rc.bl_id IS NOT NULL AND rc.dd_id IS NOT NULL ")
		.append("GROUP BY rc.contractresource_id,rc.bl_id,rc.dd_id ")
		.append(")crc ON crc.contractresource_id= b.resource_id AND crc.bl_id = d.bl_id AND crc.dd_id= d.dd_id ")
		.append("GROUP BY r.contract_id ")
		.append(") dd ON c.id = dd.contract_id ")
		
		.append("LEFT OUTER JOIN (")
		.append("SELECT r.contract_id, COUNT(d.c_bl_id) dd_count, SUM(CASE crc.component_count WHEN 2 THEN 1 ELSE 0 END) component_count ")
		.append("FROM bl_mapping d ")
		.append("LEFT OUTER JOIN bl_resource_mapping b ON b.bl_id = d.p_bl_id ")
		.append("LEFT OUTER JOIN contractresource r ON r.id = b.resource_id ")
		.append("LEFT OUTER JOIN (")
		.append("SELECT rc.contractresource_id,rc.bl_id, rc.dd_id, COUNT(rc.component_id) component_count ")
		.append("FROM resource_component rc ")
		.append("WHERE rc.component_id IN (SELECT p.id FROM price_index p WHERE p.index_name IN ('Fe', 'Moisture')) ")
		.append("AND rc.component_value_stage LIKE '%|Disport|%' AND rc.bl_id IS NOT NULL AND rc.dd_id IS NOT NULL ")
		.append("GROUP BY rc.contractresource_id,rc.bl_id,rc.dd_id ")
		.append(")crc ON crc.contractresource_id= b.resource_id AND crc.bl_id = d.p_bl_id AND crc.dd_id= d.c_bl_id ")
		.append("GROUP BY r.contract_id ")
		.append(") pd ON c.id = pd.contract_id ")
		
		.append("WHERE (cs.status_name like 'Contract%') ")
		//团队
		.append("AND (")
		.append(request.getCurrentUserId())
		.append(" in (")
		.append("SELECT DISTINCT m.user_id ")
		.append("from user_memeber m LEFT JOIN company_team t ON t.id = m.team_id ")
		.append("LEFT JOIN company_department d ON d.id = t.department_id ")
		.append("where d.is_special = TRUE ")
		.append(") OR c.profit_center_id = ")
		.append(request.getCompanyTeamId())
		.append(") ");
		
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

		logger.debug(sql.toString());
		return jdbcTemplate.query(sql.toString(), rowMappernew);
	}
}
