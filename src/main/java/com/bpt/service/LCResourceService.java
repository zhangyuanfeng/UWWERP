package com.bpt.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.repository.LCResourceRepository;
import com.constant.ItemConstants;
import com.constant.ItemEnum;

@Service
public class LCResourceService {

	@Autowired
	private LCResourceRepository lcResourceRepository;

	public LcResourceMapping findById(Integer id) {
		return lcResourceRepository.findById(id);
	}

	public List<LcResourceMapping> findByLetterofcredit(Letterofcredit lc) {
		return lcResourceRepository.findByLetterofcredit(lc);
	}

	public List<LcResourceMapping> findByResource(Contractresource resource) {
		return lcResourceRepository.findByResource(resource);
	}

	public List<Letterofcredit> findLCByResource(Contractresource resource) {
		return lcResourceRepository.findLCByResource(resource);
	}

	public List<Letterofcredit> findLCByContract(Contract contract) {
		return lcResourceRepository.findLCByContract(contract);
	}

	public List<Letterofcredit> findIssuedLCByContractOrderByRequestDate(Contract contract) {
		List<Item> statusList = new Vector<>();
		Item issued = new Item();
		issued.setId(ItemConstants.ITEM_Bank_Issued);
		statusList.add(issued);
		Item amend = new Item();
		amend.setId(ItemConstants.ITEM_LC_AMEND);
		Item amendSubmit = new Item();
		amendSubmit.setId(ItemConstants.ITEM_LC_AMEND_SUBMIT);
		statusList.add(amend);
		Item expired = new Item();
		expired.setId(ItemConstants.ITEM_LC_EXPRIED);
		statusList.add(expired);
		Item completed = new Item();
		completed.setId(ItemEnum.getInstance().LC_BANK_COMPLETED.getId());
		statusList.add(completed);
		statusList.add(amendSubmit);
		return lcResourceRepository.findIssuedLCByContractOrderByRequestDate(contract, statusList);
	}
	
	public List<Letterofcredit> findIssuedLCByResouce(Contractresource contractresouce) {
		List<Item> statusList = new Vector<>();
		Item issued = new Item();
		issued.setId(ItemConstants.ITEM_Bank_Issued);
		statusList.add(issued);
		Item amend = new Item();
		amend.setId(ItemConstants.ITEM_LC_AMEND);
		Item amendSubmit = new Item();
		amendSubmit.setId(ItemConstants.ITEM_LC_AMEND_SUBMIT);
		statusList.add(amend);
		Item expired = new Item();
		expired.setId(ItemConstants.ITEM_LC_EXPRIED);
		Item completed = new Item();
		completed.setId(ItemEnum.getInstance().LC_BANK_COMPLETED.getId());
		statusList.add(expired);
		statusList.add(completed);
		statusList.add(amendSubmit);
		return lcResourceRepository.findIssuedLCByContractResource(contractresouce, statusList);
	}

	public List<Letterofcredit> findIssuedLCByContractOrderByLcDate(Contract contract) {
		List<Item> statusList = new Vector<>();
		Item issued = new Item();
		issued.setId(ItemConstants.ITEM_Bank_Issued);
		statusList.add(issued);
		Item amend = new Item();
		amend.setId(ItemConstants.ITEM_LC_AMEND);
		Item amendSubmit = new Item();
		amendSubmit.setId(ItemConstants.ITEM_LC_AMEND_SUBMIT);
		statusList.add(amend);
		Item expired = new Item();
		expired.setId(ItemConstants.ITEM_LC_EXPRIED);
		statusList.add(expired);
		Item completed = new Item();
		completed.setId(ItemEnum.getInstance().LC_BANK_COMPLETED.getId());
		statusList.add(completed);
		statusList.add(amendSubmit);
		return lcResourceRepository.findIssuedLCByContractOrderByLcDate(contract, statusList);
	}

	public BigDecimal findTotalAmountByLC(Letterofcredit lc) {
		return lcResourceRepository.findTotalAmountByLC(lc);
	}

	public BigDecimal findTotalAmountByLCAndContract(Letterofcredit lc, Contract contract) {
		return lcResourceRepository.findTotalAmountByLCAndContract(lc, contract);
	}

	public LcResourceMapping save(LcResourceMapping lc) {
		return lcResourceRepository.save(lc);
	}

	public Iterable<LcResourceMapping> save(List<LcResourceMapping> lcResourceList) {
		return lcResourceRepository.save(lcResourceList);
	}
	
	public void delete(LcResourceMapping lc) {
		lcResourceRepository.delete(lc);
	}

	public void deleteByLetterofcredit(Letterofcredit lc) {
		lcResourceRepository.deleteByLetterofcredit(lc);
	}
	
	public void deleteByResource(Contractresource resource) {
		lcResourceRepository.deleteByResource(resource);
	}

	public BigDecimal findTotalAmountByLCAndResource(List<Item> lcstatus, Contractresource resource) {
		return lcResourceRepository.findTotalAmountByLCAndResource(lcstatus, resource);
	}

	public BigDecimal findTotalAmountByLCAndResourceAndLC(List<Item> lcstatus, Contractresource resource,
			Letterofcredit lc) {
		return lcResourceRepository.findTotalAmountByLCAndResourceAndLC(lcstatus, resource, lc);
	}

	public List<LcResourceMapping> findByExportLc(String lcRef) {
		return lcResourceRepository.findByExportLc("%" + lcRef + "%");

	}
	
	public List<LcResourceMapping> findByImportLc(String lcRef) {
		List<Item> lcscancelstatus = new Vector();
		Item cancelStatus = new Item();
		cancelStatus.setId(ItemConstants.ITEM_LC_Cancel);
		lcscancelstatus.add(cancelStatus);
		return lcResourceRepository.findByImportLc("%" + lcRef + "%",lcscancelstatus);

	}
	
	public List<LcResourceMapping> findByResource(String resourceRef) {
		return lcResourceRepository.findByResourceRef("%" + resourceRef + "%");

	}

	public Integer countLCByContractAndLCStatus(Contract contract, Item status) {
		return lcResourceRepository.countLCByContractAndLCStatus(contract, status);
	}
}
