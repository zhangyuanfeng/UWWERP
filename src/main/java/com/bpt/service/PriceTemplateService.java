package com.bpt.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.bpt.entity.Item;
import com.bpt.entity.PriceTemplate;
import com.bpt.repository.PriceTemplateRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class PriceTemplateService {

	@Autowired
	private PriceTemplateRepository priceTemplateRepository;

	public List<PriceTemplate> findAll() {
		return priceTemplateRepository.findAll();
	}

	public PriceTemplate findOne(Integer id) {
		return priceTemplateRepository.findOne(id);

	}

	public PriceTemplate submit(PriceTemplate priceTemplate) {
		return priceTemplateRepository.save(priceTemplate);
	}

	public PriceTemplate findBytemplateName(String name) {
		Pageable pageable = new PageRequest(0, 1);
		Page<PriceTemplate> misakaPage = priceTemplateRepository.findByTemplateName(name, pageable);
		PriceTemplate temp = null;
		for (PriceTemplate priceTemplatee : misakaPage.getContent()) {
			temp = priceTemplatee;
		}
		return temp;
	}

	public List<PriceTemplate> findByTtemplateName(String name) {
		return priceTemplateRepository.findByTemplateName(name);

	}

	public List<PriceTemplate> findByTtemplateNameAndPriceType(String name, Item priceType) {
		return priceTemplateRepository.findByTemplateNameAndPriceType(name, priceType);
	}

	public List<PriceTemplate> findByTemplateNameAndPriceTypeAndComponentName(String name, Item priceType,
			String componentName) {
		return priceTemplateRepository.findByTemplateNameAndPriceTypeAndComponentName(name, priceType, componentName);

	}

	public void delete(PriceTemplate priceTemplate) {
		priceTemplateRepository.delete(priceTemplate);
	}

	public List<PriceTemplate> queryByCondition(List<Condition> conditionList) {
		return priceTemplateRepository.findAll(new Specification<PriceTemplate>() {

			@Override
			public Predicate toPredicate(Root<PriceTemplate> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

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
							Predicate codePredicate = cb.equal(root.get("accuracy"), new Integer(str));

							Predicate templateNamePredicate = cb.like(cb.lower(root.get("templateName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate componentNamePredicate = cb.like(cb.lower(root.get("componentName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate componentDetailPredicate = cb.like(cb.lower(root.get("componentDetail")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							predicateList.add(cb.or(codePredicate, templateNamePredicate, componentNamePredicate,
									componentDetailPredicate));
						}
						if (dataType == 2) {
							Predicate codePredicate = cb.equal(root.get("accuracy"), new BigDecimal(str));

							Predicate templateNamePredicate = cb.like(cb.lower(root.get("templateName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate componentNamePredicate = cb.like(cb.lower(root.get("componentName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate componentDetailPredicate = cb.like(cb.lower(root.get("componentDetail")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							predicateList.add(cb.or(codePredicate, templateNamePredicate, componentNamePredicate,
									componentDetailPredicate));
						}
						if (dataType == 3) {// 3 字符
							Predicate templateNamePredicate = cb.like(cb.lower(root.get("templateName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate componentNamePredicate = cb.like(cb.lower(root.get("componentName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate priceTypePredicate = cb.like(cb.lower(root.get("priceType").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate componentDetailPredicate = cb.like(cb.lower(root.get("componentDetail")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate uomTypePredicate = cb.like(cb.lower(root.get("uomType").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							predicateList.add(cb.or(templateNamePredicate, componentNamePredicate, priceTypePredicate,
									componentDetailPredicate, uomTypePredicate));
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

	public List<PriceTemplate> findByPriceType(Item priceType) {
		return priceTemplateRepository.findByPriceType(priceType);
	}

}
