package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.EmailLog;
import com.bpt.repository.EmailLogRepository;

@Service
public class EmailLogService {

	@Autowired
	private EmailLogRepository emailLogRepository;

	public List<EmailLog> findByLinkIdAndLinkType(Integer linkId, String linkType) {
		return emailLogRepository.findByLinkIdAndLinkTypeOrderBySendTimeDesc(linkId, linkType);
	}

	public List<EmailLog> findByLinkId(Integer linkId) {
		return emailLogRepository.findByLinkId(linkId);
	}

	public EmailLog save(EmailLog emailLog) {
		return emailLogRepository.save(emailLog);
	}
}
