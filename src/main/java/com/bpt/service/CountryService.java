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

import com.bpt.entity.Country;
import com.bpt.repository.CountryRepository;
import com.bpt.repositorySHARE.CountryShareRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class CountryService {

	@Autowired
	private CountryRepository countryRepository;
	
	@Autowired
	private CountryShareRepository countryShareRepository;

	public List<Country> findAll() {
		return countryRepository.findAll();
	}

	public List<Country> queryByCondition(List<Condition> conditionList) {
		return countryRepository.findAll(new Specification<Country>() {

			@Override
			public Predicate toPredicate(Root<Country> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
				// 条件集合
				List<Predicate> predicateList = new ArrayList<Predicate>();
				// 其他条件
				for (Condition condition : conditionList) {
					// 获取范围类型
					int scopeType = condition.getScopeType();
					if (scopeType == 4) {// 4：等于（整形、浮点型）或者包含于（字符型）
						int dataType = condition.getDataType();
						String str = condition.getStrList().get(0);
						if (dataType == 1) {
							Predicate codePredicate = cb.like(root.get("code"), "%" + new Integer(str) + "%");
							predicateList.add(codePredicate);
						}
						if (dataType == 3) {// 3 字符
							Predicate countryPredicate = cb.like(cb.lower(root.get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate descPredicate = cb.like(cb.lower(root.get("desc")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							predicateList.add(cb.or(countryPredicate, descPredicate));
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

	public int countByName(String name) {
		return countryRepository.countByName(name);
	}

	public void save(Country country) {
		
		countryShareRepository.save(country);
		
		countryRepository.save(country);
	}

	public Country findByName(String name) {
		if (StringUtils.isEmpty(name)) {
			return null;
		}

		return countryRepository.findByName(StringUtils.formatSpaces(name));
	}

	public Country findById(Integer id) {
		return countryRepository.findOne(id);
	}

	public void delete(Country country) {
		countryRepository.delete(country);
	}
}
