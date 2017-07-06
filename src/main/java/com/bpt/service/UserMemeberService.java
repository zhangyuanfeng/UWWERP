package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.activiti.engine.IdentityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.repository.UserMemeberRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Service
public class UserMemeberService {

	@Autowired
	private UserMemeberRepository userMemeberRepository;

	// activiti的用户系统
	@Autowired
	private IdentityService identityService;

	public UserMemeber findById(Integer id) {
		return userMemeberRepository.findById(id);
	}

	public UserMemeber findByUserAndTeam(User user, CompanyTeam team) {
		return userMemeberRepository.findByUserAndTeam(user, team);
	}
	
	public Integer countByUserAndRole(User user, Item role) {
		return userMemeberRepository.countByUserAndRole(user, role);
	}
	
	public List<UserMemeber> findAll() {
		return userMemeberRepository.findAll();
	}
	
	public List<UserMemeber> findByTeam(CompanyTeam team){
		return userMemeberRepository.findByTeam(team);
	}

	public List<UserMemeber> findByUser(User user) {
		return userMemeberRepository.findByUser(user);
	}

	public List<CompanyTeam> findTeamByUser(User user) {
		return userMemeberRepository.findTeamByUser(user);
	}

	public List<CompanyTeam> findTeamByUserAndDepartmentName(User user, String department) {
		return userMemeberRepository.findTeamByUserAndDepartmentName(user, department);
	}
	
	public List<CompanyTeam> findTeamByDepartmentName(String department) {
		return userMemeberRepository.findTeamByDepartmentName(department);
	}

	public UserMemeber save(UserMemeber userMemeber) {

		addActivitiIDMemeberShip(userMemeber);

		return userMemeberRepository.save(userMemeber);
	}

	public List<UserMemeber> save(List<UserMemeber> userMemebers) {

		for (UserMemeber userMemeber : userMemebers) {
			this.addActivitiIDMemeberShip(userMemeber);
		}

		return (List<UserMemeber>) userMemeberRepository.save(userMemebers);
	}

	public void delete(UserMemeber userMemeber) {
		// 删除activiti中的对应关系
		String userId = userMemeber.getUser().getUserid();
		String groupId = userMemeber.getTeam().getCostCenterCode();
		int id = userMemeber.getRole().getId();
		if (id == ItemConstants.ITEM_ADMIN) {
			groupId = groupId + "03";
		}
		if (id == ItemConstants.ITEM_MEMBER) {
			groupId = groupId + "01";
		}
		if (id == ItemConstants.ITEM_MANAGER) {
			groupId = groupId + "02";
		}

		this.identityService.deleteMembership(userId, groupId);
		userMemeberRepository.delete(userMemeber);
	}

	public void deleteByUser(User user) {
		userMemeberRepository.deleteByUser(user);
	}

	public List<UserMemeber> queryByCondition(List<Condition> conditionList) {
		return userMemeberRepository.findAll(new Specification<UserMemeber>() {

			@Override
			public Predicate toPredicate(Root<UserMemeber> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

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
							Predicate userPredicate = cb.like(root.get("user").get("userid"),
									"%" + new Integer(str) + "%");

							Predicate teamPredicate = cb.like(root.get("team").get("name"),
									"%" + new Integer(str) + "%");

							Predicate rolePredicate = cb.like(root.get("role").get("name"),
									"%" + new Integer(str) + "%");

							predicateList.add(cb.or(userPredicate, teamPredicate, rolePredicate));
						}
						if (dataType == 3) {// 3 字符
							Predicate userPredicate = cb.like(cb.lower(root.get("user").get("userid")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate companyNamePredicate = cb.like(
									cb.lower(root.get("team").get("department").get("company").get("companyName")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate companyNameCnPredicate = cb.like(
									root.get("team").get("department").get("company").get("companyNameCn"),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate companyCodePredicate = cb.like(
									cb.lower(root.get("team").get("department").get("company").get("companyCode")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate departmentNamePredicate = cb.like(
									cb.lower(root.get("team").get("department").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate teamPredicate = cb.like(cb.lower(root.get("team").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate rolePredicate = cb.like(cb.lower(root.get("role").get("name")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							predicateList.add(cb.or(companyNamePredicate, companyNameCnPredicate, companyCodePredicate,
									departmentNamePredicate, userPredicate, teamPredicate, rolePredicate));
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

	/**
	 * 增加对应的activiti中的用户与组的对应关系
	 * 
	 * @param userMemeber
	 */
	private void addActivitiIDMemeberShip(UserMemeber userMemeber) {
		// 同步增加activiti中的数据
		String userId = userMemeber.getUser().getUserid();
		String groupId = userMemeber.getTeam().getCostCenterCode();
		// 先删除原有的映射关系
		identityService.deleteMembership(userId, groupId + "01");
		identityService.deleteMembership(userId, groupId + "02");
		identityService.deleteMembership(userId, groupId + "03");
		int id = userMemeber.getRole().getId();
		if (id == ItemConstants.ITEM_ADMIN) {
			groupId = groupId + "01";
		}
		if (id == ItemConstants.ITEM_MEMBER) {
			groupId = groupId + "03";
		}
		if (id == ItemConstants.ITEM_MANAGER) {
			groupId = groupId + "02";
		}

		identityService.createMembership(userId, groupId);
	}
}
