package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ControlGroup;
@Repository

public interface ControlGroupRepository extends CrudRepository<ControlGroup, Integer> {
	public ControlGroup findByName(String name);
}
