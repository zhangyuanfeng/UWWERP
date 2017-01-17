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
import com.bpt.entity.Province;
import com.bpt.repository.ProvinceRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class ProvinceService {

	@Autowired
	private ProvinceRepository provinceRepository;

	public List<Province> findAll() {
		return provinceRepository.findAll();
	}

	public List<Province> findByCountry(Country country) {
		return provinceRepository.findByCountry(country);
	}

	public Province findByName(String name) {
		if (StringUtils.isEmpty(name)) {
			return null;
		}

		return provinceRepository.findByName(StringUtils.formatSpaces(name));
	}

	public void save(Province province) {
		provinceRepository.save(province);
	}

	public List<Province> queryByCondition(List<Condition> conditionList) {
		return provinceRepository.findAll(new Specification<Province>() {

			@Override
			public Predicate toPredicate(Root<Province> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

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
							Predicate provinceNamePredicate = cb.like(cb.lower(root.get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							Predicate countryNamePredicate = cb.like(cb.lower(root.get("country").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							Predicate descPredicate = cb.like(cb.lower(root.get("desc")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							predicateList.add(cb.or(provinceNamePredicate, countryNamePredicate, descPredicate));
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
		return provinceRepository.countByName(name);
	}

	public Province findOne(Integer id) {
		return provinceRepository.findOne(id);
	}

	public Province findById(Integer id) {
		return provinceRepository.findOne(id);
	}

	public void delete(Province province) {
		provinceRepository.delete(province);
	}
}
