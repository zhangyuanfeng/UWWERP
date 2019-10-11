package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Insurance;
import com.bpt.repository.InsuranceRepository;
import com.bpt.ui.view.physical.insurance.vesselinsurance.VesselInsuranceRequest;
import com.bpt.ui.view.physical.insurance.vesselinsurance.VesselInsuranceResponse;

@Service
public class InsuranceService {

	@Autowired
	private InsuranceRepository insuranceRepository;
	@Autowired
	private JdbcTemplate jdbcTemplate;

	private SimpleDateFormat dateFormater = new SimpleDateFormat("yyyy-MM-dd");

	public Insurance findById(Integer id) {
		return insuranceRepository.findById(id);
	}

	public List<Insurance> findByResourceContract(Contract contract) {
		if (contract == null) {
			return new ArrayList<Insurance>();
		}

		return insuranceRepository.findByResourceContract(contract);
	}

	public Insurance save(Insurance insurance) {
		return insuranceRepository.save(insurance);
	}
	
	public List<Insurance> findByResource(Contractresource resource){
		return insuranceRepository.findByResource(resource);
	}

	public void delete(Insurance insurance) {
		insuranceRepository.delete(insurance);
	}
	
	public void deleteByResource(Contractresource resource) {
		insuranceRepository.deleteByResource(resource);
	}

	public List<VesselInsuranceResponse> findByVesselInsuranceRequest(VesselInsuranceRequest request) {
		String sql = "SELECT r.resource_ref AS resourceRef, v.`name` AS vesselName,	ve.event_time AS vesselDate,"
				+ "	ic.name AS insuranceCover, ve.insured_amount AS insuranceAmount, ins.insurance_ref AS insuranceRef,"
				+ " CASE WHEN ins.id IS NOT NULL THEN CASE WHEN s.name = 'Confirm Cost' OR s.name = 'Payed' THEN '已保险' ELSE '预报确定' END ELSE CASE "
				+ " WHEN e.link_id IS NULL THEN '未发送预报邮件' ELSE '发送预报邮件' END	END insuranceStatus,"
				+ " ins.issue_date AS insuranceIssueDate"
				+ " FROM contractresource r LEFT JOIN contract c ON c.id = r.contract_id"
				+ " LEFT JOIN contract_shipment_event ve ON ve.contractresource_id = r.id AND ve.event_id = 170"
				+ " LEFT JOIN ship v ON v.id = ve.vessel_id LEFT JOIN item ic ON ic.id = ve.insurance_cover_id"
				+ " LEFT JOIN insurance ins ON ins.resource_id = r.id LEFT JOIN item s ON s.id = ins.insurance_status"
				+ " LEFT JOIN (SELECT e.link_id	FROM email_log e where e.link_type = 'Insurance' GROUP BY e.link_id) e ON e.link_id = r.id"
				+ " WHERE c.role_id = 1 AND ( r.resource_ref  like 'P18%' OR r.resource_ref like 'P19%' OR r.resource_ref like 'P2%') ";

		//团队
		if(request.getCompanyTeamId()!=null) {
			sql += " AND  c.profit_center_id = " + request.getCompanyTeamId()+" ";
		}
		
		if (request.getResourceRef() != null && !request.getResourceRef().equals(""))
			sql += " AND r.resource_ref like '%" + request.getResourceRef() + "%'";

		if (request.getInsuranceRef() != null && !request.getInsuranceRef().equals(""))
			sql += " AND ins.insurance_ref like '%" + request.getInsuranceRef() + "%'";

		if (request.getVessel() != null)
			sql += " AND v.id = " + request.getVessel().getId().toString();

		if (request.getVesselDateFrom() != null)
			sql += " AND ve.event_time >= '" + dateFormater.format(request.getVesselDateFrom()) + "'";

		if (request.getVesselDateTo() != null)
			sql += " AND ve.event_time <= '" + dateFormater.format(request.getVesselDateTo()) + "'";

		if (request.getInsuranceCover() != null)
			sql += " AND ve.insurance_cover_id = " + request.getInsuranceCover().getId().toString();

		if (request.getInsuranceAmountFrom() != null)
			sql += " AND ve.insured_amount >= '" + request.getInsuranceAmountFrom().toString() + "'";

		if (request.getInsuranceAmountTo() != null)
			sql += " AND ve.insured_amount <= '" + request.getInsuranceAmountTo().toString() + "'";

		if (request.getInsuranceStatus() != null)
			sql += " AND ins.insurance_status = " + request.getInsuranceStatus().getId().toString();

		if (request.getInsuranceIssueDateFrom() != null)
			sql += " AND ins.issue_date >= '" + dateFormater.format(request.getInsuranceIssueDateFrom()) + "'";

		if (request.getInsuranceIssueDateTo() != null)
			sql += " AND ins.issue_date <= '" + dateFormater.format(request.getInsuranceIssueDateTo()) + "'";

		RowMapper<VesselInsuranceResponse> rowMapper = new BeanPropertyRowMapper<>(VesselInsuranceResponse.class);
		//System.out.println(sql);
		return jdbcTemplate.query(sql, rowMapper);

	}
}
