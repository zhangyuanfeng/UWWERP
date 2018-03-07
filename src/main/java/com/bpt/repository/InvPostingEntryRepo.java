package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.InvPostingEntry;

@Repository
public interface InvPostingEntryRepo extends CrudRepository<InvPostingEntry, Integer> {
	public InvPostingEntry findById(Integer id);
	
	public List<InvPostingEntry> findByPostFlag(Integer x);
	
	public InvPostingEntry findByInvNoAndAction(String invNO,String action);
	
	@Query(value = "select * from inv_posting_entry where post_flag < 0", nativeQuery = true)
	public List<InvPostingEntry> findByPostFlagFailed();
}
