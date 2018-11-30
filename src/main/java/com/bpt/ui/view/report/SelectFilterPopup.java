package com.bpt.ui.view.report;

import java.util.ArrayList;
import java.util.HashSet;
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
import com.vaadin.ui.CheckBox;

/**
 * 下拉筛选界面
 * 
 * @author xushuai 2017年7月27日
 */
@SuppressWarnings("serial")
public class SelectFilterPopup extends CustomField<SelectInterval> {

	private PopupButton content;
	private FilterDecorator decorator;
	private boolean settingValue;
	private SelectInterval interval;
	private CheckBox isAllSelected;

	private OptionGroup select;
	private TextField searchInput;

	private static final String DEFAULT_OK_CAPTION = "Set";
	private static final String DEFAULT_RESET_CAPTION = "Clear";

	private Button ok;
	private Button reset;
	private List<String> items = new ArrayList<>();

	public void removeAllItems() {
		items.clear();
	}

	public void addItem(String item) {
		if (!items.contains(item))
			items.add(item);
	}

	public void update() {
		select.removeAllItems();
		select.addItems(items);
	}

	public SelectFilterPopup(FilterDecorator decorator) {
		this.decorator = decorator;
		getContent();
	}

	public SelectFilterPopup(FilterDecorator decorator, List<String> items) {
		this.decorator = decorator;
		this.items = items;
		getContent();
	}

	private void initPopup() {
		final GridLayout grid = new GridLayout(2, 5);
		grid.setHeight(80, Unit.PERCENTAGE);
		grid.setWidth("100%");
		grid.setSpacing(true);
		grid.setMargin(true);
		grid.setSizeUndefined();

		grid.addComponent(new Label("模糊查询:"), 0, 0, 1, 0);

		searchInput = new TextField();
		searchInput.setNullRepresentation("");
		grid.addComponent(searchInput, 0, 1, 1, 1);

		HorizontalLayout horizontalLayout = new HorizontalLayout();
		horizontalLayout.setWidth("100%");
		grid.addComponent(horizontalLayout, 0, 2, 1, 2);

		horizontalLayout.addComponent(new Label("多选查询:"));
		isAllSelected = new CheckBox("All/Not All");
		horizontalLayout.addComponent(isAllSelected);
		horizontalLayout.setComponentAlignment(isAllSelected, Alignment.MIDDLE_RIGHT);
		isAllSelected.addValueChangeListener((e) -> {

			// 如果勾选，则将所有条目items设置为select的value，否则给个空
			if (isAllSelected.getValue()) {
				select.setValue(items);
			} else {
				select.setValue(null);
			}

		});

		select = new OptionGroup();
		select.addStyleName("erp-scrollable-y");
		select.addItems(items);
		select.setWidth("100%");
		select.setHeight("250");
		select.setMultiSelect(true);
		grid.addComponent(select, 0, 3, 1, 3);

		ok = new Button(DEFAULT_OK_CAPTION, new ClickListener() {
			@Override
			public void buttonClick(ClickEvent event) {
				String searchNow = searchInput.getValue();
				@SuppressWarnings("unchecked")
				Set<String> items = (Set<String>) select.getValue();
				setValue(new SelectInterval(searchNow, items));
				SelectFilterPopup.this.content.setPopupVisible(false);
			}
		});

		reset = new Button(DEFAULT_RESET_CAPTION, new ClickListener() {
			@Override
			public void buttonClick(ClickEvent event) {
				isAllSelected.setValue(false);
				setValue(null);
				SelectFilterPopup.this.content.setPopupVisible(false);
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
		grid.addComponent(buttons, 0, 4, 1, 4);

		this.content.setContent(grid);
	}

	@Override
	public void setValue(SelectInterval newFieldValue)
			throws com.vaadin.v7.data.Property.ReadOnlyException, ConversionException {
		settingValue = true;
		boolean nullValue = false;
		if (newFieldValue == null || (newFieldValue.getItem().equals("") && newFieldValue.getItems().size() == 0)) {
			nullValue = true;
			searchInput.setEnabled(true);
			select.setEnabled(true);
			newFieldValue = null;
		}
		interval = newFieldValue;
		select.setValue(nullValue ? null : newFieldValue.getItems());
		searchInput.setValue(nullValue ? null : newFieldValue.getItem());
		super.setValue(newFieldValue);
		updateCaption();
		settingValue = false;
	}

	private void updateCaption() {
		if (interval == null) {
			content.setCaption(decorator != null && decorator.getAllItemsVisibleString() != null
					? decorator.getAllItemsVisibleString() : "");
		} else {
			if (interval.getItem() != null && !"".equals(interval.getItem())) {
				content.setCaption(interval.getItem() + "···");
			} else {
				if (interval.getItems() != null) {
					for (String item : interval.getItems()) {
						content.setCaption(item + "···");
						break;
					}
				}
			}
		}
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
						searchInput.setValue("");
					} else {
						select.setValue(interval.getItems());
						searchInput.setValue(interval.getItem());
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
		searchInput.setEnabled(!readOnly);
	}

}
