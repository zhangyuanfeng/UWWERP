package com.bpt.ui.view.physical.Contract.Cost;

import java.io.Serializable;
import java.util.Locale;

import org.tepi.filtertable.FilterDecorator;
import org.tepi.filtertable.numberfilter.NumberFilterPopupConfig;

import com.vaadin.server.Resource;
import com.vaadin.v7.shared.ui.datefield.Resolution;

@SuppressWarnings("serial")
public class CostDecorator implements FilterDecorator, Serializable {

	public enum CostStatus {
		ITEM_COST_REQUEST, ITEM_COST_CONFIRM, ITEM_COST_REJECTED, ITEM_COST_CANCEL,ITEM_COST_UNCONFIRM;
	}

	@Override
	public String getEnumFilterDisplayName(Object propertyId, Object value) {
		if (propertyId.equals("status")) {
			CostStatus status = (CostStatus) value;
			switch (status) {
			case ITEM_COST_REQUEST:
				return "Pending Approval";
			case ITEM_COST_CONFIRM:
				return "Confirm";
			case ITEM_COST_UNCONFIRM:
				return "Unconfirm";
			case ITEM_COST_REJECTED:
				return "Rejected";
			case ITEM_COST_CANCEL:
				return "Cancle";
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

	@Override
	public String getNumberValidationErrorMessage() {
		// TODO Auto-generated method stub
		return null;
	}

}
