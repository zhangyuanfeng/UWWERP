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
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.repository.LCResourceRepository;
import com.bpt.repository.LetterofcreditRepository;
import com.bpt.ui.view.physical.Contract.LC.search.LCRequest;
import com.bpt.ui.view.physical.Contract.LC.search.LCResponse;
import com.bpt.util.StringUtils;

@Service
public class LCService {

	@Autowired
	private LetterofcreditRepository lcRepository;
	@Autowired
	private LCResourceRepository lcResourceRepository;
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
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		// 资源号 Contract Reference
		if (request.getResourceRef() != null && !"".equals(request.getResourceRef().trim())) {
			sql += " and ref.resource_ref='" + request.getResourceRef() + "'";
		}
		// 合同号Ctr No.
		if (request.getConractRef() != null && !"".equals(request.getConractRef().trim())) {
			sql += " and ref.contract_id='" + request.getConractRef() + "'";
		}
		// 业务员Operation user
		if (request.getOperationUser() != null) {
			sql += " and ref.operationuser_id=" + request.getOperationUser().getId();
		}
		
		// 客户Counter party
		if (request.getCounterParty() != null) {
			sql += " and counterCompanyCodecompany.id=" + request.getCounterParty().getId();
		}
		// 制单日期从Key-in Date From
		if (request.getKeyInDateFrom() != null) {
			sql += " and letterofcredit.create_time>'" + format.format(request.getKeyInDateFrom()) + "'";
		}
		// 制单日期从Key-in Date To
		if (request.getKeyInDateTo() != null) {
			sql += " and letterofcredit.create_time>'" + format.format(request.getKeyInDateTo()) + "'";
		}
		// 最迟付款日期 DUE DATE
		if (request.getDueDate() != null) {
			sql += " and letterofcredit.due_date = '" + format.format(request.getDueDate()) + "'";
		}
		// 到单状态 Documents presentation status
		if (request.getDocPresentationStatus() != null && !"".equals(request.getDocPresentationStatus().trim())) {
			if ("Y".equals(request.getDocPresentationStatus())) {
				sql += " and letterofcredit.doc_recive_date IS NOT NULL";
			}
			if ("N".equals(request.getDocPresentationStatus())) {
				sql += " and letterofcredit.doc_recive_date IS NULL";
			}
		}
		// 信用证状态 L/C Status
		if (request.getStatus() != null) {
			sql += " and statusitem.id=" + request.getStatus().getId();
		}
		// 信用证状态 进出口
		if (request.getLcstatus() != null) {
			sql += " and letterofcredit.imported='" + request.getLcstatus() + "'";
		}
		// 开证日期从 Issuing date From
		if (request.getIssuingDateFrom() != null) {
			sql += " and letterofcredit.lc_date>'" + format.format(request.getIssuingDateFrom()) + "'";
		}
		// 开证日期从 Issuing date To
		if (request.getIssuingDateTo() != null) {
			sql += " and letterofcredit.lc_date<'" + format.format(request.getIssuingDateTo()) + "'";
		}
		// 信用证号 L/c No.
		if (request.getLcNo() != null && !"".equals(request.getLcNo().trim())) {
			sql += " and letterofcredit.lc_reference='" + request.getLcNo() + "'";
		}
		// 开证银行 Issuing bank
		if (request.getIssuingBank() != null) {
			sql += " and issuingBankcompany.id=" + request.getIssuingBank().getId();
		}
		// 财务经办 finace operater
		if (request.getFinaceOperater() != null) {
			sql += " and ref.operationuser_id=" + request.getFinaceOperater().getId();
		}
		// 部门Group
		if (request.getGroup() != null) {
			sql += " and ref.team_id=" + request.getGroup().getId();
		}
		// 品名Commodity
		if (request.getCommodity() != null) {
			sql += " and ref.commodity_id=" + request.getCommodity().getId();
		}

		return jdbcTemplate.query(sql, rowMappernew);
	}

	public Letterofcredit findById(Integer id) {
		return lcRepository.findById(id);
	}
	
	public  Letterofcredit findByLcReference(String lcReference){
		return lcRepository.findByLcReference(lcReference);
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
		if(lc.getEditTimes()== null){
			lc.setEditTimes(0);
		}
		return lcRepository.save(lc);
	}

	public void delete(Letterofcredit lc) {
		lcRepository.delete(lc);
	}

	public List<Letterofcredit> findAll() {
		return lcRepository.findAll();
	}

	public String findResourceRefByLcId(int parseInt) {
		Letterofcredit letterofcredit = lcRepository.findById(parseInt);
		List<LcResourceMapping> list = lcResourceRepository.findByLetterofcredit(letterofcredit);
		StringBuffer name=new StringBuffer();
		for(LcResourceMapping lc:list){
			if(lc.getResource().getResourceRef()!=null ||!lc.getResource().getResourceRef().equals("")){
				name.append(lc.getResource().getResourceRef()).append("/");
			}
		}
		if (name.length() > 0){
			name.deleteCharAt(name.length()-1);
		}
		return name.toString();
	}
}
