package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.ArrivalNotice;
import com.bpt.repository.ArrivalNoticeRepository;
import com.bpt.repository.LCResourceRepository;
import com.bpt.ui.view.finance.noticeofarrival.NoticeArrivalResponse;

@Service
public class ArrivalNoticeService {

	@Autowired
	private ArrivalNoticeRepository arrivalNoticeRepository;
	@Autowired
	private LCResourceRepository lcResourceRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public ArrivalNotice save(ArrivalNotice arrivalNotice) {
		return arrivalNoticeRepository.save(arrivalNotice);

	}

	public ArrivalNotice findById(Integer id) {
		return arrivalNoticeRepository.findById(id);

	}

	public List<ArrivalNotice> findAll() {
		return (List<ArrivalNotice>) arrivalNoticeRepository.findAll();
	}

	public List<NoticeArrivalResponse> findAllResponse() {
		RowMapper<NoticeArrivalResponse> noticeArrivalResponseMapper = new BeanPropertyRowMapper<>(
				NoticeArrivalResponse.class);

		String sql = "SELECT cg.resource_ref as resourceRef, cg.load_value as loadValue, "
				+ "	lc.lc_reference as lcReference, ps.`name` as paymentStatusName,"
				+ "	CONCAT(nu.lastname, nu.firstname) as noticeUserName, CONCAT(ou.lastname, ou.firstname) as noticeOperatorUserName,"
				+ "	CONCAT(cu.lastname, cu.firstname) as contractOperatorUserName,"
				+ "	n.notice_time as noticeDate, n.create_time as createDate, n.payment_due_date as paymentDueDate"
				+ "	FROM arrival_notice n" + "	LEFT JOIN user nu on nu.id = n.notice"
				+ "	LEFT JOIN user ou on ou.id = n.operator_id" + "	LEFT JOIN letterofcredit lc on lc.id = n.lc_id"
				+ "	LEFT JOIN contract_payment p on p.id = n.payment_id"
				+ "	LEFT JOIN item ps on ps.id = p.payment_status" + "	LEFT JOIN contract cr on cr.id = n.contract_id"
				+ "	LEFT JOIN user cu on cu.id = cr.operation_user_id" + "	LEFT JOIN (" + "		SELECT "
				+ "			cr.contract_id, "
				+ "			group_concat(cr.resource_ref separator ' / ') as resource_ref, "
				+ "			group_concat(cr.load_value separator ' / ') as load_value" + "		FROM ("
				+ "			SELECT r.contract_id, r.resource_ref, IFNULL(lv.load_value, cv.contract_value) as load_value"
				+ "			FROM contractresource r" + "			LEFT JOIN ("
				+ "				SELECT c.contractresource_id, c.value as contract_value"
				+ "				FROM resource_component c "
				+ "				LEFT JOIN price_index p on p.id = c.component_id"
				+ "				WHERE p.index_code = 'Fe' AND c.component_value_stage like '%Contract Value%'"
				+ "			)	cv on cv.contractresource_id = r.id" + "			LEFT JOIN ("
				+ "				SELECT c.contractresource_id, group_concat(c.`value` separator ' , ') as load_value"
				+ "				FROM resource_component c"
				+ "				LEFT JOIN price_index p on p.id = c.component_id"
				+ "				WHERE p.index_code = 'Fe' AND c.component_value_stage like '%Load%'"
				+ "				GROUP BY c.contractresource_id" + "			) lv on lv.contractresource_id = r.id"
				+ "		)cr GROUP BY cr.contract_id" + "	) cg on cg.contract_id = n.contract_id"
				+ "	ORDER BY n.create_time DESC";
		System.out.println(sql);
		return jdbcTemplate.query(sql, noticeArrivalResponseMapper);
	}

}
