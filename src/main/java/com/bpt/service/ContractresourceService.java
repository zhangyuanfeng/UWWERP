package com.bpt.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Vector;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.AtlasResourceEst;
import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityMarketValue;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractResourcePriceForcast;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.entity.Country;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.MarketElement;
import com.bpt.entity.Pair;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceAuditData;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.repository.AtlasResourceEstRepository;
import com.bpt.repository.ContractCostRepository;
import com.bpt.repository.ContractResourcePriceForcastRepository;
import com.bpt.repository.ContractResourcePriceRepository;
import com.bpt.repository.ContractStatusRepository;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.repository.ItemRepository;
import com.bpt.repositorySHARE.PriceIndexRepository;
import com.bpt.repository.ResourcePriceQpRepository;
import com.bpt.repository.UserMemeberRepository;
import com.bpt.ui.menu.ResourceMapper;
import com.bpt.util.Condition;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;

import com.constant.ItemEnum;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.factory.NumberFactory;


@Service
public class ContractresourceService {

	@Autowired
	private ContractresourceRepository contractresourceRepository;

	@Autowired
	private ContractStatusRepository contractStatusRepository;

	@Autowired
	private ContractCostRepository contractcostRepository;

	@Autowired
	private ContractResourcePriceForcastRepository contractResourcePriceForcastRepository;

	@Autowired
	private ContractResourcePriceRepository contractResourcePriceRepository;

	@Autowired
	private BLDDMappingService blDDMappingService;
	
	@Autowired
	private DisportDeclarationService disportDeclarationService;

	@Autowired
	private PriceIndexService priceComponentService;

	@Autowired
	private PriceIndexRepository priceIndexRepository;

	@Autowired
	private ResourceComponentService resourceComponentService;
	
	@Autowired
	private ContractresourceAmendService contractresourceAmendService;
	
	@Autowired
	private ContractresourcePriceForecastService contractresourcePriceForecastService;

	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	@Autowired
	private ResourcePriceQpRepository resourcePriceQpRepository;

	@Autowired
	private UserMemeberRepository userMemberRepository;

	@Autowired
	private BLResourceMappingService blResourceMappingService;

	@Autowired
	private LCResourceService lcResourceService;
	
	@Autowired
	private LCRequestService lcRequestService;
	
	@Autowired
	private ResourcePriceQPService resourcePriceQPService;
	
	@Autowired
	private ResourceComponentPenaltyService resourceComponentPenaltyService;
	
	@Autowired
	private ContractCostPriceDetailService contractCostPriceDetailService;
	
	@Autowired
	private ContractCostService contractCostService;
	
	@Autowired
	private ContractCostDetailService contractCostDetailService;
	
	@Autowired
	private InsuranceService insuranceService;

	@Autowired
	private PreInsuranceService PreInsuranceService;
	
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	
	@Autowired
	private CommodityService commodityService;	
	
	@Autowired
	private BLDDMappingService bLDDMappingService;
	
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	
	@Autowired
	private BLMappingService bLMappingService;
	
	@Autowired
	private BillLadingService billLadingService;

	@Autowired
	private ContractInvoiceService contractInvoiceService;

	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	private static final Logger logger = LoggerFactory.getLogger(ContractresourceService.class);

	@Autowired
	private ItemRepository itemService;


	@Autowired
	private ExpressionCalculateService expressionCalculateService;

	@Autowired
	private CommodityMarketValueService commodityMarketValueService;
	
	@Autowired
	private ResourceAuditDataService resourceAuditDataService;
	
	@Autowired
	private AtlasResourceEstRepository atlasResourceEstRepository;

	private BigDecimal totalValue;
	private BigDecimal priceValue;

	public Contractresource findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return contractresourceRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public List<ResourceMapper> queryByResourceRef(String resourceRef) {
		RowMapper<ResourceMapper> resourceMapper = new BeanPropertyRowMapper<ResourceMapper>(ResourceMapper.class);

		StringBuffer buffer = new StringBuffer(
				"SELECT r.id AS resourceId, r.contract_id AS contractId, r.resource_ref AS resourceRef FROM contractresource r ");
		buffer.append(" WHERE r.resource_ref LIKE '%").append(resourceRef).append("%'");

		logger.debug(buffer.toString());
		return jdbcTemplate.query(buffer.toString(), resourceMapper);
	}
	
	public List<Contractresource> queryContractresourceByResourceRef(String resourceRef) {
		List<Contractresource> result = new Vector();
		for(Contractresource resource:contractresourceRepository.findByResourceRefContaining(resourceRef)) {
			Contract contract = resource.getContract();
			if(contract.getRoleId().getId()==ItemConstants.ITEM_ROLE_BUYER && !contract.getStatusId().getActiveResourceFlag().equalsIgnoreCase("-1")) {
				result.add(resource);
			}
		}
		return result;
	}
	
	public List<Contract> queryUnImportContractByResourceRef(String resourceRef){
		List<Contract> result = new Vector();
		for(Contractresource resource:contractresourceRepository.findByResourceRefContaining(resourceRef)) {
			List<Contractresource> resourceList = contractresourceRepository.findByCounterpartyResourceId(resource.getId());
			for(Contractresource resourceItem:contractresourceRepository.findByResourceRefContaining(resourceRef)) {
				Contract contract = resourceItem.getContract();
				if(!contract.getStatusId().getActiveResourceFlag().equalsIgnoreCase("-1")) {
					if(contract.getCounterpartyId().getId() == 1258) {
						
					}
				}
			}
		}
		
		return result;
	}
	
	public List<ResourceMapper> queryByResourceRefAndCounterPartyRef(String resourceRef) {
		RowMapper<ResourceMapper> resourceMapper = new BeanPropertyRowMapper<ResourceMapper>(ResourceMapper.class);

		StringBuffer buffer = new StringBuffer(
				"SELECT r.id AS resourceId, r.contract_id AS contractId, r.resource_ref AS resourceRef FROM contractresource r LEFT JOIN contractresource cr on cr.id = r.counterparty_resource");
		buffer.append(" WHERE r.resource_ref LIKE '%").append(resourceRef).append("%' OR  cr.resource_ref LIKE '%").append(resourceRef).append("%'");

		logger.debug(buffer.toString());
		return jdbcTemplate.query(buffer.toString(), resourceMapper);
	}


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

	public List<Contractresource> findByContractId(Integer contractid) {
		return contractresourceRepository.findByContractId(contractid);
	}
	
	public Boolean verfiyDupResource(Contract contractid,String resourceRef,Commodity commodity){
		Boolean flag = true;
		//出口不需要check
		if(contractid.getRoleId().getId().intValue()== ItemConstants.ITEM_ROLE_SELLER){
			return flag;
		}
		//合金不需要check
		if(commodity.getGroup().getId().intValue() == ItemEnum.getInstance().COMMODITY_GROUP_CR.getId()){
			return flag;
		}
		//锰矿不需要check
		if(commodity.getGroup().getId().intValue() == ItemEnum.getInstance().COMMODITY_GROUP_MN.getId()){
			return flag;
		}
		List<Contractresource> resourceList = contractresourceRepository.findByContract(contractid);
		for(Contractresource resource:resourceList){
			if(resource.getCommodityId().intValue()==commodity.getId().intValue()&&!resourceRef.equalsIgnoreCase(resource.getResourceRef())){
				flag = false;
			}
		}
		return flag;
	}
	
	public List<Contractresource> findByContractWithoutInsurance(Contract contractid) {
		return contractresourceRepository.findByContractWithoutInsurance(contractid);
	}

	public List<Contractresource> findAll() {
		return contractresourceRepository.findAll();
	}

	public Contractresource save(Contractresource contractresource) {
		return contractresourceRepository.findById(contractresourceRepository.save(contractresource).getId());
	}

	public void changeCounterPartyResource(Contractresource resourceItem){
		//删除船信息
		resourceItem.setShipName("");
		contractresourceRepository.save(resourceItem);
		
		// 删除resource_component
		resourceComponentService.deleteByContractresource(resourceItem);

		// 删除bl_disport_mapping
		bLDDMappingService.deleteByDisportDeclarationResource(resourceItem);

		// 删除disport_declaration
		List<DisportDeclaration> ddLists = disportDeclarationService.findByResource(resourceItem);
		
		for(DisportDeclaration dd:ddLists) {
			resourceComponentService.deleteByDisportDeclaration(dd);
		}
		
		disportDeclarationService.deleteByResource(resourceItem);

		// 删除declaration event
		contractShipmentEventService.deleteByContractresourceIdAndEventId(resourceItem.getId(),
				ItemEnum.getInstance().CONTRACT_EVENT_DISPORT_DECLARATION.getItem());

		// 删除bl_mapping
		List<Ladingbill> ladingbills = bLResourceMappingService.findBLByResource(resourceItem);
		
		for (Ladingbill ladingbill : ladingbills) {
			bLMappingService.deleteByChildBL(ladingbill);
		}

		// 删除bl_resource_mapping
		bLResourceMappingService.deleteByContractResource(resourceItem);

		// 删除ladingbill
		for (Ladingbill ladingbill : ladingbills) {
			contractCostService.deleteByBl(ladingbill);
			billLadingService.delete(ladingbill);
		}

		// 删除loading event
		contractShipmentEventService.deleteByContractresourceIdAndEventId(resourceItem.getId(),
				ItemEnum.getInstance().CONTRACT_EVENT_LOADING_QUANTITY.getItem());
		
		// 删除报船
		contractShipmentEventService.deleteByContractresourceIdAndEventId(resourceItem.getId(),
				ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
		
		// Cancel所有发票
		List<ContractInvoice> inviceList = contractInvoiceService.findByContractresouce(resourceItem);
		for(ContractInvoice invoice:inviceList){
			invoice.setInvoiceStatusId(ItemEnum.getInstance().INV_STATUS_Cancel.getItem());
			contractInvoiceService.save(invoice);
		}
		
		//Delete所有Cost
		//contractCostService.deleteByContractresource(resourceItem);
	}
	
	public void delete(Contractresource resourceItem) {
		contractresourcePriceForecastService.deleteByContractResource(resourceItem);
		// 删除操作
		resourcePriceQPService.deleteByContractresource(resourceItem);
		// 删除resourceComponent之前，先删除resourceComponentPenalty
		List<ResourceComponent> resourceComponentList = resourceComponentService.findByContractresource(resourceItem);
		
		for (ResourceComponent resourceComponent : resourceComponentList) {
			resourceComponentPenaltyService.deleteByResourceComponent(resourceComponent);
		}
		resourceComponentService.deleteByContractresource(resourceItem);
		contractCostPriceDetailService.deleteByResource(resourceItem);
		contractresourcePriceService.deleteByContractResource(resourceItem);

		blDDMappingService.deleteByDisportDeclarationResource(resourceItem);
		
		List<DisportDeclaration> ddList = disportDeclarationService.findByResource(resourceItem);
		
		for(DisportDeclaration dd:ddList){
			resourceComponentService.deleteByDisportDeclaration(dd);
		}

		disportDeclarationService.deleteByResource(resourceItem);
		
		// 删除bl_mapping
		List<Ladingbill> ladingbills = bLResourceMappingService.findBLByResource(resourceItem);
		
		for (Ladingbill ladingbill : ladingbills) {
			bLMappingService.deleteByChildBL(ladingbill);
		}

		// 删除bl_resource_mapping
		bLResourceMappingService.deleteByContractResource(resourceItem);

		// 删除ladingbill
		for (Ladingbill ladingbill : ladingbills) {
			contractCostService.deleteByBl(ladingbill);
			billLadingService.delete(ladingbill);
		}
		
		List<ContractresourceAmend> resourceAmendList = contractresourceAmendService.findByCounterpartyResource(resourceItem);
		
		for(ContractresourceAmend resourceAmend:resourceAmendList) {
			resourceAmend.setCounterpartyResource(null);
			contractresourceAmendService.save(resourceAmend);
		}
			
		// Cancel所有发票
		List<ContractInvoice> inviceList = contractInvoiceService.findByContractresouce(resourceItem);
		for(ContractInvoice invoice:inviceList){
			invoice.setInvoiceStatusId(ItemEnum.getInstance().INV_STATUS_Cancel.getItem());
			contractInvoiceService.save(invoice);
		}
	
		contractShipmentEventService.deleteByContractresource(resourceItem);
		
		contractCostService.deleteByContractresource(resourceItem);
		
		lcResourceService.deleteByResource(resourceItem);
		
		lcRequestService.deleteByResource(resourceItem);
		
		insuranceService.deleteByResource(resourceItem);
		
		PreInsuranceService.deleteByResource(resourceItem);
		
		contractresourceRepository.delete(resourceItem);
	}

	public List<Contractresource> findByCommodity(Commodity commodity) {
		return contractresourceRepository.findByCommodityId(commodity.getId());
	}

	public List<Contractresource> findCounterPartyResource(Item Role, Commodity commodity) {
		return contractresourceRepository.findCounterPartyResource(Role, commodity.getId());
	}

	public List<Contractresource> findActiveCounterPartyResource(Item Role, Commodity commodity, User user) {

		List<ContractStatus> activeStatusList = new ArrayList<>();
		activeStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("1"));
		activeStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("2"));
		
