package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.repository.CompanyRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;

@Service
public class CompanyService {

	@Autowired
	private CompanyRepository companyRepository;

	public Company findById(int id) {
		return companyRepository.findById(id);
	}

	public Company findByCompanyTypeAndCompanyName(Item companyType,String companyName) {
		if (StringUtils.isEmpty(companyName)) {
			return null;
		}
		
		return companyRepository.findByCompanyTypeAndCompanyName(companyType, StringUtils.formatSpaces(companyName));
	}

	public List<Company> findByCompanyTypeId(int gourpid) {
		return companyRepository.findByCompanyTypeOrderByCompanyCode(gourpid);
	}

	public List<Company> findLCIssueBank() {
		return companyRepository.findLCIssueBank();
	}

	public List<Company> findAll() {
		return companyRepository.findAllOrderByCompanyCode();
	}
	
	public List<Company> findNotBySelf() {
		return companyRepository.findAllByCompanyCode();
	}

	public List<Company> findActiveAll() {
		Item status = new Item();
		status.setId(ItemConstants.COMPANY_APPROVE);
		return companyRepository.findAllActiveOrderByCompanyCode(status);
	}

	public List<Company> findActiveByCompanyTypeId(int gourpid) {
		Item status = new Item();
		status.setId(ItemConstants.COMPANY_APPROVE);
		return companyRepository.findActiveByCompanyTypeId(status, gourpid);
	}
	
	public List<Company> findActiveExcludeCompanyTypeId(int gourpid) {
		Item status = new Item();
		status.setId(ItemConstants.COMPANY_APPROVE);
		return companyRepository.findActiveExcludeCompanyTypeId(status, gourpid);
	}
	
	public List<Company> findActiveExcludeChinese() {
		Item status = new Item();
		status.setId(ItemConstants.COMPANY_APPROVE);
		
		int gourpid = ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getId();
		
		return companyRepository.findActiveExcludeCompanyTypeId(status, gourpid);
	}

	public Page<Company> findAll(Pageable pageable) {
		return companyRepository.findAll(null, pageable);
	}

	public int countByCompanyName(String companyName) {
		return companyRepository.countByCompanyName(companyName);
	}

	public Company save(Company contract) {
		return companyRepository.save(contract);
	}

	public void delete(Integer companyId) {
		companyRepository.delete(companyId);
	}

	public void delete(Company contract) {
		companyRepository.delete(contract);
	}

	public Page<Company> findByAndCondition(List<Condition> conditionList, Pageable pageable) {

		return companyRepository.findAll(new Specification<Company>() {

			@Override
			public Predicate toPredicate(Root<Company> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
				// 条件集合
				List<Predicate> predicateList = new ArrayList<Predicate>();
				// 其他条件
				for (Condition condition : conditionList) {
					// 获取范围类型
					int scopeType = condition.getScopeType();
					if (scopeType == 4) {// 4：等于（整形、浮点型）或者包含于（字符型）
						String str = condition.getStrList().get(0);

						int dataType = condition.getDataType();
						if (dataType == 1) {// 1：整形
							// Code
							Predicate codePredicate = cb.like(root.get("companyCode"), "%" + new Integer(str) + "%");
							// Name
							Predicate namePredicate = cb.like(root.get("companyName"), "%" + new Integer(str) + "%");
							// NameCn
							Predicate nameCnPredicate = cb.like(root.get("companyNameCn"),
									"%" + new Integer(str) + "%");

							predicateList.add(cb.or(codePredicate, namePredicate, nameCnPredicate));

						} else if (dataType == 3) {// 3：字符型
							// Code
							Predicate codePredicate = cb.like(cb.lower(root.get("companyCode")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							// Name
							Predicate namePredicate = cb.like(cb.lower(root.get("companyName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							// NameCn
							Predicate nameCnPredicate = cb.like(cb.lower(root.get("companyNameCn")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							predicateList.add(cb.or(codePredicate, namePredicate, nameCnPredicate));
						} else {

						}
					}

				}

				// 返回特殊条件组合
				Predicate[] pre = new Predicate[predicateList.size()];
				return query.where(predicateList.toArray(pre)).getRestriction();
			}
		}, pageable);
	}

	public Page<Company> findByCompanyTypeId(int gourpid, Pageable pageable) {
		return companyRepository.findByCompanyTypeOrderByCompanyCode(gourpid, pageable);
	}

	public Page<Company> findByCompanyTypeAndCondition(int companyTypeId, List<Condition> conditionList,
			Pageable pageable) {

		return companyRepository.findAll(new Specification<Company>() {

			@Override
			public Predicate toPredicate(Root<Company> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
				// 条件集合
				List<Predicate> predicateList = new ArrayList<Predicate>();

				Predicate typePredicate = cb.equal(root.get("companyType"), companyTypeId);
				predicateList.add(cb.and(typePredicate));

				// 其他条件
				for (Condition condition : conditionList) {
					// 获取范围类型
					int scopeType = condition.getScopeType();
					if (scopeType == 4) {// 4：等于（整形、浮点型）或者包含于（字符型）
						String str = condition.getStrList().get(0);

						int dataType = condition.getDataType();
						if (dataType == 1) {// 1：整形
							// Code
							Predicate codePredicate = cb.like(root.get("companyCode"), "%" + new Integer(str) + "%");
							// Name
							Predicate namePredicate = cb.like(root.get("companyName"), "%" + new Integer(str) + "%");
							// NameCn
							Predicate nameCnPredicate = cb.like(root.get("companyNameCn"),
									"%" + new Integer(str) + "%");

							predicateList.add(cb.or(codePredicate, namePredicate, nameCnPredicate));

						} else if (dataType == 3) {// 3：字符型
							// Code
							Predicate codePredicate = cb.like(cb.lower(root.get("companyCode")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							// Name
							Predicate namePredicate = cb.like(cb.lower(root.get("companyName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							// NameCn
							Predicate nameCnPredicate = cb.like(cb.lower(root.get("companyNameCn")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							predicateList.add(cb.or(codePredicate, namePredicate, nameCnPredicate));
						} else {

						}
					}

				}

				// 返回特殊条件组合
				Predicate[] pre = new Predicate[predicateList.size()];
				return query.where(predicateList.toArray(pre)).getRestriction();
			}
		}, pageable);
	}

	public int countByCompanyNameAndCompanyType(String companyName,Item companyType) {
		return companyRepository.countByCompanyNameAndCompanyType(companyName,companyType);
	}

	public int countByCode(String companyCode) {
		return companyRepository.countByCode(companyCode);
	}

	public int countByCodeAndCompanyType(String companyCode, Item type) {
		return companyRepository.countByCompanyCodeAndCompanyType(companyCode, type);
	}

	public Company findByCodeAndCompanyType(String companyCode, Item type) {
		if (StringUtils.isEmpty(companyCode)) {
			return null;
		}

		return companyRepository.findByCompanyTypeAndCompanyCode(type, StringUtils.formatSpaces(companyCode));
	}

	public Company findByCode(String companyCode) {
		if (StringUtils.isEmpty(companyCode)) {
			return null;
		}

		return companyRepository.findByCode(StringUtils.formatSpaces(companyCode));
	}

	public Company findByCompanyTypeAndCode(Item companyType, String companyCode) {
		return companyRepository.findByCompanyTypeAndCompanyCode(companyType, companyCode);
	}
	
	public Company findByNameCn(String companyNameCn) {
		if (StringUtils.isEmpty(companyNameCn)) {
			return null;
		}

		return companyRepository.findByCompanyNameCn(StringUtils.formatSpaces(companyNameCn));
	}
}
