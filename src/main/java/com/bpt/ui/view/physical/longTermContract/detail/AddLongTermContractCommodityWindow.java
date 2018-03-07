package com.bpt.ui.view.physical.longTermContract.detail;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.LongTermContractCommodity;
import com.bpt.service.CommodityService;
import com.bpt.service.LongTermContractCommodityService;
import com.bpt.ui.component.BigDecimalField;
import com.bpt.ui.view.physical.longTermContract.LongTermContractDetail;
import com.bpt.util.KeyDecodeUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddLongTermContractCommodityWindow extends Window {

	private Button submit;
	
	private LongTermContract longTermContract;
	
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private LongTermContractCommodityService longTermContractCommodityService;

	private Table table;
	
	private List<Commodity> commodityList;
	private Set<Integer> selectCommodityIdSet;
	private Map<Integer, Commodity> selectCommodityList = new HashMap<Integer, Commodity>();
	
	private LongTermContractDetailView longTermContractDetailView;

	@PostConstruct
	private void init() {
		initUI();
	}
	
	private void initUI() {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("800px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		HorizontalLayout serachLayout = new HorizontalLayout();
		mainLayout.addComponent(serachLayout);
		
		// 搜索框
		TextField searchText = new TextField();
		serachLayout.addComponent(searchText);
		searchText.setInputPrompt("class/name/origin/manufactory");
		searchText.setWidth("300px");
		searchText.addStyleName("erp-form-control");
		
		Label space = new Label("");
		serachLayout.addComponent(space);
		space.setWidth("20px");
		
		// 搜索按钮
		Button searchButton = new Button(FontAwesome.SEARCH);
		serachLayout.addComponent(searchButton);
		searchButton.addStyleName("erp-btn erp-primary");

		// ComboBox的值改变
		searchText.addValueChangeListener(e -> {
			if (!StringUtils.isTrimEmpty(searchText.getValue())) {
				commodityList = commodityService.queryByCondition(KeyDecodeUtil.decode(StringUtils.trimSpaces(searchText.getValue())));
				
				initData();
			}
		});

		// 点击搜索按钮
		searchButton.addClickListener(e -> {
			if(StringUtils.isTrimEmpty(searchText.getValue())) {
				NotificationUtil.show("Please enter a query condition.");
				return ;
			}
			
			commodityList = commodityService.queryByCondition(KeyDecodeUtil.decode(StringUtils.trimSpaces(searchText.getValue())));

			initData();
		});

		table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("select", " ");
		table.setColumnHeader("id", StringConstants.Id);
		table.setColumnHeader("name", StringConstants.COMMODITY_NAME);
		table.setColumnHeader("quantity", StringConstants.QUANTITY);
		
		table.setPageLength(3);

		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("id", Label.class, null);
		table.addContainerProperty("name", Label.class, null);
		table.addContainerProperty("quantity", BigDecimalField.class, null);
		
		table.setColumnWidth("name", 380);
		
		table.setVisibleColumns("select", "id", "name", "quantity");
		
		table.setWidth("100%");

		mainLayout.addComponent(table);
		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			for (Iterator<?> ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.v7.data.Item item = table.getItem(iid);
				CheckBox checkbox = (CheckBox) (item.getItemProperty("select").getValue());
				BigDecimalField quantityTxt = (BigDecimalField) (item.getItemProperty("quantity").getValue());
				
				if(checkbox.isEnabled() && checkbox.getValue()){
					try {
						quantityTxt.validate();
					} catch (InvalidValueException invalidValueException) {
						NotificationUtil.show(invalidValueException.getMessage());
						quantityTxt.setValidationVisible(true);
						submit.setEnabled(true);
						
						return ;
					}
				}
			}

			for (Iterator<?> ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.v7.data.Item item = table.getItem(iid);
				CheckBox checkbox = (CheckBox) (item.getItemProperty("select").getValue());
				Label idTxt = (Label) (item.getItemProperty("id").getValue());
				BigDecimalField quantityTxt = (BigDecimalField) (item.getItemProperty("quantity").getValue());
				
				if(checkbox.isEnabled() && checkbox.getValue()){
					int id = NumberUtils.parseInt(idTxt.getValue());
					
					if (selectCommodityList.containsKey(id)) {
						LongTermContractCommodity longTermContractCommodity = new LongTermContractCommodity();
						
						longTermContractCommodity.setLongTermContract(longTermContract);
						longTermContractCommodity.setCommodityId(selectCommodityList.get(id).getId());
						longTermContractCommodity.setQuantity(NumberUtils.toBigDecimal(quantityTxt.getValue()));
						
						longTermContractCommodityService.save(longTermContractCommodity);
					}
				}
			}
			
			longTermContractDetailView.refreshCommodity();

			commitAfter();
		});

		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		
		setCaption("Select Commodity");
		center();
		setModal(true);
		setContent(mainLayout);
	}
	
	public void commitAfter() {
		close();
		LongTermContractDetail view = (LongTermContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getMainSheet().refreshCommodity();
	}

	public void initData() {
		int j = 1;
		selectCommodityList.clear();
		table.removeAllItems();
		
		if (ObjectUtils.isEmpty(commodityList)) {
			return;
		}
		
		for (Commodity commodity : commodityList) {
			if (commodity == null)
				continue;
			
			CheckBox select = new CheckBox();
			select.addStyleName("erp-checkbox");
			if (selectCommodityIdSet.contains(commodity.getId())) {
				// 勾选CheckBox
				select.setValue(true);
				// CheckBox不可用
				select.setEnabled(false);
			}
			
			Label id = new Label(commodity.getId().toString());
			Label name = new Label();
			
			if (commodity.getName() != null)
				name.setValue(commodity.getName());
			
			BigDecimalField quantity = new BigDecimalField();
			quantity.setRequiredError(commodity.getName() + "'s " + StringConstants.QUANTITY + " can not be null.");
			
			select.addValueChangeListener(e -> {
				if (select.getValue()) {
					selectCommodityList.put(commodity.getId(), commodity);
					quantity.setRequired(true);
				} else {
					selectCommodityList.remove(commodity.getId());
					quantity.setRequired(false);
				}
			});

			quantity.addValueChangeListener(e -> {
				try {
					quantity.validate();
					submit.setEnabled(true);
				} catch (InvalidValueException invalidValueException) {
					NotificationUtil.show(invalidValueException.getMessage());
					quantity.setValidationVisible(true);
					submit.setEnabled(false);
				}
			});

			Object[] linesTypical = new Object[4];
			linesTypical[0] = select;
			linesTypical[1] = id;
			linesTypical[2] = name;
			linesTypical[3] = quantity;
			
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
	}

	public void initData(LongTermContract longTermContract, Set<Integer> selectCommodityIdSet, LongTermContractDetailView longTermContractDetailView) {
		this.longTermContract = longTermContract;
		this.selectCommodityIdSet = selectCommodityIdSet;
		
		this.longTermContractDetailView = longTermContractDetailView;
		
		initData();
	}
}
