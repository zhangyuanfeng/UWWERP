package com.bpt.service;

import java.io.File;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.BPTSettings;
import com.bpt.GlobalDataConfiguration;
import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostDetail;
import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractResourcePriceForcast;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LCRequest;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.User;
import com.bpt.interfaces.api.BLResourceMappingController;
import com.bpt.interfaces.api.ContractController;
import com.bpt.interfaces.api.ContractCostController;
import com.bpt.interfaces.api.ContractCostDetailController;
import com.bpt.interfaces.api.ContractCostPriceDetailController;
import com.bpt.interfaces.api.ContractInvoiceController;
import com.bpt.interfaces.api.ContractInvoiceDetailController;
import com.bpt.interfaces.api.ContractInvoiceOffsetController;
import com.bpt.interfaces.api.ContractShipmentEventController;
import com.bpt.interfaces.api.ContractresourceController;
import com.bpt.interfaces.api.ContractresourcePriceController;
import com.bpt.interfaces.api.LadingbillController;
import com.bpt.interfaces.api.ResourceComponentController;
import com.bpt.interfaces.api.ResourcePriceQpController;
import com.bpt.repository.ContractRepository;
import com.bpt.ui.view.physical.Contract.needingLC.NeedLCRespond;
import com.bpt.ui.view.report.vesselMovement.VesselLaycanResponse;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ContractStatusEnum;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;

@Service
public class ContractService {

	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractController contractController;
	@Autowired
	private ContractCostController contractCostController;
	@Autowired
	private ContractCostService contractCostService;
	@Autowired
	private ContractCostDetailController contractCostDetailController;
	@Autowired
	private ContractCostDetailService contractCostDetailService;
	@Autowired
	private ContractCostPriceDetailController contractCostPriceDetailController;
	@Autowired
	private ContractCostPriceDetailService contractCostPriceDetailService;
	@Autowired
	private ContractInvoiceController contractInvoiceController;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractInvoiceDetailController contractInvoiceDetailController;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractInvoiceOffsetController contractInvoiceOffsetController;
	@Autowired
	private ContractInvoiceOffsetService contractInvoiceOffsetService;
	@Autowired
	private ContractresourceController contractresourceController;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractresourcePriceController contractresourcePriceController;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private ContractShipmentEventController contractShipmentEventController;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private LadingbillController ladingbillController;
	@Autowired
	private BillLadingService billLadingService;
	@Autowired
	private ResourceComponentController resourceComponentController;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private ResourcePriceQpController resourcePriceQpController;
	@Autowired
	private ResourcePriceQPService resourcePriceQPService;
	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ContractRepository contractRepository;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private JdbcTemplate jdbcTemplate;
	@Autowired
	private BLResourceMappingController bLResourceMappingController;
	@Autowired
	BPTSettings bptSettings;
	@Autowired
	private GlobalDataConfiguration globalDataConfiguration;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ContractresourcePriceForecastService contractResourcePriceForcastService;
	@Autowired
	private LCRequestService lcRequestService;
	@Autowired	
	private ContractEventFileService contractEventFileService;
	
	/**
	 * sql语句存放路径
	 */
	private static final String PATH = Thread.currentThread().getContextClassLoader().getResource("").toString()
			.replace("file:", "") + File.separator;

	public Contract findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return contractRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public Contract findById(Integer id) {
		return contractRepository.findById(id);
	}

	public String findContractIdById(Integer id) {
		return contractRepository.findContractIdById(id);

		// return contractRepository.findById(id).getContractId();
	}

	public Contract findByContractId(String contractid) {
		return contractRepository.findByContractId(contractid);
	}
	
	public String findShipNameByContract(Contract contract){
		String shipName = "";
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		StringBuffer vessel = new StringBuffer();
		Set<String> vesselSet = new HashSet<String>();
		for (Contractresource contractresource : resourceList) {
			// 船名
			if(contractresource.getShipName()!=null&&!vesselSet.contains(contractresource.getShipName())){
				vessel.append(vesselSet.size() > 0 ? "/" : "")
				.append(contractresource.getShipName());
				vesselSet.add(contractresource.getShipName());
			}
		}
		shipName = vessel.toString();
		return shipName;
	}
	
