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

import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.repository.CompanyTeamRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class CompanyTeamService {
	
	@Autowired
	private CompanyTeamRepository teamRepository;
	
	public List<CompanyTeam> findAll() {
		return teamRepository.findAll();
	};

	public List<CompanyTeam> findByDepartment(CompanyDepartment department){
		return teamRepository.findByDepartment(department);
	};
    
	public void save(CompanyTeam team){
		teamRepository.save(team);
	}

    public CompanyTeam findByName(String name, int companyId){
    	if (StringUtils.isEmpty(name) || companyId == 0) {
			return null;
		}
    	
    	return teamRepository.findByNameAndCompany(StringUtils.formatSpaces(name), companyId);
    }

    public List<CompanyTeam> queryByCondition(List<Condition> conditionList) {
		 return teamRepository.findAll(new Specification<CompanyTeam>(){

			@Override
			public Predicate toPredicate(Root<CompanyTeam> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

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
							Predicate namePredicate = cb.like(root.get("name"), "%" + new Integer(str) + "%");
							
							predicateList.add(namePredicate);
						} else 
						if(dataType==3){// 3 字符
							Predicate namePredicate = cb.like(cb.lower(root.get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase()+ "%");
							
							Predicate departmentNamePredicate = cb.like(cb.lower(root.get("department").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							Predicate companyNamePredicate = cb.like(cb.lower(root.get("department").get("company").get("companyName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							Predicate companyNameCnPredicate = cb.like(root.get("department").get("company").get("companyNameCn"),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
							
							Predicate companyCodePredicate = cb.like(cb.lower(root.get("department").get("company").get("companyCode")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
									
							
							predicateList.add(cb.or(namePredicate, departmentNamePredicate, companyNamePredicate, companyNameCnPredicate, companyCodePredicate));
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
	
	public int countByName(String name, int companyId) {
		return teamRepository.countByNameAndCompany(name, companyId);
	}
    
	public CompanyTeam findByCostCenterCode(String costCenter){
		return teamRepository.findByCostCenterCode(costCenter);
	}
	
	public CompanyTeam findOne(Integer id){
		return teamRepository.findOne(id);
	}
	
	public void delete(CompanyTeam team){
		teamRepository.delete(team);
	}
}
