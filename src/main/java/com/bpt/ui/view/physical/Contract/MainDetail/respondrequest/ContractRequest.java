package com.bpt.ui.view.physical.Contract.MainDetail.respondrequest;

import java.text.SimpleDateFormat;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

@Service
public class ContractRequest {

	@Autowired
	private JdbcTemplate query;

	public List<ContractRespond> queryContract(ContractRespond contractRespond) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		String sql = "select c.id as contractId, c.counterparty_ref as counterPartyRef ,  c.status_id as statusId, c.contract_id as contractRef,itm.name AS roleName,cs.status_name as statusName,  \r\n"
				+ "				u.userid as operationUser,group_concat(case c.role_id when 1 THEN cor.resource_ref  else cont.resource_ref END separator '/') as contractResourceRef, bc.company_name as broker,rc.company_name as regardAs,    \r\n"
				+ "				co.company_name as counterparty, group_concat(cor.rmb_sales separator '/') rmbSales, group_concat(m.`name` separator '/') AS commodity, \r\n"
				+ "				group_concat(m.cn_name SEPARATOR '/') commodityNameCn, SUM(cor.quantity) as  quantity,	group_concat(cor.price_short_form separator '/') as price, \r\n"
				+ "				 c.offer_date as offerDate, c.create_time as createDate, cu.name  as origin, c.payment_due_date as paymentDueDate, 	 ctp.team_name as profitCenter, \r\n"
				+ "				 ct.team_name as teamName,  group_concat(case WHEN ship.NAME is NOT null \r\n"
				+ "				then CONCAT_WS('#', ship.NAME, CASE WHEN sc.company_code='OLDENDORFF' THEN TRUE ELSE FALSE END) \r\n"
				+ "				else null end SEPARATOR '/') as shipName, ie.`name` as contractType, c.contract_date as contractDate,c.update_time as updateDate, \r\n"
				+ "				group_concat(CONCAT(DATE_FORMAT(cor.laycan_start_date,'%m%d'),'-',DATE_FORMAT(cor.laycan_end_date,'%m%d') ) separator '/') laycan, \r\n"
				+ "				dd.disport,dd.agent\r\n"
				+ "				from contract c \r\n"
				+ "				left join contract_status cs on cs.id=c.status_id   \r\n"
				+ "				left join item itm on itm.id = c.role_id \r\n"
				+ "				left join `user` u on u.id=c.operation_user_id	 \r\n"
				+ "				left join company  co on co.id=c.counterparty_id  \r\n"
				+ "				left join company  bc on bc.id=c.broker_id	 \r\n"
				+ "				left join company  rc on rc.id=c.regard_counterparty_id 	 \r\n"
				+ "				left join company_team ct on ct.id =c.cost_center  \r\n"
				+ "				left join company_team ctp on ctp.id =c.profit_center_id 	 \r\n"
				+ "				LEFT JOIN contractresource cor on cor.contract_id = c.id\r\n"
				+ "				LEFT JOIN contractresource cont on cont.id= cor.counterparty_resource  \r\n"
				+ "				left join ship on  ship.`name` = cor.ship \r\n"
				+ "				LEFT JOIN company sc ON sc.id = ship.owner_id \r\n"
				+ "				left join item ie on ie.id=c.contract_type_id \r\n"
				+ "				LEFT JOIN commodity m on m.id= cor.commodity_id \r\n"
				+ "				left join country cu on cu.id= m.country_id \r\n"
				+ "				left join item pt on pt.id=c.payment_term_id \r\n"
				+ "				left join (select cr.id,group_concat(port.shortname separator '/') disport, group_concat(ac.company_name_cn separator '/') agent from contractresource cr\r\n"
				+ "				LEFT JOIN contractresource scont on cr.id= scont.counterparty_resource \r\n"
				+ "				LEFT JOIN contractresource cont on cont.id= cr.counterparty_resource \r\n"
				+ "				LEFT JOIN disport_declaration dd on dd.resource_id = case when scont.id is null then cr.id else scont.id end\r\n"
				+ "				LEFT JOIN port on `port`.id = dd.port_id \r\n"
				+ "				LEFT JOIN company ac on ac.id = dd.disport_agent GROUP BY cr.id) dd on dd.id = cor.id";

		sql += " WHERE (cs.status_name like 'Contract%') ";
		
		sql += getCondition(contractRespond);

