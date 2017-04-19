package com.bpt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractresourceAmend;



/**
 * amend 以后的资源信息
 * @author zhangxiuzhi
 *
 */
@Repository

public interface ContractresourceAmendRepository extends JpaRepository<ContractresourceAmend, Integer> {

	public ContractresourceAmend findById(Integer id);
	
}
