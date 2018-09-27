package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.ReportComment;


@Repository
public interface ReportCommentRepository extends CrudRepository<ReportComment, Integer>{

	public ReportComment findById(Integer id);
	
	public List<ReportComment> findByReportNameAndKeyName(String reportName,String keyName);
}
