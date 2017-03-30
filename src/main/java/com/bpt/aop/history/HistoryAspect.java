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
 * 更新历史切面
 * 
 * @author 宋永
 *
 */

@Aspect
@Component
public class HistoryAspect {

	@Autowired
	private ApplicationContext context;

	/**
	 * 定义更新历史切入点，因为更新与保存都是通过save方法，所以这里指定了方法save()
	 */
	@Pointcut("execution (* com.bpt.repository.CountryRepository.save(..))")
	public void savePointcut() {

	}

	/**
	 * 在save()前需要判断是否会触发产生了变更，保存后才产生历史记录，所以这里选择通过环绕通知处理
	 * 
	 * @throws Throwable
	 * 
	 * @throws Exception
	 * @throws NoSuchFieldException
	 * @throws IllegalAccessException
	 * @throws IllegalArgumentException
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Around("savePointcut()")
	public Object arount(JoinPoint joinPoint) throws Throwable {

		// 取出参数数组
		Object[] args = joinPoint.getArgs();

		// save方法只有一个参数，该参数就是将要保存的实体对象
		Object arg = args[0];

		// 暂且只做了国家（国家实现BaseEntiy接口），如果是其他的直接屏蔽掉。后续可以在这里做些扩展，控制哪些需要历史模块！！！
		if (arg instanceof BaseEntity != true) {
			return ((ProceedingJoinPoint) joinPoint).proceed();
		}

		BaseEntity currentEntity = (BaseEntity) arg;

		// 获取对象id，如果id为空则表示新增，不做任何处理，直接保存即可；否则为更新操作
		Integer id = currentEntity.getId();
		if (id == null) {
			return ((ProceedingJoinPoint) joinPoint).proceed();
		}

		// 在保存之前，获取对象的前世
		CrudRepository crudRepository = (CrudRepository) joinPoint.getTarget();
		BaseEntity formerObject = (BaseEntity) crudRepository.findOne(id);

		// 执行save()方法
		Object returnValue = ((ProceedingJoinPoint) joinPoint).proceed();

		// 这里需要异常捕获，确保如果生成记录发生异常不影响正常的保存方法
		try {
			// 如果前世跟今生一样，则不做任何处理；否则添加历史记录
			if (!currentEntity.entityEqual(formerObject)) {

				// 获取相应的历史类
				Class tempEntityHistoryClass = Class.forName(getEntityHistory(arg.getClass()));

				// 生成历史对象
				BaseEntityHistory historyObject = (BaseEntityHistory) tempEntityHistoryClass.newInstance();

				// 将数据粘贴到历史对象
				historyObject.paste(formerObject);

				// 通过名字来获取
				BaseHistoryRepository baseHistoryRepository = (BaseHistoryRepository) context
						.getBean(getHistoryRepository(tempEntityHistoryClass));

				// 完善历史记录中的数据
				Integer version = baseHistoryRepository.countBySourceId(formerObject.getId()) + 1;
				historyObject.setVersion(version);
				historyObject.setUpdateUser(getCurrentUser());
				historyObject.setUpdateDate(new Date());

				// 保存历史记录
				baseHistoryRepository.save(historyObject);

			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		// 最后将更新后的值返回回去
		return returnValue;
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
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
