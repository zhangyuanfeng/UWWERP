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

		String sql = "select p.insured_amount insuredAmount, s.name vesselName, "
				+ "p.resource_id resourceId, cr.resource_ref resourceRef, "
				+ "r.sellContractId, r.sellContractRef, r.incoterms , sell.sellterm AS sellTerms "
				+ "from ("
					+ "SELECT MAX(id) id "
					+ "FROM pre_insurance "
					+ "WHERE resource_id IS NOT NULL AND lower(pre_insuranced) = 'yes' "
					+ "GROUP BY resource_id "
				+ ") pr "
				+ "left outer join pre_insurance p on p.id = pr.id "
				+ "left outer join contractresource cr ON cr.id = p.resource_id "
				+ "LEFT OUTER JOIN contract c ON c.id = cr.contract_id "
			  	+ "LEFT JOIN (select cr.counterparty_resource, GROUP_CONCAT(item.`name` SEPARATOR '/') sellterm from contractresource cr " + 
			  	" LEFT JOIN item on cr.incoterms_id = item.id where counterparty_resource is not null group by cr.counterparty_resource) sell on sell.counterparty_resource = cr.id " 
				+ "left outer join ship s on s.id = p.vessel_id "
				+ "left outer join ("
					+ "SELECT MAX(cr.id) resourceId, MAX(cr.resource_ref) resourceRef, MAX(itm.name) incoterms, "
					+ "MAX(cp.id) sellContractId, MAX(cp.contract_id) sellContractRef "
					+ "FROM contractresource cr "
					+ "LEFT OUTER JOIN contract c ON c.id = cr.contract_id "
					+ "LEFT OUTER JOIN contractresource cpr ON cpr.counterparty_resource = cr.id "
					+ "LEFT OUTER JOIN item itm ON itm.id = cr.incoterms_id "
					+ "LEFT OUTER JOIN contract cp ON cp.id = cpr.contract_id "
					+ "WHERE c.role_id = "+ItemConstants.ITEM_ROLE_BUYER+" AND cpr.id IS NOT NULL "
					+ "GROUP BY CONCAT(cr.id,'_', cp.id) "
				+ ") r on r.resourceId = p.resource_id "
				+ "where 1=1 ";
		
		//团队
		if(request.getCompanyTeamId()!=null) {
			sql += " AND  c.profit_center_id = " + request.getCompanyTeamId()+" ";
		}
		
		if (request.getVessel() != null && request.getVessel().getName() != null) {
			sql += "and s.name like '%" + request.getVessel().getName() + "%' ";
		} 
		if (!StringUtils.isTrimEmpty(request.getResourceRef())) {
			sql += "and r.resourceRef like '%" + StringUtils.trimSpaces(request.getResourceRef()) + "%' ";
		}
		if (!StringUtils.isTrimEmpty(request.getSellContractRef())) {
			sql += "and r.sellContractRef like '%" + StringUtils.trimSpaces(request.getSellContractRef()) + "%' ";
		}
		if (request.getIncoterms() != null && request.getIncoterms().getName() != null) {
			sql += "and r.incoterms like '%" + request.getIncoterms().getName() + "%' ";
		} 
		if (request.getInsuredAmountFrom() != null) {
			sql += " and p.p.insured_amount >= " + request.getInsuredAmountFrom() + " ";
		}
		if (request.getInsuredAmountTo() != null) {
			sql += " and p.p.insured_amount <= " + request.getInsuredAmountTo() + " ";
		}
		if (request.getCreateDateFrom() != null) {
			sql += "and p.create_date >='" + sdf.format(request.getCreateDateFrom()) + "' ";
		}
		if (request.getCreateDateTo() != null) {
			sql += "and p.create_date <='" + sdf.format(request.getCreateDateTo()) + "'";
		}
		

		RowMapper<ConfirmPreInsuranceResponse> rm = 
				new BeanPropertyRowMapper<ConfirmPreInsuranceResponse>(ConfirmPreInsuranceResponse.class);
		
		//System.out.println(sql);
		return query.query(sql, rm);
	}
}
