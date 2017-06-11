package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.Loi;

@Repository
public interface LoiRepository extends CrudRepository<Loi, Integer> {

	public List<Loi> findAll();
	
	public Loi findById(Integer id);

	public List<Loi> findByStatus(Item status);

	public List<Loi> findByContract(Contract contract);
}
