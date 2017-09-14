package com.bpt.ui.view.finance.blpool;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.BLPool;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.service.BLPoolService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddBLWindow extends Window {

	@Autowired
	private BLPoolService bLPoolService;
	@Autowired
	private ApplicationContext context;

	private List<BLPoolResponse> vos;

	@PostConstruct
	private void initUI() {

		setWidth("1000px");
		center();
		setModal(true);
		setCaption("Add BL Into The BL Pool");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		ErpPagedFilterTable<IndexedContainer> table = buildBLTable();
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));

		Button submitBtn = buildBtn();
		mainLayout.addComponent(submitBtn);
		mainLayout.setComponentAlignment(submitBtn, Alignment.BOTTOM_CENTER);

	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildBLTable() {
		ErpPagedFilterTable<IndexedContainer> table = context.getBean(ErpPagedFilterTable.class,
				"e33cb38a-992e-11e7-8868-005056be5fdf");

		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		table.setPageLength(10);

		table.setColumnHeader("select", StringConstants.Select);
		table.setColumnHeader("bLRef", StringConstants.BL_REF);
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("commodity", StringConstants.COMMODITY);
		table.setColumnHeader("vessel", StringConstants.Vessel);
		table.setColumnHeader("issueDate", StringConstants.ISSUE_DATE);
		table.setColumnHeader("weight", StringConstants.BL_WEIGHT);
		table.setColumnHeader("dischargePort", StringConstants.BL_DISCHARGE_PORT);
		table.setColumnHeader("loadingPort", StringConstants.LOADING_PORT);

		table.addGeneratedColumn("select", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				BLPoolResponse vo = (BLPoolResponse) itemId;
				CheckBox checkBox = new CheckBox();
				checkBox.addValueChangeListener((e) -> {
					vo.setSelected(checkBox.getValue());
				});
				return checkBox;
			}
		});

		vos = bLPoolService.findUsableBL();
		BeanItemContainer<BLPoolResponse> container = new BeanItemContainer<>(BLPoolResponse.class);
		container.addAll(vos);
		table.setContainerDataSource(container);

		table.setVisibleColumns("select", "bLRef", "contractRef", "resourceRef", "commodity", "vessel", "issueDate",
				"weight", "loadingPort", "dischargePort");

		return table;

	}

	private Button buildBtn() {
		ConfirmButton submitBtn = new ConfirmButton(StringConstants.SUBMIT);
		submitBtn.setInfo("Do you want to Insert these bls into the BL Pool?");
		submitBtn.setWidth("300px");
		submitBtn.addStyleName("erp-btn erp-primary");
		submitBtn.addClickListener((e) -> {

			List<BLPool> bLPools = new ArrayList<>();
			Item status = ItemEnum.getInstance().BL_USABLE.getItem();
			for (BLPoolResponse vo : vos) {
				if (vo.isSelected()) {
					BLPool bLPool = new BLPool();
					System.out.println(vo.getbLId());
					Ladingbill ladingbill = new Ladingbill();
					ladingbill.setId(vo.getbLId());
					bLPool.setLadingbill(ladingbill);

					bLPool.setStatus(status);

					bLPools.add(bLPool);
				}
			}
			if (bLPools.size() == 0) {
				NotificationUtil.error("Please select a bl.");
				return;
			}

			bLPoolService.save(bLPools);
			NotificationUtil.success("Insert success!");
			close();
		});
		return submitBtn;
	}
}
