package com.bpt.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityMarketValue;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceIndex;
import com.bpt.repository.CommodityMarketValueRepository;
import com.bpt.repository.CommodityTypicalValueRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class CommodityMarketValueService {

	@Autowired
	private CommodityMarketValueRepository commodityMarketValueRepository;

	public CommodityMarketValue findById(int id) {
		return commodityMarketValueRepository.findById(id);
	}

	public CommodityMarketValue findByCommodity(Commodity commodity) {
		return commodityMarketValueRepository.findByCommodity(commodity);
	}
	
	public List<CommodityMarketValue> findAll(){
		return commodityMarketValueRepository.findAll();
	}
}
