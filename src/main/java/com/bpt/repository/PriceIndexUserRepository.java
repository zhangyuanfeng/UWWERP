package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.PriceIndex;
import com.bpt.entity.PriceIndexUser;
import com.bpt.entity.User;


@Repository
public interface PriceIndexUserRepository extends CrudRepository<PriceIndexUser, Integer>{
	
	@Query("select distinct t.priceIndex from PriceIndexUser t where t.user = ?1")
	public List<PriceIndex> getPriceIndexByUser(User user);
	
	@Transactional
	public void deleteByUser(User user);
	
}
