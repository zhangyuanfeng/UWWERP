package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ResourceAuditData;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourceComponentPenalty;
import com.bpt.repository.ResourceAuditDataRepository;
import com.bpt.repository.ResourceComponentPenaltyRepository;

@Service
public class ResourceAuditDataService {

	@Autowired
	private ResourceAuditDataRepository resourceAuditDataRepository;

	public ResourceAuditData findById(Integer id) {
		return resourceAuditDataRepository.findOne(id);
	}

	
	public ResourceAuditData save(ResourceAuditData object) {
		return resourceAuditDataRepository.save(object);
	}
	
	public void save(List<ResourceAuditData> objects){
		resourceAuditDataRepository.save(objects);
	}
}
