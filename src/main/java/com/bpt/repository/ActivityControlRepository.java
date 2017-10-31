package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.CompanyTeam;


@Repository
public interface ActivityControlRepository extends CrudRepository<ActivityControl, Integer>{

	public ActivityControl findById(Integer id);
	
	public ActivityControl findByTeamIdAndProcessName(CompanyTeam teamId,String processName);
}
