package com.bpt.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.activiti.engine.IdentityService;
import org.activiti.engine.impl.persistence.entity.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.repository.UserMemeberRepository;
import com.bpt.repository.UserRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.vaadin.server.VaadinSession;

@Service
@Transactional
public class UserService {

	@Autowired
	private UserRepository userRepository;

	// 增加activiti的用户
	@Autowired
	private IdentityService identityService;

	@Autowired
	private UserMemeberRepository userMemeberRepository;
	
	@Autowired
	private ApplicationConfiguration applicationConfiguration;

	@Autowired
	private CompanyDepartmentService companyDepartmentService;

	public User findById(Integer id) {
		return userRepository.findById(id);
	}

	public User findByNameAndPassword(String usrid, String password) {
		return userRepository.findByUseridAndPassword(usrid, password);
	}

	public List<User> findAll() {
		return userRepository.findByIsActived(true);
	}

	public Page<User> findAll(Pageable pageable) {
		return userRepository.findAll(null, pageable);
	}

	// ---------只能选择登录用户同team的business department的user---------
	// 首先获取当前登录的用户
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public List<User> findTrader() {
		Company company = applicationConfiguration.getDefaultIntLE();
		CompanyDepartment companyDepartment = companyDepartmentService.findByName("Business Department",company.getId());
		Boolean isActived = new Boolean(true);
		return userMemeberRepository.findUserByDepartment(isActived, companyDepartment);
	}

	public List<User> findTraderAndOperationUser() {
		Set<CompanyTeam> companyTeamList = new HashSet<>();
		Set<UserMemeber> userMeneberList = new HashSet<>();
		List<User> userList = new ArrayList<>();
		User user = getCurrentUser();
		// 查询当前用户所属的所有的Team
		List<UserMemeber> usermeneberList = userMemeberRepository.findByUser(user);
		for (UserMemeber userMemeber : usermeneberList) {
			if (userMemeber.getTeam().getDepartment().getId() == ItemConstants.COMPANY_DEPARTMENT_ID) {
				companyTeamList.add(userMemeber.getTeam());
			}
		}

		for (CompanyTeam companyTeam : companyTeamList) {
			userMeneberList.addAll(userMemeberRepository.findByTeam(companyTeam));
		}

		for (UserMemeber userMemeber : userMeneberList) {
			userList.add(userMemeber.getUser());
		}

		return userList;

	}

	public User save(User user) {

		// 同步处理activiti的数据

		org.activiti.engine.identity.User auser = identityService.createUserQuery().userId(user.getUserid())
				.singleResult();
		if (auser == null) {
			auser = new UserEntity();
			auser.setId(user.getUserid());
		}

		auser.setFirstName(user.getFirstname());
		auser.setLastName(user.getLastname());
		auser.setPassword(user.getPassword());
		identityService.saveUser(auser);

		return userRepository.save(user);

	}

	public void delete(Integer companyId) {
		userRepository.delete(companyId);
	}

	public void delete(User user) {
		// 删除activiti中的数据
		org.activiti.engine.identity.User auser = identityService.createUserQuery().userId(user.getUserid())
				.singleResult();
		if (auser != null) {
			identityService.deleteUser(user.getUserid());
		}
		userRepository.delete(user);
	}

	public User findByUserid(String userid) {
		if (StringUtils.isEmpty(userid)) {
			return null;
		}

		return userRepository.findByUserid(StringUtils.formatSpaces(userid));
	}

	public Page<User> queryByCondition(List<Condition> conditionList, Pageable pageable) {
		return userRepository.findAll(new Specification<User>() {

			@Override
			public Predicate toPredicate(Root<User> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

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
							Predicate mobilePredicate = cb.like(root.get("mobile"), "%" + new Integer(str) + "%");
							predicateList.add(cb.or(mobilePredicate));
						}
						if (dataType == 3) {// 3 字符
							Predicate firstnamePredicate = cb.like(cb.lower(root.get("firstname")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate lastnamePredicate = cb.like(cb.lower(root.get("lastname")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate emailPredicate = cb.like(cb.lower(root.get("email")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate useridPredicate = cb.like(cb.lower(root.get("userid")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							predicateList
									.add(cb.or(firstnamePredicate, lastnamePredicate, emailPredicate, useridPredicate));
						}

					}
				}
				// 返回特殊条件组合
				Predicate[] pre = new Predicate[predicateList.size()];
				// 排序
				// Order order = cb.desc(root.get("id"));

				return query.where(predicateList.toArray(pre)).getRestriction();
			}

		}, pageable);
	}

	public int countByUserid(String userid) {
		return userRepository.countByUserid(userid);
	}

	public List<User> findByIsActived(Boolean isActive) {
		return userRepository.findByIsActived(isActive);

	}
	
	public List<User> findByBackup(User backup){
		return userRepository.findByBackup(backup.getId());
	}
	
}
