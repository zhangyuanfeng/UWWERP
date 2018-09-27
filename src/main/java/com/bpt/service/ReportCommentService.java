package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.ReportComment;
import com.bpt.repository.ActivityControlRepository;
import com.bpt.repository.ReportCommentRepository;

@Service
public class ReportCommentService {

	@Autowired
	private ReportCommentRepository reportCommentRepository;

	public ReportComment findById(Integer id) {
		return reportCommentRepository.findById(id);

	}
	
	public List<ReportComment> findByReportNameAndKeyName(String reportName,String keyName){
		return reportCommentRepository.findByReportNameAndKeyName(reportName, keyName);
	}

	public ReportComment save(ReportComment reportComment) {
		return reportCommentRepository.save(reportComment);

	}

}