		List<ContractStatus> exactiveStatusList = new ArrayList<>();
		exactiveStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("1"));
		exactiveStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("2"));
		exactiveStatusList.add(contractStatusRepository.findByName("Contract Closed"));
		
		List<Contractresource> resultList = new Vector();
		List<Contractresource> resoucreList = contractresourceRepository.findActiveCounterPartyResource(Role, commodity.getId(),
				activeStatusList);
		for (Contractresource resourceItem : resoucreList) {
			BigDecimal importBLQty = blResourceMappingService.getLoadTotalQty(resourceItem);
			if (importBLQty == null || importBLQty.compareTo(new BigDecimal("0")) <= 0) {
				importBLQty = resourceItem.getQuantity();
			}


			List<Contractresource> exportresoucreList = contractresourceRepository
					.findByCounterpartyActiveResourceId(resourceItem.getId(), exactiveStatusList);

			BigDecimal exportTotalQty = new BigDecimal("0");
			for (Contractresource exportItem : exportresoucreList) {
				BigDecimal exportQty = blResourceMappingService.getLoadTotalQty(exportItem);
				if (exportQty == null || exportQty.compareTo(new BigDecimal("0")) <= 0) {
					exportTotalQty = exportTotalQty.add(exportItem.getQuantity());
				} else {
					exportTotalQty = exportTotalQty.add(exportQty);
				}
			}

			if (importBLQty.compareTo(exportTotalQty) <= 0) {
				continue;
			}

			CompanyTeam profitTeam = resourceItem.getContract().getProfitCenter();
			CompanyTeam operateTeam = resourceItem.getContract().getCostCenter();
			UserMemeber profitMember = userMemberRepository.findByUserAndTeam(user, profitTeam);
			UserMemeber operateMember = userMemberRepository.findByUserAndTeam(user, operateTeam);
			if (profitMember != null || operateMember != null) {
				resultList.add(resourceItem);
			}
		}
		return resultList;
	}

	public BigDecimal findCounterPartyAmnout(Contractresource contractresource) {
		return contractresourceRepository.findCounterPartyAmnout(contractresource.getId());
	}

	public List<Contractresource> findByCounterpartyResource(Contractresource contractresource) {
		return contractresourceRepository.findByCounterpartyResourceId(contractresource.getId());
	}

	public List<Contractresource> findByCounterpartyActiveResourceId(Integer contractresourceId,
			List<ContractStatus> statusList) {
		return contractresourceRepository.findByCounterpartyActiveResourceId(contractresourceId, statusList);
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

			String maxRef = contractresourceRepository.findforResourceRef(contract, commodity.getId());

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

	public void resourceMktPrice() {
		List<ContractStatus> activeStatusList = new ArrayList<>();
		activeStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("1"));
		activeStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("2"));
		List<Contractresource> contractResourceList = contractresourceRepository.findActiveResource(activeStatusList);

		for (Contractresource resource : contractResourceList) {
			ContractResourcePriceForcast priceForcast = contractResourcePriceForcastRepository
					.findByContractresource(resource);
			if (priceForcast != null) {
				if (resource.getContract().getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER) {
					CommodityMarketValue marketValue = commodityMarketValueService
							.findByCommodityId(resource.getCommodityId());
					if (marketValue != null) {
						countMktPrice(priceForcast, marketValue);
					}
				}
				contractResourcePriceForcastRepository.save(priceForcast);
			}
		}
	}
	
	public void setLCDueDate() {
		List<Contractresource> contractResourceList = contractresourceRepository.findAll();
		for (Contractresource resource : contractResourceList) {
			try {
			ContractResourcePriceForcast priceForcast = contractResourcePriceForcastRepository
					.findByContractresource(resource);	
			String paymentDueDatevalue = resource.getContract().getPaymentDueDate();
			if (priceForcast != null && priceForcast.getLcDueDate()== null &&paymentDueDatevalue!=null&& paymentDueDatevalue.length()>2) {
				Contract contract = resource.getContract();
				String preName = paymentDueDatevalue.substring(0, 2);
				String lastName = paymentDueDatevalue.substring(2, paymentDueDatevalue.length()).trim();
				if (preName.startsWith("DD")) {
					// Determine the date，取准确日期
					SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
					priceForcast.setLcDueDate(format.parse(lastName));
				}else if (preName.startsWith("LD")) {
					// after B/L Issue，取最早提单事件日期后几天
					Integer lastDay = 0;
					lastDay = Integer.valueOf(lastName);
					if (lastDay >= 0) {
						Item eventType = new Item(ItemConstants.ITEM_LOADING_QUANTITY);
						List<ContractShipmentEvent> events = contractShipmentEventService
								.findByContractAndEventIdOrderByEventTime(contract, eventType);
						if (events.size() != 0) {
							ContractShipmentEvent event = events.get(0);
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(event.getEventTime());
							lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
							priceForcast.setLcDueDate(lastTime.getTime());
						}
					}
				} else if (preName.startsWith("VN")) {
					// after B/L Issue，取最早提单事件日期后几天
					Integer lastDay = 0;
					lastDay = Integer.valueOf(lastName);
					if (lastDay >= 0) {
						Item eventType = new Item(ItemConstants.ITEM_VESSEL_NOMINATION);
						List<ContractShipmentEvent> events = contractShipmentEventService
								.findByContractAndEventIdOrderByEventTime(contract, eventType);
						if (events.size() != 0) {
							ContractShipmentEvent event = events.get(0);
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(event.getEventTime());
							lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
							priceForcast.setLcDueDate(lastTime.getTime());
						}
					}
				} else if (preName.startsWith("CD")&&NumberUtils.isIntegerNumber(lastName)) {
					// after Contract，取合同签订日期后几天
					Integer lastDay = 0;
					lastDay = Integer.valueOf(lastName);
					if (lastDay >= 0) {
						Calendar lastTime = Calendar.getInstance();
						lastTime.setTime(contract.getContractDate());
						lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
						priceForcast.setLcDueDate(lastTime.getTime());
					}
				} else if (preName.startsWith("CS")&&NumberUtils.isIntegerNumber(lastName)) {
					// after Contract，取合同签订日期后几天
					Integer lastDay = 0;
					lastDay = Integer.valueOf(lastName);
					if (lastDay >= 0) {
						Calendar lastTime = Calendar.getInstance();
						lastTime.setTime(contract.getSignedDate());
						lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
						priceForcast.setLcDueDate(lastTime.getTime());
					}
				}else if (preName.startsWith("BD")&&NumberUtils.isIntegerNumber(lastName)) {
					// days before Laycan Start
					Integer lastDay = 0;
					lastDay = Integer.valueOf(lastName);
					if (lastDay >= 0 && resource.getLaycanStartDate()!=null) {
						Calendar date = Calendar.getInstance();
						date.setTime(resource.getLaycanStartDate());
						date.set(Calendar.DATE, date.get(Calendar.DATE) - lastDay);
						priceForcast.setLcDueDate(date.getTime());
					}
				} else if (preName.startsWith("SD")&&NumberUtils.isIntegerNumber(lastName)) {
					// after Vessel Pass SG，取经过新加坡的船移动事件后几天
					Integer lastDay = 0;
					lastDay = Integer.valueOf(lastName);
		
					Item vesselMovementType = new Item(ItemConstants.ITEM_SINGAPORE_ETA);
					List<ContractShipmentEvent> events = contractShipmentEventService
								.findByContractAndSubeventTypeOrderByEventTime(contract, vesselMovementType);
					if (events.size() != 0) {
							ContractShipmentEvent event = events.get(0);
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(event.getEventTime());
							lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
							priceForcast.setLcDueDate(lastTime.getTime());
					}
				} else if (preName.startsWith("DC")&&NumberUtils.isIntegerNumber(lastName)) {
					// after Custom Declaration，取报关事件后几天
					Integer lastDay = 0;
					lastDay = Integer.valueOf(lastName);
					if (lastDay >= 0) {
						Item eventType = new Item(ItemConstants.CUSTOM_DECLARATION);
						List<ContractShipmentEvent> events = contractShipmentEventService
								.findByContractAndEventIdOrderByEventTime(contract, eventType);
						if (events.size() != 0) {
							ContractShipmentEvent event = events.get(0);
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(event.getEventTime());
							lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
							priceForcast.setLcDueDate(lastTime.getTime());
						}
					}
				}
				
				contractResourcePriceForcastRepository.save(priceForcast);
			}
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	
	
	public void resourceMTDUpdate() {
		logger.info("UpdateMTD..init..Start");
		List<ContractResourcePriceForcast> priceForcastList = contractResourcePriceForcastRepository.findByQPTime();
		for(ContractResourcePriceForcast cpf:priceForcastList) {
		try {
			Contractresource resource = cpf.getContractresource();
			 String period = "";
		     List<Ladingbill> blList = this.blResourceMappingService.findBLByResource(resource);
		     if (blList.size() == 0){
		           period = "Contract Value";
		     }else{
		        boolean flag = true;
		        	for(Ladingbill bl:blList) {
		        		 List<ResourceComponent> resultlist = this.resourceComponentService.findPriceCountByContractresourceAndStage(resource, bl.getBlRef()+"|Actual Results|");
		        		 if (resultlist.size() >= 3){
				              period = ((ResourceComponent)resultlist.get(0)).getComponentValueStage();
				              flag = false;
				              break;
				         }
		        	}
		            
		        	if(flag) {
			        	for(Ladingbill bl:blList) {
			        		 List<ResourceComponent> resultlist = this.resourceComponentService.findPriceCountByContractresourceAndStage(resource, bl.getBlRef()+"|Disport|");
			        		 if (resultlist.size() >= 3){
					              period = ((ResourceComponent)resultlist.get(0)).getComponentValueStage();
					              flag = false;
					              break;
					         }
			        	}
		        	}
		        	
		        	if(flag) {
			        	for(Ladingbill bl:blList) {
			        		 List<ResourceComponent> resultlist = this.resourceComponentService.findPriceCountByContractresourceAndStage(resource, bl.getBlRef()+"|Load|");
			        		 if (resultlist.size() >= 3){
					              period = ((ResourceComponent)resultlist.get(0)).getComponentValueStage();
					              flag = false;
					              break;
					         }
			        	}
		        	}

		        	if(flag) {
		                 period = "Contract Value";
		            }
		        }
		        
            BigDecimal mtdValue = countPrice(resource, period, ItemConstants.ITEM_FINAL_PRICE);
            cpf.setPricecenterMTD(mtdValue);
            contractResourcePriceForcastRepository.save(cpf);
            }catch(Exception e) {
            	e.printStackTrace();
            }
		}
		logger.info("UpdateMTD..init..End");
	}

	public void resourceBalance() {
		List<ContractStatus> activeStatusList = new ArrayList<>();
		
		activeStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("1"));
		
		activeStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("2"));
		
		List<Contractresource> contractResourceList = contractresourceRepository.findActiveResource(activeStatusList);
		
//		List<Contractresource> contractResourceList = contractresourceRepository.findByContractId(12012);

		
		System.out.println("ResourceSize:"+contractResourceList.size());
		
		for (Contractresource resource : contractResourceList) {
			resourceValueForcast(resource);
		}

	}

	public BigDecimal getProAmount(Contractresource resource) {
		BigDecimal amount = new BigDecimal("0");
		amount = countAmount(resource, "Contract Value", amount, ItemConstants.ITEM_PROVISIONAL_PRICE);
		return amount;
	}

	private Date getQPQPEventDate(ResourcePriceQp elementData) {
		List<ContractShipmentEvent> contractShipmentEvent = new Vector<>();
		Date LabelValue = null;

		if (elementData.getReferenceEventId() == null) {
			return null;
		}

		if(elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Settlement_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndEventId(elementData.getContractResourcePrice().getContractResource(), 
					itemService.findById(ItemConstants.ITEM_Settlement_event_date));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			}else{
				LabelValue = null;
			}
		}
		
		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Load_Port_Nor_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
					elementData.getContractResourcePrice().getContractResource(),
					itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(),
						itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				}
			}
		}

		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Discharge_Port_Nor_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
					elementData.getContractResourcePrice().getContractResource(),
					itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(),
						itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				}else {
					LabelValue = null;
				}
			}else {
				LabelValue = null;
			}
			
			if(LabelValue == null){
				contractShipmentEvent = contractShipmentEventService
						.findByContractresourceAndSubeventType(elementData.getContractResourcePrice().getContractResource(),ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_ETA.getItem());
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
					return LabelValue;
				} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
					contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(elementData.getContractResourcePrice().getContractResource(),ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_ETA.getItem());
					if (contractShipmentEvent.size() > 0) {
						LabelValue = contractShipmentEvent.get(0).getEventTime();
						return LabelValue;
					}
				} 
			}
		}

		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_BL_date) {
			List<Ladingbill> bl = blResourceMappingService
					.findBLByResource(elementData.getContractResourcePrice().getContractResource());
			if (bl.size() > 0) {
				LabelValue = bl.get(0).getIssueDate();
			} else {
				LabelValue = null;
			}
		}

		if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
			LabelValue = elementData.getContractResourcePrice().getContractResource().getLaycanStartDate();
		}
		return LabelValue;

	}

	private Date getForcastQPEventDate(ResourcePriceQp elementData) {
		List<ContractShipmentEvent> contractShipmentEvent = new Vector<>();
		Date LabelValue = new Date();
		if (elementData.getReferenceEventId() == null) {
			return null;
		}
		
		if(elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Settlement_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndEventId(elementData.getContractResourcePrice().getContractResource(), 
					itemService.findById(ItemConstants.ITEM_Settlement_event_date));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			}else{
				LabelValue = null;
			}
		}
			
		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Load_Port_Nor_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
					elementData.getContractResourcePrice().getContractResource(),
					itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(),
						itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				} else {
					List<Ladingbill> bl = blResourceMappingService
							.findBLByResource(elementData.getContractResourcePrice().getContractResource());
					if (bl.size() > 0) {
						LabelValue = bl.get(0).getIssueDate();
					} else if (elementData.getContractResourcePrice().getContractResource()
							.getLaycanEndDate() != null) {
						LabelValue = elementData.getContractResourcePrice().getContractResource().getLaycanEndDate();
					} else if (elementData.getContractResourcePrice().getContractResource()
							.getLatestShipmentDate() != null) {
						LabelValue = elementData.getContractResourcePrice().getContractResource()
								.getLatestShipmentDate();
					}
				}
			}
		}
		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Discharge_Port_Nor_date) {
			LabelValue = getNorDate(elementData.getContractResourcePrice().getContractResource());
		}

		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_BL_date) {
			List<Ladingbill> bl = blResourceMappingService
					.findBLByResource(elementData.getContractResourcePrice().getContractResource());
			if (bl.size() > 0) {
				LabelValue = bl.get(0).getIssueDate();
			} else if (elementData.getContractResourcePrice().getContractResource().getLaycanEndDate() != null) {
				LabelValue = elementData.getContractResourcePrice().getContractResource().getLaycanEndDate();
			} else if (elementData.getContractResourcePrice().getContractResource().getLatestShipmentDate() != null) {
				LabelValue = elementData.getContractResourcePrice().getContractResource().getLatestShipmentDate();
			}
		}
		if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
			LabelValue = elementData.getContractResourcePrice().getContractResource().getLaycanStartDate();
		}
		return LabelValue;
	}

	private Date getNorDate(Contractresource resource) {
		List<Ladingbill> bl = blResourceMappingService.findBLByResource(resource);
		Date LabelValue = null;
		Date loadDate = null;

		List<ContractShipmentEvent> contractShipmentEvent = contractShipmentEventService
				.findByContractresourceAndSubeventType(resource,
						itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
		if (contractShipmentEvent.size() > 0) {
			LabelValue = contractShipmentEvent.get(0).getEventTime();
			return LabelValue;
		} else if (resource.getCounterpartyResource() != null) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(resource,
					itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
				return LabelValue;
			}
		} 
		
		contractShipmentEvent = contractShipmentEventService
				.findByContractresourceAndSubeventType(resource,ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_ETA.getItem());
		if (contractShipmentEvent.size() > 0) {
			LabelValue = contractShipmentEvent.get(0).getEventTime();
			return LabelValue;
		} else if (resource.getCounterpartyResource() != null) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(resource,ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_ETA.getItem());
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
				return LabelValue;
			}
		} 

		if (bl.size() > 0) {
			loadDate = bl.get(0).getIssueDate();
		} else if (resource.getLaycanEndDate() != null) {
			loadDate = resource.getLaycanEndDate();
		} else if (resource.getLatestShipmentDate() != null) {
			loadDate = resource.getLatestShipmentDate();
		}

		if (loadDate != null) {
			Country country = commodityService.findById(resource.getCommodityId()).getCountry();
			if (country!=null&&country.getShipday()!=null) {
				GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
				gcLast.setTime(loadDate);
				gcLast.add(Calendar.DATE, country.getShipday());
				LabelValue = gcLast.getTime();
			} else {
				GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
				gcLast.setTime(loadDate);
				gcLast.add(Calendar.DATE, 5);
				LabelValue = gcLast.getTime();
			}
		}

		return LabelValue;
	}

	private void countMKTPrice(Contractresource resourceItem, String parameterPeriod, int PriceType) {

		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(PriceType);
		List<ContractResourcePrice> provisionaltypicalValueList = contractResourcePriceRepository
				.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);

		BigDecimal WMTamount = new BigDecimal("0");
		BigDecimal DMTamount = new BigDecimal("0");
		BigDecimal BLamount = new BigDecimal("0");
		BigDecimal BLDMTamount = new BigDecimal("0");
		//BigDecimal moisture = new BigDecimal("0");

		PriceIndex priceIndex = priceIndexRepository.findByComponentCode("WMT");
		List<ResourceComponent> componentList = resourceComponentService
				.findByContractresourceAndPriceIndex(resourceItem, priceIndex);

		for (ResourceComponent component : componentList) {
			if (component.getComponentValueStage() != null
					&& component.getComponentValueStage().contains(parameterPeriod)) {
				WMTamount = WMTamount.add(component.getValue());
				
				if (component.getDisportDeclaration() != null
						&& component.getBl() != null) {
					BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
							component.getBl(), component.getDisportDeclaration());
					if (blDD != null) {
						BLamount = BLamount.add(blDD.getAmount());
					} else {
						BLamount = BLamount.add(component.getBl().getWeight());
					}
				} else if (component.getBl() != null) {
					BLamount = BLamount.add(component.getBl().getWeight());
				} else {
					ResourceComponent resourceContractComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
									"Contract Value", priceIndex);
					BLamount = resourceContractComponent.getValue();
				}
			}
		}

		PriceIndex priceDMTIndex = priceIndexRepository.findByComponentCode("DMT");
		List<ResourceComponent> componentDMTList = resourceComponentService
				.findByContractresourceAndPriceIndex(resourceItem, priceDMTIndex);

		for (ResourceComponent component : componentDMTList) {
			if (component.getComponentValueStage() != null
					&& component.getComponentValueStage().contains(parameterPeriod)) {
				DMTamount = DMTamount.add(component.getValue());
			}
		}

		
		if(BLamount.compareTo(new BigDecimal(0))==0){
			BLamount = WMTamount;
		}

		PriceIndex unitIndex = priceIndexRepository.findByComponentCode("Moisture");
		List<ResourceComponent> unitIndexList = resourceComponentService
				.findByContractresourceAndPriceIndex(resourceItem, unitIndex);
		ResourceComponent unitComponent = null;
		
		BigDecimal loadwater = null;
		
		BigDecimal contractwater = null;

		for (ResourceComponent component : unitIndexList) {
			if (component.getComponentValueStage() != null
					&& component.getComponentValueStage().contains(parameterPeriod) && component.getValue() != null) {
				unitComponent = component;
			}
			if (component.getComponentValueStage() != null
					&& component.getComponentValueStage().contains("|Load|") && component.getValue() != null) {
				loadwater = component.getValue();
			}
			if (component.getComponentValueStage() != null
					&& component.getComponentValueStage().contains("Contract Value") && component.getValue() != null) {
				contractwater = component.getValue();
			}
		}
		
		if(loadwater==null) {
			loadwater = contractwater ;
		}

		if (unitComponent != null) {
			if (!ObjectUtils.isEmpty(provisionaltypicalValueList)) {
				for (ContractResourcePrice crPrice : provisionaltypicalValueList) {
					String uomType = crPrice.getUomType() == null ? "" : crPrice.getUomType().getName();
					Integer precision = crPrice.getPrecision() == null ? 0 : crPrice.getPrecision();
					BigDecimal unitValue = expressionCalculateService.getMKTPrice(crPrice,
							unitComponent.getComponentValueStage());
					BigDecimal price = new BigDecimal(0);
					if (unitValue != null)
						price = unitValue.setScale(precision, BigDecimal.ROUND_HALF_UP);
					BigDecimal amount = new BigDecimal(0);
					BigDecimal totalamount = new BigDecimal(0);
					BigDecimal unit = new BigDecimal(1);

					if (StringUtils.equals(uomType, "Total")) {
						amount = new BigDecimal(1);
					} else {
						// Get Amount
						if (uomType.startsWith("WMT")) {
							amount = WMTamount;
						} else if (uomType.startsWith("BL WMT") && BLamount.compareTo(new BigDecimal("0")) > 0) {
							amount = BLamount;
						} else if (uomType.startsWith("BL DMT") && BLamount.compareTo(new BigDecimal("0")) > 0) {
							amount = BLamount.multiply((new BigDecimal(100)).subtract(loadwater).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP));
						} else if (uomType.startsWith("WMT")) {
							amount = WMTamount;
						} else if (uomType.startsWith("DMT")) {
							amount = WMTamount.multiply((new BigDecimal(100)).subtract(loadwater).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP));
						}

						// DMTU or WMTU
						if (uomType.length() == 4) {
							PriceIndex unitFeIndex = priceIndexRepository.findByComponentCode("Fe");
							ResourceComponent unitFeComponent = null;
							if (unitFeIndex != null)
								unitFeComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(

												crPrice.getContractResource(), unitComponent.getComponentValueStage(),
												unitFeIndex);

							if (unitFeComponent != null && unitFeComponent.getValue() != null) {
								unit = unitFeComponent.getValue();
							}
						}
					}
	//				System.out.println("price:"+price+"amount:"+amount+"unit:"+unit);
					totalamount = price.multiply(amount).multiply(unit).setScale(2, BigDecimal.ROUND_HALF_UP);
	//				System.out.println("subamount:"+totalamount);
					totalValue = totalValue.add(totalamount);
				}
			}
			if (resourceItem.getPriceUint() == null || resourceItem.getPriceUint().getId() == ItemConstants.ITEM_DMT) {
				if (DMTamount.compareTo(new BigDecimal(0)) > 0)
					priceValue = totalValue.divide(DMTamount, 4, BigDecimal.ROUND_HALF_UP);
			} else {
				if (WMTamount.compareTo(new BigDecimal(0)) > 0)
					priceValue = totalValue.divide(WMTamount, 4, BigDecimal.ROUND_HALF_UP);
			}
