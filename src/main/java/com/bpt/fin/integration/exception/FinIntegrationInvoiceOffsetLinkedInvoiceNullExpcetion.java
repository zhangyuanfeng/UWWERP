package com.bpt.fin.integration.exception;

import com.constant.PostFlagConst;

public class FinIntegrationInvoiceOffsetLinkedInvoiceNullExpcetion extends FinIntegrationException {

	public FinIntegrationInvoiceOffsetLinkedInvoiceNullExpcetion() {
		super(PostFlagConst.OFFSET_INVOICE_LINKED_NULL);
	}

}
