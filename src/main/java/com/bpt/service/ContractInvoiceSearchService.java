package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Query;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.orm.hibernate4.HibernateCallback;
import org.springframework.orm.hibernate4.HibernateTemplate;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractInvoice;
import com.bpt.repository.ContractInvoiceRepository;
import com.bpt.ui.view.physical.Contract.Payment.search.InvoiceSearchFiled;
import com.bpt.ui.view.physical.Contract.confirmpayment.search.ConfirmPaymentResponse;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;

@Service
public class ContractInvoiceSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;
	@Autowired
	private ContractInvoiceRepository contractInvoiceRepository;
	
	public List<ContractInvoice> findByInvoiceSearchFiled(InvoiceSearchFiled searchFiled) {
		List<ContractInvoice> list = new ArrayList<ContractInvoice>();
		
		if (searchFiled == null)
			return list;
		
		List<Integer> ids = findInvoiceIdByInvoiceSearchFiled(searchFiled);
		
		if (ObjectUtils.isEmpty(ids))
			return list;
		
		for (Integer id : ids) {
			ContractInvoice invoice = contractInvoiceRepository.findById(id);
			
			if (invoice != null) {
				list.add(invoice);
			}
		}
		
		return list;
	}
	
	private List<Integer> findInvoiceIdByInvoiceSearchFiled (InvoiceSearchFiled searchFiled) {
		RowMapper<Integer> rowMappernew = new BeanPropertyRowMapper<Integer>(Integer.class);
		
		String sql = "select distinct ci.id "
				+ "from contract_invoice ci "
				+ "left outer join company cp on cp.id = ci.counterparty_id "
				+ "left outer join contract_invoice_detail cid on cid.invoice_id = ci.id "
				+ "left outer join contract_cost cc on cc.id = cid.cost_id "
				+ "left outer join contract c on c.id = cc.contract_id "
				+ "left outer join contractresource cr on cr.id = cc.contractresource_id "
				+ "where 1=1 ";
		
		if (searchFiled == null)
			return new ArrayList<Integer>();
		
		if (searchFiled.getCounterparty() != null && searchFiled.getCounterparty().getId() != null)
			sql += "and cp.id=" + searchFiled.getCounterparty().getId() + " ";
		
		if (!StringUtils.isTrimEmpty(searchFiled.getInvoiceRef()))
			sql += "and lower(ci.invoice_ref) like %" + StringUtils.trimSpaces(searchFiled.getInvoiceRef()) + "% ";
		
		if (!StringUtils.isTrimEmpty(searchFiled.getConractRef()))
			sql += "and lower(c.contract_id) like %" + StringUtils.trimSpaces(searchFiled.getConractRef()) + "% ";
		
		if (!StringUtils.isTrimEmpty(searchFiled.getResourceRef()))
			sql += "and lower(cr.resource_ref) like %" + StringUtils.trimSpaces(searchFiled.getResourceRef()) + "% ";
		
		return jdbcTemplate.query(sql, rowMappernew);
	}
}
