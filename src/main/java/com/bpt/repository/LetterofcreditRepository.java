package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface LetterofcreditRepository extends CrudRepository<Letterofcredit, Integer> {

	public Letterofcredit findById(Integer id);
	
	public String findLcReferenceById(Integer id);

	public List<Letterofcredit> findAll();
	public List<Letterofcredit> findByImported(String imported);

	public List<Letterofcredit> findByStatus(Item status);
	
	public Letterofcredit findByLcReference(String lcReference);
}
