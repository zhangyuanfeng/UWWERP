package com.bpt.ui.view.finance.blpool;

import java.util.ArrayList;
import java.util.Date;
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
import com.bpt.entity.User;
import com.bpt.service.BLPoolService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddBLWindow extends Window {

	@Autowired
	private BLPoolService bLPoolService;
	@Autowired
	private ApplicationContext context;

	private List<BLPoolResponse> bLPoolResponses;

	private BLPoolRequest bLPoolRequest = new BLPoolRequest();

	private BeanItemContainer<BLPoolResponse> container;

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

		mainLayout.addComponent(buildSearchLayout());

		ErpPagedFilterTable<IndexedContainer> table = buildBLTable();
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));

		HorizontalLayout actionLayout = new HorizontalLayout();
		
		Button TTBLBtn = buildBtn();
		Button DABLBtn = buildDABtn();
		Button DPBLBtn = buildDPBtn();
		mainLayout.addComponent(actionLayout);
		actionLayout.addComponent(TTBLBtn);
		actionLayout.addComponent(DABLBtn);
		actionLayout.addComponent(DPBLBtn);
		actionLayout.setComponentAlignment(TTBLBtn, Alignment.BOTTOM_CENTER);
		actionLayout.setComponentAlignment(DABLBtn, Alignment.BOTTOM_CENTER);
		actionLayout.setComponentAlignment(DPBLBtn, Alignment.BOTTOM_CENTER);
		
		updateData();
	}

	private HorizontalLayout buildSearchLayout() {
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setSpacing(true);

		Label bLRefLabel = new Label("BL Ref");
		mainLayout.addComponent(bLRefLabel);
		mainLayout.setComponentAlignment(bLRefLabel, Alignment.MIDDLE_CENTER);

		TextField bLRefTextField = new TextField();
		bLRefTextField.setWidth("200px");
		mainLayout.addComponent(bLRefTextField);

		Label resoruceRefLabel = new Label("Resource Ref");
		mainLayout.addComponent(resoruceRefLabel);
		mainLayout.setComponentAlignment(resoruceRefLabel, Alignment.MIDDLE_CENTER);

		TextField resourceTextField = new TextField();
		resourceTextField.setWidth("200px");
		mainLayout.addComponent(resourceTextField);

		Button searchBtn = new Button(StringConstants.Search);
		searchBtn.setWidth("100px");
		searchBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(searchBtn);
		mainLayout.setComponentAlignment(searchBtn, Alignment.MIDDLE_CENTER);
		searchBtn.addClickListener((e) -> {
			bLPoolRequest.setResourceRef(resourceTextField.getValue());
			bLPoolRequest.setbLRef(bLRefTextField.getValue());
			updateData();
		});

		Button clearBtn = new Button(StringConstants.CLEAR);
		clearBtn.setWidth("100px");
		clearBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(clearBtn);
		mainLayout.setComponentAlignment(clearBtn, Alignment.MIDDLE_CENTER);
		clearBtn.addClickListener((e) -> {
			bLRefTextField.clear();
			resourceTextField.clear();
			bLPoolRequest.setResourceRef(null);
			bLPoolRequest.setbLRef(null);
			updateData();
		});

		return mainLayout;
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
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLPoolResponse bLPoolResponse = (BLPoolResponse) itemId;
				CheckBox checkBox = new CheckBox();
				checkBox.setValue(bLPoolResponse.isSelected());
				checkBox.addValueChangeListener((e) -> {
					bLPoolResponse.setSelected(checkBox.getValue());
				});
				return checkBox;
			}
		});

		container = new BeanItemContainer<>(BLPoolResponse.class);
		table.setContainerDataSource(container);

		table.setVisibleColumns("select", "bLRef", "contractRef", "resourceRef", "commodity", "vessel", "issueDate",
				"weight", "loadingPort", "dischargePort");

		return table;

	}

	private Button buildBtn() {
		ConfirmButton submitBtn = new ConfirmButton(StringConstants.BLTT);
		submitBtn.setInfo("Do you want to Insert these bls into the TT BL Pool?");
		submitBtn.setWidth("300px");
		submitBtn.addStyleName("erp-btn erp-primary");
		submitBtn.addClickListener((e) -> {
			
			Item status = ItemEnum.getInstance().BL_READY_FOR_COLLECTION.getItem();
			
			List<BLPool> bLPools = new ArrayList<>();			
			for (BLPoolResponse bLPoolResponse : bLPoolResponses) {
				if (bLPoolResponse.isSelected()) {
					BLPool bLPool = new BLPool();
					Ladingbill ladingbill = new Ladingbill();
					ladingbill.setId(bLPoolResponse.getbLId());
					bLPool.setLadingbill(ladingbill);

					bLPool.setStatus(status);
					bLPool.setCreateDate(new Date());
					bLPool.setOperator(getCurrentUser());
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
	
	private Button buildDABtn() {
		ConfirmButton submitBtn = new ConfirmButton(StringConstants.BLDA);
		submitBtn.setInfo("Do you want to Insert these bls into the DA BL Pool?");
		submitBtn.setWidth("300px");
		submitBtn.addStyleName("erp-btn erp-secondary");
		submitBtn.addClickListener((e) -> {
			
			Item status = ItemEnum.getInstance().BL_DA.getItem();
			
			List<BLPool> bLPools = new ArrayList<>();			
			for (BLPoolResponse bLPoolResponse : bLPoolResponses) {
				if (bLPoolResponse.isSelected()) {
					BLPool bLPool = new BLPool();
					Ladingbill ladingbill = new Ladingbill();
					ladingbill.setId(bLPoolResponse.getbLId());
					bLPool.setLadingbill(ladingbill);

					bLPool.setStatus(status);
					bLPool.setCreateDate(new Date());
					bLPool.setOperator(getCurrentUser());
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

	private Button buildDPBtn() {
		ConfirmButton submitBtn = new ConfirmButton(StringConstants.BLDA);
		submitBtn.setInfo("Do you want to Insert these bls into the DP BL Pool?");
		submitBtn.setWidth("300px");
		submitBtn.addStyleName("erp-btn erp-primary");
		submitBtn.addClickListener((e) -> {
			
			Item status = ItemEnum.getInstance().BL_DP.getItem();
			
			List<BLPool> bLPools = new ArrayList<>();			
			for (BLPoolResponse bLPoolResponse : bLPoolResponses) {
				if (bLPoolResponse.isSelected()) {
					BLPool bLPool = new BLPool();
					Ladingbill ladingbill = new Ladingbill();
					ladingbill.setId(bLPoolResponse.getbLId());
					bLPool.setLadingbill(ladingbill);

					bLPool.setStatus(status);
					bLPool.setCreateDate(new Date());
					bLPool.setOperator(getCurrentUser());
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
	
	// 获取当前用户
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private void updateData() {
		container.removeAllItems();
		bLPoolResponses = bLPoolService.findReadyForCollectionBL(bLPoolRequest);
		container.addAll(bLPoolResponses);
	}
}
