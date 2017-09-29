package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeProduct;

@Repository
public interface DerivativeProductRepository extends CrudRepository<DerivativeProduct, Integer> {

	public DerivativeProduct findById(Integer id);
	
	@Query("select t from DerivativeProduct t where lower(t.productCode)= lower(:code)")
    public DerivativeProduct findByCode(@Param("code") String code);
	
	public List<DerivativeProduct> findByProductTypeId(Integer productType);
	
	public List<DerivativeProduct> findByFutureGroup(Integer futureGroup);
	
	@Query("select t from DerivativeProduct t where t.productCode like :date and t.futureGroup = :futureGroup order by productCode desc")
	public List<DerivativeProduct> findByDateAndFutureGroup(@Param("date") String date, @Param("futureGroup") Integer futureGroup);
	
	public List<DerivativeProduct> findAll();
}
