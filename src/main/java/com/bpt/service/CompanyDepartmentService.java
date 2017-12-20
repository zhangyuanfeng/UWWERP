package com.bpt.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.repository.CompanyDepartmentRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class CompanyDepartmentService {
	
	@Autowired
	private CompanyDepartmentRepository departmentRepository;
	
	public List<CompanyDepartment> findAll() {
		return departmentRepository.findAll();
	};

	public List<CompanyDepartment> findByCompany(Company company){
		return departmentRepository.findByCompany(company);
	};
	
	public List<CompanyDepartment> findByCompanyAndBiz(Company company){
		List<CompanyDepartment> list =  departmentRepository.findByCompany(company);
		List<CompanyDepartment> deplist = new Vector<>(); 
		for(CompanyDepartment department:list){
			if(department.getName()!=null){
				if(department.getName().startsWith("Biz")){
					deplist.add(department);
				}
			}
		}
		return deplist;
	};
	
	
	public List<CompanyDepartment> findByCompanyId(int companyId){
		return departmentRepository.findByCompanyId(companyId);
	};
	
	public CompanyDepartment findByCompanyAndName(Company company,String name) {
		return departmentRepository.findByCompanyAndName(company, name);
	}
    
	public void save(CompanyDepartment department){
		departmentRepository.save(department);
	}
	
    public CompanyDepartment findByName(String name, int companyId){
    	if (StringUtils.isEmpty(name) || companyId == 0) {
			return null;
		}
    	
    	return departmentRepository.findByNameAndCompany(StringUtils.formatSpaces(name), companyId);
    }

    public List<CompanyDepartment> queryByCondition(List<Condition> conditionList) {
		 return departmentRepository.findAll(new Specification<CompanyDepartment>(){

			@Override
			public Predicate toPredicate(Root<CompanyDepartment> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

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
							Predicate codePredicate = cb.like(root.get("departmentCode"), "%" + str + "%");
							
							Predicate namePredicate = cb.like(root.get("name"), "%" + str + "%");
							
							Predicate companyCodePredicate = cb.like(root.get("company").get("companyCode"), "%" + str + "%");
							
							predicateList.add(cb.or(codePredicate, namePredicate, companyCodePredicate));
						} else 
						if(dataType==3){// 3 字符
							Predicate codePredicate = cb.like(cb.lower(root.get("departmentCode")),
									"%" + str.toLowerCase()+ "%");
							
							Predicate namePredicate = cb.like(cb.lower(root.get("name")),
									"%" + str.toLowerCase()+ "%");
							
							Predicate companyNamePredicate = cb.like(cb.lower(root.get("company").get("companyName")),
									"%" + str.toLowerCase() + "%");
							
							Predicate companyNameCnPredicate = cb.like(root.get("company").get("companyNameCn"),
									"%" + str.toLowerCase() + "%");
							
							Predicate companyCodePredicate = cb.like(cb.lower(root.get("company").get("companyCode")),
									"%" + str.toLowerCase() + "%");
									
							
							predicateList.add(cb.or(codePredicate, namePredicate, companyNamePredicate, companyNameCnPredicate, companyCodePredicate));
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
		return departmentRepository.countByNameAndCompany(name, companyId);
	}
    
	public CompanyDepartment findOne(Integer id){
		return departmentRepository.findOne(id);
	}
	
	public void delete(CompanyDepartment department){
		departmentRepository.delete(department);
	}
	
    public CompanyDepartment findByCode(String code){
    	if (StringUtils.isEmpty(code)) {
			return null;
		}
    	
    	return departmentRepository.findByCode(StringUtils.formatSpaces(code));
    }
	
    public int countByCode(String code){
    	return departmentRepository.countByCode(StringUtils.formatSpaces(code));
    }
}
