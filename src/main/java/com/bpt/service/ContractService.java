package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.BPTSettings;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.repository.ContractRepository;
import com.constant.ItemConstants;

@Service
public class ContractService {

	@Autowired
	private ContractRepository contractRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	BPTSettings bptSettings;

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

	public List<Contract> findAll() {
		return contractRepository.findAll();
	}

	@Transactional
	public Contract save(Contract contract) {
		return contractRepository.save(contract);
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

			String number = jdbcTemplate.queryForObject("select nextval2('C')", String.class);
			if (number.length() == 1) {
				number = "00" + number;
			} else if (number.length() == 2) {
				number = "0" + number;
			}

			contract_ref = contract_ref + number;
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

			String number = jdbcTemplate.queryForObject("select nextval4('C','" + sdf.format(current) + "')",
					String.class);

			if (number.length() == 1) {
				number = "00" + number;
			} else if (number.length() == 2) {
				number = "0" + number;
			}

			contract_ref = contract_ref + number;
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

}