		sql = sql + " group by c.id order by c.update_time desc ";
		RowMapper<ContractRespond> rm = new BeanPropertyRowMapper<ContractRespond>(ContractRespond.class);
//		System.out.println(sql);
		return query.query(sql, rm);

	}

	public List<ContractRespond> queryUnsignedContract(ContractRespond contractRespond) {
		String sql = " select c.id as contractId, c.counterparty_ref as counterPartyRef,  c.status_id as statusId, c.contract_id as contractRef,itm.name AS roleName,cs.status_name as statusName,"
				+ "  u.userid as operationUser,rr.resourceRef as contractResourceRef, bc.company_name as broker,rc.company_name as regardAs,"
				+ "  co.company_name as counterparty, cr.rmbSales,cr.commodityName AS commodity, cr.commodityNameCn, cr.quantity,"
				+ "	 cr.priceShortForm as price,  c.offer_date as offerDate, c.create_time as createDate, cr.name  as origin, "
				+ "	 ctp.team_name as profitCenter, ct.team_name as teamName,  cse.`name` as shipName, ie.`name` as contractType,"
				+ "  c.contract_date as contractDate,c.update_time as updateDate,cr.laycan, pt.name paymentTerm"
				
				+ "	 from contract c"
				+ "  left join contract_status cs on cs.id=c.status_id"
				+ "  left join item itm on itm.id = c.role_id" 
				+ "	 left join `user` u on u.id=c.operation_user_id"
				+ "	 left join  company  co on co.id=c.counterparty_id"
				+ "	 left join  company  bc on bc.id=c.broker_id"
				+ "	 left join  company  rc on rc.id=c.regard_counterparty_id"
				+ "	 left join company_team ct on ct.id =c.cost_center"
				+ "	 left join company_team ctp on ctp.id =c.profit_center_id"
				
				+ "	 left join (select contract_id,	group_concat(case WHEN s.NAME is NOT null "
				+ "	 then CONCAT_WS('#', s.NAME, CASE WHEN sc.company_code='OLDENDORFF' THEN TRUE ELSE FALSE END) "
				+ "	 else null end SEPARATOR '/') AS NAME from contract_shipment_event con "
				+ "	 left join ship   s on s.id=con.vessel_id LEFT JOIN company sc ON sc.id = s.owner_id"
				+ "	 where con.event_id=170 group by contract_id ) cse on cse.contract_id=c.id "
				
				+ "	 left join item ie on ie.id=c.contract_type_id"
				
				+ "  LEFT JOIN  ("
				+ "  select r.contract_id, group_concat(case ctr.role_id when 1 THEN r.resource_ref  else cont.resource_ref END separator '/')  as resourceRef"
				+ "  from contractresource as r " 
				+ "  LEFT JOIN contract ctr on ctr.id = r.contract_id  "
				+ "  LEFT JOIN contractresource cont on cont.id=r.counterparty_resource  GROUP BY r.contract_id"
				+ " )as rr on  rr.contract_id = c.id" 
				
				+ "  LEFT JOIN ("
				+ " select r.contract_id, group_concat(r.rmb_sales separator '/') as rmbSales , group_concat(m.`name` separator '/') as commodityName , group_concat(m.cn_name SEPARATOR '/') AS commodityNameCn,  SUM(quantity) as quantity,group_concat(r.price_short_form separator '/') as priceShortForm, cu.name"
				+ " ,group_concat(CONCAT(DATE_FORMAT(r.laycan_start_date,'%m%d'),'-',DATE_FORMAT(laycan_end_date,'%m%d') ) separator '/') as laycan,r.laycan_start_date as laycanFromDate"
				+ " from contractresource as r LEFT JOIN commodity m on m.id= r.commodity_id"
				+ " left join country cu on cu.id= m.country_id "
				+ " GROUP BY r.contract_id )as cr on  cr.contract_id = c.id "
				
				+ "	 left join item pt on pt.id=c.payment_term_id";
/*				
				+ "  LEFT JOIN ("
				+ " SELECT ctr.`id` contract_id, COUNT(t.`resource_id`) insurance_count, COUNT(r.`id`) resource_count"
				+ " FROM contract ctr LEFT OUTER JOIN `contractresource` r ON r.`contract_id` = ctr.`id`"
				+ " LEFT OUTER JOIN (SELECT DISTINCT resource_id FROM `pre_insurance`) t ON r.`id` = t.`resource_id`"
				+ " GROUP BY ctr.`id` )as csr on  csr.contract_id = c.id ";
*/
		// 展示所有未签合同(Draft,post,approve)，以及所有未进行预保的合同
//		sql += " WHERE (cs.status_name in ('Contract Draft', 'Contract Posted', 'Contract Confirmed') OR (csr.insurance_count < csr.resource_count OR csr.resource_count = 0)) ";
		
		sql += " WHERE cs.status_name in ('Contract Draft', 'Contract Posted', 'Contract Confirmed','Offer Posted', 'Offer Confirm','Offer Rejected') ";
		
		sql += getCondition(contractRespond);
		
		sql = sql + " order by c.update_time desc ";
		RowMapper<ContractRespond> rm = new BeanPropertyRowMapper<ContractRespond>(ContractRespond.class);
		//System.out.println(sql);
		return query.query(sql, rm);

	}
	
	public List<ContractRespond> queryNotPreInsuredContract(ContractRespond contractRespond) {
		String sql = " select c.id as contractId, c.counterparty_ref as counterPartyRef,  c.status_id as statusId, c.contract_id as contractRef,itm.name AS roleName,cs.status_name as statusName,"
				+ "  u.userid as operationUser,rr.resourceRef as contractResourceRef, bc.company_name as broker,rc.company_name as regardAs,"
				+ "  co.company_name as counterparty, cr.rmbSales,cr.commodityName AS commodity, cr.commodityNameCn, cr.quantity,"
				+ "	 cr.priceShortForm as price,  c.offer_date as offerDate, c.create_time as createDate, cr.name  as origin, "
				+ "	 ctp.team_name as profitCenter, ct.team_name as teamName,  cse.`name` as shipName, ie.`name` as contractType,"
				+ "  c.contract_date as contractDate,c.update_time as updateDate,cr.laycan, pt.name paymentTerm"
				
				+ "	 from contract c"
				+ "  left join contract_status cs on cs.id=c.status_id"
				+ "  left join item itm on itm.id = c.role_id" 
				+ "	 left join `user` u on u.id=c.operation_user_id"
				+ "	 left join  company  co on co.id=c.counterparty_id"
				+ "	 left join  company  bc on bc.id=c.broker_id"
				+ "	 left join  company  rc on rc.id=c.regard_counterparty_id"
				+ "	 left join company_team ct on ct.id =c.cost_center"
				+ "	 left join company_team ctp on ctp.id =c.profit_center_id"
				
				+ "	 left join (select contract_id,	group_concat(case WHEN s.NAME is NOT null "
				+ "	 then CONCAT_WS('#', s.NAME, CASE WHEN sc.company_code='OLDENDORFF' THEN TRUE ELSE FALSE END) "
				+ "	 else null end SEPARATOR '/') AS NAME from contract_shipment_event con "
				+ "	 left join ship   s on s.id=con.vessel_id LEFT JOIN company sc ON sc.id = s.owner_id"
				+ "	 where con.event_id=170 group by contract_id ) cse on cse.contract_id=c.id "
				
				+ "	 left join item ie on ie.id=c.contract_type_id"
				
				+ "  LEFT JOIN  ("
				+ "  select r.contract_id, group_concat(case ctr.role_id when 1 THEN r.resource_ref  else cont.resource_ref END separator '/')  as resourceRef"
				+ "  from contractresource as r " 
				+ "  LEFT JOIN contract ctr on ctr.id = r.contract_id  "
				+ "  LEFT JOIN contractresource cont on cont.id=r.counterparty_resource  GROUP BY r.contract_id"
				+ " )as rr on  rr.contract_id = c.id" 
				
				+ "  LEFT JOIN ("
				+ " select r.contract_id, group_concat(r.rmb_sales separator '/') as rmbSales , group_concat(m.`name` separator '/') as commodityName , group_concat(m.cn_name SEPARATOR '/') AS commodityNameCn,  SUM(quantity) as quantity,group_concat(r.price_short_form separator '/') as priceShortForm, cu.name"
				+ " ,group_concat(CONCAT(DATE_FORMAT(r.laycan_start_date,'%m%d'),'-',DATE_FORMAT(laycan_end_date,'%m%d') ) separator '/') as laycan,r.laycan_start_date as laycanFromDate"
				+ " from contractresource as r LEFT JOIN commodity m on m.id= r.commodity_id"
				+ " left join country cu on cu.id= m.country_id "
				+ " GROUP BY r.contract_id )as cr on  cr.contract_id = c.id "
				
				+ "	 left join item pt on pt.id=c.payment_term_id"
				
				+ "  LEFT JOIN ("
				+ " SELECT ctr.`id` contract_id, COUNT(t.`resource_id`) insurance_count, COUNT(r.`id`) resource_count"
				+ " FROM contract ctr LEFT OUTER JOIN `contractresource` r ON r.`contract_id` = ctr.`id`"
				+ " LEFT OUTER JOIN (SELECT DISTINCT resource_id FROM `pre_insurance`) t ON r.`id` = t.`resource_id`"
				+ " GROUP BY ctr.`id` )as csr on  csr.contract_id = c.id ";

		// 展示所有未签合同(Draft,post,approve)，以及所有未进行预保的合同
		sql += " WHERE cs.status_name like 'Contract%' and (csr.insurance_count < csr.resource_count OR csr.resource_count = 0) ";
		
		sql += getCondition(contractRespond);
		
		sql = sql + " order by c.update_time desc ";
		RowMapper<ContractRespond> rm = new BeanPropertyRowMapper<ContractRespond>(ContractRespond.class);
		
		//System.out.println(sql);
		
		return query.query(sql, rm);

	}
	
	public List<ContractRespond> queryNeedingLCContract(ContractRespond contractRespond) {
		String sql = " select c.id as contractId, c.counterparty_ref as counterPartyRef,  c.status_id as statusId, c.contract_id as contractRef,itm.name AS roleName,cs.status_name as statusName,"
				+ "  u.userid as operationUser,rr.resourceRef as contractResourceRef, bc.company_name as broker,rc.company_name as regardAs,c.payment_due_date as lastLC, "
				+ "  co.company_name as counterparty, cr.rmbSales,cr.commodityName AS commodity, cr.commodityNameCn, cr.quantity,"
				+ "	 cr.priceShortForm as price,  c.offer_date as offerDate, c.create_time as createDate, cr.name  as origin, "
				+ "	 ctp.team_name as profitCenter, ct.team_name as teamName,  cse.`name` as shipName, ie.`name` as contractType,"
				+ "  c.contract_date as contractDate,c.update_time as updateDate,cr.laycan, pt.name paymentTerm"				
				+ "	 from contract c"
				+ "  left join contract_status cs on cs.id=c.status_id"
				+ "  left join item itm on itm.id = c.role_id" 
				+ "	 left join `user` u on u.id=c.operation_user_id"
				+ "	 left join  company  co on co.id=c.counterparty_id"
				+ "	 left join  company  bc on bc.id=c.broker_id"
				+ "	 left join  company  rc on rc.id=c.regard_counterparty_id"
				+ "	 left join company_team ct on ct.id =c.cost_center"
				+ "	 left join company_team ctp on ctp.id =c.profit_center_id"
				
				+ "	 left join (select contract_id,	group_concat(case WHEN s.NAME is NOT null "
				+ "	 then CONCAT_WS('#', s.NAME, CASE WHEN sc.company_code='OLDENDORFF' THEN TRUE ELSE FALSE END) "
				+ "	 else null end SEPARATOR '/') AS NAME from contract_shipment_event con "
				+ "	 left join ship   s on s.id=con.vessel_id LEFT JOIN company sc ON sc.id = s.owner_id"
				+ "	 where con.event_id=170 group by contract_id ) cse on cse.contract_id=c.id "
				
				+ "	 left join item ie on ie.id=c.contract_type_id"
			
				+ "  LEFT JOIN  ("
				+ "  select r.contract_id, group_concat(case ctr.role_id when 1 THEN r.resource_ref  else cont.resource_ref END separator '/')  as resourceRef"
				+ "  from contractresource as r " 
				+ "  LEFT JOIN contract ctr on ctr.id = r.contract_id  "
				+ "  LEFT JOIN contractresource cont on cont.id=r.counterparty_resource  GROUP BY r.contract_id"
				+ " )as rr on  rr.contract_id = c.id" 				
				+ "  LEFT JOIN ("
				+ " select r.contract_id, group_concat(r.rmb_sales separator '/') as rmbSales , group_concat(m.`name` separator '/') as commodityName , group_concat(m.cn_name SEPARATOR '/') AS commodityNameCn,  SUM(quantity) as quantity,group_concat(r.price_short_form separator '/') as priceShortForm, cu.name"
				+ " ,group_concat(CONCAT(DATE_FORMAT(r.laycan_start_date,'%m%d'),'-',DATE_FORMAT(laycan_end_date,'%m%d') ) separator '/') as laycan,r.laycan_start_date as laycanFromDate"
				+ " from contractresource as r LEFT JOIN commodity m on m.id= r.commodity_id"
				+ " left join country cu on cu.id= m.country_id "
				+ " GROUP BY r.contract_id )as cr on  cr.contract_id = c.id "				
				+ "	 left join item pt on pt.id=c.payment_term_id"
				+ "  LEFT JOIN ("
				+ " SELECT ctr.`id` contract_id, COUNT(t.`resource_id`) LC_count"
				+ " FROM contract ctr LEFT OUTER JOIN `contractresource` r ON r.`contract_id` = ctr.`id`"
				+ " LEFT OUTER JOIN (SELECT DISTINCT resource_id FROM `lc_resource_mapping`) t ON r.`id` = t.`resource_id`"
				+ " GROUP BY ctr.`id` )as cLC on cLC.contract_id = c.id ";

		// 展示所有未签合同(Draft,post,approve)，以及所有未进行预保的合同
		sql += " WHERE cs.status_name like 'Contract%' AND cs.active_resource_flag in ('1','2')  AND (pt.name like '%LC%'  OR pt.name like 'L/C') AND cLC.LC_count = 0 ";
		
		sql += getCondition(contractRespond);
		
		sql = sql + " order by c.update_time desc ";
		RowMapper<ContractRespond> rm = new BeanPropertyRowMapper<ContractRespond>(ContractRespond.class);
		
		System.out.println(sql);
		
		return query.query(sql, rm);

	}
	
	public List<ContractRespond> queryResourceVesselMovement(ContractRespond contractRespond) {
		String sql = "SELECT c.id AS contractId, c.counterparty_ref as counterPartyRef,  c.status_id AS statusId, c.contract_id AS contractRef,cs.status_name AS statusName,"
				+ "  cse.`name` AS shipName, rr.`resource_ref` contractResourceRef, csm.*"
				
				+ "	 from contract c"
				+ "  left join contract_status cs on cs.id=c.status_id"
				+ "  LEFT JOIN contractresource rr ON rr.contract_id = c.id " 
				+ "	 left join company_team ctp on ctp.id =c.profit_center_id"
				
				+ "	 left join (select contractresource_id,	group_concat(case WHEN s.NAME is NOT null "
				+ "	 then CONCAT_WS('#', s.NAME, CASE WHEN sc.company_code='OLDENDORFF' THEN TRUE ELSE FALSE END) "
				+ "	 else null end SEPARATOR '/') AS NAME from contract_shipment_event con "
				+ "	 left join ship s on s.id=con.vessel_id LEFT JOIN company sc ON sc.id = s.owner_id"
				+ "  WHERE con.event_id=170 GROUP BY contractresource_id ) cse ON cse.contractresource_id=rr.id"
				
				+ "  LEFT JOIN (SELECT con.contractresource_id, con.event_time eventTime, vm.name vesselMovement, con.dhl, con.event_name eventName,"
				+ "  CASE WHEN con.port_of_loading IS NOT NULL THEN lp.name ELSE up.name END locationName "
				+ "  FROM (SELECT MAX(id) id, contractresource_id FROM contract_shipment_event WHERE contractresource_id IS NOT NULL AND event_id = 224 GROUP BY contractresource_id" 
				+ "  ) sm "
				+ "  LEFT JOIN contract_shipment_event con ON con.id = sm.id"
				+ "  LEFT JOIN item vm ON con.subevent_type = vm.id" 
				
				+ "  LEFT JOIN `port` lp ON con.port_of_loading = lp.id"
				+ "  LEFT JOIN `port` up ON con.port_of_unloading = up.id"
				+ "  ) csm ON csm.contractresource_id=rr.id ";

		sql += " WHERE c.role_id = 1 ";
		
		sql += getCondition(contractRespond);
		
		sql = sql + " order by c.update_time desc ";
		RowMapper<ContractRespond> rm = new BeanPropertyRowMapper<ContractRespond>(ContractRespond.class);
		//System.out.println(sql);
		return query.query(sql, rm);

	}
	
	private String getCondition(ContractRespond contractRespond) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		//团队
		String sql = " AND c.profit_center_id = " + contractRespond.getCompanyTeamId()+" ";

		// 查装期from（有的合同没有资源，需要限制合同为有资源的合同）
		if (contractRespond.getLaycanFromDate() != null) {
			sql = sql+ " and c.id in (SELECT r.contract_id FROM contractresource as r" + " where r.laycan_start_date>='"
					+ sdf.format(contractRespond.getLaycanFromDate()) + "'" + " GROUP BY r.contract_id ) ";			
		}
		// 查装期to
		if (contractRespond.getLaycanToDate() != null) {
			sql = sql + " and c.id in (SELECT r.contract_id FROM contractresource as r" + " where r.laycan_end_date<='"
					+ sdf.format(contractRespond.getLaycanToDate()) + "'" + " GROUP BY r.contract_id ) ";
		}
		// 按月份查询
		if (contractRespond.getLaycanMonth() != null) {
			SimpleDateFormat sdfMonth = new SimpleDateFormat("yyMM");
			String date = sdfMonth.format(contractRespond.getLaycanMonth());
			sql = sql + " and SUBSTRING(rr.resourceRef FROM 2 FOR 4) ='" + date + "'";
		}
		
		if (contractRespond.getStatusName() != null) {
			if (StringUtils.equals(contractRespond.getStatusName(), "Not pre-insured")) {
				sql = sql + " and (csr.insurance_count < csr.resource_count OR csr.resource_count = 0)";
			}else if (StringUtils.equals(contractRespond.getStatusName(), "All")) {
				sql = sql + " ";
			}
			else {
				sql = sql + " and cs.status_name='" + contractRespond.getStatusName() + "'";
			}
		}else {
			sql = sql + " and c.status_id NOT IN ( 7, 8, 24, 25 ) ";
		}

		if (contractRespond.getRoleName() != null) {
			sql += " and itm.name like '%" + contractRespond.getRoleName() + "%' ";
		}

		if (contractRespond.getContractRef() != null) {
			sql = sql + " and c.contract_id like '%" + contractRespond.getContractRef() + "%'";
		}

		if (contractRespond.getContractResourceRef() != null) {
			sql = sql + " and rr.resourceRef like '%" + contractRespond.getContractResourceRef() + "%'";
		}

		if (contractRespond.getCounterParty() != null) {
			sql = sql + " and co.company_code='" + contractRespond.getCounterParty() + "'";
		}

		if (contractRespond.getOperationUser() != null) {
			sql = sql + " and u.userid ='" + contractRespond.getOperationUser() + "'";
		}
		if (contractRespond.getCommodity() != null) {
			sql = sql + " and cr.commodityName  like '%" + contractRespond.getCommodity() + "%'";
		}
		if (contractRespond.getCommodityNameCn() != null) {
			sql = sql + " and cr.commodityNameCn  like '%" + contractRespond.getCommodityNameCn() + "%'";
		}
		if (contractRespond.getOrigin() != null) {
			sql = sql + " and cu.name ='" + contractRespond.getOrigin() + "'";
		}
		if (contractRespond.getTeamName() != null) {
			sql = sql + " and ct.team_name ='" + contractRespond.getTeamName() + "'";
		}
		if (contractRespond.getCreateFromDate() != null) {
			sql = sql + " and DATE(c.create_time) >= DATE('" + sdf.format(contractRespond.getCreateFromDate()) + "')";
		}
		if (contractRespond.getCreateToDate() != null) {
			sql = sql + " and DATE(c.create_time) <= DATE('" + sdf.format(contractRespond.getCreateToDate()) + "')";
		}
		if (contractRespond.getOfferFromDate() != null) {
			sql = sql + " and DATE(c.offer_date) >= DATE('" + sdf.format(contractRespond.getOfferFromDate()) + "')";
		}
		if (contractRespond.getOfferToDate() != null) {
			sql = sql + " and DATE(c.offer_date) <= DATE('" + sdf.format(contractRespond.getOfferToDate()) + "')";
		}
		if (contractRespond.getFromContractDate() != null) {
			sql = sql + " and DATE(c.contract_date) >= DATE('" + sdf.format(contractRespond.getFromContractDate()) + "')";
		}
		if (contractRespond.getToContractDate() != null) {
			sql = sql + " and DATE(c.contract_date) <= DATE('" + sdf.format(contractRespond.getToContractDate()) + "')";
		}
		
		return sql;
	}
}
