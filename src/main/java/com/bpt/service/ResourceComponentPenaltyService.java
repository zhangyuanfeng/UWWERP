package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourceComponentPenalty;
import com.bpt.repository.ResourceComponentPenaltyRepository;

@Service
public class ResourceComponentPenaltyService {

	@Autowired
	private ResourceComponentPenaltyRepository resourceComponentPenaltyRepository;

	public ResourceComponentPenalty findById(Integer id) {
		return resourceComponentPenaltyRepository.findOne(id);
	}

	public ResourceComponentPenalty findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return resourceComponentPenaltyRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public List<ResourceComponentPenalty> findByResourceComponent(ResourceComponent resourceComponent) {
		return resourceComponentPenaltyRepository.findByResourceComponent(resourceComponent);

	}

	public ResourceComponentPenalty save(ResourceComponentPenalty resourceComponentPenalty) {
		return resourceComponentPenaltyRepository.save(resourceComponentPenalty);

	}

	public void delete(ResourceComponentPenalty resourceComponentPenalty) {
		resourceComponentPenaltyRepository.delete(resourceComponentPenalty);
	}

	public void deleteByResourceComponent(ResourceComponent resourceComponent) {
		resourceComponentPenaltyRepository.deleteByResourceComponent(resourceComponent);
	}

}
