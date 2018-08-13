package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractResourceReportCmmt;


@Repository
public interface ContractResourceReportCmmtRepository extends CrudRepository<ContractResourceReportCmmt, Integer>{
	
	public ContractResourceReportCmmt findById(Integer id);
	
	public ContractResourceReportCmmt findByResourceIdAndReportCommentName(Integer resourcrId,String cmmtName);
	
}
