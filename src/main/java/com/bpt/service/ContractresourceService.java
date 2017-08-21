package com.bpt.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractResourcePriceForcast;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.repository.ContractResourcePriceForcastRepository;
import com.bpt.repository.ContractResourcePriceRepository;
import com.bpt.repository.ContractStatusRepository;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.repository.PriceComponentDetailRepository;
import com.bpt.util.Condition;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Service
public class ContractresourceService {

	@Autowired
	private ContractresourceRepository contractresourceRepository;

	@Autowired
	private ContractStatusRepository contractStatusRepository;
	
	@Autowired
	private ContractResourcePriceForcastRepository contractResourcePriceForcastRepository;
	
	@Autowired
	private ContractResourcePriceRepository contractResourcePriceRepository;
	
	@Autowired
	private PriceComponentDetailRepository priceComponentDetailRepository;

	public Contractresource findById(Integer id) {
		return contractresourceRepository.findById(id);
	}

	public Contractresource findByResourceRef(String resourceRef) {
		if (StringUtils.isTrimEmpty(resourceRef)) {
			return null;
		}

		return contractresourceRepository.findByResourceRef(resourceRef);
	}

	public List<Contractresource> findByContract(Contract contractid) {
		return contractresourceRepository.findByContract(contractid);
	}

	public List<Contractresource> findAll() {
		return contractresourceRepository.findAll();
	}

	public Contractresource save(Contractresource contract) {
		return contractresourceRepository.findById(contractresourceRepository.save(contract).getId());
	}

	public void delete(Contractresource contract) {
		contractresourceRepository.delete(contract);
	}

	public List<Contractresource> findByCommodity(Commodity commodity) {
		return contractresourceRepository.findByCommodity(commodity);
	}

	public List<Contractresource> findCounterPartyResource(Item Role, Commodity commodity) {
		return contractresourceRepository.findCounterPartyResource(Role, commodity);
	}

	public List<Contractresource> findActiveCounterPartyResource(Item Role, Commodity commodity) {

		List<ContractStatus> activeStatusList = new ArrayList<>();
		activeStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("1"));
		activeStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("2"));
		return contractresourceRepository.findActiveCounterPartyResource(Role, commodity, activeStatusList);
	}

	public BigDecimal findCounterPartyAmnout(Contractresource contractresource) {
		return contractresourceRepository.findCounterPartyAmnout(contractresource.getId());
	}

	public List<Contractresource> findByCounterpartyResource(Contractresource contractresource) {
		return contractresourceRepository.findByCounterpartyResourceId(contractresource.getId());
	}

	public List<Contractresource> queryByCondition(List<Condition> conditionList) {
		return contractresourceRepository.findAll(new Specification<Contractresource>() {

			@Override
			public Predicate toPredicate(Root<Contractresource> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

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
							Predicate contractRefPredicate = cb.like(root.get("contract").get("contractId"),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							Predicate resourceRefPredicate = cb.equal(root.get("resourceRef"),
									"%" + StringUtils.trimSpaces(str).toLowerCase() + "%");

							predicateList.add(cb.or(contractRefPredicate, resourceRefPredicate));
						} else if (dataType == 3) {// 3 字符
							Predicate contractRefPredicate = cb.like(cb.upper(root.get("contract").get("contractId")),
									"%" + StringUtils.trimSpaces(str).toUpperCase() + "%");

							Predicate resourceRefPredicate = cb.equal(cb.upper(root.get("resourceRef")),
									"%" + StringUtils.trimSpaces(str).toUpperCase() + "%");

							predicateList.add(cb.or(contractRefPredicate, resourceRefPredicate));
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

	public String findResourceRef(Contract contract, Commodity commodity) {

		String resourceRef = "";
		if (contract.getRoleId() != null && contract.getRoleId().getId() == ItemConstants.ITEM_BUYER) {
			String findResourceRef = contract.getContractId() + commodity.getShortName();

			String maxRef = contractresourceRepository.findforResourceRef(contract, commodity);

			String num = "";

			if (maxRef != null && maxRef.length() > 2) {
				num = maxRef.substring(maxRef.length() - 2, maxRef.length());

				if (num != null && NumberUtils.isIntegerNumber(num)) {
					int runningnum = NumberUtils.parseInt(num);
					runningnum = runningnum + 1;
					num = new Integer(runningnum).toString();
					if (num.length() == 1) {
						num = "0" + num;
					}
				} else {
					num = "02";
				}
			}

			resourceRef = findResourceRef + num;
		} else {
			String findResourceRef = contract.getContractId();
			String maxRef = contractresourceRepository.findforResourceRef(contract);
			String num = "01";

			if (maxRef != null && maxRef.length() > 2) {
				num = maxRef.substring(maxRef.length() - 2, maxRef.length());

				if (num != null && NumberUtils.isIntegerNumber(num)) {
					int runningnum = NumberUtils.parseInt(num);
					runningnum = runningnum + 1;
					num = new Integer(runningnum).toString();
					if (num.length() == 1) {
						num = "0" + num;
					}
				} else {
					num = "01";
				}
			}
			resourceRef = findResourceRef + num;
		}
		return resourceRef;
	}

	public List<Contractresource> findByContractAndResourceRef(Integer contractId, String resourceRef) {
		if (contractId == null) {
			return new ArrayList<Contractresource>();
		}

		if (StringUtils.isTrimEmpty(resourceRef)) {
			Contract contract = new Contract();
			contract.setId(contractId);

			return contractresourceRepository.findByContract(contract);
		}

		resourceRef = StringUtils.trimSpaces(resourceRef).toLowerCase();

		return contractresourceRepository.findByContractAndResourceRef(contractId, resourceRef);
	}

	public void resourceBalance(){
		List<ContractStatus> activeStatusList = new ArrayList<>();
		activeStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("2"));
		List<Contractresource> contractResourceList = contractresourceRepository.findActiveResource(activeStatusList);
		
		for(Contractresource resource:contractResourceList){
			ContractResourcePriceForcast priceForcast = contractResourcePriceForcastRepository.findByContractresource(resource);
			if(priceForcast!=null){
				if(priceForcast.getQpStart()!=null&&priceForcast.getQpEnd()!=null){
					List<ContractResourcePrice> priceList = contractResourcePriceRepository.findByContractResource(resource);
					for(ContractResourcePrice price:priceList){
					}
				}
			}
		}
		
	}
}