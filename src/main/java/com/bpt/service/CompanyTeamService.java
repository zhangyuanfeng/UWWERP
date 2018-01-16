package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.activiti.engine.IdentityService;
import org.activiti.engine.identity.Group;
import org.activiti.engine.impl.persistence.entity.GroupEntity;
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
	
	//增加activiti的用户组
	@Autowired
	private IdentityService identityService;
	
	public List<CompanyTeam> findAll() {
		return teamRepository.findAll();
	};

	public List<CompanyTeam> findByDepartment(CompanyDepartment department){
		return teamRepository.findByDepartment(department);
	};
    
	public void save(CompanyTeam team){
		
		team = teamRepository.save(team);
		
		//增加对应的技能组的信息
		
//		identityService.deleteGroup();
		String costId = team.getCostCenterCode();
		

		Group group01 = identityService.createGroupQuery().groupId(costId+"01").singleResult();
		if (group01==null){
			group01 = new GroupEntity();
			group01.setId(costId+"01");
		}
		group01.setName(team.getName()+"01");
		group01.setType("assignment");
		
		identityService.saveGroup(group01);
		
		Group group02 = identityService.createGroupQuery().groupId(costId+"02").singleResult();
		if (group02==null){
			group02 = new GroupEntity();
			group02.setId(costId+"02");
		}
		group02.setName(team.getName()+"02");
		group02.setType("assignment");
		
		identityService.saveGroup(group02);
		
		Group group03 = identityService.createGroupQuery().groupId(costId+"03").singleResult();
		if (group03==null){
			group03 = new GroupEntity();
			group03.setId(costId+"03");
		}
		group03.setName(team.getName()+"03");
		group03.setType("assignment");
		
		identityService.saveGroup(group03);
		
	}
	
	public CompanyTeam findByTeamName(String name){
		return teamRepository.findByTeamName(name);
		
	}
	
	public CompanyTeam findByTeamNameAndDepartmentNameAndCompanyName(String teamname, String dptName, String companyName){
		return teamRepository.findByTeamNameAndDepartmentNameAndCompanyName(teamname, dptName, companyName);		
	}
	
	public CompanyTeam findByTeamNameAndDepartmentName(String teamname, String dptName){
		return teamRepository.findByTeamNameAndDepartmentName(teamname, dptName);		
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
							Predicate codePredicate = cb.like(root.get("costCenterCode"), "%" + str + "%");
							
							Predicate namePredicate = cb.like(root.get("name"), "%" + new Integer(str) + "%");
							
							Predicate departmentCodePredicate = cb.like(root.get("department").get("departmentCode"),
									"%" + str  + "%");
							
							Predicate companyCodePredicate = cb.like(root.get("department").get("company").get("companyCode"),
									"%" + str + "%");
							
							predicateList.add(cb.or(codePredicate, namePredicate, 
									departmentCodePredicate, companyCodePredicate));
						} else 
						if(dataType==3){// 3 字符
							Predicate codePredicate = cb.like(cb.lower(root.get("costCenterCode")), "%" + str + "%");
							
							Predicate namePredicate = cb.like(cb.lower(root.get("name")),
									"%" + str.toLowerCase()+ "%");
							
							Predicate departmentNamePredicate = cb.like(cb.lower(root.get("department").get("name")),
									"%" + str.toLowerCase() + "%");
							
							Predicate departmentCodePredicate = cb.like(cb.lower(root.get("department").get("departmentCode")),
									"%" + str.toLowerCase()  + "%");
							
							Predicate companyNamePredicate = cb.like(cb.lower(root.get("department").get("company").get("companyName")),
									"%" + str.toLowerCase() + "%");
							
							Predicate companyNameCnPredicate = cb.like(root.get("department").get("company").get("companyNameCn"),
									"%" + str.toLowerCase() + "%");
							
							Predicate companyCodePredicate = cb.like(cb.lower(root.get("department").get("company").get("companyCode")),
									"%" + str.toLowerCase() + "%");
							
							predicateList.add(cb.or(codePredicate, namePredicate, 
									departmentNamePredicate, departmentCodePredicate, 
									companyNamePredicate, companyNameCnPredicate, companyCodePredicate));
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
	
	public CompanyTeam findById(Integer id) {
		return teamRepository.findOne(id);
	}
	
	public CompanyTeam findOne(Integer id){
		return teamRepository.findOne(id);
	}
	
	public void delete(CompanyTeam team){
		teamRepository.delete(team);
	}

	public int CountByDepartment(CompanyDepartment department) {
		int count = teamRepository.countByDepartment(department);
		return count;
	}
}
