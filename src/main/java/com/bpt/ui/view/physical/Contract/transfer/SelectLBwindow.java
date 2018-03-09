package com.bpt.ui.view.physical.Contract.transfer;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Ship;
import com.bpt.service.BLPoolService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.util.NumberUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectLBwindow extends Window {

	private AddBLTransferWindow window;
	private Button submit;
	private BeanItemContainer<Ladingbill> LadingbillContainer;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private BLPoolService bLPoolService;
	@Autowired
	private CommodityService commodityService;
	private List<BLTransferMapping> blTransferMappingList;

	private List<Ladingbill> selectLadingBillList = new ArrayList<>();

	public SelectLBwindow(AddBLTransferWindow addBLTransferWindow) {
		window = addBLTransferWindow;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("800px");
		setCaption(StringConstants.Select_LadingBill);

		Panel panel = new Panel();
		setContent(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		// 选择提单的表表
		Table table = buildTable();
		mainLayout.addComponent(table);

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponents(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

	}

	public Table buildTable() {
		Table table = new Table();
		table.setWidth("100%");
		table.setPageLength(5);
		table.addStyleName("erp-table erp-table-striped");

		LadingbillContainer = new BeanItemContainer<Ladingbill>(Ladingbill.class);
		table.setContainerDataSource(LadingbillContainer);

		table.addGeneratedColumn("select", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				CheckBox checkBox = new CheckBox();
				if (check(ladingbill)) {
					// 如果已经添加过
					checkBox.setEnabled(false);
					checkBox.setValue(true);
				} else {
					// 如果没有添加过
					checkBox.addValueChangeListener(e -> {
						if (checkBox.getValue())
							selectLadingBillList.add(ladingbill);
						else
							selectLadingBillList.remove(ladingbill);
					});
				}
				return checkBox;
			}
		});

		table.addGeneratedColumn("commodity", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				Commodity commodity = commodityService.findById(ladingbill.getResource().getCommodityId());
				if (ladingbill.getResource() == null || commodity == null)
					return null;
				else
					return new Label(commodity.getName());
			}
		});

		table.addGeneratedColumn("vessel", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				if (ladingbill.getVessel() == null)
					return null;
				else
					return new Label(ladingbill.getVessel().getName());
			}
		});

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("issueDate", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				if (ladingbill.getIssueDate() == null)
					return null;
				else
					return new Label(sdf.format(ladingbill.getIssueDate()));
			}
		});

		table.addGeneratedColumn("weight", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				if (ladingbill.getWeight() == null)
					return null;
				else
					return new Label(NumberUtils.numberToString(ladingbill.getWeight(), true));
			}
		});

		table.addGeneratedColumn("dischargePort", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				if (ladingbill.getDischargePort() == null)
					return null;
				else
					return new Label(ladingbill.getDischargePort().getName());
			}
		});

		table.addGeneratedColumn("loadingPort", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Ladingbill ladingbill = (Ladingbill) itemId;
				if (ladingbill.getLoadingPort() == null)
					return null;
				else
					return new Label(ladingbill.getLoadingPort().getName());
			}
		});

		table.setColumnHeader("select", "");
		table.setColumnHeader("blRef", StringConstants.LADING_BILL_REF);
		table.setColumnHeader("commodity", StringConstants.COMMODITY);
		table.setColumnHeader("vessel", StringConstants.Vessel);
		table.setColumnHeader("issueDate", StringConstants.ISSUE_DATE);
		table.setColumnHeader("weight", StringConstants.BL_WEIGHT);
		table.setColumnHeader("dischargePort", StringConstants.BL_DISCHARGE_PORT);
		table.setColumnHeader("loadingPort", StringConstants.LOADING_PORT);

		table.setVisibleColumns("select", "blRef", "commodity", "vessel", "issueDate", "weight", "dischargePort",
				"loadingPort");
		return table;

	}

	private void initEvent() {
		submit.addClickListener(e -> {
			window.addLading(selectLadingBillList);
			this.close();
		});
	}

	private void initData() {
		Contract contract = window.getContract();
		blTransferMappingList = window.getBLTransferMapping();

		Item vnEvent = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();

		// 由合同查询出资源
		List<Contractresource> contractResourceList = contractresourceService.findByContract(contract);
		Set<Ladingbill> ladingbillliist = new HashSet<>();
		for (Contractresource contractresource : contractResourceList) {
			// 由资源查询出提单，在blresourcemaping中
			// List<Ladingbill> ladingbillList =
			// blResourceMappingService.findBLByResource(contractresource);
			List<Ladingbill> ladingbillList = bLPoolService.findReceivedBLFromBLPoolByResource(contractresource);

			Ship vessel = null;
			List<ContractShipmentEvent> mvList = contractShipmentEventService
					.findByContractresourceAndEventId(contractresource, vnEvent);
			if (!ObjectUtils.isEmpty(mvList))
				for (ContractShipmentEvent event : mvList) {
					if (vessel == null && event.getVessel() != null) {
						vessel = event.getVessel();
					}
				}

			for (Ladingbill bl : ladingbillList) {
				bl.setResource(contractresource);
				bl.setVessel(vessel);
			}

			ladingbillliist.addAll(ladingbillList);
		}

		LadingbillContainer.addAll(ladingbillliist);
	}

	private boolean check(Ladingbill ladingbill) {
		for (BLTransferMapping blTransferMapping : blTransferMappingList) {
			if (blTransferMapping.getLadingBillId().getId().equals(ladingbill.getId())) {
				return true;
			}
		}
		return false;
	}

}
