package com.bpt.ui.view.physical.Contract.MainDetail;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.PriceTemplate;
import com.bpt.service.PriceTemplateService;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.Property.ValueChangeEvent;
import com.vaadin.v7.data.Property.ValueChangeListener;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectPriceTempleWindow extends Window {

	private ComboBox searchTextField;
	private Button searchBtn;
	private Button submit;
	private BeanItemContainer<PriceTemplate> templeContainer;
	@Autowired
	private PriceTemplateService priceTemplateService;
	private Map<Integer, PriceTemplate> tempMap = new HashMap<>();
	private Set<String> priceSet = new HashSet<String>();
	private Set<String> selectedSet = new HashSet<String>();
	private Contractresource contractResource;
	private AfterSelectPriceTemplate after;
	// 首款还是尾款
	private Item priceType;

	public SelectPriceTempleWindow(Item priceType, Contractresource contractResource, AfterSelectPriceTemplate after) {
		this.priceType = priceType;
		this.contractResource = contractResource;
		List<ContractResourcePrice> contractResourcePrices = contractResource.getContractResourcePrices();
		// 获取当前资源的价格，然后根据首款还是尾款过滤出相应的价格，然后将价格名称存起来，用来控制同一价格名称的价格只允许选择一个。
		for (ContractResourcePrice contractResourcePrice : contractResourcePrices) {
			if (priceType.getId().equals(contractResourcePrice.getPriceType().getId())) {
				priceSet.add(contractResourcePrice.getComponentName());
			}
		}
		this.after = after;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}
	
	private void initEvent() {
		searchBtn.addClickListener(e -> {
			templeContainer.removeAllItems();
			PriceTemplate pt = (PriceTemplate) searchTextField.getValue();
			List<PriceTemplate> list = new ArrayList<>();
			if (pt != null) {
				list.addAll(priceTemplateService.findByTtemplateNameAndPriceType(pt.getTemplateName(), priceType));
			} else {
				list.addAll(priceTemplateService.findByTtemplateNameAndPriceType("%", priceType));
			}
			templeContainer.addAll(list);

			// 清空集合
			tempMap.clear();
			selectedSet.clear();
		});

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			try {

				Set<String> tmpset = new HashSet<String>();

				Set<Entry<Integer, PriceTemplate>> list = tempMap.entrySet();
				List<ContractResourcePrice> contractResourcePrices = new ArrayList<>();
				for (Entry<Integer, PriceTemplate> entry : list) {
					PriceTemplate pt = entry.getValue();

					if (tmpset.contains(pt.getComponentName())) {
						NotificationUtil.error(pt.getComponentName() + " can only choose one.");
						submit.setEnabled(true);
						return;
					} else
						tmpset.add(pt.getComponentName());

					ContractResourcePrice contractResourcePrice = new ContractResourcePrice();
					contractResourcePrice.setComponentDetail(pt.getComponentDetail());
					contractResourcePrice.setComponentName(pt.getComponentName());
					contractResourcePrice.setPrecision(pt.getAccuracy());
					contractResourcePrice.setPriceType(pt.getPriceType());
					contractResourcePrice.setUomType(pt.getUomType());
					if (contractResource.getId() != null) {
						contractResourcePrice.setContractResource(contractResource);
					}
					contractResourcePrices.add(contractResourcePrice);
				}
				// contractresourcePriceService.save(contractResourcePrices);
				after.afterSelected(contractResourcePrices);
			} catch (Exception se) {
				NotificationUtil.show("Something is wrong!");
				submit.setEnabled(true);
			}
			close();
		});
	}

	private void initUI() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);

		HorizontalLayout searchLayout = buildSearch();
		mainLayout.addComponent(searchLayout);

		Table table = buildTable();
		mainLayout.addComponent(table);

		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);

		setCaption(StringConstants.Select_Price_Temple);
		center();
		setModal(true);
		setContent(mainLayout);

	}

	private Table buildTable() {
		Table templeTable = new Table();
		templeTable.addStyleName("erp-table erp-table-striped");
		templeContainer = new BeanItemContainer<PriceTemplate>(PriceTemplate.class);
		templeTable.setContainerDataSource(templeContainer);

		templeTable.setColumnHeader("select", "");
		templeTable.setColumnHeader("id", StringConstants.Id);
		templeTable.setColumnHeader("templateName", StringConstants.TEMPLATE_NAME);
		templeTable.setColumnHeader("priceType", StringConstants.PRICE_TYPE);
		templeTable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
		templeTable.setColumnHeader("componentDetail", StringConstants.COMPONENT_DETAIL);
		templeTable.setColumnHeader("uomType", StringConstants.UOM_TYPE);
		templeTable.setColumnHeader("accuracy", StringConstants.PRECISION);
		templeTable.setPageLength(5);

		templeTable.addGeneratedColumn("select", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceTemplate priceTemplate = (PriceTemplate) itemId;

				CheckBox checkBox = new CheckBox();
				if (priceSet.contains(priceTemplate.getComponentName()))
					checkBox.setEnabled(false);
				else
					checkBox.setEnabled(true);
				checkBox.addStyleName("erp-checkbox");
				checkBox.addValueChangeListener(new ValueChangeListener() {

					@Override
					public void valueChange(ValueChangeEvent event) {
						if (checkBox.getValue()) {
							if (priceSet.contains(priceTemplate.getComponentName())) {
								NotificationUtil.show(priceTemplate.getComponentName() + " already exists.");
								return;
							}

							if (selectedSet.contains(priceTemplate.getComponentName())) {
								NotificationUtil.show(priceTemplate.getComponentName() + " can only choose one.");
								checkBox.setValue(false);
								return;
							}

							tempMap.put(priceTemplate.getId(), priceTemplate);
							selectedSet.add(priceTemplate.getComponentName());
						} else {
							if (tempMap.containsKey(priceTemplate.getId())) {
								selectedSet.remove(priceTemplate.getComponentName());
								tempMap.remove(priceTemplate.getId());
							}
						}
					}
				});

				return checkBox;
			}
		});
		templeTable.addGeneratedColumn("priceType", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceTemplate priceTemplate = (PriceTemplate) itemId;
				if (priceTemplate.getPriceType() == null)
					return new Label("");
				return new Label(priceTemplate.getPriceType().getName());
			}
		});
		templeTable.addGeneratedColumn("uomType", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceTemplate priceTemplate = (PriceTemplate) itemId;
				if (priceTemplate.getUomType() == null)
					return new Label("");
				return new Label(priceTemplate.getUomType().getName());
			}
		});
		templeTable.setVisibleColumns("select", "id", "templateName", "priceType", "componentName", "componentDetail",
				"uomType", "accuracy");
		return templeTable;
	}

	private HorizontalLayout buildSearch() {
		HorizontalLayout searchLayout = new HorizontalLayout();
		searchLayout.setSpacing(true);

		Label title = new Label(StringConstants.TEMPLATE_NAME);
		searchLayout.addComponent(title);

		searchTextField = new ComboBox();
		Item item = new Item();
		item.setId(priceType.getId());
		List<PriceTemplate> priceTemplateValueList = priceTemplateService.findByPriceType(item);
		BeanItemContainer<PriceTemplate> priceTemplateValueContainer = new BeanItemContainer<PriceTemplate>(
				PriceTemplate.class);
		priceTemplateValueContainer.addAll(priceTemplateValueList);
		searchTextField.setContainerDataSource(priceTemplateValueContainer);
		searchTextField.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		searchTextField.setItemCaptionPropertyId("templateName");
		//searchTextField.setNullSelectionAllowed(false);
		searchLayout.addComponent(searchTextField);

		searchBtn = new Button(StringConstants.Search);
		searchLayout.addComponent(searchBtn);
		return searchLayout;
	}

}
