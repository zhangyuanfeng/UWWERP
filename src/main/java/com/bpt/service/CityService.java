package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.bpt.entity.City;
import com.bpt.entity.Province;
import com.bpt.repository.CityRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class CityService {
	
	@Autowired
	private CityRepository cityRepository;
	
	public List<City> findAll() {
		return cityRepository.findAll();
	};

	public List<City> findByProvince(Province province){
		return cityRepository.findByProvince(province);
	};
    
	public void save(City city){
		cityRepository.save(city);
	}

    public City findByName(String name){
    	if (StringUtils.isEmpty(name)) {
			return null;
		}
    	
    	return cityRepository.findByName(StringUtils.formatSpaces(name));
    }

    public List<City> queryByCondition(List<Condition> conditionList) {
		 return cityRepository.findAll(new Specification<City>(){

			@Override
			public Predicate toPredicate(Root<City> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

				// 条件集合
				List<Predicate> predicateList = new ArrayList<Predicate>();
				// 其他条件
				for (Condition condition : conditionList) {
					// 获取范围类型
					int scopeType = condition.getScopeType();
					if (scopeType == 4)  {// 4：等于（整形、浮点型）或者包含于（字符型）
						int dataType = condition.getDataType();
						String str = condition.getStrList().get(0);
						if(dataType==1){
							Predicate codePredicate = cb.like(root.get("code"), "%" + new Integer(str) + "%");
							predicateList.add(codePredicate);
						}
						if(dataType==3){// 3 字符
							Predicate cityNamePredicate = cb.like(cb.lower(root.get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase()+ "%");
							
							Predicate provinceNamePredicate = cb.like(cb.lower(root.get("province").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							Predicate countryNamePredicate = cb.like(cb.lower(root.get("province").get("country").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							Predicate descPredicate = cb.like(cb.lower(root.get("desc")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							predicateList.add(cb.or(cityNamePredicate,provinceNamePredicate,countryNamePredicate,descPredicate));
						}

					}
				}	
				// 返回特殊条件组合
				Predicate[] pre = new Predicate[predicateList.size()];
				// 排序
				//Order order = cb.desc(root.get("id"));
				
				return query.where(predicateList.toArray(pre)).getRestriction();
			}
			 
		 });
	};
	
	public int countByName(String name) {
		return cityRepository.countByName(name);
	}
    
	public City findOne(Integer  id){
		return cityRepository.findOne(id);
	}
	
	public void delete(City city){
		cityRepository.delete(city);
	}
}
