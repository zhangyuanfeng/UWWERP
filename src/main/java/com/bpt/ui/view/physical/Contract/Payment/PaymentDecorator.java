package com.bpt.ui.view.physical.Contract.Payment;

import java.io.Serializable;
import java.text.DateFormat;
import java.util.Locale;

import org.tepi.filtertable.FilterDecorator;
import org.tepi.filtertable.numberfilter.NumberFilterPopupConfig;

import com.vaadin.server.Resource;
import com.vaadin.shared.ui.datefield.Resolution;

@SuppressWarnings("serial")
public class PaymentDecorator implements FilterDecorator, Serializable {

	public enum PaymentStatus {
		ITEM_PAYMENT_DRAFT, ITEM_PAYMENT_REQUEST, ITEM_APPROVED, ITEM_PAYMENT_REJECT, ITEM_PAYMENT_RECEIEVED;
	}

	@Override
	public String getEnumFilterDisplayName(Object propertyId, Object value) {
		if (propertyId.equals("status")) {
			PaymentStatus status = (PaymentStatus) value;
			switch (status) {
			case ITEM_PAYMENT_DRAFT:
				return "Draft";
			case ITEM_PAYMENT_REQUEST:
				return "Pending Approval";
			case ITEM_APPROVED:
				return "Approved";
			case ITEM_PAYMENT_REJECT:
				return "Reject";
			case ITEM_PAYMENT_RECEIEVED:
				return "Received";
			}
		}
		return null;
	}

	@Override
	public Resource getEnumFilterIcon(Object propertyId, Object value) {
		return null;
	}

	@Override
	public String getBooleanFilterDisplayName(Object propertyId, boolean value) {
		return null;
	}

	@Override
	public Resource getBooleanFilterIcon(Object propertyId, boolean value) {
		return null;
	}

	@Override
	public boolean isTextFilterImmediate(Object propertyId) {
		return true;
	}

	@Override
	public int getTextChangeTimeout(Object propertyId) {
		// TODO Auto-generated method stub
		return 500;
	}

	@Override
	public String getFromCaption() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getToCaption() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getSetCaption() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getClearCaption() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Resolution getDateFieldResolution(Object propertyId) {
		return Resolution.DAY;
	}

	@Override
	public String getDateFormatPattern(Object propertyId) {
		return "yyyy-MM-dd";
	}

	@Override
	public Locale getLocale() {
		return null;
	}

	@Override
	public String getAllItemsVisibleString() {
		return null;
	}

	@Override
	public NumberFilterPopupConfig getNumberFilterPopupConfig() {
		return null;
	}

	@Override
	public boolean usePopupForNumericProperty(Object propertyId) {
		return true;
	}

}
