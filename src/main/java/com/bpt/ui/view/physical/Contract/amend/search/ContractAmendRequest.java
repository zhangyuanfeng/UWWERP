package com.bpt.ui.view.physical.Contract.amend.search;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.constant.ItemConstants;

@Service
public class ContractAmendRequest {

	@Autowired
	private JdbcTemplate query;

	public List<ContractRespond> queryContract(int contractId) {

		String sql = " select c.id contractId, c.status_id statusId, c.contract_id contractRef, c.offer_date offerDate, c.create_time, "
				+ "itm.name roleName, cs.status_name statusName, u.userid operationUser,rr.resourceRef contractResourceRef, "
				+ "co.company_code counterparty, cr.commodityName commodity, cr.commodityNameCn, cr.quantity, "
				+ "cr.priceShortForm price, cr.name origin, "
				+ "ct.team_name teamName, cse.`name` shipName, ie.`name` contractType, c.contract_date , cr.laycan" 
				+ "	from contract_amend c"
				+ "	left join contract_status cs on cs.id=c.status_id"
				+ " left join item itm on itm.id = c.role_id" 
				+ " left join `user` u on u.id=c.operation_user_id"
				+ "	left join company co on co.id=c.counterparty_id"
				+ "	left join company_team ct on ct.id =c.cost_center"
				+ "	left join ("
					+ "select contract_id, group_concat(s.name separator '/')  name "
					+ "from contract_shipment_event con "
					+ "left join ship s on s.id=con.vessel_id "
					+ "where con.event_id="+ItemConstants.ITEM_VESSEL_NOMINATION+" group by contract_id"
				+ " ) cse on cse.contract_id=c.id "
				+ " left join item ie on ie.id=c.contract_type_id"
				+ " LEFT JOIN  ("
					+ "select r.contract_id, "
					+ "group_concat(case ctr.role_id when 1 THEN r.resource_ref  else cont.resource_ref END separator '/')  resourceRef "
					+ "from contractresource_amend r "
					+ "LEFT JOIN contract ctr on ctr.id = r.contract_id  "
					+ "LEFT JOIN contractresource cont on cont.id=r.counterparty_resource "
					+ "GROUP BY r.contract_id"
				+ " )rr on  rr.contract_id = c.id" 
				+ " LEFT JOIN ("
					+ "select r.contract_id, group_concat(m.`name` separator '/') commodityName, "
					+ "group_concat(m.cn_name SEPARATOR '/') commodityNameCn, "
					+ "SUM(quantity) quantity, group_concat(r.price_short_form separator '/') priceShortForm, cu.name, "
					+ "group_concat(CONCAT(DATE_FORMAT(r.laycan_start_date,'%m%d'),'-',DATE_FORMAT(laycan_end_date,'%m%d') ) separator '/') laycan "
					+ "from contractresource_amend r "
					+ "LEFT JOIN commodity m on m.id= r.commodity_id "
					+ "left join country cu on cu.id= m.country_id "
					+ "GROUP BY r.contract_id"
				+ ")cr on  cr.contract_id = c.id ";

		sql += " WHERE cs.status_name like 'Contract%' and c.contract_amend_id=" + contractId;

		RowMapper<ContractRespond> rm = new BeanPropertyRowMapper<ContractRespond>(ContractRespond.class);
		// System.out.println(sql);
		return query.query(sql, rm);

	}

}
