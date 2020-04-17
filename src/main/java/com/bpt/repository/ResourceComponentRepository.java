package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Commodity;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;

/**
 * @author zyf
 *
 */
@Repository

public interface ResourceComponentRepository extends CrudRepository<ResourceComponent, Integer> {

	public ResourceComponent findById(Integer id);
	
	public ResourceComponent findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	@Query("select r FROM ResourceComponent r where r.contractresource = ?1 AND r.event = ?2 order by r.priceComponent.componentType,r.priceComponent.sort ")
	public List<ResourceComponent> findByContractresourceAndEvent(Contractresource contractresource,
			ContractShipmentEvent event);
	
	public List<ResourceComponent> findByContractresourceAndPriceComponent(Contractresource contractresource,
			PriceIndex priceComponent) ;
	
	public List<ResourceComponent> findByContractresourceAndComponentValueStage(Contractresource contractresource,
            String componentValueStage) ;
	
	@Query("select r FROM ResourceComponent r where r.contractresource = ?1 AND r.event = ?2 AND r.value > 0 order by r.priceComponent.componentType,r.priceComponent.sort ")
	public List<ResourceComponent> findByContractresourceAndEventOrderByPriceComponent_ComponentType_Id(Contractresource contractresource,
			ContractShipmentEvent event);
	
	@Query("select r FROM ResourceComponent r where r.contractresource = ?1 AND r.componentValueStage like ?2 AND r.value > 0 order by r.priceComponent.componentType,r.priceComponent.sort ")
	public abstract List<ResourceComponent> findByContractresourceAndStageOrderByPriceComponent_ComponentType_Id(Contractresource paramContractresource, String paramString);

	@Query("select r FROM ResourceComponent r where r.contractresource = ?1 AND r.componentValueStage like ?2 AND r.value > 0 AND r.priceComponent IN ?3 ")
	public abstract List<ResourceComponent> findPriceCountByContractresourceAndStage(Contractresource paramContractresource, String paramString, List<PriceIndex> indexs);

	
	public ResourceComponent findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(Contractresource contractresource,
			Ladingbill bl, DisportDeclaration disportDeclaration, PriceIndex priceComponent);
	
	public List<ResourceComponent> findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(Contractresource contractresource,
			ContractShipmentEvent event,Ladingbill bl, DisportDeclaration disportDeclaration, PriceIndex priceComponent);
	
	public List<ResourceComponent> findByContractresourceAndEventAndBlAndDisportDeclaration(Contractresource contractresource,
			ContractShipmentEvent event,Ladingbill bl, DisportDeclaration disportDeclaration);

	public List<ResourceComponent> findByContractresourceAndComponentValueStageAndPriceComponent(Contractresource contractresource,String componentValueStage, PriceIndex priceComponent);
	
	@Query(value = "select * from resource_component where contractresource_id = ?1 AND event_id = ?2 AND component_id = ?3" ,nativeQuery=true)
	public ResourceComponent findByContractresourceAndEventAndPriceComponent(Integer contractresource,
			Integer event, Integer priceComponent);

	public List<ResourceComponent> findAll();
	
	public ResourceComponent findByContractresourceAndBlAndEventAndPriceComponent(Contractresource contractresource,
			Ladingbill bl, ContractShipmentEvent event, PriceIndex priceComponent);

	@Transactional
	public void deleteByContractresource(Contractresource resource);
	
	@Transactional
	public void deleteByDisportDeclaration(DisportDeclaration dd);
	
	@Transactional
	public void deleteByContractresourceAndComponentValueStage(Contractresource contractresource, String componentValueStage);
	
	@Transactional
	public void deleteByBl(Ladingbill bl);

	@Query("select distinct r.priceComponent FROM ResourceComponent r WHERE r.contractresource=?1 AND NOT EXISTS (select c FROM CommodityTypicalValue c WHERE c.priceComponent = r.priceComponent AND c.commodityId =?2)")
	public List<PriceIndex> QueryDistinctCompontByContractresource(Contractresource contractresource,
			Integer commodity);
	
	@Query("select distinct r.componentValueStage FROM ResourceComponent r WHERE r.contractresource=?1 ")
	public List<String> QueryDistinctComponetNameByContractresource(Contractresource contractresource);
	
	@Query("select r FROM ResourceComponent r WHERE r.bl=?1 and r.disportDeclaration is null")
	public List<ResourceComponent> findByBlAndNullDd(Ladingbill bl);
	
	@Query("select r FROM ResourceComponent r WHERE r.bl=?1 and r.priceComponent.componentType=?2")
	public List<ResourceComponent> findByBlAndComponentType(Ladingbill bl, Item componentType);
	
	@Query("select r FROM ResourceComponent r WHERE r.contractresource=?1 and r.priceComponent.componentType=?2  order by r.priceComponent.sort")
	public List<ResourceComponent> findByContractresourceAndComponentType(Contractresource contractresource, Item componentType);`
	
	@Query("select r FROM ResourceComponent r WHERE r.contractresource=?1 and r.componentValueStage = ?2 and r.priceComponent.componentType=?3  order by r.priceComponent.sort")
    public List<ResourceComponent> findByContractresourceAndComponentValueStageAndComponentType(Contractresource contractresource,String stage, Item componentType);
	
	@Query("select r FROM ResourceComponent r WHERE r.contractresource=?1")
	public List<ResourceComponent> findByContractresource(Contractresource contractresourcee);
	
	@Query("select r FROM ResourceComponent r WHERE r.bl=?1")
	public List<ResourceComponent> findByBl(Ladingbill bl);
	
	@Query("select r FROM ResourceComponent r WHERE r.disportDeclaration =?1")
	public List<ResourceComponent> findByDisportDeclaration(DisportDeclaration dd);
	
	@Query("select r FROM ResourceComponent r WHERE r.contractresource=?1 and r.priceComponent.componentType=?2 and lower(r.componentValueStage)=?3")
	public List<ResourceComponent> findByContractresourceAndComponentTypeAndComponentValueStage(Contractresource contractresource, Item componentType,
			String componentValueStage);
	
	@Query("select r FROM ResourceComponent r WHERE r.bl=?1 and r.priceComponent=?2 and lower(r.componentValueStage)=?3")
	public List<ResourceComponent> findByBlAndPriceComponentAndComponentValueStage(Ladingbill bl, PriceIndex priceComponent, String componentValueStage);
	
	@Query("select r FROM ResourceComponent r WHERE r.contractresource=?1 and r.priceComponent=?2 and lower(r.componentValueStage)=?3")
	public List<ResourceComponent> findByContractresourceAndPriceComponentAndComponentValueStage(Contractresource contractresource, PriceIndex priceComponent, String componentValueStage);

}
