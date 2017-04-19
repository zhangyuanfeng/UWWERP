package com.bpt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractAmend;

/**
 * amend的数据
 * @author zhangxiuzhi
 *
 */
@Repository
public interface ContractAmendRepository extends JpaRepository<ContractAmend, Integer> {


}
