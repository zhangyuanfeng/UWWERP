package com.bpt.aop.history;

import static org.hamcrest.CoreMatchers.instanceOf;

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

import com.bpt.entity.Country;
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
	@Pointcut("execution (* com.bpt.repository.*.save(..))")
	public void savePointcut() {

	}

	/**
	 * 在save()前需要判断是否会触发产生了变更，保存后才产生历史记录，所以这里选择通过环绕通知处理
	 * 
	 * @throws Exception
	 * @throws NoSuchFieldException
	 * @throws IllegalAccessException
	 * @throws IllegalArgumentException
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Around("savePointcut()")
	public void arount(JoinPoint joinPoint) {

		try {
			// 取出参数数组
			Object[] args = joinPoint.getArgs();
			// 地球人都知道只有一个参数，该参数就是将要保存的实体对象
			Object arg = args[0];

			if (arg instanceof Country != true) {
				((ProceedingJoinPoint) joinPoint).proceed();
				return;
			}

			BaseEntity currentEntity = (BaseEntity) arg;

			// 获取对象id，如果id为空则表示新增，不做任何处理
			Integer id = currentEntity.getId();
			if (id == null) {
				return;
			}

			// 获取对象的前世
			CrudRepository crudRepository = (CrudRepository) joinPoint.getTarget();
			BaseEntity formerObject = (BaseEntity) crudRepository.findOne(id);

			// 如果前世跟今生一样，则不做任何处理；否则添加历史记录
			if (currentEntity.entityEqual(formerObject)) {
				return;
			}

			// 执行save()方法
			((ProceedingJoinPoint) joinPoint).proceed();

			// 通过实体类的注解找到相应的历史实体类
			EntityHistoryClass entityHistoryClass = currentEntity.getClass().getAnnotation(EntityHistoryClass.class);
			Class tempEntityHistoryClass = entityHistoryClass.value();

			// 生成历史对象
			BaseEntityHistory historyObject = (BaseEntityHistory) tempEntityHistoryClass.newInstance();

			// 将数据粘贴到历史对象
			historyObject.paste(formerObject);

			// 找到历史类的Repository
			HistoryServiceClass historyServiceClass = historyObject.getClass().getAnnotation(HistoryServiceClass.class);

			BaseHistoryService baseHistoryService = (BaseHistoryService) context.getBean(historyServiceClass.value());

			// 完善历史记录中的数据
			Integer version = baseHistoryService.countBySourceId(formerObject.getId()) + 1;
			historyObject.setVersion(version);
			historyObject.setUpdateUser(getCurrentUser());
			historyObject.setUpdateDate(new Date());

			// 保存历史记录
			baseHistoryService.save(historyObject);
		} catch (Throwable e) {
			// 出现异常，即保存失败，也没必要新增历史记录
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		String s = "3";
		System.out.println(s instanceof String);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
