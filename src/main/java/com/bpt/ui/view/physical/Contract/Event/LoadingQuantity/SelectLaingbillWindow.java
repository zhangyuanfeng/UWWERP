package com.bpt.ui.view.physical.Contract.Event.LoadingQuantity;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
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
	private LadingbillSelect select;
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private BLMappingService bLMappingService;

	// 选择的提单，及其选择量
	private Map<Ladingbill, Double> tempMap = new HashMap<>();
	// 所有提单
	private List<Ladingbill> parentLadingbills;
	// 资源的提单，以及提单的剩余量
	private Map<Ladingbill, Double> ladingMap;

	public SelectLaingbillWindow(LadingbillSelect select) {
		this.select = select;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	public Map<Ladingbill, Double> getLadingbills(List<Ladingbill> parentLadingbills,
			Set<Ladingbill> currentLadingbill) {

		Map<Ladingbill, Double> ladingbillMap = new HashMap<>();

		for (Ladingbill parentLadingbill : parentLadingbills) {
			// 根据提单查询出相关的销售提单
			List<Ladingbill> childLadingbills = bLMappingService.findByParentBL(parentLadingbill);
			double weight = parentLadingbill.getWeight();
			for (Ladingbill childLadingbill : childLadingbills) {
				if (currentLadingbill.contains(childLadingbill))
					continue;
				weight -= childLadingbill.getWeight() == null ? 0 : childLadingbill.getWeight();
			}
			ladingbillMap.put(parentLadingbill, weight);
		}
		return ladingbillMap;
	}

	private void dealWeight(Map<Ladingbill, Double> sourceMap) {
		Set<Entry<Ladingbill, Double>> entrys = sourceMap.entrySet();
		for (Entry<Ladingbill, Double> entry : entrys) {
			Ladingbill key = entry.getKey();
			Double value = entry.getValue();
			Double tempValue = ladingMap.get(key);
			if (tempValue == null) {
				tempValue = 0D;
			}
			ladingMap.put(key, tempValue - value);
		}
	}

	private void refreshTable() {
		ladingbillContainer.removeAllItems();
		ladingbillContainer.addAll(parentLadingbills);
	}

	// 初始化数据
	public void initData(Contractresource resource, Map<Ladingbill, Double> sourceMap,
			Set<Ladingbill> currentLadingbill) {
		// 显示买盘资源的总量
		totalWeigth.setValue(resource.getQuantity().toString());
		// 获取买盘资源的所有提单
		parentLadingbills = bLResourceMappingService.findBLByResource(resource);
		// 计算买盘提单-原始剩余量
		ladingMap = getLadingbills(parentLadingbills, currentLadingbill);
		// 调整当前剩余量
		dealWeight(sourceMap);

		ladingbillContainer.removeAllItems();
		ladingbillContainer.addAll(parentLadingbills);
	}

	private void initEvent() {
		submit.addClickListener(e -> {
			// 不能为零
			Set<Entry<Ladingbill, Double>> entrys = tempMap.entrySet();
			for (Entry<Ladingbill, Double> entry : entrys) {
				if (entry.getValue() == 0) {
					NotificationUtil.error("Weight can not be zero!");
					return;
				}
			}
			// 回传选择的值
			select.setLading(tempMap);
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

		Label totalWeightLabel = new Label(StringConstants.Resource_Total_Weight);
		totalWeightLayout.addComponent(totalWeightLabel);
		totalWeigth = new Label();
		totalWeightLayout.addComponent(totalWeigth);

		// 资源提单
		Table table = buildTable();
		mainLayout.addComponent(table);

		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);

		setCaption(StringConstants.Select_Ladingbill);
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
		templeTable.setColumnHeader("blRef", StringConstants.BL_NO);
		templeTable.setColumnHeader("issueDate", StringConstants.BL_Date);
		templeTable.setColumnHeader("weight", StringConstants.Load_Qty);
		templeTable.setColumnHeader("remainingWeight", StringConstants.Remaining_Weight);
		templeTable.setColumnHeader("selectWeight", StringConstants.Select_Weight);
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
						tempMap.put(ladingbill, ladingMap.get(ladingbill));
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
				weightValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$",
						"The weight is a Double and has 1-4 decimal places."));
				if (tempMap.containsKey(ladingbill))
					weightValue.setValue(tempMap.get(ladingbill).toString());
				weightValue.setEnabled(tempMap.containsKey(ladingbill));
				weightValue.addValueChangeListener(e -> {
					String val = weightValue.getValue();
					String newstr = weightValue.getValue().trim().replaceAll(",", "");

					if (!val.equals(newstr)) {
						weightValue.setValue(newstr);
						return;
					}
					weightValue.validate();

					Double value = new Double(0);
					if (!weightValue.getValue().equals("")) {
						value = Double.valueOf(weightValue.getValue());
						// 0<=x<=剩余量
						Double rWeight = ladingMap.get(ladingbill);
						if (value > rWeight)
							value = rWeight;
						if (value < 0)
							value = (double) 0;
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

}
