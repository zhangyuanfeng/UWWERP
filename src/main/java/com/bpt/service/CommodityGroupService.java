package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.CommodityGroup;
import com.bpt.repository.CommodityGroupRepository;

@Service
public class CommodityGroupService {

	@Autowired
	private CommodityGroupRepository commodityGroupRepository;

	public List<CommodityGroup> findAll() {
		return commodityGroupRepository.findAll();
	}
}