	public String findReousrceNameByContract(Contract contract){
		String resourceName = "";
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		StringBuffer resource = new StringBuffer();
		Set<String> resourceSet = new HashSet<String>();
		for (Contractresource contractresource : resourceList) {
			// 资源名
			if(contractresource.getShipName()!=null){
				resource.append(resourceSet.size() > 0 ? "/" : "")
				.append(contractresource.getResourceRef());
				resourceSet.add(contractresource.getResourceRef());
			}
		}
		resourceName = resource.toString();
		return resourceName;
	}

	public List<Contract> findAll() {
		return contractRepository.findAll();
	}

	@Transactional
	public Contract save(Contract contract) {
		if(contract.getStatusId().equals(ContractStatusEnum.getInstance().Contract_Cancel.getStatus())) {
			//合同取消时，取消相关的cost
			cancelCost(contract);
		}
			
		return contractRepository.save(contract);
	}
	
	private void cancelCost(Contract contract) {
		Item cancelStatus = ItemEnum.getInstance().COST_STATUS_CANCEL.getItem();
		List<ContractCost> contractCosts = contractCostService.findByContract(contract);
		for(ContractCost contractCost:contractCosts) {
			if(!contractCost.getStatus().equals(cancelStatus)) {
				contractCost.setStatus(cancelStatus);
				contractCostService.save(contractCost);
			}
		}
	}

	public List<Contract> findByPaymentTermIdAndStatusId(Item paymentTerm, ContractStatus statusId) {
		return contractRepository.findByPaymentTermIdAndStatusId(paymentTerm, statusId);
	}

	public List<Contract> findByStatusId(ContractStatus statusId) {
		return contractRepository.findByStatusId(statusId);
	}

	public List<Contract> findByStatusId(String name) {
		return contractRepository.findByStatusIdName(name);
	}

	public List<Contract> findByNotStatusId(Integer statusId) {
		return contractRepository.findByNotStatusId(statusId);
	}

	public List<Contract> findByStatusIds(List<Integer> statusIds) {
		return contractRepository.findByStatusIds(statusIds);
	}

	public void delete(Contract contract) {
		contractRepository.delete(contract);
	}

