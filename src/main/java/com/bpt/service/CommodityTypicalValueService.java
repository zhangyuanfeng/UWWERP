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
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceIndex;
import com.bpt.repository.CommodityTypicalValueRepository;
import com.bpt.repositorySHARE.CommodityTypicalValueShareRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class CommodityTypicalValueService {

	@Autowired
	private CommodityTypicalValueRepository commodityTypicalValueRepository;
	
	@Autowired
	private CommodityTypicalValueShareRepository commodityTypicalValueShareRepository;

	public CommodityTypicalValue findById(int id) {
		return commodityTypicalValueRepository.findById(id);
	}

	public CommodityTypicalValue findByTypicalValue(CommodityTypicalValue typicalValue) {
		if (typicalValue == null) {
			return null;
		}

		if (typicalValue.getCommodityId() == null) {
			return null;
		}

		if (typicalValue.getPriceComponent() == null || typicalValue.getPriceComponent().getId() == null) {
			return null;
		}

		return commodityTypicalValueRepository.findByTypicalValue(typicalValue.getCommodityId(),
				typicalValue.getPriceComponent().getId());
	}

	public List<CommodityTypicalValue> findByCommodity(Commodity commodity) {
		return commodityTypicalValueRepository.findByCommodityId(commodity.getId());
	}

	public List<CommodityTypicalValue> findByCommodityId(Integer commodity) {
		return commodityTypicalValueRepository.findByCommodityId(commodity);
	}
	
	public List<CommodityTypicalValue> findByPriceComponent(PriceIndex priceComponent) {
		return commodityTypicalValueRepository.findByPriceComponent(priceComponent);
	}

	public CommodityTypicalValue save(CommodityTypicalValue typicalValue) {
		
		if(typicalValue.getId()!=null) {
			CommodityTypicalValue shareCommdityTypeValue = commodityTypicalValueShareRepository.findById(typicalValue.getId());
			
			if(typicalValue.getMaxValue()!=null)
				shareCommdityTypeValue.setMaxValue(typicalValue.getMaxValue());
			else
				shareCommdityTypeValue.setMaxValue(null);
			if(typicalValue.getMinValue()!=null)
				shareCommdityTypeValue.setMinValue(typicalValue.getMinValue());
			else
				shareCommdityTypeValue.setMinValue(null);
			if(typicalValue.getStandardValue()!=null)
				shareCommdityTypeValue.setStandardValue(typicalValue.getStandardValue());
			else
				shareCommdityTypeValue.setStandardValue(null);
			commodityTypicalValueShareRepository.save(shareCommdityTypeValue);
		}else {
			commodityTypicalValueShareRepository.save(typicalValue);
		}
		
		return commodityTypicalValueRepository.save(typicalValue);
	}

	public void delete(CommodityTypicalValue typicalValue) {
		
		commodityTypicalValueShareRepository.delete(typicalValue);
		
		commodityTypicalValueRepository.delete(typicalValue);
	}

	public List<CommodityTypicalValue> findAll() {
		return commodityTypicalValueRepository.findAll();
	}

	public List<CommodityTypicalValue> queryByCondition(List<Condition> conditionList) {
		return commodityTypicalValueRepository.findAll(new Specification<CommodityTypicalValue>() {
			@Override
			public Predicate toPredicate(Root<CommodityTypicalValue> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

				// 条件集合
				List<Predicate> predicateList = new ArrayList<Predicate>();
				// 其他条件
				for (Condition condition : conditionList) {
					// 获取范围类型
					int scopeType = condition.getScopeType();
					if (scopeType == 4) {// 4：等于（整形、浮点型）或者包含于（字符型）
						int dataType = condition.getDataType();
						String str = condition.getStrList().get(0);
						if (dataType == 1) {// 1：整形
							Predicate standardValuePredicate = cb.equal(root.get("standardValue"), new BigDecimal(str));
							predicateList.add(cb.or(standardValuePredicate));

						} else if (dataType == 3) {// 3 字符
							Predicate namePredicate = cb.like(
									cb.lower(root.join("commodity", JoinType.LEFT).get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate shortNamePredicate = cb.like(
									cb.lower(root.join("commodity", JoinType.LEFT).get("shortName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate componentCodePredicate = cb.like(
									cb.lower(root.join("priceComponent", JoinType.LEFT).get("componentCode")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate componentNamePredicate = cb.like(
									cb.lower(root.join("priceComponent", JoinType.LEFT).get("componentName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate manufactoryPredicate = cb.like(
									cb.lower(root.join("commodity", JoinType.LEFT).join("manufactory", JoinType.LEFT)
											.get("companyName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							predicateList.add(cb.or(namePredicate, shortNamePredicate, componentCodePredicate,
									componentNamePredicate, manufactoryPredicate));
						}

					}
				}
				// 返回特殊条件组合
				Predicate[] pre = new Predicate[predicateList.size()];
				// 排序
				// Order order = cb.desc(root.get("id"));

				return query.where(predicateList.toArray(pre)).getRestriction();
			}

		});
	}

	public CommodityTypicalValue findByCommodityAndPriceComponent(Commodity commodity, PriceIndex priceIndex) {

		return commodityTypicalValueRepository.findByCommodityIdAndPriceComponent(commodity.getId(), priceIndex);
	}
	
	
	public CommodityTypicalValue findByCommodityIdAndPriceComponent(Integer commodity, PriceIndex priceIndex) {

		return commodityTypicalValueRepository.findByCommodityIdAndPriceComponent(commodity, priceIndex);
	}
}
