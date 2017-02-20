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
import com.bpt.repository.CompanyRepository;
import com.bpt.util.Condition;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;

@Service
public class CompanyService {

	@Autowired
	private CompanyRepository companyRepository;


	public Company findById(int id) {
		return companyRepository.findById(id);
	}
	
	public Company findByCompanyName(String companyName) {
		if (StringUtils.isEmpty(companyName)) {
			return null;
		}
		
		return companyRepository.findByCompanyName(StringUtils.formatSpaces(companyName));
	}
	
	public List<Company> findByCompanyTypeId(int gourpid){
		return companyRepository.findByCompanyTypeOrderByCompanyCode(gourpid);
	}
	
	public List<Company> findAll(){
		return companyRepository.findAllOrderByCompanyCode();
	}
	
	public Page<Company> findAll(Pageable pageable) {
		return companyRepository.findAll(null,pageable);
	}
	
	public int countByCompanyName(String companyName){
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
						if (dataType == 3) {// 3：字符型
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
						}else{
							
						}
					}

				}

				// 返回特殊条件组合
				Predicate[] pre = new Predicate[predicateList.size()];
				return query.where(predicateList.toArray(pre)).getRestriction();
			}
		}, pageable);
	}
	
	public List<Company> findByAndCondition(List<Condition> conditionList) {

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
						if (dataType == 3) {// 3：字符型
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
						}else{
							
						}
					}

				}

				// 返回特殊条件组合
				Predicate[] pre = new Predicate[predicateList.size()];
				return query.where(predicateList.toArray(pre)).getRestriction();
			}
		});
	}
	
	public Page<Company> findByCompanyTypeId(int gourpid, Pageable pageable){
		return companyRepository.findByCompanyTypeOrderByCompanyCode(gourpid, pageable);
	}
	
	public Page<Company> findByCompanyTypeAndCondition(List<Condition> conditionList, Pageable pageable) {

		return companyRepository.findAll(new Specification<Company>() {

			@Override
			public Predicate toPredicate(Root<Company> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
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
							Predicate namePredicate = cb.like(cb.lower(root.get("companyName")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							// NameCn
							Predicate nameCnPredicate = cb.like(cb.lower(root.get("companyNameCn")), 
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							predicateList.add(cb.or(codePredicate, namePredicate, nameCnPredicate));
						}else{
							
						}
					}

				}

				// 返回特殊条件组合
				Predicate[] pre = new Predicate[predicateList.size()];
				return query.where(predicateList.toArray(pre)).getRestriction();
			}
		}, pageable);
	}

	public int countByName(String companyName){
		return companyRepository.countByName(companyName);
	}
	
	public int countByCode(String companyCode){
		return companyRepository.countByCode(companyCode);
	}
	
	public Company findByCode(String companyCode) {
		if (StringUtils.isEmpty(companyCode)) {
			return null;
		}
		
		return companyRepository.findByCode(StringUtils.formatSpaces(companyCode));
	}
}
