package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.FinAuditFile;


@Repository
public interface FinAuditFileRepository extends CrudRepository<FinAuditFile, Integer>{

	public FinAuditFile findById(Integer id);
	
}
