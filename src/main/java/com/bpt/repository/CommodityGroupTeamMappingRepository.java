package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.CommodityGroup;
import com.bpt.entity.CommodityGroupTeamMapping;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.User;

/**
 * 
 * @author 宋永
 *
 */
@Repository
public interface CommodityGroupTeamMappingRepository extends CrudRepository<CommodityGroupTeamMapping, Integer> {

	@Query("select m.companyTeam from CommodityGroupTeamMapping m where m.commodityGroup = ?1")
	public List<CompanyTeam> findCompanyTeamByCommodityGroup(CommodityGroup commodityGroup);
	
	@Query("select m.commodityGroup from CommodityGroupTeamMapping m where m.companyTeam = ?1")
	public List<CommodityGroup> findCommodityGroupByCompanyTeam(CompanyTeam companyTeam);

}
