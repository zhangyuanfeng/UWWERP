package com.bpt.repositorySHARE;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Item;
import com.bpt.entity.PriceIndex;

@Repository
public interface PriceIndexRepository extends CrudRepository<PriceIndex, Integer> {

	public PriceIndex findById(Integer id);

	public PriceIndex findByComponentCode(String componentCode);

	@Query("select t from PriceIndex t where lower(t.componentCode)= :code")
	public PriceIndex findByCode(@Param("code") String code);

	@Query("select t from PriceIndex t where t.componentType in ?1")
	public List<PriceIndex> findByComponentTypes(List<Item> types);
	
	public List<PriceIndex> findByComponentType(Item type);

	@Query("select t from PriceIndex t order by t.componentCode ")
	public List<PriceIndex> findAllOrderByComponentCode();

	public List<PriceIndex> findAll();

	public List<PriceIndex> findByComponentDesc(String componentDesc);

	@Query("select t from PriceIndex t where t.componentType != ?1 order by t.componentCode ")
	public List<PriceIndex> findAllExcludePhysicsOrderByComponentCode(Item physics);

	@Query("select t from PriceIndex t where lower(t.componentCode) like %?1% and t.componentType != ?2 order by t.componentCode ")
	public List<PriceIndex> findByComponentCodeExcludePhysicsOrderByComponentCode(String componentCode, Item physics);

	public List<PriceIndex> findByPdfFileName(String pdfFileName);
	
	public PriceIndex findByPdfFileNameAndPdfPathDescription(String pdfFileName,String pdfPathDescription);
	
	public PriceIndex findByComponentNameAndComponentType(String componentName, Item componentType);

	public List<PriceIndex> findByComponentTypeAndComponentDesc(Item gourpid, String indexDesc);
}
