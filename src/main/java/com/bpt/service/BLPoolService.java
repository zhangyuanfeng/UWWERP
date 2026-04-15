package com.bpt.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLPool;
import com.bpt.entity.Company;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Letterofcredit;
import com.bpt.repository.BLPoolRepository;
import com.bpt.ui.view.finance.blpool.BLPoolRequest;
import com.bpt.ui.view.finance.blpool.BLPoolResponse;
import com.constant.ItemEnum;

@Service
public class BLPoolService {

	@Autowired
	private BLPoolRepository bLPoolRepository;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	public BLPool findById(Integer id) {
		return bLPoolRepository.findOne(id);
	}

	public BLPool save(BLPool bLPool) {
		return bLPoolRepository.save(bLPool);
	}

	public List<BLPool> save(List<BLPool> bLPools) {
		return (List<BLPool>) bLPoolRepository.save(bLPools);
	}

	public List<BLPool> findAll() {
		return bLPoolRepository.findAll();
	}

	public void deleteBLPool(BLPool bLPool) {
		bLPoolRepository.delete(bLPool);
	}

	public void deleteByLadingbill(Ladingbill bl) {
		bLPoolRepository.deleteByLadingbill(bl);
	}
	
	public void deleteById(Integer id) {
		bLPoolRepository.delete(id);
	}

	public List<BLPoolResponse> findByBLPoolRequest(BLPoolRequest bLPoolRequest) {
		RowMapper<BLPoolResponse> rowMappernew = new BeanPropertyRowMapper<BLPoolResponse>(BLPoolResponse.class);
		String sql = " SELECT distinct bp.id AS id, s. NAME AS status, cbl.bl_ref AS bLRef, cbl.issue_date AS issueDate,"
				+ "				  cbl.weight, cbl.id AS bLId, dp. NAME AS dischargePort, lp. NAME AS loadingPort, cc.contract_id AS contractRef,"
				+ "				 	ccr.resource_ref AS resourceRef, cm.name AS commodity, ccr.ship AS vessel, "
				+ "				  case when cc.role_id = 1 then scy.company_name else cy.company_name end counterparty, issueBank.company_name as issueBank,"
				+ "				  bp.create_date AS createDate,bp.update_time AS updateTime, bt.send_date AS deliverDate, ou.userid AS operator,uu.userid AS udpateBy,CASE WHEN bp.dhl_no is not null THEN bp.dhl_no ELSE elc.dhl_no END AS dhl"
				+ "				  FROM bl_pool bp LEFT JOIN item s ON s.id = bp.status_id"
				+ "				  LEFT JOIN ladingbill cbl ON cbl.id = bp.bl_id LEFT JOIN `port` dp ON dp.id = cbl.discharge_port"
				+ "				  LEFT JOIN `port` lp ON lp.id = cbl.loading_port LEFT JOIN bl_resource_mapping cbrm ON cbrm.bl_id = cbl.id"
				+ "				  LEFT JOIN contractresource ccr ON ccr.id = cbrm.resource_id LEFT JOIN contract cc ON cc.id = ccr.contract_id"
				+ "				  LEFT JOIN lc_resource_mapping ilrm on ccr.id = ilrm.resource_id"
				+ "				  LEFT JOIN letterofcredit ilc on ilc.id = ilrm.lc_id"
				+ "				  LEFT JOIN company issueBank on ilc.issue_bank_id = issueBank.id"
				+ "				  LEFT JOIN company cy ON cy.id = cc.counterparty_id"
				+ "				  LEFT JOIN bl_mapping bm ON bm.p_bl_id = cbl.id"
				+ "				  LEFT JOIN ladingbill pbl ON pbl.id = bm.p_bl_id"
				+ "				  LEFT JOIN bl_resource_mapping pbrm on pbrm.bl_id = pbl.id LEFT JOIN contractresource pcr ON pcr.id = pbrm.resource_id"
				+ "				  LEFT JOIN bl_resource_mapping sbrm on sbrm.bl_id = bm.c_bl_id LEFT JOIN contractresource scr ON scr.id = sbrm.resource_id"
				+ "				  LEFT JOIN lc_resource_mapping elrm on scr.id = elrm.resource_id"
				+ "				  LEFT JOIN letterofcredit elc on elc.id = elrm.lc_id"
				+ "				  LEFT JOIN contract scc ON scc.id = scr.contract_id"
				+ "				  LEFT JOIN company scy ON scy.id = scc.counterparty_id"
				+ "				  LEFT JOIN commodity cm ON cm.id = ccr.commodity_id"
				+ "				  LEFT JOIN ( SELECT bm.lading_bill_id, b.send_date, b.dhl_no FROM bl_transfer b LEFT JOIN bl_transfer_mapping bm "
				+ "				  ON bm.bl_transfer_id = b.id GROUP BY bm.lading_bill_id) bt ON bt.lading_bill_id = bp.bl_id"
				+ "				  LEFT JOIN user ou ON ou.id = bp.operator_user_id "
				+ "				  LEFT JOIN user uu ON uu.id = bp.update_by "
				+ " WHERE 1=1 AND  (bp.lc_id is NULL OR bp.lc_id = ilc.id)";	
		//团队
		if(bLPoolRequest.getCompanyTeamId()!=null)
			sql += " AND  cc.profit_center_id = " + bLPoolRequest.getCompanyTeamId()+" ";
		
		if (bLPoolRequest.getStatus() != null) {
			sql += " AND bp.status_id = " + bLPoolRequest.getStatus().getId();
		}
		
		sql += " Order By bp.create_date desc ";
		//System.out.println(sql);
		List<BLPoolResponse> result = jdbcTemplate.query(sql, rowMappernew);
		return result;
	}

