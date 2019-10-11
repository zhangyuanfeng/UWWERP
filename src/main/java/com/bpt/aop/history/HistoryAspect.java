package com.bpt.aop.history;

import java.util.Date;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Component;

import com.bpt.entity.User;
import com.vaadin.server.VaadinSession;

/**
 * 更新历史切面:新增：0；更新：1；删除：-1
 * 
 * @author 宋永
 *
 */

@Aspect
@Component
public class HistoryAspect {

	public static final Integer SAVE_OPERATION = 0;
	public static final Integer UPDATE_OPERATION = 1;
	public static final Integer DELETE_OPERATION = -1;

	@Autowired
	private ApplicationContext context;

	/**
	 * 删除：delete()
	 */
	@Pointcut("execution (void com.bpt.repository.*.delete(..))")
	public void deletePointcut() {

	}

	@Around("deletePointcut()")
	public void deleteAround(JoinPoint joinPoint) throws Throwable {

		// 取出参数数组
		Object[] args = joinPoint.getArgs();

		// delete方法只有一个参数，该参数就是将要保存的实体对象
		Object arg = args[0];

		// 只有实现了BaseEntiy接口的实体类才可以进行历史记录追踪，如果是其他的直接屏蔽掉。
		if (arg instanceof BaseEntity != true) {
			((ProceedingJoinPoint) joinPoint).proceed();
			return;
		}

		//
		BaseEntity currentEntity = (BaseEntity) arg;

		// 执行delete方法,删除方法的返回值是null
		((ProceedingJoinPoint) joinPoint).proceed();

		// 生成历史记录
		createHistory(currentEntity, DELETE_OPERATION);
	}

	/**
	 * 更新或者保存：save()
	 */
	@Pointcut("execution (* com.bpt.repository.*.save(..))")
	public void savePointcut() {

	}

	/**
	 * 在save()前需要判断是否会触发产生了变更，保存后才产生历史记录，所以这里选择通过环绕通知处理
	 * 
	 * @throws Throwable
	 * 
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Around("savePointcut()")
	public Object saveAround(JoinPoint joinPoint) throws Throwable {

		// 取出参数数组
		Object[] args = joinPoint.getArgs();

		// save方法只有一个参数，该参数就是将要操作的实体对象
		Object arg = args[0];	

		// 只有实现了BaseEntiy接口的实体类才可以进行历史记录追踪，如果是其他的直接屏蔽掉。
		if (arg instanceof BaseEntity != true) {
			return ((ProceedingJoinPoint) joinPoint).proceed();
		}

		BaseEntity currentEntity = (BaseEntity) arg;

		// 获取对象id
		Integer id = currentEntity.getId();

		// 声明前世，用于比较是否发生变化
		BaseEntity formerObject = null;

		// id为空说明新增，新增是没有前世的，而修改有。
		if (id != null) {
			// 在保存之前，获取对象的前世
			CrudRepository crudRepository = (CrudRepository) joinPoint.getTarget();
			formerObject = (BaseEntity) crudRepository.findOne(id);
		}

		// 执行save()方法
		Object returnValue = ((ProceedingJoinPoint) joinPoint).proceed();
		
//		createHistory(currentEntity,formerObject);

		if (id == null) {
			// 新增
			createHistory(currentEntity, SAVE_OPERATION);
		} else {
			// 更新，如果前世跟今生一样，则不做任何处理；否则添加历史记录
			if (!currentEntity.entityEqual(formerObject)) {
				createHistory(currentEntity, UPDATE_OPERATION);
			}
		}

		// 最后将更新后的值返回回去
		return returnValue;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private void createHistory(BaseEntity currentEntity,BaseEntity formerObject) throws Throwable {
		// 获取相应的历史类
		Class tempEntityHistoryClass = Class.forName(getEntityHistory(currentEntity.getClass()));

		// 生成历史对象
		BaseEntityHistory historyObject = (BaseEntityHistory) tempEntityHistoryClass.newInstance();

		// 通过名字来获取
		BaseHistoryRepository baseHistoryRepository = (BaseHistoryRepository) context
				.getBean(getHistoryRepostioryClass(tempEntityHistoryClass));

		// 完善历史记录中的数据
		Integer version = baseHistoryRepository.countBySourceId(currentEntity.getId()) + 1;
		
		if(version==1) {
			// 将数据粘贴到历史对象
			historyObject.paste(currentEntity);
			historyObject.setVersion(version);
			if (getCurrentUser() != null)
				historyObject.setUpdateUserId(getCurrentUser().getId());
			historyObject.setUpdateDate(new Date());
			historyObject.setOperationType(SAVE_OPERATION);
			
			// 保存历史记录
			baseHistoryRepository.save(historyObject);
		}else if (!currentEntity.entityEqual(formerObject)){
			// 将数据粘贴到历史对象
			historyObject.paste(currentEntity);
			historyObject.setVersion(version);
			if (getCurrentUser() != null)
				historyObject.setUpdateUserId(getCurrentUser().getId());
			historyObject.setUpdateDate(new Date());
			historyObject.setOperationType(UPDATE_OPERATION);
			
			// 保存历史记录
			baseHistoryRepository.save(historyObject);
		}
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	private void createHistory(BaseEntity currentEntity, Integer operationType) throws Throwable {
		// 获取相应的历史类
		Class tempEntityHistoryClass = Class.forName(getEntityHistory(currentEntity.getClass()));

		// 生成历史对象
		BaseEntityHistory historyObject = (BaseEntityHistory) tempEntityHistoryClass.newInstance();

		// 将数据粘贴到历史对象
		historyObject.paste(currentEntity);

		// 通过名字来获取
		BaseHistoryRepository baseHistoryRepository = (BaseHistoryRepository) context
				.getBean(getHistoryRepostioryClass(tempEntityHistoryClass));

		// .getBean(getHistoryRepository(tempEntityHistoryClass));
		

		// 完善历史记录中的数据
		Integer version = baseHistoryRepository.countBySourceId(currentEntity.getId()) + 1;
		historyObject.setVersion(version);
		if (getCurrentUser() != null)
			historyObject.setUpdateUserId(getCurrentUser().getId());
		historyObject.setUpdateDate(new Date());
		historyObject.setOperationType(operationType);
		// 保存历史记录
		baseHistoryRepository.save(historyObject);
	}

	/**
	 * 获取实体类的Repository的类名简称
	 * 
	 * @param entityClass
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	private static String getHistoryRepository(Class entityClass) {
		String name = entityClass.getSimpleName() + "Repository";
		return name.substring(0, 1).toLowerCase() + name.substring(1);
	}

	private Class getHistoryRepostioryClass(Class entityClass) throws ClassNotFoundException {
		String name = "com.bpt.repository.history." + entityClass.getSimpleName() + "Repository";
		return Class.forName(name);
	}

	/**
	 * 根据实体类，以及包之间的关系获取相应的历史实体类
	 * 
	 * @param entityClass
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	private static String getEntityHistory(Class entityClass) {
		return entityClass.getPackage().getName() + ".history." + entityClass.getSimpleName() + "History";
	}

	private User getCurrentUser() {
		VaadinSession obj = VaadinSession.getCurrent();

		if (obj == null) {
			User user = new User();
			user.setId(0);
			user.setUserid("system");
			user.setLastname("system");

			return user;
		}

		return (User) obj.getAttribute(User.class.getName());
	}
}
