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
import com.bpt.entity.Country;
import com.bpt.entity.Place;
import com.bpt.entity.Province;
import com.bpt.repository.PlaceRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class PlaceService {

	@Autowired
	private PlaceRepository placeRepository;

	public Place findById(int id) {
		return placeRepository.findById(id);
	}
	
	public Place findByName(String name) {
    	if (StringUtils.isEmpty(name)) {
			return null;
		}
    	
    	return placeRepository.findByName(StringUtils.formatSpaces(name));
    }

	public List<Place> findAll() {
		return placeRepository.findAll();
	}

	public Place save(Place place) {
		return placeRepository.save(place);
	}

	public void delete(Place place) {
		placeRepository.delete(place);
	}
	
	public List<Place> queryByCondition(List<Condition> conditionList) {
		 return placeRepository.findAll(new Specification<Place>(){

			@Override
			public Predicate toPredicate(Root<Place> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

				// 条件集合
				List<Predicate> predicateList = new ArrayList<Predicate>();
				// 其他条件
				for (Condition condition : conditionList) {
					// 获取范围类型
					int scopeType = condition.getScopeType();
					if (scopeType == 4)  {// 4：等于（整形、浮点型）或者包含于（字符型）
						int dataType = condition.getDataType();
						String str = condition.getStrList().get(0);
						if(dataType==3){// 3 字符
							Predicate namePredicate = cb.like(cb.lower(root.get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase()+ "%");
							
							Predicate cityNamePredicate = cb.like(cb.lower(root.get("city").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							Predicate provinceNamePredicate = cb.like(cb.lower(root.get("province").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							Predicate countryNamePredicate = cb.like(cb.lower(root.get("country").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							Predicate descPredicate = cb.like(cb.lower(root.get("desc")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							predicateList.add(cb.or(namePredicate,cityNamePredicate,provinceNamePredicate,countryNamePredicate,descPredicate));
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
	}
	
	public int countByCountry(Country country){
		return placeRepository.countByCountry(country);
	}
	public int countByProvince(Province province) {
		return placeRepository.countByProvince(province);
	}
	public int countByCity(City city) {
		return placeRepository.countByCity(city);
	}
	
	public int countByName(String name) {
		return placeRepository.countByName(name);
	}
}