	public String findContractSequeue(Item contractRole) {

		String contract_ref = new String("P");
		if (bptSettings.getOwnCompanyCode() != null) {
			contract_ref = bptSettings.getOwnCompanyCode();
		}
		if (contractRole.getId() == ItemConstants.ITEM_BUYER) {
			Date current = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("yyMM");
			contract_ref = contract_ref + sdf.format(current);
			jdbcTemplate.setDataSource(globalDataConfiguration.secondDataSource());
			if (contract_ref.contains("BPT")) {
				String number = jdbcTemplate.queryForObject("select nextval4('B'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			}else if (contract_ref.contains("BP")) {
				String number = jdbcTemplate.queryForObject("select nextval4('BP'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			}else if (contract_ref.contains("SU")) {
				String number = jdbcTemplate.queryForObject("select nextval4('SU'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			} else if (contract_ref.contains("E")) {
				String number = jdbcTemplate.queryForObject("select nextval4('E'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			}else {
				String number = jdbcTemplate.queryForObject("select nextval4('C'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			}
			jdbcTemplate.setDataSource(globalDataConfiguration.primaryDataSource());
		} else {
			Date current = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("yy");
			contract_ref = contract_ref + sdf.format(current);
			String number = jdbcTemplate.queryForObject("select nextval3('S')", String.class);
			if (number.length() == 1) {
				number = "000" + number;
			} else if (number.length() == 2) {
				number = "00" + number;
			} else if (number.length() == 3) {
				number = "0" + number;
			}
			contract_ref = contract_ref + number + "-S";
		}
		return contract_ref;
	}

	public String findOfferSequeue(Item contractRole, Date resourceMonth) {

		String contract_ref = new String("P");
		if (bptSettings.getOwnCompanyCode() != null) {
			contract_ref = bptSettings.getOwnCompanyCode();
		}
		if (contractRole.getId() == ItemConstants.ITEM_BUYER) {
			Date current = resourceMonth;
			SimpleDateFormat sdf = new SimpleDateFormat("yyMM");
			contract_ref = contract_ref + sdf.format(current);
			jdbcTemplate.setDataSource(globalDataConfiguration.secondDataSource());
			if (contract_ref.contains("BPT")) {
				String number = jdbcTemplate.queryForObject("select nextval4('B'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			}else if (contract_ref.contains("BP")) {
				String number = jdbcTemplate.queryForObject("select nextval4('BP'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			}else if (contract_ref.contains("SU")) {
				String number = jdbcTemplate.queryForObject("select nextval4('SU'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			} else if (contract_ref.contains("E")) {
				String number = jdbcTemplate.queryForObject("select nextval4('E'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			} else if (contract_ref.contains("S")) {
				String number = jdbcTemplate.queryForObject("select nextval4('S'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			}else if (contract_ref.contains("FC")) {
				String number = jdbcTemplate.queryForObject("select nextval4('FC'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			} else {
				String number = jdbcTemplate.queryForObject("select nextval4('C'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			}
			jdbcTemplate.setDataSource(globalDataConfiguration.primaryDataSource());
		} else {
			Date current = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("yy");
			contract_ref = contract_ref + sdf.format(current);
			String number = jdbcTemplate.queryForObject("select nextval3('S')", String.class);
			if (number.length() == 1) {
				number = "000" + number;
			} else if (number.length() == 2) {
				number = "00" + number;
			} else if (number.length() == 3) {
				number = "0" + number;
			}
			contract_ref = contract_ref + number + "-S";
		}
		return contract_ref;
	}

	public String findOfferSequeueWithProfitCenter(Item contractRole, Date resourceMonth, CompanyTeam profitcenter) {

		String contract_ref = new String("P");
		if (bptSettings.getOwnCompanyCode() != null) {
			contract_ref = bptSettings.getOwnCompanyCode();
			
			if(profitcenter!=null&&profitcenter.getName()!=null&&profitcenter.getName().equalsIgnoreCase("Biz FOX")) {
				contract_ref = "FC";
			}
		}
		if (contractRole.getId() == ItemConstants.ITEM_BUYER) {
			Date current = resourceMonth;
			SimpleDateFormat sdf = new SimpleDateFormat("yyMM");
			contract_ref = contract_ref + sdf.format(current);
			jdbcTemplate.setDataSource(globalDataConfiguration.secondDataSource());
			if (contract_ref.contains("BPT")) {
				String number = jdbcTemplate.queryForObject("select nextval4('B'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			}else if (contract_ref.contains("BP")) {
				String number = jdbcTemplate.queryForObject("select nextval4('BP'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			}else if (contract_ref.contains("SU")) {
				String number = jdbcTemplate.queryForObject("select nextval4('SU'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			} else if (contract_ref.contains("E")) {
				String number = jdbcTemplate.queryForObject("select nextval4('E'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			} else if (contract_ref.contains("SK")) {
				String number = jdbcTemplate.queryForObject("select nextval4('SK'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			}else if (contract_ref.contains("FC")) {
				String number = jdbcTemplate.queryForObject("select nextval4('FC'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			} else {
				String number = jdbcTemplate.queryForObject("select nextval4('C'," + sdf.format(current) + ")",
						String.class);
				if (number.length() == 1) {
					number = "00" + number;
				} else if (number.length() == 2) {
					number = "0" + number;
				}
				contract_ref = contract_ref + number;
			}
			jdbcTemplate.setDataSource(globalDataConfiguration.primaryDataSource());
		} else {
			Date current = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("yy");
			contract_ref = contract_ref + sdf.format(current);
			String number = jdbcTemplate.queryForObject("select nextval3('S')", String.class);
			if (number.length() == 1) {
				number = "000" + number;
			} else if (number.length() == 2) {
				number = "00" + number;
			} else if (number.length() == 3) {
				number = "0" + number;
			}
			contract_ref = contract_ref + number + "-S";
		}
		return contract_ref;
	}

	public List<Contract> findByContractId() {
		return contractRepository.findByContractId();

	}

	public List<Contract> findByRoleId(Item roleId) {
		return contractRepository.findByRoleId(roleId);

	}

	public List<Contract> findByCounterpartyId(Company counterpartyId) {
		return contractRepository.findByCounterpartyId(counterpartyId);

	}

	public List<Contract> findByCounterpartyIdAndRoleId(Company counterpartyId, Item roleId) {
		return contractRepository.findByCounterpartyIdAndRoleId(counterpartyId, roleId);

	}

	public List<Contract> findByContractIdAndRoleId(String Id, Item roleId) {
		return contractRepository.findByCounterpartyIdAndRoleId(Id, roleId);

	}

	/**
	 * 同步合同相关单据到PSU服务器中
	 * 
	 * @param currentContract
	 * @throws Exception
	 */
	public void sendToPSU(Contract currentContract) throws Exception {
		try {
			// 注意下面的顺序，数据之间有依赖
			// 1.合同
			Contract contract = contractService.findById(currentContract.getId());
			Company currentCompany = companyService.findByCodeAndCompanyType(apiConfiguration.getCurrentDatabaseName(),ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem());
			contract.setCounterpartyId(currentCompany);
			contract.setOfferCounterparty(currentCompany);
			contract.setShipCounterpartyId(currentCompany);
			contract.setInvoiceCounterpartyId(currentCompany);
			contract.setRoleId(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem());
			contractController.sendContract(contract);

			// 2.资源
			List<Contractresource> contractresources = contractresourceService.findByContract(contract);
			for (Contractresource contractresource : contractresources) {
				// 因为该出口资源在PSU那边将作为进口资源，需要将CounterpartyResource置空
				contractresource.setCounterpartyResource(null);
				contractresourceController.sendContractresource(contractresource);

				// 3.资源价格
				List<ContractResourcePrice> contractResourcePrices = contractresourcePriceService
						.findByContractRresource(contractresource);
				for (ContractResourcePrice contractResourcePrice : contractResourcePrices) {
					contractresourcePriceController.sendContractResourcePrice(contractResourcePrice);

					//
					List<ContractCostPriceDetail> contractCostPriceDetails = contractCostPriceDetailService
							.findByResourcePrice(contractResourcePrice);
					for (ContractCostPriceDetail contractCostPriceDetail : contractCostPriceDetails) {
						contractCostPriceDetailController.sendContractCostPriceDetail(contractCostPriceDetail);
					}

					// 4.资源价格QP
					List<ResourcePriceQp> resourcePriceQps = resourcePriceQPService
							.findByPriceId(contractResourcePrice);
					for (ResourcePriceQp resourcePriceQp : resourcePriceQps) {
						resourcePriceQpController.sendResourcePriceQp(resourcePriceQp);
					}
				}

			}

			// 5.合同Event
			List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService.findByContract(contract);
			for (ContractShipmentEvent contractShipmentEvent : contractShipmentEvents) {
				contractShipmentEventController.sendContractShipmentEvent(contractShipmentEvent);
			}

			// 6.资源提单
			for (Contractresource contractresource : contractresources) {
				List<BLResourceMapping> bLResourceMappings = bLResourceMappingService
						.findByContractResource(contractresource);
				for (BLResourceMapping bLResourceMapping : bLResourceMappings) {
					ladingbillController.sendLadingbill(bLResourceMapping.getBl());
					bLResourceMappingController.sendBLResourceMapping(bLResourceMapping);
				}
			}

			// 7.资源指标（合同和装港）
			for (Contractresource contractresource : contractresources) {
				List<ResourceComponent> resourceComponents = resourceComponentService
						.findByContractresource(contractresource);
				for (ResourceComponent resourceComponent : resourceComponents) {
					resourceComponentController.sendResourceComponent(resourceComponent);
				}
			}

			// 8.资源Cost
			List<ContractCost> contractCosts = contractCostService.findByContract(contract);
			for (ContractCost contractCost : contractCosts) {
				// 状态过滤
				// if
				// (contractCost.getStatus().equals(ItemEnum.getInstance().COST_STATUS_CANCEL.getItem()))
				// continue;

				if (contractCost.getPaymentRole().equals(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem())) {
					contractCost.setPaymentRole(ItemEnum.getInstance().PAYMENT_ROLE_AR.getItem());
				} else {
					contractCost.setPaymentRole(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem());
				}
				contractCost.setCompany(currentCompany);
				contractCostController.sendContractCost(contractCost);

				List<ContractCostDetail> contractCostDetails = contractCostDetailService.findByCost(contractCost);
				for (ContractCostDetail contractCostDetail : contractCostDetails) {
					contractCostDetailController.sendContractCostDetail(contractCostDetail);
				}
			}

			// 资源Invoice
			List<ContractInvoice> contractInvoices = contractInvoiceService.findByContract(contract);
			for (ContractInvoice contractInvoice : contractInvoices) {
				// 状态过滤
				// if
				// (contractInvoice.getInvoiceStatusId().equals(ItemEnum.getInstance().INV_STATUS_Cancel.getItem()))
				// continue;

				if (contractInvoice.getPaymentRole().equals(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem())) {
					contractInvoice.setPaymentRole(ItemEnum.getInstance().PAYMENT_ROLE_AR.getItem());
				} else {
					contractInvoice.setPaymentRole(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem());
				}
				contractInvoice.setCounterpartyId(currentCompany);

				// ContractId、 ResourceId
				List<ContractInvoiceDetail> contractInvoiceDetails = contractInvoiceDetailService
						.findByContractInvoice(contractInvoice);
				Contractresource resouceItem = null;
				for (ContractInvoiceDetail contractInvoiceDetail : contractInvoiceDetails) {
					ContractCost contractCost = contractInvoiceDetail.getContractCost();
					if (contractCost.getContractresource() != null) {
						resouceItem = contractCost.getContractresource();
						break;
					}
				}

				contractInvoiceController.sendContractInvoice(contractInvoice, resouceItem);

				// 资源发票明细
				for (ContractInvoiceDetail contractInvoiceDetail : contractInvoiceDetails) {
					contractInvoiceDetailController.sendContractInvoiceDetail(contractInvoiceDetail);

				}
			}

			for (ContractInvoice contractInvoice : contractInvoices) {
				// 资源发票关联明细
				List<ContractInvoiceOffset> contractInvoiceOffsets = contractInvoiceOffsetService
						.findByContractInvoice(contractInvoice);
				for (ContractInvoiceOffset contractInvoiceOffset : contractInvoiceOffsets) {
					contractInvoiceOffsetController.sendContractInvoiceOffset(contractInvoiceOffset);
				}
			}

		} catch (Exception e) {
			throw new RuntimeException("Send unsuccessfully");
		}
	}
	
	/**
	 * 合同状态更新- 从Contract_Confirmed到Contract_Signed
	 */
	public void signedContract() {
		List<Contract> contracts = contractRepository.findByStatusId(ContractStatusEnum.getInstance().Contract_Confirmed.getStatus());
		
		//检查双签文件
		for (Contract contract : contracts) {
			List<ContractEventFile> eventFiles = contractEventFileService.findByEventLinkTypeAndEventLinkId("Contract", contract.getId());
			for(ContractEventFile file:eventFiles) {
				if(file.getAttachmentType()!=null && file.getAttachmentType().getId().intValue() == ItemEnum.getInstance().ATTACHMENT_TYPE_CONTRACT_SIGNED.getId()) {
					contract.setStatusId(ContractStatusEnum.getInstance().Contract_Signed.getStatus());
					contract.setUpdateBy(file.getUpLoadUser());
					contract.setUpdateTime(file.getUploadTime());
					contract.setSignedDate(file.getActionDate());
					contractRepository.save(contract);			
					break;
				}
			}
		}
		
		
	}
	
	/**
	 * 合同状态更新- 从Contract_Confirmed,Contract_Signed 到 Delivered
	 */
	public void deliverdContract() {
		
		Date currentDate = new Date();
		User system = new User();
		system.setId(6);
		
		List<Contract> contracts = contractRepository
				.findByStatusId(ContractStatusEnum.getInstance().Contract_Signed.getStatus());
//		contracts.addAll(contractRepository.findByStatusId(ContractStatusEnum.getInstance().Contract_Confirmed.getStatus()));
		for (Contract contract : contracts) {
			// 处理资源尾款发票情况
			if (resourceWithFinalInvoice(contract)){
				contract.setStatusId(ContractStatusEnum.getInstance().Contract_Delivered.getStatus());
				contract.setUpdateBy(system);
				contract.setUpdateTime(currentDate);
				contractRepository.save(contract);
			}	
		}
		
	}
	/**
	 * 合同状态更新- 从Delivered 到 Close
	 */
	public void closeContract() {
		Date currentDate = new Date();
		User system = new User();
		system.setId(6);

		// 获取所有Delivered状态的合同
		List<Contract> contracts = contractRepository
				.findByStatusId(ContractStatusEnum.getInstance().Contract_Delivered.getStatus());
		contracts.addAll(contractRepository
				.findByStatusId(ContractStatusEnum.getInstance().Contract_Signed.getStatus()));
//		contracts.addAll(contractRepository
//				.findByStatusId(ContractStatusEnum.getInstance().Contract_Confirmed.getStatus()));
		for (Contract contract : contracts) {
			// 处理资源尾款发票情况
			if (!resourceWithFinalInvoice(contract))
				continue;

			// 处理费用关联发票情况
			if (!costWithInvoice(contract))
				continue;

			// 处理发票结算情况
			if (!invoiceWithSettle(contract))
				continue;

			contract.setStatusId(ContractStatusEnum.getInstance().Contract_Closed.getStatus());
			contract.setUpdateBy(system);
			contract.setUpdateTime(currentDate);
			contractRepository.save(contract);
		}
	}

	// 所有非Cancel 发票都已经结算完毕
	public boolean invoiceWithSettle(Contract contract) {
//		BigDecimal paymentAmount = jdbcTemplate.queryForObject("SELECT	SUM(pd.amount) AS inv_amount_sum FROM contract_payment_detail pd "+
//				"LEFT JOIN contract_payment p ON p.id = pd.payment_id "+
//				"WHERE p.payment_status <> 68 AND pd.contract_invoice_id IN (select distinct contract_invoice_detail.invoice_id from contract_invoice_detail "+
//	"LEFT JOIN contract_cost on contract_cost.id = contract_invoice_detail.cost_id "+
//	"LEFT JOIN contract_invoice on contract_invoice.id = contract_invoice_detail.invoice_id "+
//	"WHERE contract_cost.contract_id = "+contract.getId()+" AND contract_invoice.invoice_status_id not in (67))",BigDecimal.class);
//		
//		BigDecimal invoiceAmount = jdbcTemplate.queryForObject("select SUM(contract_invoice.amount) from contract_invoice "+
//				"WHERE contract_invoice.id IN (select distinct contract_invoice_detail.invoice_id from contract_invoice_detail "+
//	"LEFT JOIN contract_cost on contract_cost.id = contract_invoice_detail.cost_id "+
//	"LEFT JOIN contract_invoice on contract_invoice.id = contract_invoice_detail.invoice_id "+
//	"WHERE contract_cost.contract_id = "+contract.getId()+" AND contract_invoice.invoice_status_id not in (67))",BigDecimal.class);
//		
//		if(paymentAmount!=null&&invoiceAmount!=null&&paymentAmount.subtract(invoiceAmount).compareTo(new BigDecimal("-0.01"))>0){
//			return true;
//		}else{
//			return false;
//		}
		
		Integer count = jdbcTemplate.queryForObject("select count(ci.id) from contract_invoice ci "+
						"LEFT JOIN (select contract_invoice_id, sum(cpd.amount) amount from contract_payment_detail cpd "+
						"LEFT JOIN contract_payment cp on cp.id = cpd.payment_id "+
						"where cp.payment_status = 38 GROUP BY cpd.contract_invoice_id) pay on pay.contract_invoice_id = ci.id "+
						"where contract_id = "+contract.getId()+" and ci.invoice_status_id != 67 and (ci.amount - pay.amount > 0.01 or pay.amount is null )",Integer.class);
		
		if (count == 0){
			return true;
		}else{
			return false;
		}
	}
	
	public boolean invoiceWithSettleByResource(Contractresource contractresource) {
//		BigDecimal paymentAmount = jdbcTemplate.queryForObject("SELECT	SUM(pd.amount) AS inv_amount_sum FROM contract_payment_detail pd "+
//				"LEFT JOIN contract_payment p ON p.id = pd.payment_id "+
//				"WHERE p.payment_status <> 68 AND pd.contract_invoice_id IN (select distinct contract_invoice_detail.invoice_id from contract_invoice_detail "+
//	"LEFT JOIN contract_cost on contract_cost.id = contract_invoice_detail.cost_id "+
//	"LEFT JOIN contract_invoice on contract_invoice.id = contract_invoice_detail.invoice_id "+
//	"WHERE contract_cost.contract_id = "+contract.getId()+" AND contract_invoice.invoice_status_id not in (67))",BigDecimal.class);
//		
//		BigDecimal invoiceAmount = jdbcTemplate.queryForObject("select SUM(contract_invoice.amount) from contract_invoice "+
//				"WHERE contract_invoice.id IN (select distinct contract_invoice_detail.invoice_id from contract_invoice_detail "+
//	"LEFT JOIN contract_cost on contract_cost.id = contract_invoice_detail.cost_id "+
//	"LEFT JOIN contract_invoice on contract_invoice.id = contract_invoice_detail.invoice_id "+
//	"WHERE contract_cost.contract_id = "+contract.getId()+" AND contract_invoice.invoice_status_id not in (67))",BigDecimal.class);
//		
//		if(paymentAmount!=null&&invoiceAmount!=null&&paymentAmount.subtract(invoiceAmount).compareTo(new BigDecimal("-0.01"))>0){
//			return true;
//		}else{
//			return false;
//		}
		
		Integer count = jdbcTemplate.queryForObject("select count(ci.id) from contract_invoice ci " + 
				"						LEFT JOIN ( select contract_invoice_id, sum(cpd.amount) amount from contract_payment_detail cpd " + 
				"						LEFT JOIN contract_payment cp on cp.id = cpd.payment_id " + 
				"						where cp.payment_status = 38 GROUP BY cpd.contract_invoice_id) pay on pay.contract_invoice_id = ci.id " + 
				"						LEFT JOIN contract_invoice_detail cid on cid.invoice_id = ci.id " + 
				"						LEFT JOIN contract_cost cc on cc.id = cid.cost_id " + 
				"						where ci.invoice_status_id != 67 and (ci.amount - pay.amount > 0.01 or pay.amount is null ) and cc.contractresource_id = '"+contractresource.getId()+"'",Integer.class);
		
		if (count == 0){
			return true;
		}else{
			return false;
		}
	}

	// 所有非Cancel Cost都已经关联发票
	private boolean costWithInvoice(Contract contract) {
			Integer count = jdbcTemplate.queryForObject("SELECT count(o.id) FROM contract_cost o "+
					"LEFT JOIN (select i.id,cid.cost_id from contract_invoice_detail cid " +
					"LEFT JOIN contract_invoice i ON i.id = cid.invoice_id where invoice_status_id <> 67 ) d ON d.cost_id = o.id " +
					"WHERE o.cost_status <> 131 AND d.id is null and o.contract_id = "+contract.getId(), Integer.class);
			if (count == 0){
				return true;
			}else{
				return false;
			}
	}

	// 所有资源都有尾款发票
	private boolean resourceWithFinalInvoice(Contract contract) {
			// 查询资源是否存在非Cancel状态的Final类型的发票
			Integer count = jdbcTemplate.queryForObject("SELECT	count(r.id) FROM contractresource r "
					+ "INNER JOIN contract_cost o ON o.contractresource_id = r.id  "
					+ "INNER JOIN contract c ON c.id = r.contract_id  "
					+ "INNER JOIN contract_invoice_detail d ON d.cost_id = o.id "
					+ "INNER JOIN contract_invoice i ON i.id = d.invoice_id  WHERE c.id = " + contract.getId()
					+ " AND (( o.cost_status != 131 AND i.invoice_status_id != 67 AND i.invoice_type_id=156 ) OR r.final_invoice IS NOT NULL)",
					Integer.class);
			if (count == 0){
				return false;
			}else{
				return true;
			}
	}
	
	//所有长协合同
	public List<Contract> findByLongTermContract(LongTermContract longTermContract){
		return contractRepository.findByLongTermContract(longTermContract);
	}

	public List<NeedLCRespond> queryNeedingLCContract(Integer companyTeamId) {
		
		String sql = StringUtils.file2String(new File(PATH + StringConstants.LCNeedL_Report_Query), "UTF-8");
		
		if(companyTeamId==null) {
			sql = sql + " AND c.profit_center_id not in (27,34) ";
		}else {
			sql = sql + " AND c.profit_center_id = "+companyTeamId;
		}
		
		RowMapper<NeedLCRespond> rowMapper = new BeanPropertyRowMapper<>(NeedLCRespond.class);

		return jdbcTemplate.query(sql,rowMapper);
	}
}
