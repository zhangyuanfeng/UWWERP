package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.Company;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.repository.LCResourceRepository;
import com.bpt.repository.LetterofcreditRepository;
import com.bpt.ui.view.physical.Contract.LC.search.LCRequest;
import com.bpt.ui.view.physical.Contract.LC.search.LCResponse;
import com.constant.ItemEnum;
import com.vaadin.server.VaadinSession;

@Service
public class LCService {

	@Autowired
	private LetterofcreditRepository lcRepository;
	@Autowired
	private LCResourceRepository lcResourceRepository;
	@Autowired
	private JdbcTemplate jdbcTemplate;
	/**
	 * sql�����·��
	 */
	// private static final String PATH =
	// Thread.currentThread().getContextClassLoader().getResource("").toString()
	// .replace("file:", "") + File.separator;

	private SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

	public List<LCResponse> findLCBySql(LCRequest request) {

		RowMapper<LCResponse> rowMappernew = new BeanPropertyRowMapper<LCResponse>(LCResponse.class);
		// String sql = StringUtils.file2String(new File(PATH + "viewsql" +
		// File.separator + "lc.sql"), "UTF-8");
		StringBuffer sql = new StringBuffer();
		sql.append(
				" SELECT letterofcredit.id AS 'lcId', letterofcredit.lc_reference AS 'lcNo', letterofcredit.lc_date AS 'lcDate', "
						+ "	letterofcredit.lc_amount AS 'amount',CONCAT('+',letterofcredit.positive_tolerance,'%/-',letterofcredit.negative_tolerance,'%') tolerance, ROUND(letterofcredit.lc_amount*(100+letterofcredit.positive_tolerance)/100,2) maxamount, letterofcredit.actual_lc_expiry_date AS 'expiryDate',ur.userid AS 'creater', "
						+ "	letterofcredit.doc_recive_date AS 'documentsPresentationDate', 	CASE WHEN letterofcredit.presentation_basis = 116 AND letterofcredit.doc_presentation_days IS NOT NULL AND AResourceR.issue_date is NOT NULL THEN "
						+ "	DATE_ADD(AResourceR.issue_date, INTERVAL letterofcredit.doc_presentation_days DAY) ELSE "
						+ "	CASE WHEN letterofcredit.presentation_basis = 117 AND letterofcredit.doc_presentation_days IS NOT NULL AND letterofcredit.lc_date  is NOT NULL THEN "
						+ "	DATE_ADD(letterofcredit.lc_date, INTERVAL letterofcredit.doc_presentation_days DAY) END END AS 'dueDate', "
						+ "	letterofcredit.doc_presentation_days AS 'presentDate', 	letterofcredit.presentation_basis AS 'presentBais', "
						+ "	letterofcredit.create_time AS 'keyinDate', 	letterofcredit.update_time AS 'updateDate', 	"
						+ " statusitem. NAME AS 'lxStatus', 	settlementitem. NAME AS 'settlementTimes', "
						+ "	beneficiarycompany.company_name AS 'beneficiary', "
						+ " applicantcompany.company_name AS 'applicant', "
						+ " counterCompanyCodecompany.company_name AS 'counterCompanyCode', "
						+ "	issuingBankcompany.company_code AS 'issuingBank', AResourceR.commodity_name AS 'commodity', "
						+ "	AResourceR.resource_ref AS 'resourceRef', AResourceR.provisional_price AS 'price', "
						+ " AResourceR.importProvInvPmtDueDate AS importProvInvPmtDueDate, "
						+ "	AResourceR.presented_docs_action_date AS presentedDocsActionDate,"
						+ " AResourceR.contract_id AS 'contractRef', AResourceR.regardAs, AResourceR.userid AS 'finaceOperater', 	AResourceR.team_name AS 'group', "
						+ "	AResourceR.payment_due_date AS 'latestLCIssueDate', AResourceR.payment_term_id AS payment_term_id, 	"
						+ " AResourceR.amount AS 'payment_amount', AResourceR.weight AS 'bl_weight', AResourceR.issue_date AS 'bl_date', AResourceR.ship AS 'vessel', "
						+ " mvt.vessel_movement AS 'vesselMovement', lcquantity.quantity AS 'quantity', advBankcompany.company_name AS 'advisingBank' "
						+ " FROM letterofcredit LEFT JOIN item statusitem ON statusitem.id = letterofcredit.status_id "
						+ " LEFT JOIN item settlementitem ON settlementitem.id = letterofcredit.settlement_times"
						+ " LEFT JOIN `user` ur ON ur.id = letterofcredit.create_by "
						+ " LEFT JOIN company beneficiarycompany ON beneficiarycompany.id = letterofcredit.counterparty_id"
						+ " LEFT JOIN company applicantcompany ON applicantcompany.id = letterofcredit.applicant"
						+ " LEFT JOIN company counterCompanyCodecompany ON counterCompanyCodecompany.id = letterofcredit.counterparty_id"
						+ " LEFT JOIN company issuingBankcompany ON issuingBankcompany.id = letterofcredit.issue_bank_id"
						+ " LEFT JOIN company advBankcompany ON advBankcompany.id = letterofcredit.advising_bank"
						+ " LEFT JOIN (SELECT lrm.lc_id, cf.presented_docs_action_date, GROUP_CONCAT(CASE c.role_id  "
						+ " WHEN 1 THEN 	cr.resource_ref ELSE cont.resource_ref END SEPARATOR '/ ' ) AS resource_ref, CASE c.role_id   WHEN 1 THEN 	cr.ship ELSE cont.ship END ship,"
						+ " case when minpd.importProvInvPmtDueDate is not null then minpd.importProvInvPmtDueDate else minfpd.importProvInvPmtDueDate end AS importProvInvPmtDueDate, "
						+ " group_concat(lrm.provisional_price SEPARATOR '/' ) AS provisional_price, "
						+ " group_concat( cm.`name` SEPARATOR '/') AS commodity_name, c.contract_id, rc.company_name_cn regardAs, c.payment_due_date, c.payment_term_id, "
						+ "	ct.team_name, ct.id, u.userid,c.id as contractId, c.trader_id,c.profit_center_id,c.cost_center,SUM(cp.amount) amount, SUM(rbl.weight) weight, rbl.issue_date "						
						+ " FROM lc_resource_mapping lrm LEFT JOIN contractresource cr ON lrm.resource_id = cr.id "
						+ "	LEFT JOIN contractresource cont ON cont.id = cr.counterparty_resource 	"
						
						+ " LEFT JOIN contract_payment cp ON lrm.lc_id=cp.lc "
						+ " LEFT JOIN (SELECT blr.resource_id,bl.issue_date, SUM(weight) weight FROM bl_resource_mapping blr LEFT JOIN ladingbill bl ON blr.bl_id=bl.id GROUP BY blr.resource_id"
						+ " ) rbl ON lrm.resource_id=rbl.resource_id "
						
						+ " LEFT JOIN "
						+ " (select icimv.contract_id as cid,min(cp.payment_due_date) as importProvInvPmtDueDate "
						+ " from "
						+ " inv_contract_id_match_view icimv "
						+ " JOIN contract_invoice ci on icimv.inv_id = ci.id and ci.invoice_status_id in (63,64,152,153,154)  and invoice_type_id = 141  " //-- prov -- approved completed received sent customer_confirmed
						+ " JOIN contract_payment_detail cpd on cpd.contract_invoice_id = ci.id "
						+ " JOIN contract_payment cp on cp.id = cpd.payment_id and cp.payment_status in (36,37,38,246) "
						+ " group by icimv.contract_id) minpd on minpd.cid = cont.contract_id" 
						+ " LEFT JOIN "
						+ " (select icimv.contract_id as cid,min(cp.payment_due_date) as importProvInvPmtDueDate "
						+ " from "
						+ " inv_contract_id_match_view icimv "
						+ " JOIN contract_invoice ci on icimv.inv_id = ci.id and ci.invoice_status_id in (63,64,152,153,154)  and invoice_type_id = 156  " //-- final -- approved completed received sent customer_confirmed
						+ " JOIN contract_payment_detail cpd on cpd.contract_invoice_id = ci.id "
						+ " JOIN contract_payment cp on cp.id = cpd.payment_id and cp.payment_status in (36,37,38,246) "
						+ " group by icimv.contract_id) minfpd on minfpd.cid = cont.contract_id" 
						+ " LEFT JOIN commodity cm ON cm.id = cr.commodity_id "
						+ "	LEFT JOIN contract c on c.id = cr.contract_id "
						+ "	LEFT JOIN company rc on rc.id = c.regard_counterparty_id "
						+ "	LEFT JOIN company_team ct ON ct.id = c.cost_center "
						+ "	LEFT JOIN `user` u ON u.id = c.operation_user_id  "
						+ " LEFT JOIN (SELECT f.event_link_id AS contract_id, min(f.action_date) as presented_docs_action_date"
						+ "	FROM contract_event_file f LEFT JOIN item t on f.attachment_type = t.id "
						+ " WHERE t.`name` = 'Presented Docs' AND f.event_link_type = 'Contract'	GROUP BY f.event_link_id)cf ON cf.contract_id = c.id"
						+ "	GROUP BY lrm.lc_id 	ORDER BY lrm.lc_id )"
						+ " AResourceR ON AResourceR.lc_id = letterofcredit.id  LEFT JOIN (SELECT SUM( lc_resource_mapping.qunatity ) AS quantity,"
						+ "	lc_resource_mapping.lc_id 	FROM lc_resource_mapping GROUP BY lc_resource_mapping.lc_id ) lcquantity "
						+ " ON lcquantity.lc_id = letterofcredit.id  LEFT JOIN ( SELECT l.`lc_id`,	GROUP_CONCAT( cs.vessel_movement SEPARATOR '/ ') "
						+ " vessel_movement FROM `lc_resource_mapping` l LEFT OUTER JOIN "
						+ " (SELECT r.`id`, s.`event_id`, CASE WHEN s.vessel_movement IS NOT NULL THEN s.vessel_movement "
						+ " WHEN r.laycan_end_date IS NOT NULL THEN CONCAT( 'Latest Laycan Date ', DATE_FORMAT( r.laycan_end_date, '%Y-%m-%d' ) ) "
						+ " WHEN r.latest_shipment_date IS NOT NULL THEN CONCAT( 'Latest Shipment Date ', DATE_FORMAT( r.latest_shipment_date, 	"
						+ "	'%Y-%m-%d' ) ) 	ELSE '' END vessel_movement FROM `contractresource` r LEFT OUTER JOIN"
						+ " ( SELECT e.`contractresource_id`, e.`event_id`, CONCAT( e.`detail`, ' ', DATE_FORMAT(e.`event_time`, '%Y-%m-%d') )"
						+ "	 vessel_movement FROM (SELECT MAX(`id`) id 	FROM  `contract_shipment_event` WHERE event_id =  "
						+ ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getId()
						+ " GROUP BY `contractresource_id` ) g LEFT OUTER JOIN `contract_shipment_event` e ON e.`id` = g.id 	) s"
						+ " ON s.contractresource_id = r.`id` 	ORDER BY r.`id` ) cs ON cs.id = l.resource_id GROUP BY	l.`lc_id` ) "
						+ " mvt ON mvt.lc_id = letterofcredit.id  WHERE	1 = 1 ");
		
		//团队
		if(request.getCompanyTeamId()!=null) {
			sql.append( " AND  AResourceR.profit_center_id = " + request.getCompanyTeamId()+" ");
		}
		
		// ��Դ�� Contract Reference
		if (request.getResourceRef() != null && !"".equals(request.getResourceRef().trim())) {
			sql.append(" and AResourceR.resource_ref like'%" + request.getResourceRef() + "%'");
		}
		// ��ͬ��Ctr No.
		if (request.getConractRef() != null && !"".equals(request.getConractRef().trim())) {
			sql.append(" and AResourceR.contract_id='" + request.getConractRef() + "'");
		}
		// ҵ��ԱOperation user
		if (request.getOperationUser() != null) {
			sql.append(" and AResourceR.userid=" + request.getOperationUser().getId());
		}

		// �ͻ�Counter party
		if (request.getCounterParty() != null) {
			sql.append(" and counterCompanyCodecompany.id=" + request.getCounterParty().getId());
		}
		// �Ƶ����ڴ�Key-in Date From
		if (request.getKeyInDateFrom() != null) {
			sql.append(" and letterofcredit.create_time>'" + format.format(request.getKeyInDateFrom()) + "'");
		}
		// �Ƶ����ڴ�Key-in Date To
		if (request.getKeyInDateTo() != null) {
			sql.append(" and letterofcredit.create_time>'" + format.format(request.getKeyInDateTo()) + "'");
		}
		// ��ٸ������� DUE DATE
		if (request.getDueDate() != null) {
			sql.append(" and letterofcredit.due_date = '" + format.format(request.getDueDate()) + "'");
		}
		// ����״̬ Documents presentation status
		if (request.getDocPresentationStatus() != null && !"".equals(request.getDocPresentationStatus().trim())) {
			if ("Y".equals(request.getDocPresentationStatus())) {
				sql.append(" and letterofcredit.doc_recive_date IS NOT NULL");
			}
			if ("N".equals(request.getDocPresentationStatus())) {
				sql.append(" and letterofcredit.doc_recive_date IS NULL");
			}
		}
		// ����֤״̬ L/C Status
		if (request.getStatus() != null) {
			sql.append(" and statusitem.id=" + request.getStatus().getId());
		}
		// ����֤״̬ ������
		if (request.getLcstatus() != null) {
			sql.append(" and letterofcredit.imported='" + request.getLcstatus() + "'");
		}
		// ��֤���ڴ� Issuing date From
		if (request.getIssuingDateFrom() != null) {
			sql.append(" and letterofcredit.lc_date>'" + format.format(request.getIssuingDateFrom()) + "'");
		}
		// ��֤���ڴ� Issuing date To
		if (request.getIssuingDateTo() != null) {
			sql.append(" and letterofcredit.lc_date<'" + format.format(request.getIssuingDateTo()) + "'");
		}
		// ����֤�� L/c No.
		if (request.getLcNo() != null && !"".equals(request.getLcNo().trim())) {
			sql.append(" and letterofcredit.lc_reference='" + request.getLcNo() + "'");
		}
		// ��֤���� Issuing bank
		if (request.getIssuingBank() != null) {
			sql.append(" and issuingBankcompany.id=" + request.getIssuingBank().getId());
		}
		// ���񾭰� finace operater
		if (request.getFinaceOperater() != null) {
			sql.append(" and AResourceR.userid=" + request.getFinaceOperater().getId());
		}
		// ����Group
		if (request.getGroup() != null) {
			sql.append(" and AResourceR.team_id=" + request.getGroup().getId());
		}
		// Ʒ��Commodity
		if (request.getCommodity() != null) {
			sql.append(" and AResourceR.commodity_name like '%" + request.getCommodity().getName() + "'%");
		}

		sql.append(" order by letterofcredit.create_time desc ");
		
		System.out.println(sql.toString());
		return jdbcTemplate.query(sql.toString(), rowMappernew);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
	public Letterofcredit findById(Integer id) {
		return lcRepository.findById(id);
	}

	public Letterofcredit findByLcReference(String lcReference) {
		return lcRepository.findByLcReference(lcReference);
	}

	public String findLcReferenceById(Integer id) {
		// return lcRepository.findLcReferenceById(id);
		return lcRepository.findById(id).getLcReference();
	}
	
	public String findResourceReferenceByLC(Letterofcredit lc) {
		List<LcResourceMapping> lcresourceMappings = lcResourceRepository.findByLetterofcredit(lc);
		Set<String> resourceNoSet = new HashSet<String>();
		for (LcResourceMapping LcResourceMapping : lcresourceMappings) {
			if (LcResourceMapping.getResource() != null) {
				Contractresource tmp;
				if (LcResourceMapping.getResource().getCounterpartyResource() != null)
					tmp = LcResourceMapping.getResource().getCounterpartyResource();
				else
					tmp = LcResourceMapping.getResource();
				if (!resourceNoSet.contains(tmp.getResourceRef())) {
					resourceNoSet.add(tmp.getResourceRef());
				}
			}
		}
		
		StringJoiner resourceJoiner = new StringJoiner("/");
		resourceNoSet.forEach(resourceJoiner::add);
		return resourceJoiner.toString();
	}
	
	public String findVesselNameByLC(Letterofcredit lc) {
		List<LcResourceMapping> lcresourceMappings = lcResourceRepository.findByLetterofcredit(lc);
		Set<String> resourceNoSet = new HashSet<String>();
		for (LcResourceMapping LcResourceMapping : lcresourceMappings) {
			if (LcResourceMapping.getResource() != null && !resourceNoSet.contains(LcResourceMapping.getResource().getShipName())) {
				resourceNoSet.add(LcResourceMapping.getResource().getShipName());
			}
		}
		
		StringJoiner resourceJoiner = new StringJoiner("/");
		resourceNoSet.forEach(resourceJoiner::add);
		return resourceJoiner.toString();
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

	public String findResourceRefByLcId(int parseInt) {
		Letterofcredit letterofcredit = lcRepository.findById(parseInt);
		List<LcResourceMapping> list = lcResourceRepository.findByLetterofcredit(letterofcredit);
		StringBuffer name = new StringBuffer();
		for (LcResourceMapping lc : list) {
			if (lc.getResource().getResourceRef() != null || !lc.getResource().getResourceRef().equals("")) {
				name.append(lc.getResource().getResourceRef()).append("/");
			}
		}
		if (name.length() > 0) {
			name.deleteCharAt(name.length() - 1);
		}
		return name.toString();
	}
	
	public List<Letterofcredit> findActiveLCByIssueBank(Integer bankid){
		return lcRepository.findActiveLCByIssueBank(bankid);
	}
	
	public List<Letterofcredit> findActiveLCByIssueBankAndLCType(Integer bankid,Integer lcTypeid){
		return lcRepository.findActiveLCByIssueBankAndLCType(bankid, lcTypeid);
	}
	
	public List<Letterofcredit> findActiveLCByIssueBankOrderByLCType(Integer bankid){
		return lcRepository.findActiveLCByIssueBankOrderByLCType(bankid);
	}
	
	public List<Letterofcredit> findByStatusAndIssueBank(Item status,Company bank){
		return lcRepository.findByStatusAndIssueBank(status, bank);
	}
	
	public List<Letterofcredit> findByStatusAndIssueBankAndLCType(Item status,Company bank,Item lcType){
		return lcRepository.findByStatusAndIssueBankAndLcType(status, bank, lcType);
	}
}
