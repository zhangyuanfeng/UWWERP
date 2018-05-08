package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.CommodityGroup;
import com.bpt.entity.CompanyTeam;
import com.bpt.repository.CommodityGroupTeamMappingRepository;

@Service
public class CommodityGroupTeamMappingService {

	@Autowired
	private CommodityGroupTeamMappingRepository commodityGroupTeamMappingRepository;

	public List<CompanyTeam> findCompanyTeamByCommodityGroup(CommodityGroup commodityGroup) {
		return commodityGroupTeamMappingRepository.findCompanyTeamByCommodityGroup(commodityGroup);
	}

	public List<CommodityGroup> findCommodityGroupByCompanyTeam(CompanyTeam companyTeam) {
		return commodityGroupTeamMappingRepository.findCommodityGroupByCompanyTeam(companyTeam);
	}
}