//			System.out.println("TotalPrice:"+totalValue);
//			System.out.println("priceValue:"+priceValue);
			totalValue = totalValue.setScale(2, BigDecimal.ROUND_HALF_UP);
		}
	}

	private void countMktPrice(ContractResourcePriceForcast forcast, CommodityMarketValue commodityMarketValue) {
		BigDecimal unitValue = expressionCalculateService.getMarketPrice(forcast, commodityMarketValue).setScale(4,
				RoundingMode.HALF_UP);
		BigDecimal amount = unitValue.multiply(forcast.getQuantity()).setScale(2, RoundingMode.HALF_UP);
		forcast.setMarketPrice(unitValue);
		forcast.setMarketAmount(amount);
	}

	private BigDecimal countPrice(Contractresource resourceItem, String parameterPeriod, int PriceType) {
		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(PriceType);
		List<ContractResourcePrice> provisionaltypicalValueList = contractResourcePriceRepository
				.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);

		BigDecimal totalValue = new BigDecimal(0);
		BigDecimal priceValue = new BigDecimal(0);
		BigDecimal WMTamount = new BigDecimal(0);
		BigDecimal DMTamount = new BigDecimal(0);

		PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
		ResourceComponent resourceComponent = null;
		if (priceIndex != null)
			resourceComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod, priceIndex);

		PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");
		ResourceComponent resourceComponentDMT = null;
		if (priceIndex != null)
			resourceComponentDMT = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(
					resourceItem, parameterPeriod, priceIndexDMT);

		if (resourceComponent != null) {
			if (resourceComponent.getValue() == null) {
				return priceValue;
			}
			WMTamount = resourceComponent.getValue();
			if (resourceComponentDMT != null && resourceComponentDMT.getValue() != null) {
				DMTamount = resourceComponentDMT.getValue();
			} else {
				PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
				ResourceComponent unitComponent = resourceComponentService
						.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod,
								unitIndex);
				if (unitComponent != null && unitComponent.getValue() != null) {
					BigDecimal moisture = new BigDecimal(100).subtract(unitComponent.getValue());
					DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
				}
			}
		}

		if (!ObjectUtils.isEmpty(provisionaltypicalValueList)){
				for (ContractResourcePrice crPrice : provisionaltypicalValueList) {
					//String componentName = StringUtils.ObjectToString(crPrice.getComponentName());
					String uomType = crPrice.getUomType() == null ? "" : crPrice.getUomType().getName();
					Integer precision = crPrice.getPrecision() == null ? 0 : crPrice.getPrecision();
	
					BigDecimal unitValue = expressionCalculateService.getPrice(crPrice, parameterPeriod).getValue();
	
					BigDecimal price = new BigDecimal(0);
					if (unitValue != null)
						price = unitValue.setScale(precision, BigDecimal.ROUND_HALF_UP);
	
					BigDecimal amount = new BigDecimal(0);
					BigDecimal totalamount = new BigDecimal(0);
					BigDecimal unit = new BigDecimal(1);
	
					if (StringUtils.equals(uomType, "Total")) {
						amount = new BigDecimal(1);
					} else {
						// Get Amount
						if (uomType.startsWith("WMT")) {
							if (resourceComponent != null && resourceComponent.getValue() != null)
								amount = WMTamount;
						} else if (uomType.startsWith("BL WMT")) {
							if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
									&& resourceComponent.getBl() != null) {
								BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
										resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
								if (blDD != null) {
									amount = amount.add(blDD.getAmount());
								} else {
									amount = amount.add(resourceComponent.getBl().getWeight());
								}
							} else if (resourceComponent != null && resourceComponent.getBl() != null) {
								amount = resourceComponent.getBl().getWeight();
							} else {
								ResourceComponent resourceContractComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
												"Contract Value", priceIndex);
								amount = resourceContractComponent.getValue();
	
							}
	
						} else if (uomType.startsWith("BL DMT")) {
							PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
							
							if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
									&& resourceComponent.getBl() != null) {
								BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
										resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
								
								ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
										(resourceItem, resourceComponent.getBl() , null , unitIndex, null);
								if (blDD != null) {
									amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(blDD.getAmount()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
								} else {
									amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
								}
							} else if (resourceComponent != null && resourceComponent.getBl() != null) {
								amount = resourceComponent.getBl().getWeight();
							} else {
								ResourceComponent resourceContractComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
												"Contract Value", priceIndexDMT);
								amount = resourceContractComponent.getValue();
	
							}
	
						} else {
							amount = DMTamount;
						}
	
						// DMTU or WMTU
						if (uomType.length() == 4) {
							PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
							ResourceComponent unitComponent = null;
							if (unitIndex != null)
								unitComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(
												crPrice.getContractResource(), parameterPeriod, unitIndex);
	
							if (unitComponent != null && unitComponent.getValue() != null) {
								unit = unitComponent.getValue();
							}
						}
					}
	
					totalamount = price.multiply(amount).multiply(unit).setScale(2, BigDecimal.ROUND_HALF_UP);
					totalValue = totalValue.add(totalamount);
				}
	
			if (resourceItem.getPriceUint() == null || resourceItem.getPriceUint().getId() == ItemConstants.ITEM_DMT) {
				if (DMTamount.compareTo(new BigDecimal(0)) > 0)
					priceValue = totalValue.divide(DMTamount, 4, BigDecimal.ROUND_HALF_UP);
			} else {
				if (WMTamount.compareTo(new BigDecimal(0)) > 0)
					priceValue = totalValue.divide(WMTamount, 4, BigDecimal.ROUND_HALF_UP);
			}
		}
		
		System.out.println("proValue"+priceValue);
		return priceValue;
	}

	private BigDecimal countCurrentPrice(Contractresource resourceItem, String parameterPeriod, int PriceType) {
		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(PriceType);
		List<ContractResourcePrice> provisionaltypicalValueList = contractResourcePriceRepository
				.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);

		BigDecimal totalValue = new BigDecimal(0);
		BigDecimal priceValue = new BigDecimal(0);
		BigDecimal WMTamount = new BigDecimal(0);
		BigDecimal DMTamount = new BigDecimal(0);

		PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
		ResourceComponent resourceComponent = null;
		if (priceIndex != null)
			resourceComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod, priceIndex);

		PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");
		ResourceComponent resourceComponentDMT = null;
		if (priceIndex != null)
			resourceComponentDMT = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(
					resourceItem, parameterPeriod, priceIndexDMT);

		if (resourceComponent != null) {
			if (resourceComponent.getValue() == null) {
				return priceValue;
			}
			WMTamount = resourceComponent.getValue();
			if (resourceComponentDMT != null && resourceComponentDMT.getValue() != null) {
				DMTamount = resourceComponentDMT.getValue();
			} else {
				PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
				ResourceComponent unitComponent = resourceComponentService
						.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod,
								unitIndex);
				if (unitComponent != null && unitComponent.getValue() != null) {
					BigDecimal moisture = new BigDecimal(100).subtract(unitComponent.getValue());
					DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
				}
			}
		}

		if (!ObjectUtils.isEmpty(provisionaltypicalValueList)){
				for (ContractResourcePrice crPrice : provisionaltypicalValueList) {
					//String componentName = StringUtils.ObjectToString(crPrice.getComponentName());
					String uomType = crPrice.getUomType() == null ? "" : crPrice.getUomType().getName();
					Integer precision = crPrice.getPrecision() == null ? 0 : crPrice.getPrecision();
	
					BigDecimal unitValue = expressionCalculateService.getCurrentPrice(crPrice, parameterPeriod);
	
					BigDecimal price = new BigDecimal(0);
					if (unitValue != null)
						price = unitValue.setScale(precision, BigDecimal.ROUND_HALF_UP);
	
					BigDecimal amount = new BigDecimal(0);
					BigDecimal totalamount = new BigDecimal(0);
					BigDecimal unit = new BigDecimal(1);
	
					if (StringUtils.equals(uomType, "Total")) {
						amount = new BigDecimal(1);
					} else {
						// Get Amount
						if (uomType.startsWith("WMT")) {
							if (resourceComponent != null && resourceComponent.getValue() != null)
								amount = WMTamount;
						} else if (uomType.startsWith("BL WMT")) {
							if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
									&& resourceComponent.getBl() != null) {
								BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
										resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
								if (blDD != null) {
									amount = amount.add(blDD.getAmount());
								} else {
									amount = amount.add(resourceComponent.getBl().getWeight());
								}
							} else if (resourceComponent != null && resourceComponent.getBl() != null) {
								amount = resourceComponent.getBl().getWeight();
							} else {
								ResourceComponent resourceContractComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
												"Contract Value", priceIndex);
								amount = resourceContractComponent.getValue();
	
							}
	
						} else if (uomType.startsWith("BL DMT")) {
							PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
							
							if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
									&& resourceComponent.getBl() != null) {
								BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
										resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
								
								ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
										(resourceItem, resourceComponent.getBl() , null , unitIndex, null);
								if (blDD != null) {
									amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(blDD.getAmount()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
								} else {
									amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
								}
							} else if (resourceComponent != null && resourceComponent.getBl() != null) {
								amount = resourceComponent.getBl().getWeight();
							} else {
								ResourceComponent resourceContractComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
												"Contract Value", priceIndexDMT);
								amount = resourceContractComponent.getValue();
	
							}
	
						} else {
							amount = DMTamount;
						}
	
						// DMTU or WMTU
						if (uomType.length() == 4) {
							PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
							ResourceComponent unitComponent = null;
							if (unitIndex != null)
								unitComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(
												crPrice.getContractResource(), parameterPeriod, unitIndex);
	
							if (unitComponent != null && unitComponent.getValue() != null) {
								unit = unitComponent.getValue();
							}
						}
					}
	
					totalamount = price.multiply(amount).multiply(unit).setScale(2, BigDecimal.ROUND_HALF_UP);
					totalValue = totalValue.add(totalamount);
				}
	
			if (resourceItem.getPriceUint() == null || resourceItem.getPriceUint().getId() == ItemConstants.ITEM_DMT) {
				if (DMTamount.compareTo(new BigDecimal(0)) > 0)
					priceValue = totalValue.divide(DMTamount, 4, BigDecimal.ROUND_HALF_UP);
			} else {
				if (WMTamount.compareTo(new BigDecimal(0)) > 0)
					priceValue = totalValue.divide(WMTamount, 4, BigDecimal.ROUND_HALF_UP);
			}
		}
		return priceValue;
	}
	
	private BigDecimal countMonthPrice(Contractresource resourceItem, String parameterPeriod, int PriceType, Date date) {
		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(PriceType);
		List<ContractResourcePrice> provisionaltypicalValueList = contractResourcePriceRepository
				.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);

		BigDecimal totalValue = new BigDecimal(0);
		BigDecimal priceValue = new BigDecimal(0);
		BigDecimal WMTamount = new BigDecimal(0);
		BigDecimal DMTamount = new BigDecimal(0);

		PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
		ResourceComponent resourceComponent = null;
		if (priceIndex != null)
			resourceComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod, priceIndex);

		PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");
		ResourceComponent resourceComponentDMT = null;
		if (priceIndex != null)
			resourceComponentDMT = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(
					resourceItem, parameterPeriod, priceIndexDMT);

		if (resourceComponent != null) {
			if (resourceComponent.getValue() == null) {
				return priceValue;
			}
			WMTamount = resourceComponent.getValue();
			if (resourceComponentDMT != null && resourceComponentDMT.getValue() != null) {
				DMTamount = resourceComponentDMT.getValue();
			} else {
				PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
				ResourceComponent unitComponent = resourceComponentService
						.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod,
								unitIndex);
				if (unitComponent != null && unitComponent.getValue() != null) {
					BigDecimal moisture = new BigDecimal(100).subtract(unitComponent.getValue());
					DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
				}
			}
		}

		if (!ObjectUtils.isEmpty(provisionaltypicalValueList)){
				for (ContractResourcePrice crPrice : provisionaltypicalValueList) {
					//String componentName = StringUtils.ObjectToString(crPrice.getComponentName());
					String uomType = crPrice.getUomType() == null ? "" : crPrice.getUomType().getName();
					Integer precision = crPrice.getPrecision() == null ? 0 : crPrice.getPrecision();
	
					BigDecimal unitValue = expressionCalculateService.getMonthPrice(crPrice, parameterPeriod,date);
	
					BigDecimal price = new BigDecimal(0);
					if (unitValue != null)
						price = unitValue.setScale(precision, BigDecimal.ROUND_HALF_UP);
	
					BigDecimal amount = new BigDecimal(0);
					BigDecimal totalamount = new BigDecimal(0);
					BigDecimal unit = new BigDecimal(1);
	
					if (StringUtils.equals(uomType, "Total")) {
						amount = new BigDecimal(1);
					} else {
						// Get Amount
						if (uomType.startsWith("WMT")) {
							if (resourceComponent != null && resourceComponent.getValue() != null)
								amount = WMTamount;
						} else if (uomType.startsWith("BL WMT")) {
							if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
									&& resourceComponent.getBl() != null) {
								BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
										resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
								if (blDD != null) {
									amount = amount.add(blDD.getAmount());
								} else {
									amount = amount.add(resourceComponent.getBl().getWeight());
								}
							} else if (resourceComponent != null && resourceComponent.getBl() != null) {
								amount = resourceComponent.getBl().getWeight();
							} else {
								ResourceComponent resourceContractComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
												"Contract Value", priceIndex);
								amount = resourceContractComponent.getValue();
	
							}
	
						} else if (uomType.startsWith("BL DMT")) {
							PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
							
							if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
									&& resourceComponent.getBl() != null) {
								BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
										resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
								
								ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
										(resourceItem, resourceComponent.getBl() , null , unitIndex, null);
								if (blDD != null) {
									amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(blDD.getAmount()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
								} else {
									amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
								}
							} else if (resourceComponent != null && resourceComponent.getBl() != null) {
								amount = resourceComponent.getBl().getWeight();
							} else {
								ResourceComponent resourceContractComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
												"Contract Value", priceIndexDMT);
								amount = resourceContractComponent.getValue();
	
							}
	
						} else {
							amount = DMTamount;
						}
	
						// DMTU or WMTU
						if (uomType.length() == 4) {
							PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
							ResourceComponent unitComponent = null;
							if (unitIndex != null)
								unitComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(
												crPrice.getContractResource(), parameterPeriod, unitIndex);
	
							if (unitComponent != null && unitComponent.getValue() != null) {
								unit = unitComponent.getValue();
							}
						}
					}
	
					totalamount = price.multiply(amount).multiply(unit).setScale(2, BigDecimal.ROUND_HALF_UP);
					totalValue = totalValue.add(totalamount);
				}
	
			if (resourceItem.getPriceUint() == null || resourceItem.getPriceUint().getId() == ItemConstants.ITEM_DMT) {
				if (DMTamount.compareTo(new BigDecimal(0)) > 0)
					priceValue = totalValue.divide(DMTamount, 4, BigDecimal.ROUND_HALF_UP);
			} else {
				if (WMTamount.compareTo(new BigDecimal(0)) > 0)
					priceValue = totalValue.divide(WMTamount, 4, BigDecimal.ROUND_HALF_UP);
			}
		}
		return priceValue;
	}
	
	private BigDecimal countAmount(Contractresource resourceItem, String parameterPeriod, BigDecimal unitPrice,
			int PriceType) {
		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(PriceType);
		List<ContractResourcePrice> provisionaltypicalValueList = contractResourcePriceRepository
				.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);

		BigDecimal totalValue = new BigDecimal(0);
		BigDecimal priceValue = new BigDecimal(0);
		BigDecimal WMTamount = new BigDecimal(0);
		BigDecimal DMTamount = new BigDecimal(0);

		PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
		ResourceComponent resourceComponent = null;
		if (priceIndex != null)
			resourceComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod, priceIndex);

		PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");
		ResourceComponent resourceComponentDMT = null;
		if (priceIndex != null)
			resourceComponentDMT = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(
					resourceItem, parameterPeriod, priceIndexDMT);

		if (resourceComponent != null) {
			if (resourceComponent.getValue() == null) {
				return priceValue;
			}
			WMTamount = resourceComponent.getValue();
			if (resourceComponentDMT != null && resourceComponentDMT.getValue() != null) {
				DMTamount = resourceComponentDMT.getValue();
			} else {
				PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
				ResourceComponent unitComponent = resourceComponentService
						.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod,
								unitIndex);
				if (unitComponent != null && unitComponent.getValue() != null) {
					BigDecimal moisture = new BigDecimal(100).subtract(unitComponent.getValue());
					DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
				}
			}
		}

		if (!ObjectUtils.isEmpty(provisionaltypicalValueList))
			for (ContractResourcePrice crPrice : provisionaltypicalValueList) {
				//String componentName = StringUtils.ObjectToString(crPrice.getComponentName());
				String uomType = crPrice.getUomType() == null ? "" : crPrice.getUomType().getName();
				Integer precision = crPrice.getPrecision() == null ? 0 : crPrice.getPrecision();

				BigDecimal unitValue = expressionCalculateService.getCurrentPrice(crPrice, parameterPeriod);

				BigDecimal price = new BigDecimal(0);
				if (unitValue != null)
					price = unitValue.setScale(precision, BigDecimal.ROUND_HALF_UP);

				BigDecimal amount = new BigDecimal(0);
				BigDecimal totalamount = new BigDecimal(0);
				BigDecimal unit = new BigDecimal(1);

				if (StringUtils.equals(uomType, "Total")) {
					amount = new BigDecimal(1);
				} else {
					// Get Amount
					if (uomType.startsWith("WMT")) {
						if (resourceComponent != null && resourceComponent.getValue() != null)
							amount = WMTamount;
					} else if (uomType.startsWith("BL WMT")) {
						if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
								&& resourceComponent.getBl() != null) {
							BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
									resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
							if (blDD != null) {
								amount = amount.add(blDD.getAmount());
							} else {
								amount = amount.add(resourceComponent.getBl().getWeight());
							}
						} else if (resourceComponent != null && resourceComponent.getBl() != null) {
							amount = resourceComponent.getBl().getWeight();
						} else {
							ResourceComponent resourceContractComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
											"Contract Value", priceIndex);
							amount = resourceContractComponent.getValue();

						}

					} else if (uomType.startsWith("BL DMT")) {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
						
						if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
								&& resourceComponent.getBl() != null) {
							BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
									resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
							
							ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
									(resourceItem, resourceComponent.getBl() , null , unitIndex, null);
							if (blDD != null) {
								amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(blDD.getAmount()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
							} else {
								amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
							}
						} else if (resourceComponent != null && resourceComponent.getBl() != null) {
							amount = resourceComponent.getBl().getWeight();
						} else {
							ResourceComponent resourceContractComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
											"Contract Value", priceIndexDMT);
							amount = resourceContractComponent.getValue();

						}

					}else {
						amount = DMTamount;
					}

					// DMTU or WMTU
					if (uomType.length() == 4) {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
						ResourceComponent unitComponent = null;
						if (unitIndex != null)
							unitComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(
											crPrice.getContractResource(), parameterPeriod, unitIndex);

						if (unitComponent != null && unitComponent.getValue() != null) {
							unit = unitComponent.getValue();
						}
					}
				}

				totalamount = price.multiply(amount).multiply(unit).setScale(2, BigDecimal.ROUND_HALF_UP);
				totalValue = totalValue.add(totalamount);
			}

		return totalValue;
	}

	public List<Contractresource> findSameVesselResourceByResource(Contractresource resource) {

		List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(resource,
				ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());

		// 因为只有买盘才可以这么做，如果要实现卖盘就需要重新调整逻辑了
		String sql = "select DISTINCT r.id from contractresource r  "
				+ " left join contract_shipment_event e on r.id = e.contractresource_id and e.event_id = 170"
				+ " where r.contract_id = " + resource.getContract().getId().toString() + " and ( e.vessel_id is null";
		if (events.size() > 0 && events.get(0).getVessel() != null) {
			sql += " OR e.vessel_id = " + events.get(0).getVessel().getId().toString();
		}
		sql += ")";
		
		List<Integer> resourceIds = jdbcTemplate.queryForList(sql, Integer.class);

		List<Contractresource> resources = contractresourceRepository.findByIds(resourceIds);

		return resources;
	}
	
	public void testMktDate(){
		Contractresource resource = contractresourceRepository.findOne(3791);
		countMKTPrice(resource, "|Disport|", 50);
	}

	//更新Price Index 的 确定QP时间
	public void updatePriceQP(){
			List<ResourcePriceQp> qpList = resourcePriceQPService.findAllQPWithoutTime();
			for(ResourcePriceQp resourcePriceQp:qpList){
				if(resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Date_Range) {
					resourcePriceQp.setQpstartDay(resourcePriceQp.getStartDay());
					resourcePriceQp.setQpendDay(resourcePriceQp.getEndDay());
					resourcePriceQPService.save(resourcePriceQp);
				}else{
					Date startDay = new Date();
					Date endDay = new Date();
					Date eventDate = getEventDate(resourcePriceQp);
					if (eventDate == null) {
						continue;
					}
					if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_Month) {
						GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
						gcLast.setTime(eventDate);
						gcLast.add(Calendar.MONTH, 0);
						gcLast.set(Calendar.DAY_OF_MONTH, 1);
						startDay = gcLast.getTime();
						gcLast.add(Calendar.MONTH, 1);
						gcLast.add(Calendar.DATE, -1);
						endDay = gcLast.getTime();
					} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus1) {
						GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
						gcLast.setTime(eventDate);
						gcLast.add(Calendar.MONTH, 1);
						gcLast.set(Calendar.DAY_OF_MONTH, 1);
						startDay = gcLast.getTime();
						gcLast.add(Calendar.MONTH, 1);
						gcLast.add(Calendar.DATE, -1);
						endDay = gcLast.getTime();
					} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus2) {
						GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
						gcLast.setTime(eventDate);
						gcLast.add(Calendar.MONTH, 2);
						gcLast.set(Calendar.DAY_OF_MONTH, 1);
						startDay = gcLast.getTime();
						gcLast.add(Calendar.MONTH, 1);
						gcLast.add(Calendar.DATE, -1);
						endDay = gcLast.getTime();
					} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus3) {
						GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
						gcLast.setTime(eventDate);
						gcLast.add(Calendar.MONTH, 3);
						gcLast.set(Calendar.DAY_OF_MONTH, 1);
						startDay = gcLast.getTime();
						gcLast.add(Calendar.MONTH, 1);
						gcLast.add(Calendar.DATE, -1);
						endDay = gcLast.getTime();
					} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus4) {
						GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
						gcLast.setTime(eventDate);
						gcLast.add(Calendar.MONTH, 4);
						gcLast.set(Calendar.DAY_OF_MONTH, 1);
						startDay = gcLast.getTime();
						gcLast.add(Calendar.MONTH, 1);
						gcLast.add(Calendar.DATE, -1);
						endDay = gcLast.getTime();
					} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Index ||resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Index) {
						continue;
					} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Period || resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period) {
						if(resourcePriceQp.getDayBefore()==null||resourcePriceQp.getDayAfter()==null){
							continue;
						}
						GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
						gcLast.setTime(eventDate);
						gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore());
						startDay = gcLast.getTime();
						gcLast.setTime(eventDate);
						gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + resourcePriceQp.getDayAfter() + 1);
						endDay = gcLast.getTime();
					}  else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
						eventDate = resourcePriceQp.getContractResourcePrice().getContractResource().getLaycanStartDate();
						GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
						gcLast.setTime(eventDate);
						gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore() + 1);
						startDay = gcLast.getTime();
						endDay = eventDate;
					}
					
					resourcePriceQp.setQpstartDay(startDay);
					resourcePriceQp.setQpendDay(endDay);
					
					resourcePriceQPService.save(resourcePriceQp);
				}
			}
	}
	
	private Date getEventDate(ResourcePriceQp elementData) {
		List<ContractShipmentEvent> contractShipmentEvent = new Vector();
		Date LabelValue = new Date();
		if (elementData.getReferenceEventId() == null) {
			return LabelValue;
		}
		if(elementData.getContractResourcePrice()==null){
			return null;
		}
		
		if(elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Settlement_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndEventId(elementData.getContractResourcePrice().getContractResource(), 
					itemService.findById(ItemConstants.ITEM_Settlement_event_date));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			}else{
				LabelValue = null;
			}
		}
			
		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Load_Port_Nor_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
					elementData.getContractResourcePrice().getContractResource(),
					itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(),
						itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				} else {
					LabelValue = null;
				}
			}
		}
		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Discharge_Port_Nor_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
					elementData.getContractResourcePrice().getContractResource(),
					itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(),
						itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				}else {
					LabelValue = null;
				}
			}else {
				LabelValue = null;
			}
			
			if(LabelValue == null){
				contractShipmentEvent = contractShipmentEventService
						.findByContractresourceAndSubeventType(elementData.getContractResourcePrice().getContractResource(),ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_ETA.getItem());
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
					return LabelValue;
				} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
					contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(elementData.getContractResourcePrice().getContractResource(),ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_ETA.getItem());
					if (contractShipmentEvent.size() > 0) {
						LabelValue = contractShipmentEvent.get(0).getEventTime();
						return LabelValue;
					} else {
						LabelValue = null;
					}
				} else {
					LabelValue = null;
				}
			}
		}
		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_BL_date) {
			List<Ladingbill> bl = billLadingService
					.findByResource(elementData.getContractResourcePrice().getContractResource());
			if (bl.size() > 0) {
				LabelValue = bl.get(0).getIssueDate();
			} else {
				LabelValue = null;
			}
		}
		if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
			LabelValue = elementData.getContractResourcePrice().getContractResource().getLaycanStartDate();
		}
		
		if(LabelValue == null) {
			return null;
		}
		
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(LabelValue);
		// 时
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		// 分
		calendar.set(Calendar.MINUTE, 0);
		// 秒
		calendar.set(Calendar.SECOND, 0);
		// 毫秒
		calendar.set(Calendar.MILLISECOND, 0);
		
		LabelValue = calendar.getTime();
		
		return LabelValue;
	}

	public List<Contractresource> findActiveResource() {
		List<ContractStatus> activeStatusList = new ArrayList<>();
		activeStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("1"));
		activeStatusList.addAll(contractStatusRepository.findByActiveResourceFlag("2"));
		List<Contractresource> contractResourceList = contractresourceRepository.findActiveResource(activeStatusList);
		return contractResourceList;
	}
	
	public List<Contractresource> findByContractStatusAndRole(List<ContractStatus> statusList, Item role){
		return contractresourceRepository.findByContractStatusAndRole(statusList, role);
	}
	
	public BigDecimal getLCEstPrice(Contractresource resourceItem){

		String parameterPeriod = "";		
		 List<Ladingbill> blList = this.blResourceMappingService.findBLByResource(resourceItem);
	        if (blList.size() == 0){
	        	parameterPeriod = "Contract Value";
	        }else{
	        	boolean flag = true;
	        	
		        for(Ladingbill bl:blList) {
		        	List<ResourceComponent> resultlist = this.resourceComponentService.findPriceCountByContractresourceAndStage(resourceItem, bl.getBlRef()+"|Load|");
		        	if (resultlist.size() >= 3){
		        		parameterPeriod = ((ResourceComponent)resultlist.get(0)).getComponentValueStage();
				        flag = false;
				        break;
				    }
		        }

	        	if(flag) {
	        		parameterPeriod = "Contract Value";
	            }
	        }
	        
			Item provisionalPriceType = new Item();
			provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
			List<ContractResourcePrice> provisionaltypicalValueList = contractResourcePriceRepository
					.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);

			BigDecimal totalValue = new BigDecimal(0);
			BigDecimal priceValue = new BigDecimal(0);
			BigDecimal WMTamount = new BigDecimal(0);
			BigDecimal DMTamount = new BigDecimal(0);

			PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
			ResourceComponent resourceComponent = null;
			if (priceIndex != null)
				resourceComponent = resourceComponentService
						.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod, priceIndex);

			PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");
			ResourceComponent resourceComponentDMT = null;
			if (priceIndex != null)
				resourceComponentDMT = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(
						resourceItem, parameterPeriod, priceIndexDMT);

			if (resourceComponent != null) {
				if (resourceComponent.getValue() == null) {
					return priceValue;
				}
				WMTamount = resourceComponent.getValue();
				if (resourceComponentDMT != null && resourceComponentDMT.getValue() != null) {
					DMTamount = resourceComponentDMT.getValue();
				} else {
					PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
					ResourceComponent unitComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod,
									unitIndex);
					if (unitComponent != null && unitComponent.getValue() != null) {
						BigDecimal moisture = new BigDecimal(100).subtract(unitComponent.getValue());
						DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
					}
				}
			}

			if (!ObjectUtils.isEmpty(provisionaltypicalValueList)){
					for (ContractResourcePrice crPrice : provisionaltypicalValueList) {

						String uomType = crPrice.getUomType() == null ? "" : crPrice.getUomType().getName();
						Integer precision = crPrice.getPrecision() == null ? 0 : crPrice.getPrecision();
		
						BigDecimal unitValue = expressionCalculateService.getEstProPrice(crPrice, parameterPeriod).getValue();
		
						BigDecimal price = new BigDecimal(0);
						if (unitValue != null)
							price = unitValue.setScale(precision, BigDecimal.ROUND_HALF_UP);
		
						BigDecimal amount = new BigDecimal(0);
						BigDecimal totalamount = new BigDecimal(0);
						BigDecimal unit = new BigDecimal(1);
		
						if (StringUtils.equals(uomType, "Total")) {
							amount = new BigDecimal(1);
						} else {
							// Get Amount
							if (uomType.startsWith("WMT")) {
								if (resourceComponent != null && resourceComponent.getValue() != null)
									amount = WMTamount;
							} else if (uomType.startsWith("BL WMT")) {
								if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
										&& resourceComponent.getBl() != null) {
									BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
											resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
									if (blDD != null) {
										amount = amount.add(blDD.getAmount());
									} else {
										amount = amount.add(resourceComponent.getBl().getWeight());
									}
								} else if (resourceComponent != null && resourceComponent.getBl() != null) {
									amount = resourceComponent.getBl().getWeight();
								} else {
									ResourceComponent resourceContractComponent = resourceComponentService
											.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
													"Contract Value", priceIndex);
									amount = resourceContractComponent.getValue();
								}
							} else if (uomType.startsWith("BL DMT")) {
								PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
								
								if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
										&& resourceComponent.getBl() != null) {
									BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
											resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
									
									ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
											(resourceItem, resourceComponent.getBl() , null , unitIndex, null);
									if (blDD != null) {
										amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(blDD.getAmount()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
									} else {
										amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
									}
								} else if (resourceComponent != null && resourceComponent.getBl() != null) {
									amount = resourceComponent.getBl().getWeight();
								} else {
									ResourceComponent resourceContractComponent = resourceComponentService
											.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
													"Contract Value", priceIndexDMT);
									amount = resourceContractComponent.getValue();
								}
							} else {
								amount = DMTamount;
							}
		
							// DMTU or WMTU
							if (uomType.length() == 4) {
								PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
								ResourceComponent unitComponent = null;
								if (unitIndex != null)
									unitComponent = resourceComponentService
											.findByContractresourceAndComponentNameAndPriceComponent(
													crPrice.getContractResource(), parameterPeriod, unitIndex);
		
								if (unitComponent != null && unitComponent.getValue() != null) {
									unit = unitComponent.getValue();
								}
							}
						}
		
						totalamount = price.multiply(amount).multiply(unit).setScale(2, BigDecimal.ROUND_HALF_UP);
						totalValue = totalValue.add(totalamount);
					}
		
				if (resourceItem.getPriceUint() == null || resourceItem.getPriceUint().getId() == ItemConstants.ITEM_DMT) {
					if (DMTamount.compareTo(new BigDecimal(0)) > 0)
						priceValue = totalValue.divide(DMTamount, 4, BigDecimal.ROUND_HALF_UP);
				} else {
					if (WMTamount.compareTo(new BigDecimal(0)) > 0)
						priceValue = totalValue.divide(WMTamount, 4, BigDecimal.ROUND_HALF_UP);
				}
			}
			
			return priceValue;
	}
	
	public void auditData() {
		List<ContractResourcePriceForcast> priceForcastList = contractResourcePriceForcastRepository.findByQPNotEnd();
		
		for(ContractResourcePriceForcast priceForcast:priceForcastList) {
			
			Contractresource  resource = priceForcast.getContractresource();
			
			String period = "";
	          
	        List<Ladingbill> blList = this.blResourceMappingService.findBLByResource(resource);
	        if (blList.size() == 0){
	            period = "Contract Value";
	        }else{
	        	boolean flag = true;
		        for(Ladingbill bl:blList) {
		        	 List<ResourceComponent> resultlist = this.resourceComponentService.findPriceCountByContractresourceAndStage(resource, bl.getBlRef()+"|Disport|");
		        	 if (resultlist.size() >= 3){
				             period = ((ResourceComponent)resultlist.get(0)).getComponentValueStage();
				             flag = false;
				             break;
				     }
		        }
		               	
	        	if(flag||(resource.getFeSettlement()!=null&&resource.getFeSettlement().getId().intValue()==ItemEnum.getInstance().FE_SETTLEMENT_TYPE_LP.getId())) {
		        	for(Ladingbill bl:blList) {
		        		 List<ResourceComponent> resultlist = this.resourceComponentService.findPriceCountByContractresourceAndStage(resource, bl.getBlRef()+"|Load|");
		        		 if (resultlist.size() >= 3){
				              period = ((ResourceComponent)resultlist.get(0)).getComponentValueStage();
				              flag = false;
				              break;
				         }
		        	}
	        	}

	        	if(flag) {
	                 period = "Contract Value";
	            }
	        }
			
			BigDecimal WMTamount = new BigDecimal(0);
			BigDecimal DMTamount = new BigDecimal(0);

			PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
			ResourceComponent resourceComponent = null;
			if (priceIndex != null)
				resourceComponent = resourceComponentService
						.findByContractresourceAndComponentNameAndPriceComponent(resource, period, priceIndex);

			PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");
			ResourceComponent resourceComponentDMT = null;
			if (priceIndex != null)
				resourceComponentDMT = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(
						resource, period, priceIndexDMT);

			if (resourceComponent != null) {

				WMTamount = resourceComponent.getValue();
				if (resourceComponentDMT != null && resourceComponentDMT.getValue() != null) {
					DMTamount = resourceComponentDMT.getValue();
				} else {
					PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
					ResourceComponent unitComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(resource, period,
									unitIndex);
					if (unitComponent != null && unitComponent.getValue() != null) {
						BigDecimal moisture = new BigDecimal(100).subtract(unitComponent.getValue());
						DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
					}
				}
			}
			
			List<ContractResourcePrice> provisionaltypicalValueList = contractResourcePriceRepository
					.findByContractResourceAndPriceType(resource, ItemEnum.getInstance().FINAL_PRICE.getItem());	
	        
	        for(ContractResourcePrice finalPrice:provisionaltypicalValueList) {
	        	ResourceAuditData auditData = new ResourceAuditData();
	        	
	        	auditData.setContractresource(resource);
	        	
	        	auditData.setPriceShort(finalPrice.getComponentDetail());
	        	
	        	Pair priceValuePair = expressionCalculateService.getMktPrice(finalPrice, period);
	        	
	        	auditData.setPriceCal(priceValuePair.getKey());
	        	
	        	String uomType = finalPrice.getUomType() == null ? "" : finalPrice.getUomType().getName();
				Integer precision = finalPrice.getPrecision() == null ? 0 : finalPrice.getPrecision();

				BigDecimal price = new BigDecimal(0);
				if (priceValuePair.getValue() != null)
					price = priceValuePair.getValue().setScale(precision, BigDecimal.ROUND_HALF_UP);

				BigDecimal amount = new BigDecimal(0);
				BigDecimal totalamount = new BigDecimal(0);
				BigDecimal unit = new BigDecimal(1);

				
				if (StringUtils.equals(uomType, "Total")) {
					amount = new BigDecimal(1);
				} else {
					// Get Amount
					if (uomType.startsWith("WMT")) {
						if (resourceComponent != null && resourceComponent.getValue() != null)
							amount = WMTamount;
					} else if (uomType.startsWith("BL WMT")) {
						if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
								&& resourceComponent.getBl() != null) {
							BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
									resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
							if (blDD != null) {
								amount = amount.add(blDD.getAmount());
							} else {
								amount = amount.add(resourceComponent.getBl().getWeight());
							}
						} else if (resourceComponent != null && resourceComponent.getBl() != null) {
							amount = resourceComponent.getBl().getWeight();
						} else {
							ResourceComponent resourceContractComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(resource,
											"Contract Value", priceIndex);
							amount = resourceContractComponent.getValue();

						}

					} else if (uomType.startsWith("BL DMT")) {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
						
						if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
								&& resourceComponent.getBl() != null) {
							BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
									resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
							
							ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
									(resource, resourceComponent.getBl() , null , unitIndex, null);
							if (blDD != null) {
								amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(blDD.getAmount()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
							} else {
								amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
							}
						} else if (resourceComponent != null && resourceComponent.getBl() != null) {
							amount = resourceComponent.getBl().getWeight();
						} else {
							ResourceComponent resourceContractComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(resource,
											"Contract Value", priceIndexDMT);
							amount = resourceContractComponent.getValue();

						}

					}else {
						amount = DMTamount;
					}

					// DMTU or WMTU
					if (uomType.length() == 4) {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
						ResourceComponent unitComponent = null;
						if (unitIndex != null)
							unitComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(
											finalPrice.getContractResource(), period, unitIndex);

						if (unitComponent != null && unitComponent.getValue() != null) {
							unit = unitComponent.getValue();
						}
						
						auditData.setPriceShort(auditData.getPriceShort()+"*Fe");
						auditData.setPriceCal(auditData.getPriceCal()+"*"+unit);
					}
				
				}
				
				totalamount = price.multiply(amount).multiply(unit).setScale(2, BigDecimal.ROUND_HALF_UP);
				
				auditData.setPriceUnit(price.multiply(unit));
				auditData.setPriceTotal(totalamount);
				
				resourceAuditDataService.save(auditData);
	        }
			 
		}
		
	}
	
    @Async("doSomethingExecutor")
	public void resourceValueForcast(Contractresource resource) {
    	
    	logger.info("do something, message={}", resource.getResourceRef());
    	
    	try{
			
			ContractResourcePriceForcast priceForcast = contractResourcePriceForcastRepository
					.findByContractresource(resource);
			
			if (priceForcast == null) {
				priceForcast = new ContractResourcePriceForcast();
				priceForcast.setContractresource(resource);
				priceForcast.setProPrice(new BigDecimal("0"));
				priceForcast.setProUnitPrice(new BigDecimal("0"));
				priceForcast.setFinalPrice(new BigDecimal("0"));
				priceForcast.setFinalUnitPrice(new BigDecimal("0"));
				priceForcast.setPricecenterPro(new BigDecimal("0"));
				priceForcast.setPricecenterMTD(new BigDecimal("0"));
				priceForcast.setPricecenterFinal(new BigDecimal("0"));
				priceForcast.setQuantity(resource.getQuantity());
				priceForcast.setFreightUnitPrice(new BigDecimal("0"));
				priceForcast.setCommissionUnitPrice(new BigDecimal("0"));
			}
			
			if (priceForcast.getPricecenterFinal() == null || priceForcast.getPricecenterFinal().compareTo(new BigDecimal("30")) < 0) {		
				Contract contract = resource.getContract();
				String paymentDueDatevalue = resource.getContract().getPaymentDueDate();
				
				//检查LC Due Date
				if((priceForcast.getLcDueDate()==null || priceForcast.getLcDueDate().after(new Date())) && paymentDueDatevalue!=null&&paymentDueDatevalue.length()>2){
					String preName = paymentDueDatevalue.substring(0, 2);
					String lastName = paymentDueDatevalue.substring(2, paymentDueDatevalue.length()).trim();
					if (preName.startsWith("DD") && lastName.length()==10) {
						// Determine the date，取准确日期
						SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
						priceForcast.setLcDueDate(format.parse(lastName));
					}else if (preName.startsWith("LD")) {
						// after B/L Issue，取最早提单事件日期后几天
						Integer lastDay = 0;
						lastDay = Integer.valueOf(lastName);
						if (lastDay >= 0) {
							Item eventType = new Item(ItemConstants.ITEM_LOADING_QUANTITY);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndEventIdOrderByEventTime(contract, eventType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
								priceForcast.setLcDueDate(lastTime.getTime());
							}
						}
					} else if (preName.startsWith("CD")&&NumberUtils.isIntegerNumber(lastName) && contract.getContractDate()!=null) {
						// after Contract，取合同签订日期后几天
						Integer lastDay = 0;
						lastDay = Integer.valueOf(lastName);
						if (lastDay >= 0) {
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(contract.getContractDate());
							lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
							priceForcast.setLcDueDate(lastTime.getTime());
						}
					}else if (preName.startsWith("CS")&&NumberUtils.isIntegerNumber(lastName) && contract.getSignedDate()!=null) {
						// after Contract，取合同签订日期后几天
						Integer lastDay = 0;
						lastDay = Integer.valueOf(lastName);
						if (lastDay >= 0) {
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(contract.getSignedDate());
							lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
							priceForcast.setLcDueDate(lastTime.getTime());
						}
					}else if (preName.startsWith("BD")&&NumberUtils.isIntegerNumber(lastName)) {
						// days before Laycan Start
						Integer lastDay = 0;
						lastDay = Integer.valueOf(lastName);
						if (lastDay >= 0 && resource.getLaycanStartDate()!=null) {
							Calendar date = Calendar.getInstance();
							date.setTime(resource.getLaycanStartDate());
							date.set(Calendar.DATE, date.get(Calendar.DATE) - lastDay);
							priceForcast.setLcDueDate(date.getTime());
						}
					} else if (preName.startsWith("SD")&&NumberUtils.isIntegerNumber(lastName)) {
						// after Vessel Pass SG，取经过新加坡的船移动事件后几天
						Integer lastDay = 0;
						lastDay = Integer.valueOf(lastName);
						if (lastDay >= 0) {
							Item vesselMovementType = new Item(ItemConstants.ITEM_SINGAPORE_ETA);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndSubeventTypeOrderByEventTime(contract, vesselMovementType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
								priceForcast.setLcDueDate(lastTime.getTime());
							}
						}
					}else if (preName.startsWith("VN")) {
						// after B/L Issue，取最早提单事件日期后几天
						Integer lastDay = 0;
						lastDay = Integer.valueOf(lastName);
						if (lastDay >= 0) {
							Item eventType = new Item(ItemConstants.ITEM_VESSEL_NOMINATION);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndEventIdOrderByEventTime(contract, eventType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
								priceForcast.setLcDueDate(lastTime.getTime());
							}
						}
					} else if (preName.startsWith("DC")&&NumberUtils.isIntegerNumber(lastName)) {
						// after Custom Declaration，取报关事件后几天
						Integer lastDay = 0;
						lastDay = Integer.valueOf(lastName);
						if (lastDay >= 0) {
							Item eventType = new Item(ItemConstants.CUSTOM_DECLARATION);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndEventIdOrderByEventTime(contract, eventType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
								priceForcast.setLcDueDate(lastTime.getTime());
							}
						}
					}
				}
				
				List<ContractResourcePrice> priceList = contractResourcePriceRepository.findByContractResource(resource);	
				
				//计算NOR时间
				priceForcast.setNorDate(getNorDate(resource));
				
				//计算价格公式的QP
				ResourcePriceQp mainQP = null;
				
				for (ContractResourcePrice price : priceList) {
					//根据尾款公式计算
					if (price.getPriceType().getId() == ItemConstants.ITEM_FINAL_PRICE) {
						List<ResourcePriceQp> qpList = resourcePriceQpRepository.findByContractResourcePrice(price);
						for (ResourcePriceQp qp : qpList) {
							if (qp.getPriceIndexNameId().getShip() == null) {
								mainQP = qp;
								break;
							}
						}
						if (mainQP != null) {
							break;
						}
					}
				}
	
				if (mainQP != null) {
					if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Date_Range) {
						priceForcast.setQpStart(mainQP.getStartDay());
						priceForcast.setQpEnd(mainQP.getEndDay());
						priceForcast.setQpEventDate(mainQP.getEndDay());
					} else {
						Date qpEventDate = getQPQPEventDate(mainQP);
						if (qpEventDate != null) {
							priceForcast.setQpEventDate(qpEventDate);
						} else {
							qpEventDate = getForcastQPEventDate(mainQP);
						}
						if (qpEventDate != null) {
							Date startDay = null;
							Date endDay = null;
							if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_Month) {
								GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
								gcLast.setTime(qpEventDate);
								gcLast.add(Calendar.MONTH, 0);
								gcLast.set(Calendar.DAY_OF_MONTH, 1);
								startDay = gcLast.getTime();
								gcLast.add(Calendar.MONTH, 1);
								gcLast.add(Calendar.DATE, -1);
								endDay = gcLast.getTime();
							} else if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus1) {
								GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
								gcLast.setTime(qpEventDate);
								gcLast.add(Calendar.MONTH, 1);
								gcLast.set(Calendar.DAY_OF_MONTH, 1);
								startDay = gcLast.getTime();
								gcLast.add(Calendar.MONTH, 1);
								gcLast.add(Calendar.DATE, -1);
								endDay = gcLast.getTime();
							} else if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus2) {
								GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
								gcLast.setTime(qpEventDate);
								gcLast.add(Calendar.MONTH, 2);
								gcLast.set(Calendar.DAY_OF_MONTH, 1);
								startDay = gcLast.getTime();
								gcLast.add(Calendar.MONTH, 1);
								gcLast.add(Calendar.DATE, -1);
								endDay = gcLast.getTime();
							} else if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus3) {
								GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
								gcLast.setTime(qpEventDate);
								gcLast.add(Calendar.MONTH, 3);
								gcLast.set(Calendar.DAY_OF_MONTH, 1);
								startDay = gcLast.getTime();
								gcLast.add(Calendar.MONTH, 1);
								gcLast.add(Calendar.DATE, -1);
								endDay = gcLast.getTime();
							} else if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus4) {
								GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
								gcLast.setTime(qpEventDate);
								gcLast.add(Calendar.MONTH, 4);
								gcLast.set(Calendar.DAY_OF_MONTH, 1);
								startDay = gcLast.getTime();
								gcLast.add(Calendar.MONTH, 1);
								gcLast.add(Calendar.DATE, -1);
								endDay = gcLast.getTime();
							} else if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Index
									|| mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Index
									|| mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period
									|| mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Period) {
								GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
								gcLast.setTime(qpEventDate);
								gcLast.add(Calendar.DATE, gcLast.get(Calendar.DATE) + (mainQP.getDayAfter()!=null?mainQP.getDayAfter():0));
								endDay = gcLast.getTime();
								gcLast.setTime(qpEventDate);
								gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - (mainQP.getDayBefore()!=null?mainQP.getDayBefore():0));
								startDay = gcLast.getTime();
							} else if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
								GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
								gcLast.setTime(qpEventDate);
								gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - (mainQP.getDayBefore()!=null?mainQP.getDayBefore():0));
								startDay = gcLast.getTime();
								gcLast.setTime(qpEventDate);
								gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - (mainQP.getDayBefore()!=null?mainQP.getDayBefore():0) + 1);
								endDay = gcLast.getTime();
							}
							priceForcast.setQpStart(startDay);
							priceForcast.setQpEnd(endDay);
						}
					}
					priceForcast.setHasQP(1);
				} else {
					priceForcast.setHasQP(0);
				}	

				totalValue = new BigDecimal("0");
				priceValue = new BigDecimal("0");
				
				BigDecimal proValue = new BigDecimal("0");
				BigDecimal currentMTD = new BigDecimal("0");
				BigDecimal mtdValue = new BigDecimal("0");
				BigDecimal finalValue = new BigDecimal("0");
				BigDecimal finalAmount = new BigDecimal("0");

				BigDecimal freightValue = new BigDecimal("0");
				BigDecimal commissionValue = new BigDecimal("0");

		        String period = "";
		        String parameterPeriod = "";
		          
		        List<Ladingbill> blList = this.blResourceMappingService.findBLByResource(resource);
		        
		        if (blList.size() == 0){
		            period = "Contract Value";
		            parameterPeriod = "Contract Value";
		        }else{
		        	boolean flag = true;
  	
		        	if(flag||(resource.getFeSettlement()!=null&&resource.getFeSettlement().getId().intValue()==ItemEnum.getInstance().FE_SETTLEMENT_TYPE_LP.getId())) {
			        	for(Ladingbill bl:blList) {
			        		 List<ResourceComponent> resultlist = this.resourceComponentService.findPriceCountByContractresourceAndStage(resource, bl.getBlRef()+"|Load|");
			        		 if (resultlist.size() >= 3){
					              period = ((ResourceComponent)resultlist.get(0)).getComponentValueStage();
					              parameterPeriod = "|Load|";
					              flag = false;
					              break;
					         }
			        	}
		        	}

		        	if(flag) {
		                 period = "Contract Value";
		                 parameterPeriod = "Contract Value";
		            }
		        }
		        
		       if (resource.getIncoterms().getId().intValue() == ItemEnum.getInstance().INCORTERM_TYPE_FOB.getId()) {
		            freightValue = countPrice(resource, period, ItemConstants.ITEM_Freight_PRICE);
		       }

		       commissionValue = countPrice(resource, period, ItemEnum.getInstance().COMMISION_PRICE.getId());
		       
		       PriceIndex priceDMTIndex;
		       List<ResourceComponent> componentDMTList;
		       		       
		       BigDecimal DMTamount = new BigDecimal(0);
		       
	           boolean getPro = false;
	           
	           List<ContractCost> costProList = this.contractcostRepository.findByContractresourceAndCostType(
		  	              resource, ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getItem());
		          
	           List<ContractCost> costPro2ndList = this.contractcostRepository.findByContractresourceAndCostType(
		  	              resource, ItemEnum.getInstance().COST_TYPE_2nd_PROVISIONAL.getItem());
	           
	           if (costPro2ndList.size() > 0){
	  	        	BigDecimal totalPro = new BigDecimal(0);
	  	            for (ContractCost procost : costPro2ndList) {
	  	            	if (procost.getStatus().getId().intValue() != ItemEnum.getInstance().COST_STATUS_CANCEL.getId()) {
		  	               proValue = procost.getUnit_price();
		  	               totalPro = totalPro.add(procost.getAmount());
				           priceForcast.setProUnitPrice(proValue);
				           priceForcast.setPricecenterPro(proValue);
				           
				           getPro = true;
	  	            	}
	  	            }
			        priceForcast.setProPrice(totalPro);
	  	       }else if (costProList.size() > 0){
	  	        	BigDecimal totalPro = new BigDecimal(0);
	  	            for (ContractCost procost : costProList) {
	  	            	if (procost.getStatus().getId().intValue() != ItemEnum.getInstance().COST_STATUS_CANCEL.getId()) {
		  	               proValue = procost.getUnit_price();
		  	               totalPro = totalPro.add(procost.getAmount());
				           priceForcast.setProUnitPrice(proValue);
				           priceForcast.setPricecenterPro(proValue);
				           
				           getPro = true;
	  	            	}
	  	            }
			        priceForcast.setProPrice(totalPro);
	  	       }
		       
		       if ((priceForcast.getProUnitPrice() == null) || !getPro){
		    	   
		           priceDMTIndex = this.priceIndexRepository.findByComponentCode("DMT");
		           componentDMTList = this.resourceComponentService
		              .findByContractresourceAndPriceIndex(resource, priceDMTIndex);
		            
		           for (ResourceComponent component : componentDMTList) {
		             if ((component.getComponentValueStage() != null) && 
		                (component.getComponentValueStage().contains(parameterPeriod))) {
		                DMTamount = DMTamount.add(component.getValue());
		              }
		           }

		  	       proValue = countPrice(resource, period, ItemConstants.ITEM_PROVISIONAL_PRICE);
		  	       if(proValue.compareTo(new BigDecimal("10"))<0) {
		  	        	proValue = getLCEstPrice(resource);
		  	        }
				    priceForcast.setProPrice(proValue.multiply(DMTamount).setScale(2, 4));
				    priceForcast.setPricecenterPro(proValue);
				    priceForcast.setProUnitPrice(new BigDecimal("0"));

		      }
		       
			  if ((priceForcast.getHasQP().intValue() == 0) || ((priceForcast.getQpStart() != null) && priceForcast.getQpEventDate()!=null && 
					  (priceForcast.getQpStart().before(new Date())))){
				   //进入QP
			       mtdValue = countPrice(resource, period, ItemConstants.ITEM_FINAL_PRICE);
			  } else {
				   //未进入QP
				   currentMTD = countCurrentPrice(resource, period, ItemConstants.ITEM_FINAL_PRICE);
				   priceForcast.setCurrentMTD(currentMTD);
				   
				   if(contract.getRegardCounterpartyId().getCompanyCode().equalsIgnoreCase("ATLAS")) {
					   Date caldate = new Date();
					   SimpleDateFormat monthDateFormat = new SimpleDateFormat("yyyy-MM");
					   while(priceForcast.getQpEnd()!=null && caldate.before(priceForcast.getQpEnd())) {
						   String month = monthDateFormat.format(caldate);
						   AtlasResourceEst estMonth = atlasResourceEstRepository.findByContractresourceAndMonth(resource, month);
						   if(estMonth==null) {
							   estMonth = new AtlasResourceEst();
							   estMonth.setContractresource(resource);
							   estMonth.setMonth(month);
						   }
						   
						   estMonth.setEstPrice(countMonthPrice(resource, period, ItemConstants.ITEM_FINAL_PRICE,caldate));
						   
						   atlasResourceEstRepository.save(estMonth);
						   
						   GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
						   gcLast.setTime(caldate);
						   gcLast.set(Calendar.MONTH, gcLast.get(Calendar.MONTH) + 1);
						   
						   caldate = gcLast.getTime();
					   }
				   }
			  }	
		       
		      if (priceForcast.getHasQP().intValue() == 0 || (priceForcast.getHasQP().intValue() == 1 && priceForcast.getQpEventDate() == null) || (priceForcast.getQpStart() != null && (priceForcast.getQpEnd().after(new Date())))){
		    	   //掉期预估价格
		           this.totalValue = new BigDecimal("0");
		           this.priceValue = new BigDecimal("0");
		           countMKTPrice(resource, period, ItemConstants.ITEM_FINAL_PRICE);
		           if(DMTamount.compareTo(new BigDecimal(0))==0) {
			           priceDMTIndex = this.priceIndexRepository.findByComponentCode("DMT");
			           componentDMTList = this.resourceComponentService
			              .findByContractresourceAndPriceIndex(resource, priceDMTIndex);
			           
			           for (ResourceComponent component : componentDMTList) {
				             if ((component.getComponentValueStage() != null) && 
				                (component.getComponentValueStage().contains(parameterPeriod))) {
				                DMTamount = DMTamount.add(component.getValue());
				              }
				           }
		           }
		           priceForcast.setFinalPrice(this.priceValue.multiply(DMTamount).setScale(2, 4));
		           priceForcast.setFinalUnitPrice(this.priceValue);
		      }else {
			    	//QP已结束
		            List<ContractCost> costList = this.contractcostRepository.findByContractresourceAndCostType(
		              resource, ItemEnum.getInstance().COST_TYPE_FINAL.getItem());
		            if (costList.size() > 0){
		              for (ContractCost finalcost : costList) {
		                if (finalcost.getStatus().getId().intValue() != ItemEnum.getInstance().COST_STATUS_CANCEL.getId()) {
		                  finalValue = finalcost.getUnit_price();
		                  mtdValue = finalcost.getUnit_price();
		                  finalAmount = finalAmount.add(finalcost.getAmount());
		                }
		              }
		              
		                priceForcast.setFinalPrice(finalAmount);
		            }else {
		            	priceForcast.setFinalUnitPrice(mtdValue);
		            }
		      }
		       
		      priceForcast.setPricecenterMTD(mtdValue);
		      priceForcast.setPricecenterFinal(finalValue);			
		      priceForcast.setFreightUnitPrice(freightValue);
		      priceForcast.setCommissionUnitPrice(commissionValue);
			
			}
			
			contractResourcePriceForcastRepository.save(priceForcast);
			
			}catch(Exception e){
				System.out.println("Some Exception as Resource:"+resource.getId()+"|"+e.getMessage());
			}
	}
}