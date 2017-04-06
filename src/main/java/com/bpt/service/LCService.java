package com.bpt.service;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.repository.LetterofcreditRepository;
import com.bpt.ui.view.physical.Contract.LC.search.LCRequest;
import com.bpt.ui.view.physical.Contract.LC.search.LCResponse;
import com.bpt.util.StringUtils;

@Service
public class LCService {

	@Autowired
	private LetterofcreditRepository lcRepository;
	@Autowired
	private JdbcTemplate jdbcTemplate;
	/**
	 * sql语句存放路径
	 */
	private static final String PATH = Thread.currentThread().getContextClassLoader().getResource("").toString()
			.replace("file:", "") + File.separator;

	public List<LCResponse> findLCBySql(LCRequest request) {
		RowMapper<LCResponse> rowMappernew = new BeanPropertyRowMapper<LCResponse>(LCResponse.class);
		String sql = StringUtils.file2String(new File(PATH + "viewsql" + File.separator + "lc.sql"), "UTF-8");
		// String sql = "SELECT statusitem. NAME AS 'lxStatus', ref.resource_ref
		// AS 'resourceRef', ref.contract_id AS 'contractRef',
		// letterofcredit.lc_reference AS 'lcNo',"
		// + " letterofcredit.lc_date AS
		// 'lcDate',beneficiarycompany.company_code AS
		// 'beneficiary',counterCompanyCodecompany.company_code AS
		// 'counterCompanyCode',"
		// + " ref.`name` AS 'commodity',FORMAT(letterofcredit.lc_amount /
		// lcqunatity.qunatity,2) AS 'price',lcqunatity.qunatity AS
		// 'qunatity',letterofcredit.lc_amount AS 'amount',"
		// + " issuingBankcompany.company_code AS
		// 'issuingBank',letterofcredit.expiry_date AS
		// 'expiryDate',letterofcredit.due_date AS 'dueDate',ref.operationuser
		// AS 'finaceOperater',"
		// + " ref.team_name AS 'group'" + " FROM letterofcredit"
		// + " LEFT JOIN item statusitem ON statusitem.id =
		// letterofcredit.status_id"
		// + " LEFT JOIN (SELECT
		// lc_resource_mapping.lc_id,cc.resource_ref,cc.contract_id,cc.`name`,cc.operationuser,cc.team_name
		// FROM lc_resource_mapping"
		// + " LEFT JOIN (SELECT
		// contractresource_commodity.id,contractresource_commodity.resource_ref,contract.contract_id,contractresource_commodity.commodity_id,"
		// + " contractresource_commodity.`name`,userteam.userid AS
		// operationuser,userteam.team_name FROM contract"
		// + " LEFT JOIN ( SELECT contractresource.*, commodity.`name` FROM
		// contractresource LEFT JOIN commodity ON commodity.id =
		// contractresource.commodity_id"
		// + " ) contractresource_commodity ON
		// contractresource_commodity.contract_id = contract.id"
		// + " LEFT JOIN ( SELECT `user`.id, `user`.userid,
		// company_team.team_name FROM `user`"
		// + " LEFT JOIN company_team ON company_team.id = `user`.team_id )
		// userteam ON userteam.id = contract.operation_user_id"
		// + " ) cc ON cc.id = lc_resource_mapping.resource_id ) AS ref ON
		// ref.lc_id = letterofcredit.id"
		// + " LEFT JOIN company beneficiarycompany ON beneficiarycompany.id =
		// letterofcredit.applicant"
		// + " LEFT JOIN company counterCompanyCodecompany ON
		// counterCompanyCodecompany.id = letterofcredit.counterparty_id"
		// + " LEFT JOIN company issuingBankcompany ON issuingBankcompany.id =
		// letterofcredit.issue_bank_id"
		// + " LEFT JOIN ( SELECT SUM( lc_resource_mapping.qunatity ) AS
		// qunatity, lc_resource_mapping.lc_id FROM lc_resource_mapping GROUP BY
		// lc_resource_mapping.lc_id ) lcqunatity ON lcqunatity.lc_id =
		// letterofcredit.id";
		if (request.getResourceRef() != null && !"".equals(request.getResourceRef())) {
			sql += " and ref.resource_ref='" + request.getResourceRef() + "'";
		}
		if (request.getConractRef() != null && !"".equals(request.getConractRef())) {
			sql += " and ref.contract_id='" + request.getConractRef() + "'";
		}
		if (request.getLcstatus() != null) {
			sql += " and letterofcredit.imported='" + request.getLcstatus() + "'";
		}
		if(request.getStatus()!=null){
			sql+=" and statusitem.id="+request.getStatus().getId();
		}
		if (request.getLcNo() != null && !"".equals(request.getLcNo())) {
			sql += " and letterofcredit.lc_reference='" + request.getLcNo() + "'";
		}
		if (request.getIssuingBank() != null) {
			sql += " and issuingBankcompany.id=" + request.getIssuingBank().getId();
		}
		if (request.getGroup() != null) {
			sql += " and ref.team_id=" + request.getGroup().getId();
		}
		if (request.getOperationUser() != null) {
			sql += " and ref.operationuser_id=" + request.getOperationUser().getId();
		}
		if (request.getCounterParty() != null) {
			sql += " and counterCompanyCodecompany.id=" + request.getCounterParty().getId();
		}
		if (request.getIssuingDateFrom() != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			sql += " and letterofcredit.lc_date>'" + format.format(request.getIssuingDateFrom()) + "'";
		}
		if (request.getIssuingDateTo() != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			sql += " and letterofcredit.lc_date<'" + format.format(request.getIssuingDateTo()) + "'";
		}
		if (request.getDueDate() != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			sql += " and letterofcredit.due_date = '" + format.format(request.getDueDate()) + "'";
		}

		return jdbcTemplate.query(sql, rowMappernew);
	}

	public Letterofcredit findById(Integer id) {
		return lcRepository.findById(id);
	}

	public String findLcReferenceById(Integer id) {
		// return lcRepository.findLcReferenceById(id);
		return lcRepository.findById(id).getLcReference();
	}

	public List<Letterofcredit> findByStatus(Item status) {
		return lcRepository.findByStatus(status);
	}

	public List<Letterofcredit> findByImported(String imported) {
		return lcRepository.findByImported(imported);
	}

	public Letterofcredit save(Letterofcredit lc) {
		return lcRepository.save(lc);
	}

	public void delete(Letterofcredit lc) {
		lcRepository.delete(lc);
	}

	public List<Letterofcredit> findAll() {
		return lcRepository.findAll();
	}
}
