package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.physical.confirmPreInsurance.search.ConfirmPreInsuranceRequest;
import com.bpt.ui.view.physical.confirmPreInsurance.search.ConfirmPreInsuranceResponse;
import com.bpt.ui.view.physical.insurance.requestrespond.PreInsuranceRequest;
import com.bpt.ui.view.physical.insurance.requestrespond.PreInsuranceResponse;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Service
public class PreInsuranceSearchService {
	
	@Autowired
	private JdbcTemplate query;
		
	public List<PreInsuranceResponse> queryPreInsurance(PreInsuranceRequest request) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		String sql = "select p.id preInsuranceId, cr.resource_ref resourceRef, s.name vesselName, "
				+ "c.name insuranceCover, p.insured_amount insuredAmount, p.pre_insuranced preInsuranced, "
		         +  " ie.name AS incoterms, "
		         +  " sell.sellterm AS sellTerms, "
				+ " p.create_date createDate "
				+ "from pre_insurance p "
				+ "left outer join contractresource cr on cr.id = p.resource_id "
				+ "LEFT JOIN contract cc ON cc.id = cr.contract_id "
				+ "left outer join ship s on s.id = p.vessel_id "
				+ "left outer join item c on c.id = p.insurance_cover_id "
				+  "LEFT JOIN item ie on ie.id=cr.incoterms_id "
			  	+ " LEFT JOIN (select cr.counterparty_resource, GROUP_CONCAT(item.`name` SEPARATOR '/') sellterm from contractresource cr " 
			  	+ " LEFT JOIN item on cr.incoterms_id = item.id where counterparty_resource is not null group by cr.counterparty_resource) sell on sell.counterparty_resource = cr.id " 
				+ "where 1=1 and cr.resource_ref like 'P2%'  and c.`name`!='No Insurance' ";
		
		//团队
		if(request.getCompanyTeamId()!=null) {
			sql += " AND  cc.profit_center_id = " + request.getCompanyTeamId()+" ";
		}
		
		if (!StringUtils.isTrimEmpty(request.getResourceRef())) {
			sql += "and cr.resource_ref like '%" + StringUtils.trimSpaces(request.getResourceRef()) + "%' ";
		}
		if (request.getVessel() != null && request.getVessel().getName() != null) {
			sql += "and s.name like '%" + request.getVessel().getName() + "%' ";
		} 
		if (request.getInsuranceCover() != null && request.getInsuranceCover().getName() != null) {
			sql += "and c.name like '%" + request.getInsuranceCover().getName() + "%' ";
		}
		if (request.getInsuredAmountFrom() != null) {
			sql += " and p.insured_amount >= " + request.getInsuredAmountFrom() + " ";
		}
		if (request.getInsuredAmountTo() != null) {
			sql += " and p.insured_amount <= " + request.getInsuredAmountTo() + " ";
		}
		if (!StringUtils.isTrimEmpty(request.getPreInsuranced())) {
			sql += "and p.pre_insuranced = '" + StringUtils.trimSpaces(request.getPreInsuranced()) + "' ";
		} else {
			if (request.getPreInsuranced() != null) {
				sql += "and (p.pre_insuranced is null or p.pre_insuranced='') ";
			}
		}
		if (request.getCreateDateFrom() != null) {
			sql += "and p.create_date >='" + sdf.format(request.getCreateDateFrom()) + "' ";
		}
		if (request.getCreateDateTo() != null) {
			sql += "and p.create_date <='" + sdf.format(request.getCreateDateTo()) + "'";
		}
	

		RowMapper<PreInsuranceResponse> rm = new BeanPropertyRowMapper<PreInsuranceResponse>(PreInsuranceResponse.class);
		
