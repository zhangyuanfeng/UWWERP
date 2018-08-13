package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractResourceReportCmmt;
import com.bpt.repository.ContractResourceReportCmmtRepository;

@Service
public class ContractResourceReportCmmtService {

	@Autowired
	private ContractResourceReportCmmtRepository crrcRepository;
	
	public ContractResourceReportCmmt findByResourceIdAndReportCommentName(Integer resourcrId,String cmmtName){
		return crrcRepository.findByResourceIdAndReportCommentName(resourcrId, cmmtName);
	}
	
	public ContractResourceReportCmmt save(ContractResourceReportCmmt crrc){
		return crrcRepository.save(crrc);
	}
}
