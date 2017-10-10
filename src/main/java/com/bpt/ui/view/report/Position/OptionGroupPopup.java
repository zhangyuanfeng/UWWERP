package com.bpt.ui.view.report.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.tepi.filtertable.FilterDecorator;
import org.tepi.filtertable.numberfilter.NumberFilterPopupConfig;
import com.bpt.ui.view.report.SelectInterval;
import org.vaadin.hene.popupbutton.PopupButton;
import org.vaadin.hene.popupbutton.PopupButton.PopupVisibilityEvent;

import com.vaadin.v7.data.util.converter.Converter.ConversionException;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.v7.ui.CustomField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;

/**
 * 下拉筛选界面
 * 
 * @author xushuai 2017年9月22日
 */
@SuppressWarnings("serial")
public class OptionGroupPopup extends CustomField<Object> {

	private PopupButton content;
	private FilterDecorator decorator;
	private boolean settingValue;
	private Set<Object> interval;
	private PositionRequest positionRequest;

	private OptionGroup select;

	private static final String DEFAULT_OK_CAPTION = "Set";
	private static final String DEFAULT_RESET_CAPTION = "Clear";

	private Button ok;
	private Button reset;
//	private List<String> items = new ArrayList<>();

//	public void removeAllItems() {
//		items.clear();
//	}

//	public void addItem(String item) {
//		if (!items.contains(item))
//			items.add(item);
//	}

	public void update() {
		select.removeAllItems();
//		select.addItems(items);
	}

	public OptionGroupPopup(OptionGroup select,PositionRequest positionRequest) {
		this.positionRequest=positionRequest;
		this.select=select;
		getContent();
	}

	private void initPopup() {
		final GridLayout grid = new GridLayout(2, 2);
		grid.setHeight("450");
		grid.setWidth("100%");
		grid.setSpacing(true);
		grid.setMargin(true);
		grid.setSizeUndefined();
		select.addStyleName("erp-scrollable-y");
		select.setWidth("100%");
		select.setHeight("350");
		select.setMultiSelect(true);
		grid.addComponent(select, 0, 0, 1, 0);

		ok = new Button(DEFAULT_OK_CAPTION, new ClickListener() {
			@Override
			public void buttonClick(ClickEvent event) {
				@SuppressWarnings("unchecked")
				Set<String> items = (Set<String>) select.getValue();
				setValue(items);
				OptionGroupPopup.this.content.setPopupVisible(false);
			}
		});

		reset = new Button(DEFAULT_RESET_CAPTION, new ClickListener() {
			@Override
			public void buttonClick(ClickEvent event) {
				setValue(null);
				OptionGroupPopup.this.content.setPopupVisible(false);
			}
		});

		HorizontalLayout buttons = new HorizontalLayout();
		buttons.setWidth("100%");
		buttons.setSpacing(true);
		ok.setWidth("100%");
		buttons.addComponent(ok);
		buttons.setExpandRatio(ok, 1.0f);
		buttons.addComponent(reset);
		reset.setWidth("100%");
		buttons.addComponent(reset);
		buttons.setExpandRatio(reset, 1.0f);
		buttons.setExpandRatio(ok, 1);
		buttons.setComponentAlignment(ok, Alignment.MIDDLE_RIGHT);
		grid.addComponent(buttons, 0, 1, 1, 1);
		this.content.setContent(grid);
	}

	@Override
	public void setValue(Object newFieldValue)
			throws com.vaadin.v7.data.Property.ReadOnlyException, ConversionException {
		settingValue = true;
		boolean nullValue = false;
		if (newFieldValue == null) {
			nullValue = true;
			select.setEnabled(true);
			newFieldValue = null;
		}
		interval = (Set<Object>) newFieldValue;
		select.setValue(nullValue ? null : newFieldValue);
		super.setValue(newFieldValue);
		updateCaption();
		settingValue = false;
	}

	private void updateCaption() {
//		if (interval == null) {
//			content.setCaption(decorator != null && decorator.getAllItemsVisibleString() != null
//					? decorator.getAllItemsVisibleString() : "");
//		} else {
			if(select.getValue()!=null&&interval!=null){
				if(((Set)select.getValue()).size()>0||interval.size()>0){
					content.setCaption("Selected");
				}else{
					content.setCaption("");
				}
			}
//		}
	}

	@Override
	public void attach() {
		super.attach();
		setFilterDecorator(decorator);
	}

	public void setFilterDecorator(FilterDecorator decorator) {
		this.decorator = decorator;

		String ok = DEFAULT_OK_CAPTION;
		String reset = DEFAULT_RESET_CAPTION;

		if (decorator != null && decorator.getNumberFilterPopupConfig() != null) {
			NumberFilterPopupConfig conf = decorator.getNumberFilterPopupConfig();
			if (conf.getOkCaption() != null) {
				ok = conf.getOkCaption();
			}
			if (conf.getResetCaption() != null) {
				reset = conf.getResetCaption();
			}
		}

		this.ok.setCaption(ok);
		this.reset.setCaption(reset);
	}

	@Override
	public Component initContent() {
		if (content == null) {
			content = new PopupButton();
			content.setWidth(100, Unit.PERCENTAGE);
			setImmediate(true);
			setStyleName("numberfilterpopup");
			initPopup();
			setFilterDecorator(decorator);
			content.addPopupVisibilityListener(new PopupButton.PopupVisibilityListener() {

				@Override
				public void popupVisibilityChange(PopupVisibilityEvent event) {
					if (settingValue) {
						settingValue = false;
					} else if (interval == null) {
						select.setValue("");
					} else {
						select.setValue(interval);
					}
				}
			});
			updateCaption();
		}
		return content;
	}

	@Override
	public Class<? extends SelectInterval> getType() {
		return SelectInterval.class;
	}

	@Override
	public void setReadOnly(boolean readOnly) {
		super.setReadOnly(readOnly);
		ok.setEnabled(!readOnly);
		reset.setEnabled(!readOnly);
		select.setEnabled(!readOnly);
	}

}