		//System.out.println(sql);
		return query.query(sql, rm);
	}
	
	public List<ConfirmPreInsuranceResponse> findConfirmPreInsuranceBySql(ConfirmPreInsuranceRequest request) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		String sql = " select bcr.resource_ref resourceRef, com.`name` comodity, cr.ship vesselName, bls.issue_date blDate, bls.loadport, bls.disport , item.`name` curr, "
				+ "crf.qp_start_time qpStart, crf.qp_end_time qpEnd, CASE WHEN cr.incoterms_id in (9,80,81) THEN IFNULL(finalcost.finalcost,crfsell.pricecenter_mtd*bls.issue_weight) ELSE IFNULL(buyfinalcost.finalcost,crfbuy.pricecenter_mtd*bls.issue_weight) END as sumInsured, "
				+ "CASE WHEN cr.incoterms_id in (9,80,81) THEN IFNULL(finalcost.finalcost,crfsell.pricecenter_mtd*bls.issue_weight)*1.1 ELSE IFNULL(buyfinalcost.finalcost,crfbuy.pricecenter_mtd*bls.issue_weight)*1.1 END  as sumInsured110, "
				+ " 0.05 rate, "
				+ "CASE WHEN cr.incoterms_id in (9,80,81) THEN ROUND(IFNULL(finalcost.finalcost,crfsell.pricecenter_mtd*bls.issue_weight)*1.1*0.0005,2) ELSE ROUND(IFNULL(buyfinalcost.finalcost,crfbuy.pricecenter_mtd*bls.issue_weight)*1.1*0.0005,2) END as premium, "
				+ "CASE WHEN cr.incoterms_id in (9,80,81) THEN 'N' ELSE 'Y' END interest, sellincoterm.name exportIncoterm, buyincoterm.name importIncoterm, "
				+ "CASE WHEN insurance.id is not NULL THEN 'Y' ELSE 'N' END hasInsure , bcom.company_code counterParty "
				+ "from contractresource cr  "
				+ "LEFT JOIN contract c on cr.contract_id = c.id  "
				+ "LEFT JOIN commodity com on cr.commodity_id = com.id  "
				+ "LEFT JOIN ( "
				+ "	SELECT "
				+ "		issue_date, "
				+ "		SUM(weight) AS issue_weight, "
				+ "		bl_resource_mapping.resource_id, "
				+ "		lport.name loadport, dport.name disport "
				+ "	FROM "
				+ "		ladingbill "
				+ "	INNER JOIN bl_resource_mapping ON bl_resource_mapping.bl_id = ladingbill.id "
				+ "	INNER JOIN port lport ON ladingbill.loading_port = lport.id  "
				+ "  INNER JOIN port dport ON ladingbill.discharge_port = dport.id  "
				+ "	GROUP BY "
				+ "		bl_resource_mapping.resource_id "
				+ "	ORDER BY "
				+ "		ladingbill.issue_date "
				+ ") bls ON bls.resource_id = cr.id "
				+ "LEFT JOIN item ON item.id = cr.currency "
				+ "LEFT JOIN item sellincoterm ON sellincoterm.id = cr.incoterms_id "
				+ "LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = cr.id  "
				+ "LEFT JOIN ( "
				+ "select contractresource_id, ROUND(SUM(amount),2) finalcost from contract_cost  "
				+ "where cost_type = 144 and cost_status = 129 GROUP BY contractresource_id "
				+ ") finalcost ON finalcost.contractresource_id = cr.id "
				+ " LEFT JOIN contract_resource_forcast crfbuy on crfbuy.contract_resource_id = cr.counterparty_resource  "
				+ " LEFT JOIN contract_resource_forcast crfsell on crfsell.contract_resource_id = cr.id  "
				+ "LEFT JOIN ( "
				+ "select contractresource_id, ROUND(SUM(amount),2) finalcost from contract_cost  "
				+ "where cost_type = 144 and cost_status = 129 GROUP BY contractresource_id "
				+ ") buyfinalcost ON buyfinalcost.contractresource_id = cr.counterparty_resource "
				+ "LEFT JOIN contractresource bcr on bcr.id = cr.counterparty_resource "
				+ "LEFT JOIN contract bc on bc.id = bcr.contract_id "
				+ "LEFT JOIN company bcom on bcom.id = bc.counterparty_id "
				+ "LEFT JOIN item buyincoterm ON buyincoterm.id = bcr.incoterms_id "
				+ "LEFT JOIN insurance ON insurance.resource_id = bcr.id "				
				+ "WHERE cr.counterparty_resource is not null ";
		
		//团队
		if(request.getCompanyTeamId()!=null) {
			sql += " AND  c.profit_center_id = " + request.getCompanyTeamId()+" ";
		}
		


		RowMapper<ConfirmPreInsuranceResponse> rm = 
				new BeanPropertyRowMapper<ConfirmPreInsuranceResponse>(ConfirmPreInsuranceResponse.class);
		
		//System.out.println(sql);
		return query.query(sql, rm);
	}
}
