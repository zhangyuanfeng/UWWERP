package com.bpt.ui.view.physical.Contract.Event.LoadingQuantity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLMapping;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceTemplate;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractShipmentEventService;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectLaingbillWindow extends Window {

	SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
	private Button submit;

	private BeanItemContainer<Ladingbill> ladingbillContainer;
	private Label totalWeigth;

	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private BLMappingService bLMappingService;
	// 资源的提单，以及提单的剩余量
	private Map<Ladingbill, Double> ladingMap;
	// 选择的提单，及其选择量
	private Map<Ladingbill, Double> tempMap = new HashMap<>();
	// 查询到的提单
	private Set<Ladingbill> Ladingbills;
	// 资源
	private Contractresource resource;

	private LadingbillSelect select;

	public SelectLaingbillWindow(LadingbillSelect select) {
		this.select = select;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	// 初始化数据
	public void init(Contractresource resource, List<BLMapping> bLMappings) {
		this.resource = resource;
		// 设置资源的总量
		totalWeigth.setValue(resource.getQuantity().toString());

		ladingMap = getLadingbills(resource);
		// 取出提单
		Ladingbills = ladingMap.keySet();
		// 替换对象，因为重新查询导致内存地址变更
		for (BLMapping bLMapping : bLMappings) {
			Ladingbill parentBL = bLMapping.getParentBL();
			tempMap.put(parentBL, bLMapping.getChildBL().getWeight());

			Set<Entry<Ladingbill, Double>> entrys = ladingMap.entrySet();
			for (Entry<Ladingbill, Double> entry : entrys) {
				Ladingbill key = entry.getKey();
				Double value = entry.getValue();
				if (key.getId().equals(parentBL.getId())) {
					ladingMap.remove(key);
					ladingMap.put(parentBL, value);
				}
			}
		}

		ladingbillContainer.removeAllItems();
		ladingbillContainer.addAll(Ladingbills);

	}

	private void refreshTable() {
		ladingbillContainer.removeAllItems();
		ladingbillContainer.addAll(Ladingbills);
	}

	private void initEvent() {

		submit.addClickListener(e -> {
			List<BLMapping> bLMappings = new ArrayList<>();

			Set<Entry<Ladingbill, Double>> entrys = tempMap.entrySet();
			for (Entry<Ladingbill, Double> entry : entrys) {

				Ladingbill ladingbill = entry.getKey();
				Ladingbill childLadingbill = null;
				Double value = entry.getValue();

				// 如果重量等于原始重量和剩余重量，不再新建
				if (value.equals(resource.getQuantity()) && value.equals(ladingMap.get(ladingbill))) {
					childLadingbill = ladingbill;
				} else {
					childLadingbill = new Ladingbill();
					childLadingbill.setWeight(value);
				}
				BLMapping bLMapping = new BLMapping();
				bLMapping.setParentBL(ladingbill);
				bLMapping.setChildBL(childLadingbill);
				bLMappings.add(bLMapping);
			}
			select.setLading(bLMappings);

			close();

		});

	}

	private void initUI() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);

		// 资源总量
		HorizontalLayout totalWeightLayout = new HorizontalLayout();
		mainLayout.addComponent(totalWeightLayout);

		Label totalWeightLabel = new Label("Resource Total Wight:");
		totalWeightLayout.addComponent(totalWeightLabel);
		totalWeigth = new Label();
		totalWeightLayout.addComponent(totalWeigth);

		// 资源提单
		Table table = buildTable();
		mainLayout.addComponent(table);

		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);

		setCaption("Select Ladingbill");
		center();
		setModal(true);
		setContent(mainLayout);

	}

	private Table buildTable() {

		Table templeTable = new Table();
		templeTable.addStyleName("erp-table erp-table-striped");

		ladingbillContainer = new BeanItemContainer<Ladingbill>(Ladingbill.class);
		templeTable.setContainerDataSource(ladingbillContainer);

		templeTable.setColumnHeader("select", "");
		templeTable.setColumnHeader("blRef", "BL NO");
		templeTable.setColumnHeader("issueDate", "BL Date");
		templeTable.setColumnHeader("weight", "Load Qty");
		templeTable.setColumnHeader("remainingWeight", "Remaining Weight");
		templeTable.setColumnHeader("selectWeight", "Select Weight");
		templeTable.setPageLength(5);

		templeTable.addGeneratedColumn("select", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;

				CheckBox checkBox = new CheckBox();
				checkBox.addStyleName("erp-checkbox");
				checkBox.setValue(tempMap.containsKey(ladingbill));
				checkBox.addValueChangeListener(e -> {
					if (checkBox.getValue()) {
						tempMap.put(ladingbill, new Double(0));
					} else {
						tempMap.remove(ladingbill);
					}
					refreshTable();
				});
				return checkBox;
			}
		});
		// 提单号
		templeTable.addGeneratedColumn("blRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				if (ladingbill.getBlRef() == null)
					return null;
				return new Label(ladingbill.getBlRef());
			}
		});

		// 提单日
		templeTable.addGeneratedColumn("issueDate", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;

				if (ladingbill.getIssueDate() == null)
					return null;
				return new Label(format.format(ladingbill.getIssueDate()));
			}
		});

		// 提单量
		templeTable.addGeneratedColumn("weight", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				if (ladingbill.getWeight() == null)
					return null;
				return new Label(ladingbill.getWeight().toString());
			}
		});
		// 剩余量
		templeTable.addGeneratedColumn("remainingWeight", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				return new Label(ladingMap.get(ladingbill).toString());
			}
		});

		// 选择量
		templeTable.addGeneratedColumn("selectWeight", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				TextField weightValue = new TextField();
				if (tempMap.containsKey(ladingbill))
					weightValue.setValue(tempMap.get(ladingbill).toString());
				weightValue.setEnabled(tempMap.containsKey(ladingbill));
				weightValue.addValueChangeListener(e -> {
					Double value = new Double(0);
					if (!weightValue.getValue().equals("")) {
						value = Double.valueOf(weightValue.getValue());
						Double rWeight = ladingMap.get(ladingbill);
						if (value > rWeight)
							value = rWeight;
					}
					weightValue.setValue(value.toString());
					tempMap.put(ladingbill, value);
				});
				return weightValue;
			}
		});
		templeTable.setVisibleColumns("select", "id", "blRef", "issueDate", "weight", "remainingWeight",
				"selectWeight");
		return templeTable;
	}

	// 根据买盘资源查询出其所有提单，提单分为两张。1.一次全部销售bl_resource_mapping。2.多次销售bl_mapping
	public Map<Ladingbill, Double> getLadingbills(Contractresource resource) {
		Map<Ladingbill, Double> ladingbillMap = new HashMap<>();

		// 获取该资源的所有提单
		List<Ladingbill> parentLadingbills = bLResourceMappingService.findBLByResource(resource);

		for (Ladingbill parentLadingbill : parentLadingbills) {
			// 根据提单查询出相关的销售提单
			List<Ladingbill> childLadingbills = bLMappingService.findByParentBL(parentLadingbill);
			double weight = parentLadingbill.getWeight();
			for (Ladingbill childLadingbill : childLadingbills) {
				weight -= childLadingbill.getWeight() == null ? 0 : childLadingbill.getWeight();
			}
			ladingbillMap.put(parentLadingbill, weight);
		}
		return ladingbillMap;
	}
}
