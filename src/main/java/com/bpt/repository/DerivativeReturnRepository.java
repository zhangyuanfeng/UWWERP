package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import com.bpt.entity.DerivativeReturn;
import com.bpt.entity.Item;


@Repository
public interface DerivativeReturnRepository extends CrudRepository<DerivativeReturn, Integer>{

	public DerivativeReturn findById(Integer id);
	
	public DerivativeReturn findByProductAndProductMonth(Item product,Integer month);
	
}
