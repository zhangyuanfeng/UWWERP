package com.bpt.ui.view.physical.longTermContract.detail;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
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
import com.bpt.ui.view.physical.longTermContract.LongTermContractDetail;
import com.bpt.util.KeyDecodeUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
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
	private List<Commodity> selectCommodityList = new ArrayList<>();
	
	private LongTermContractDetailView longTermContractDetailView;

	@PostConstruct
	private void init() {
		initUI();
	}
	
	private void initUI() {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		HorizontalLayout serachLayout = new HorizontalLayout();
		serachLayout.setWidth("100%");
		mainLayout.addComponent(serachLayout);
		
		// 搜索框
		TextField searchText = new TextField();
		searchText.setInputPrompt("class/name/origin/manufactory");
		searchText.setWidth("100%");
		searchText.addStyleName("erp-form-control");
		// 搜索按钮
		Button searchButton = new Button(FontAwesome.SEARCH);
		searchButton.addStyleName("erp-btn erp-primary");
		
		serachLayout.addComponent(searchText);
		serachLayout.addComponent(searchButton);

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
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("select", " ");
		table.setColumnHeader("id", StringConstants.Id);
		table.setColumnHeader("shortName", StringConstants.COMMODITY_NAME_SHORT);
		table.setColumnHeader("group", StringConstants.COMMODITY_GROUP);
		table.setColumnHeader("cnName", StringConstants.COMMODITY_NAME_CN);
		table.setColumnHeader("name", StringConstants.COMMODITY_NAME);
		table.setColumnHeader("grade", StringConstants.COMMODITY_GRADE);
		table.setColumnHeader("country", StringConstants.COMMODITY_COUNTRY);
		table.setColumnHeader("manufactory", StringConstants.COMMODITY_MANUFACTORY);
		
		table.setPageLength(3);

		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("id", Label.class, null);
		table.addContainerProperty("shortName", Label.class, null);
		table.addContainerProperty("group", Label.class, null);
		table.addContainerProperty("cnName", Label.class, null);
		table.addContainerProperty("name", Label.class, null);
		table.addContainerProperty("grade", Label.class, null);
		table.addContainerProperty("country", Label.class, null);
		table.addContainerProperty("manufactory", Label.class, null);

		table.setVisibleColumns("select", "id", "shortName", "group", "cnName", "name", "grade",
				"country", "manufactory");
		
		table.setWidth("100%");

		mainLayout.addComponent(table);
		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");

		submit.addClickListener(e -> {
			submit.setEnabled(false);

			for (Commodity commodity : selectCommodityList) {
				if (commodity == null)
					continue;
				
				LongTermContractCommodity longTermContractCommodity = new LongTermContractCommodity();
				
				longTermContractCommodity.setLongTermContract(longTermContract);
				longTermContractCommodity.setCommodity(commodity);
				
				longTermContractCommodityService.save(longTermContractCommodity);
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
		
		DecimalFormat decimalFormat = new DecimalFormat("0.00");
		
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
			
			select.addValueChangeListener(e -> {
				if (select.getValue()) {
					selectCommodityList.add(commodity);
				} else {
					selectCommodityList.remove(commodity);
				}
			});
			
			Label id = new Label(commodity.getId().toString());
			
			Label shortName = new Label();
			Label group = new Label();
			Label cnName = new Label();
			Label name = new Label();
			Label grade = new Label();
			Label country = new Label();
			Label manufactory = new Label();
			
			if (commodity.getName() != null)
				name.setValue(commodity.getName());
			
			if (commodity.getGroup() != null && !StringUtils.isTrimEmpty(commodity.getGroup().getName()))
				group.setValue(commodity.getGroup().getName());
			else
				group.setValue("");
			
			if (!StringUtils.isTrimEmpty(commodity.getShortName()))
				shortName.setValue(commodity.getShortName());
			else
				shortName.setValue("");
			
			if (!StringUtils.isTrimEmpty(commodity.getCnName()))
				cnName.setValue(commodity.getCnName());
			else
				cnName.setValue("");

			if (commodity.getCountry() != null && !StringUtils.isTrimEmpty(commodity.getCountry().getName()))
				country.setValue(commodity.getCountry().getName());
			else
				country.setValue("");
			
			if (commodity.getManufactory()!= null && !StringUtils.isTrimEmpty(commodity.getManufactory().getCompanyName()))
				manufactory.setValue(commodity.getManufactory().getCompanyName());
			else
				manufactory.setValue("");
			
			if (!StringUtils.isTrimEmpty(commodity.getGrade()))
				grade.setValue(commodity.getGrade());
			else
				grade.setValue("");

			Object[] linesTypical = new Object[9];
			linesTypical[0] = select;
			linesTypical[1] = id;
			linesTypical[2] = shortName;
			linesTypical[4] = group;
			linesTypical[3] = cnName;
			linesTypical[5] = name;
			linesTypical[6] = grade;
			linesTypical[7] = country;
			linesTypical[8] = manufactory;
			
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
