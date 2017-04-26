package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.physical.insurance.requestrespond.InsuranceRespond;
import com.bpt.ui.view.physical.insurance.requestrespond.PreInsuranceRequest;
import com.bpt.ui.view.physical.insurance.requestrespond.PreInsuranceResponse;
import com.bpt.util.StringUtils;

@Service
public class PreInsuranceSearchService {
	
	@Autowired
	private JdbcTemplate query;
		
	public List<PreInsuranceResponse> queryPreInsurance(PreInsuranceRequest request) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		String sql = "select p.id preInsuranceId, cr.resource_ref resourceRef, s.name vesselName, "
				+ "c.name insuranceCover, p.insured_amount insuredAmount, p.pre_insuranced preInsuranced, "
				+ "p.create_date createDate "
				+ "from pre_insurance p "
				+ "left outer join contractresource cr on cr.id = p.resource_id "
				+ "left outer join ship s on s.id = p.vessel_id "
				+ "left outer join item c on c.id = p.insurance_cover_id "
//				+ "left outer join user uc on uc.id = p.create_by "
				+ "where 1=1 ";

		if (request != null) {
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
		}

		RowMapper<PreInsuranceResponse> rm = new BeanPropertyRowMapper<PreInsuranceResponse>(PreInsuranceResponse.class);
		System.out.println(sql);

		return query.query(sql, rm);

	}
}
