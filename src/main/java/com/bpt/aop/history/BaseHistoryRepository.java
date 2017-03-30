package com.bpt.aop.history;

import java.io.Serializable;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseHistoryRepository<T, ID extends Serializable> extends CrudRepository<T, ID> {

	/**
	 * 这个方法，需要根据具体的情况使用HQL来处理即可
	 * 
	 * @param id
	 * @return
	 */
	public Integer countBySourceId(Integer id);

}
