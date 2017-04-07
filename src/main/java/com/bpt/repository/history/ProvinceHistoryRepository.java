package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ProvinceHistory;

@Repository
public interface ProvinceHistoryRepository extends BaseHistoryRepository<ProvinceHistory, Integer> {

	@Query(" SELECT count(p.id) from ProvinceHistory p where p.provinceId = ?1 ")
	public Integer countBySourceId(Integer id);

}
