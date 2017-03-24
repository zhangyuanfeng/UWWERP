package com.bpt.aop.history;

public interface BaseHistoryService {

	public Integer countBySourceId(Integer id);

	public void save(BaseEntityHistory entryHistory);

}
