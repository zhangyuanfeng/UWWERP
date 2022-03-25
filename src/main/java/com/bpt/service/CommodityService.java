package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.Item;
import com.bpt.repository.CommodityRepository;
import com.bpt.repositorySHARE.CommodityShareRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class CommodityService {

	@Autowired
	private CommodityRepository commodityRepository;
	
	@Autowired
	private CommodityShareRepository commodityShareRepository;
	
	private Logger logger = LoggerFactory.getLogger(CommodityService.class);

	public Commodity findById(Integer id) {
		if(id==null)
			return null;
		return commodityRepository.findById(id);
	}
	
	public List<String> findAllCommodityGroup(){
		return commodityRepository.findAllCommodityGroup();
	}
	
	public Commodity findByName(String name) {
		if (StringUtils.isEmpty(name)) {
			return null;
		}

		return commodityRepository.findByName(StringUtils.formatSpaces(name));
	}

	public List<Commodity> findByGroupId(Item gourpid) {
		return commodityRepository.findByGroup(gourpid);
	}

	public List<Commodity> findByCountryId(int countryId) {
		return commodityRepository.findByCountryId(countryId);
	}
	
	public List<Commodity> findByDescription(String desc){
		return commodityRepository.findByDescription(desc);
	}

	public List<Commodity> findAll() {
		return commodityRepository.findAll();
	}

	public Commodity save(Commodity c) {
		
		if(c.getId()!=null) {
			Commodity bptComm = commodityShareRepository.findById(c.getId());
		
			if(bptComm == null) {
				bptComm = new Commodity();
			}
		
			bptComm.setCnName(c.getCnName());
			bptComm.setCountry(c.getCountry());
			bptComm.setDescription(c.getDescription());
			bptComm.setDischargingPort(c.getDischargingPort());
			bptComm.setGrade(c.getGrade());
			bptComm.setGroup(c.getGroup());
			bptComm.setManufactory(c.getManufactory());
			bptComm.setName(c.getName());
			bptComm.setShortName(c.getShortName());
			commodityShareRepository.save(bptComm);
		}else {
			commodityShareRepository.save(c);
		}
		
		return commodityRepository.save(c);
	}

	public void delete(Commodity c) {
		
		commodityShareRepository.delete(c);
		
		commodityRepository.delete(c);
	}

	public List<Commodity> queryByCondition(List<Condition> conditionList) {
		return commodityRepository.findAll(new Specification<Commodity>() {

			@Override
			public Predicate toPredicate(Root<Commodity> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

				// 条件集合
				List<Predicate> predicateList = new ArrayList<Predicate>();
				// 其他条件
				for (Condition condition : conditionList) {
					logger.debug(condition.getDataType().toString());
					logger.debug(condition.getScopeType().toString());
					logger.debug(condition.getStrList().toString());
					// 获取范围类型
					int scopeType = condition.getScopeType();
					if (scopeType == 4) {// 4：等于（整形、浮点型）或者包含于（字符型）
						int dataType = condition.getDataType();
						String str = condition.getStrList().get(0);
						if (dataType == 3) {// 3 字符
							Predicate shortNamePredicate = cb.like(cb.lower(root.get("shortName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate cnNamePredicate = cb.like(cb.upper(root.get("cnName")),
									"%" + StringUtils.trimSpaces(str).toUpperCase() + "%");

							Predicate namePredicate = cb.like(cb.lower(root.get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate groupPredicate = cb.like(cb.lower(root.get("group").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate countryNamePredicate = cb.like(
									cb.lower(root.join("country", JoinType.LEFT).get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate manufactoryPredicate = cb.like(
									cb.lower(root.join("manufactory", JoinType.LEFT).get("companyName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate descPredicate = cb.like(cb.lower(root.get("description")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate gradePredicate = cb.like(cb.lower(root.get("grade")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							predicateList.add(cb.or(shortNamePredicate, cnNamePredicate, namePredicate, groupPredicate,
									countryNamePredicate, manufactoryPredicate, descPredicate, gradePredicate));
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
}
