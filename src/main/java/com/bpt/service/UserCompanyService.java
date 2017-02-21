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
import com.bpt.entity.UserCompany;
import com.bpt.repository.UserCompanyRepository;
import com.bpt.util.Condition;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;

@Service
public class UserCompanyService {

	@Autowired
	private UserCompanyRepository userCompanyRepository;


	public UserCompany findById(Integer id) {
		return userCompanyRepository.findById(id);
	}
	
	public UserCompany findByCompany(Company company) {
		return userCompanyRepository.findByCompany(company);
	}
	
	public UserCompany findByName(String companyName) {
		if (StringUtils.isEmpty(companyName)) {
			return null;
		}
		
		return userCompanyRepository.findByName(StringUtils.formatSpaces(companyName));
	}
	
	public List<UserCompany> findByCompanyTypeId(int gourpid){
		return userCompanyRepository.findByCompanyTypeOrderByCompanyCode(gourpid);
	}
	
	public List<UserCompany> findAll(){
		return userCompanyRepository.findAllOrderByCompanyCode();
	}
	
	public Page<UserCompany> findAll(Pageable pageable) {
		return userCompanyRepository.findAll(null,pageable);
	}

	public UserCompany save(UserCompany contract) {
		return userCompanyRepository.save(contract);
	}
	
	public List<UserCompany> save(List<UserCompany> userCompanys) {
		return (List<UserCompany>) userCompanyRepository.save(userCompanys);
	}
	
	public void delete(Integer userCompanyId) {
		userCompanyRepository.delete(userCompanyId);
	}
	
	public void delete(UserCompany contract) {
		userCompanyRepository.delete(contract);
	}
	
	public Page<UserCompany> findByAndCondition(List<Condition> conditionList, Pageable pageable) {

		return userCompanyRepository.findAll(new Specification<UserCompany>() {

			@Override
			public Predicate toPredicate(Root<UserCompany> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
				// 条件集合
				List<Predicate> predicateList = new ArrayList<Predicate>();
				// 其他条件
				for (Condition condition : conditionList) {
					// 获取范围类型
					int scopeType = condition.getScopeType();
					if (scopeType == 4) {// 4：等于（整形、浮点型）或者包含于（字符型）
						String str = condition.getStrList().get(0);

						int dataType = condition.getDataType();
						if (dataType == 3) {// 3：字符型
							// Code
							Predicate codePredicate = cb.like(cb.lower(root.get("companyCode")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							// Name
							Predicate namePredicate = cb.like(cb.lower(root.get("company").get("companyName")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							// NameCn
							Predicate nameCnPredicate = cb.like(cb.lower(root.get("company").get("companyNameCn")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							predicateList.add(cb.or(codePredicate, namePredicate, nameCnPredicate));
						}
					}

				}

				// 返回特殊条件组合
				Predicate[] pre = new Predicate[predicateList.size()];
				return query.where(predicateList.toArray(pre)).getRestriction();
			}
		}, pageable);
	}
	
	public List<UserCompany> findByAndCondition(List<Condition> conditionList) {

		return userCompanyRepository.findAll(new Specification<UserCompany>() {

			@Override
			public Predicate toPredicate(Root<UserCompany> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
				// 条件集合
				List<Predicate> predicateList = new ArrayList<Predicate>();
				// 其他条件
				for (Condition condition : conditionList) {
					// 获取范围类型
					int scopeType = condition.getScopeType();
					if (scopeType == 4) {// 4：等于（整形、浮点型）或者包含于（字符型）
						String str = condition.getStrList().get(0);

						int dataType = condition.getDataType();
						if (dataType == 3) {// 3：字符型
							// Code
							Predicate codePredicate = cb.like(cb.lower(root.get("companyCode")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							// Name
							Predicate namePredicate = cb.like(cb.lower(root.get("company").get("companyName")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							// NameCn
							Predicate nameCnPredicate = cb.like(cb.lower(root.get("company").get("companyNameCn")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							predicateList.add(cb.or(codePredicate, namePredicate, nameCnPredicate));
						}
					}

				}

				// 返回特殊条件组合
				Predicate[] pre = new Predicate[predicateList.size()];
				return query.where(predicateList.toArray(pre)).getRestriction();
			}
		});
	}
	
	public Page<UserCompany> findByCompanyTypeId(int gourpid, Pageable pageable){
		return userCompanyRepository.findByCompanyTypeOrderByCompanyCode(gourpid, pageable);
	}
	
	public Page<UserCompany> findByCompanyTypeAndCondition(List<Condition> conditionList, Pageable pageable) {

		return userCompanyRepository.findAll(new Specification<UserCompany>() {

			@Override
			public Predicate toPredicate(Root<UserCompany> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
				// 条件集合
				List<Predicate> predicateList = new ArrayList<Predicate>();
				// 其他条件
				int i = 0;
				for (Condition condition : conditionList) {
					if (i == 0) {
						String str = condition.getStrList().get(0);
						Predicate typePredicate = cb.equal(root.get("companyTypeId"),NumberUtils.parseInt(str));
						predicateList.add(cb.and(typePredicate));
						
						i ++;
						continue;
					}
					// 获取范围类型
					int scopeType = condition.getScopeType();
					if (scopeType == 4) {// 4：等于（整形、浮点型）或者包含于（字符型）
						String str = condition.getStrList().get(0);

						int dataType = condition.getDataType();
						if (dataType == 3) {// 3：字符型
							// Code
							Predicate codePredicate = cb.like(cb.lower(root.get("companyCode")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							// Name
							Predicate namePredicate = cb.like(cb.lower(root.get("company").get("companyName")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							// NameCn
							Predicate nameCnPredicate = cb.like(cb.lower(root.get("company").get("companyNameCn")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							predicateList.add(cb.or(codePredicate, namePredicate, nameCnPredicate));
						}
					}

				}

				// 返回特殊条件组合
				Predicate[] pre = new Predicate[predicateList.size()];
				return query.where(predicateList.toArray(pre)).getRestriction();
			}
		}, pageable);
	}

	public int countByCompany(Company company){
		return userCompanyRepository.countByCompany(company);
	}
	
	public UserCompany findByCode(String companyCode) {
		if (StringUtils.isEmpty(companyCode)) {
			return null;
		}
		
		return userCompanyRepository.findByCode(StringUtils.formatSpaces(companyCode));
	}
	
	public List<Company> findCompany() {
		return userCompanyRepository.findCompany();
	}
}