	public List<BLPoolResponse> findReadyForCollectionBL(BLPoolRequest bLPoolRequest) {
		RowMapper<BLPoolResponse> rowMappernew = new BeanPropertyRowMapper<>(BLPoolResponse.class);
		String sql = "SELECT distinct cbl.id AS bLId, cbl.bl_ref AS bLRef, lc.lc_reference AS lcRef, lc.id AS lcId, cbl.issue_date AS issueDate, cbl.weight, dp. NAME AS dischargePort,"
				+ "	lp.NAME AS loadingPort, cc.contract_id AS contractRef, ccr.resource_ref AS resourceRef, cm.NAME AS commodity,"
				+ "	ve.NAME AS vessel, cy.company_code counterparty "
				+ " FROM ladingbill cbl LEFT JOIN `port` dp ON dp.id = cbl.discharge_port"
				+ " LEFT JOIN `port` lp ON lp.id = cbl.loading_port LEFT JOIN bl_resource_mapping cbrm ON cbrm.bl_id = cbl.id"
				+ " LEFT JOIN contractresource ccr ON ccr.id = cbrm.resource_id LEFT JOIN contract cc ON cc.id = ccr.contract_id"
				+ " LEFT JOIN company cy ON cy.id = cc.counterparty_id"
				+ " LEFT JOIN bl_mapping bm ON bm.c_bl_id = cbl.id LEFT JOIN ladingbill pbl ON pbl.id = bm.p_bl_id"
				+ " LEFT JOIN bl_resource_mapping pbrm ON pbrm.bl_id = pbl.id LEFT JOIN contractresource pcr ON pcr.id = pbrm.resource_id"
				+ " LEFT JOIN commodity cm ON cm.id = ccr.commodity_id LEFT JOIN (SELECT r.id, 	s.`name` FROM contractresource r "
				+ " LEFT JOIN contract_shipment_event e ON e.contractresource_id = r.id LEFT JOIN ship s ON s.id = e.vessel_id "
				+ "	LEFT JOIN item t ON t.id = e.event_id WHERE t.`name` = 'Vessel Nomination' GROUP BY	r.id ) ve ON ve.id = ccr.id"
				+ " LEFT JOIN lc_resource_mapping lrm ON lrm.resource_id = ccr.id"
				+ " LEFT JOIN letterofcredit lc ON lrm.lc_id = lc.id AND lc.status_id in (121,122) "
				+ " WHERE cbl.id NOT in ( SELECT  p.bl_id FROM bl_pool p ) AND cc.role_id = 1";

		if (bLPoolRequest.getResourceRef() != null && !bLPoolRequest.getResourceRef().isEmpty()) {
			sql += " AND ccr.resource_ref like '%" + bLPoolRequest.getResourceRef() + "%'";
		}

		if (bLPoolRequest.getbLRef() != null && !bLPoolRequest.getbLRef().isEmpty()) {
			sql += " AND cbl.bl_ref like '%" + bLPoolRequest.getbLRef() + "%'";
		}
		
		return jdbcTemplate.query(sql, rowMappernew);
	}

	public List<Ladingbill> findBLFromBLPoolByResourceAndStatus(Contractresource resource, Item status) {
		return bLPoolRepository.findBLFromBLPoolByResourceAndStatus(resource, status);
	}

	public List<Ladingbill> findReceivedBLFromBLPoolByResource(Contractresource contractresource) {
		return bLPoolRepository.findBLFromBLPoolByResourceAndStatus(contractresource,
				ItemEnum.getInstance().BL_RECEIVED.getItem());
	}
	
	public List<Ladingbill> findBLFromBLPoolByCounterparty(Company counterparty) {
		return bLPoolRepository.findBLFromBLPoolByCounterpartyAndStatus(counterparty, ItemEnum.getInstance().BL_RECEIVED.getItem());
	}

	public BLPool findByLadingbill(Ladingbill bl) {
		List<BLPool> blPoolList = bLPoolRepository.findByLadingbill(bl);
		
		if(blPoolList==null || blPoolList.size()==0) {
			return null;
		}else {
			return blPoolList.get(0);
		}
	}
}
