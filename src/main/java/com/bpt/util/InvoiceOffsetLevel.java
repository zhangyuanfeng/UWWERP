package com.bpt.util;

import java.math.BigDecimal;
import java.util.ArrayList;

import com.bpt.entity.ContractInvoice;

public class InvoiceOffsetLevel {

	private ArrayList<ContractInvoice> invoices = new ArrayList<ContractInvoice>();
	
	private BigDecimal offsetAmt = new BigDecimal("0");
}
