package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;

import com.bpt.entity.Contract;
import com.constant.ItemEnum;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;

public class QuantityPeriodSelectWindow extends Window {

	private ComboBox comboBox;
	private Contract contract;
	private Button button;

	public QuantityPeriodSelectWindow(Button button, ComboBox comboBox, Contract contract) {
		setCaption(button.getCaption());
		center();
		setModal(true);

		this.comboBox = comboBox;
		this.contract = contract;
		this.button = button;

		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(false);
		setContent(mainLayout);

		LinkedHashMap<String, List<String>> map = praseData(comboBox.getItemIds());

		for (Entry<String, List<String>> entry : map.entrySet()) {
			mainLayout.addComponent(buidTable(entry));
		}

	}

	private static String CONTRACT = "Contract";
	private static String LOAD = "Load";
	private static String CIQ = "CIQ";
	private static String DISPORT = "Disport";
	private static String DECLARE = "Declare";
	private static String SGS = "SGS";
	private static String ACTUAL = "Actual";
	private static String FTZPort = "FTZPort";

	private LinkedHashMap<String, List<String>> praseData(Collection<?> itemIds) {
		LinkedHashMap<String, List<String>> map = new LinkedHashMap<>();
		map.put(CONTRACT, new ArrayList<>());
		map.put(LOAD, new ArrayList<>());
		map.put(DECLARE, new ArrayList<>());
		map.put(DISPORT, new ArrayList<>());
		map.put(SGS, new ArrayList<>());
		map.put(ACTUAL, new ArrayList<>());

		boolean isExport = contract.getRoleId().equals(ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem());

		for (Object itemId : itemIds) {
			String item = (String) itemId;

//			// 出口没有All
//			if (isExport && item.contains("All")) {
//				continue;
//			}

			if (item.contains(CONTRACT)) {
				map.get(CONTRACT).add(item);
			} else if (item.contains(LOAD)) {
				map.get(LOAD).add(item);
			} else if (item.contains(DECLARE)) {
				map.get(DECLARE).add(item);
			} else if (item.contains(SGS)) {
				map.get(SGS).add(item);
			} else if (item.contains(CIQ) || item.contains(DISPORT) || item.contains(FTZPort)) {
				map.get(DISPORT).add(item);
			} else if (item.contains(ACTUAL)) {
				map.get(ACTUAL).add(item);
			}
		}
		for (List<String> list : map.values()) {
			list.sort(new Comparator<String>() {

				@Override
				public int compare(String o1, String o2) {
					if(o1.contains("All") && o2.contains("All"))
						return o1.length()-o2.length();
					else if (o1.contains("All"))
						return -1;
					else if (o2.contains("All"))
						return 1;
					else
						return o1.length()-o2.length();
				}
			});
		}

		return map;
	}

	private Table buidTable(Entry<String, List<String>> entry) {

		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("name", entry.getKey());
		table.setSortEnabled(false);
		// table.setPageLength(8);
		table.setHeight("300px");
		table.setWidth("220px");

		BeanItemContainer<Period> container = new BeanItemContainer<>(Period.class);
		table.setContainerDataSource(container);

		table.addGeneratedColumn("name", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Period period = (Period) itemId;
				Button btn = new Button(period.getName());
				btn.setWidth("200px");
				btn.setDescription(period.getValue());
				btn.addStyleName("erp-btn link");
				btn.addClickListener((e) -> {
					if(period!=null) {
						comboBox.setValue(period.getValue());
						button.setCaption(period.getValue());
					}
					QuantityPeriodSelectWindow.this.close();
				});
				return btn;
			}
		});
		table.setVisibleColumns("name");

		for (String value : entry.getValue()) {
			container.addItem(new Period(value));
		}

		return table;
	}

	class Period {

		private String value;

		private String name;

		public Period(String value) {
			super();
			this.value = value;

			if (value.equals("All Load") || value.equals("All Disport CIQ") || value.equals("All Disport SGS")
					|| value.equals("All Actual")) {
				this.name = "All";
			} else if (value.contains("Load|")) {
				this.name = value.replace("Load|", "");
			} else if (value.contains("Disport|")) {
				this.name = value.replace("Disport|", "");
			} else if (value.contains("Declare|")) {
				this.name = value.replace("Declare|", "");
			} else if (value.contains("Actual Results|")) {
				this.name = value.replace("Actual Results|", "");
			} else if(value.contains("All Disport ")){
				this.name = value.replace("All Disport ", "");
			}else if(value.contains("All Declare ")){
				this.name = value.replace("All Declare ", "");
			}else {
				this.name = value;
			}
		}

		public String getValue() {
			return value;
		}

		public void setValue(String value) {
			this.value = value;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

	}
}
