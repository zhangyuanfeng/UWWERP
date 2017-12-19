package com.bpt.service;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.NoticeDebet;
import com.bpt.repository.NoticeDebetRepository;

@Service
public class NoticeDebetService {

	@Autowired
	private NoticeDebetRepository noticeDebetRepository;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;
	@Autowired
	private JdbcTemplate jdbcTemplate;

	public NoticeDebet save(NoticeDebet noticeDebet) {
		if (noticeDebet.getDebetNoticeRef() == null || noticeDebet.getDebetNoticeRef().isEmpty()) {
			noticeDebet.setDebetNoticeRef(getNoticeDebetRef());
		}
		return noticeDebetRepository.save(noticeDebet);

	}

	// 规则：PSU(取Default Company的Code)年月日+流水-DN ， 如PSU17121501/DN
	private String getNoticeDebetRef() {
		String companyCode = applicationConfiguration.getDefaultIntLE().getCompanyCode();

		SimpleDateFormat dateFormater = new SimpleDateFormat("yyMMdd");
		String dateCode = dateFormater.format(new Date());

		DecimalFormat decimalFormater = new DecimalFormat("00"); 
		String sql = "select count(n.id)+1 from notice_debet n where DATE_FORMAT(n.create_time, '%Y-%m-%d')=DATE_FORMAT(NOW(), '%Y-%m-%d')";
		String streamCode = decimalFormater.format(jdbcTemplate.queryForObject(sql, Integer.class));

		String suffixCode = "/DN";

		return companyCode + dateCode + streamCode + suffixCode;
	}

	public List<NoticeDebet> findAll() {
		return (List<NoticeDebet>) noticeDebetRepository.findAll();
	}

	public NoticeDebet findById(Integer id) {
		return noticeDebetRepository.findById(id);
	}
}
