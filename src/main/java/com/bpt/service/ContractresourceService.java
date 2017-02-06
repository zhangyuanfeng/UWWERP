package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class ContractresourceService {

	@Autowired
	private ContractresourceRepository contractresourceRepository;

	public Contractresource findById(Integer id) {
		return contractresourceRepository.findById(id);
	}
	
	public Contractresource findByResourceRef(String resourceRef){
		return contractresourceRepository.findByResourceRef(resourceRef);
	}

	public List<Contractresource> findByContract(Contract contractid) {
		return contractresourceRepository.findByContract(contractid);
	}

	public List<Contractresource> findAll() {
		return contractresourceRepository.findAll();
	}

	public Contractresource save(Contractresource contract) {
		return contractresourceRepository.save(contract);
	}

	public void delete(Contractresource contract) {
		contractresourceRepository.delete(contract);
	}
	
	public List<Contractresource> findByCommodity(Commodity commodity){
		return contractresourceRepository.findByCommodity(commodity);
	}
	
	public List<Contractresource> findCounterPartyResource(Item Role,Commodity commodity){
		return contractresourceRepository.findCounterPartyResource(Role, commodity);
	}

	public Double findCounterPartyAmnout(Contractresource contractresource){
		return contractresourceRepository.findCounterPartyAmnout(contractresource);
	}
	
	public List<Contractresource> queryByCondition(List<Condition> conditionList) {
		 return contractresourceRepository.findAll(new Specification<Contractresource>(){

			@Override
			public Predicate toPredicate(Root<Contractresource> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

				// 条件集合
				List<Predicate> predicateList = new ArrayList<Predicate>();
				// 其他条件
				for (Condition condition : conditionList) {
					// 获取范围类型
					int scopeType = condition.getScopeType();
					if (scopeType == 4)  {// 4：等于（整形、浮点型）或者包含于（字符型）
						int dataType = condition.getDataType();
						String str = condition.getStrList().get(0);
						if(dataType==1) {
							Predicate contractPredicate = cb.equal(root.get("contract").get("id"), new Integer(StringUtils.trimSpaces(str)));
							
							Predicate counterpartyResourcePredicate = cb.equal(root.get("counterpartyResource").get("id"), new Integer(StringUtils.trimSpaces(str)));
							
							predicateList.add(cb.or(contractPredicate, counterpartyResourcePredicate));
						}
						if(dataType==3) {// 3 字符
							Predicate contractPredicate = cb.like(cb.upper(root.get("contract").get("id")),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");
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
	}
}