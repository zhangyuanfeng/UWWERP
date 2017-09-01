package com.bpt.ui.view.physical.Contract.Invoice.search;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.tepi.filtertable.FilterGenerator;
import org.tepi.filtertable.FilterTable;

import com.bpt.util.NotificationUtil;
import com.vaadin.data.Container.Filter;
import com.vaadin.data.util.filter.Compare;
import com.vaadin.data.util.filter.Or;
import com.vaadin.data.util.filter.SimpleStringFilter;
import com.vaadin.server.Sizeable.Unit;
import com.vaadin.ui.AbstractField;
import com.vaadin.ui.Field;
import com.vaadin.ui.Notification;
import com.bpt.ui.view.report.SelectFilterPopup;
import com.bpt.ui.view.report.SelectInterval;

@SuppressWarnings("serial")
public class InvoiceFilterGenerator implements FilterGenerator, Serializable {

	private List<String> invoiceRefItems = null;
	private List<String> resourceRefItems = null;


	public void setInvoiceRefItems(List<String> invoiceRefItems) {
		this.invoiceRefItems = invoiceRefItems;
	}

	public void setResourceRefItems(List<String> resourceRefItems) {
		this.resourceRefItems = resourceRefItems;
	}

	@Override
	public Filter generateFilter(Object propertyId, Object value) {
//		if ("invoiceRef".equals(propertyId)) {
//			if (value != null) {
//				Set<String> items = ((SelectInterval) value).getItems();
//				List<Compare.Equal> equals = new ArrayList<Compare.Equal>();
//				for (String item : items) {
//					equals.add(new Compare.Equal(propertyId, (String) item));
//				}
//				return new Or(equals.toArray(new Compare.Equal[equals.size()]));
//			}
//		}else
		if ("resourceRef".equals(propertyId)) {
			if (value != null) {
				String searchItem=((SelectInterval) value).getItem();
				if(searchItem!=null&&!"".equals(searchItem)){
					return new SimpleStringFilter(propertyId, searchItem,
							true, false);
				}
				Set<String> items = ((SelectInterval) value).getItems();
				List<Compare.Equal> equals = new ArrayList<Compare.Equal>();
				for (String item : items) {
					equals.add(new Compare.Equal(propertyId, (String) item));
				}
				return new Or(equals.toArray(new Compare.Equal[equals.size()]));
			}
		}
		return null;
	}

	@Override
	public Filter generateFilter(Object propertyId, Field<?> originatingField) {
		return null;
	}

	@Override
	public AbstractField<?> getCustomFilterComponent(Object propertyId) {
//		if ("invoiceRef".equals(propertyId)) {
//			SelectFilterPopup nfp = new SelectFilterPopup(new FilterTable().getFilterDecorator(), invoiceRefItems);
//			nfp.setWidth(200, Unit.PERCENTAGE);
//			nfp.setImmediate(true);
//			return nfp;
//		}
		if ("resourceRef".equals(propertyId)) {
			SelectFilterPopup nfp = new SelectFilterPopup(new FilterTable().getFilterDecorator(), resourceRefItems);
			nfp.setWidth(200, Unit.PERCENTAGE);
			nfp.setImmediate(true);
			return nfp;
		}
		return null;
	}

	@Override
	public void filterRemoved(Object propertyId) {
		NotificationUtil.show("Filter removed from: " + propertyId, Notification.Type.TRAY_NOTIFICATION);
	}

	@Override
	public void filterAdded(Object propertyId, Class<? extends Filter> filterType, Object value) {
		NotificationUtil.show("Filter added to: " + propertyId, Notification.Type.TRAY_NOTIFICATION);
	}

	@Override
	public Filter filterGeneratorFailed(Exception reason, Object propertyId, Object value) {
		return null;
	}
}