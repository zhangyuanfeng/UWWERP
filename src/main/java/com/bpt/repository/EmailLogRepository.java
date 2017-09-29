package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.EmailLog;

@Repository
public interface EmailLogRepository extends CrudRepository<EmailLog, Integer> {

	public List<EmailLog> findByLinkIdAndLinkTypeOrderBySendTimeDesc(Integer linkId, String linkType);

	public List<EmailLog> findByLinkId(Integer linkId);

}
