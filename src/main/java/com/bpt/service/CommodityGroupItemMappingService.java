package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.CommodityGroup;
import com.bpt.entity.Item;
import com.bpt.repository.CommodityGroupItemMappingRepository;

@Service
public class CommodityGroupItemMappingService {

	@Autowired
	private CommodityGroupItemMappingRepository commodityGroupItemMappingRepository;

	public List<Item> findItemByCommodityGroup(CommodityGroup commodityGroup) {
		return commodityGroupItemMappingRepository.findItemByCommodityGroup(commodityGroup);
	}
}
