package com.bpt.ui.view.derivative.teamPorfit.derivativeswap;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.DerivativeSwap;
import com.bpt.service.DerivativeSwapService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.event.MouseEvents.ClickEvent;
import com.vaadin.event.MouseEvents.ClickListener;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class DerivativeSwapWindow extends Window {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private DerivativeSwapService derivativeSwapService;

	private DerivativeSwapRequest request = new DerivativeSwapRequest();
	private BeanItemContainer<DerivativeSwapResponse> container;

	public DerivativeSwapWindow(CompanyTeam team) {
		request.setTeamId(team.getId());
	}

	@PostConstruct
	private void init() {
		initUI();
		refreshData();
	}

	private void refreshData() {
		container.removeAllItems();
		container.addAll(derivativeSwapService.findByDerivativeSwapRequest(request));
	}

	private void initUI() {
		setCaption("Derivative Swap Info");
		setWidth("1000px");
		center();
		setModal(true);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		HorizontalLayout actionLayout = new HorizontalLayout();
		actionLayout.setWidth("100%");
		mainLayout.addComponent(actionLayout);

		//
		Button addBtn = new Button("Add");
		addBtn.addStyleName("erp-btn erp-primary erp-pull-right erp-mr-5");
		actionLayout.addComponent(addBtn);
		addBtn.addClickListener((e) -> {
			AddDerivativeSwapWindow window = context.getBean(AddDerivativeSwapWindow.class);
			DerivativeSwap derivativeSwap = new DerivativeSwap();
			derivativeSwap.setTeamId(request.getTeamId());
			window.initData(derivativeSwap);
			UI.getCurrent().addWindow(window);
			window.addCloseListener(new CloseListener() {
				@Override
				public void windowClose(CloseEvent e) {
					refreshData();
				}
			});
		});

		//
		ErpPagedFilterTable swapPosTable = context.getBean(ErpPagedFilterTable.class,
				"c4070686-5e4a-11e8-aa2c-005056be5fdf");
		swapPosTable.setWidth("100%");
		swapPosTable.setFilterBarVisible(true);
		swapPosTable.setPageLength(10);
		mainLayout.addComponent(swapPosTable);
		mainLayout.addComponent(swapPosTable.createControls(new PagedFilterControlConfig()));

		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("swapType", "swapContract", "strategic");
		swapPosTable.setFilterGenerator(erpFilterGenerator);

		container = new BeanItemContainer<>(DerivativeSwapResponse.class);
		swapPosTable.setContainerDataSource(container);

		swapPosTable.setColumnHeader("teamName", StringConstants.TEAM);
		swapPosTable.setColumnHeader("swapType", StringConstants.SWAP_TYPE);
		swapPosTable.setColumnHeader("swapContract", StringConstants.SWAP_CONTRACT);
		swapPosTable.setColumnHeader("strategic", StringConstants.STRATEGIC);
		swapPosTable.setColumnHeader("openDate", StringConstants.OPEN_DATE);
		swapPosTable.setColumnHeader("closeDate", StringConstants.CLOSE_DATE);
		swapPosTable.setColumnHeader("openBroker", StringConstants.OPEN_BROKER);
		swapPosTable.setColumnHeader("closeBroker", StringConstants.CLOSE_BROKER);
		swapPosTable.setColumnHeader("openTradecode", StringConstants.OPEN_TRADECODE);
		swapPosTable.setColumnHeader("closeTradecode", StringConstants.CLOSE_TRADECODE);
		swapPosTable.setColumnHeader("openPrice", StringConstants.OPEN_PRICE);
		swapPosTable.setColumnHeader("closePrice", StringConstants.CLOSE_PRICE);
		swapPosTable.setColumnHeader("openQty", StringConstants.OPEN_QTY);
		swapPosTable.setColumnHeader("closeQty", StringConstants.CLOSE_QTY);
		swapPosTable.setColumnHeader("openCommisson", StringConstants.OPEN_COMMISSON);
		swapPosTable.setColumnHeader("closeCommisson", StringConstants.CLOSE_COMMISSON);
		swapPosTable.setColumnHeader("clearFee", StringConstants.CLEAR_FEE);
		swapPosTable.setColumnHeader("currentPrice", StringConstants.CURRENT_PRICE);
		swapPosTable.setColumnHeader("marketAmount", StringConstants.MARKET_AMOUNT);
		swapPosTable.setColumnHeader("profit", StringConstants.PROFIT);
		swapPosTable.setColumnHeader("size", StringConstants.SIZE);
		swapPosTable.setColumnHeader("action", StringConstants.ACTION);

		swapPosTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				DerivativeSwapResponse response = (DerivativeSwapResponse) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button editBtn = new Button("Edit");
				editBtn.addStyleName("erp-txt-blue link");
				btnLayout.addComponent(editBtn);
				editBtn.addClickListener((e) -> {
					DerivativeSwap derivativeSwap = derivativeSwapService.findById(response.getId());
					AddDerivativeSwapWindow window = context.getBean(AddDerivativeSwapWindow.class);
					window.initData(derivativeSwap);
					UI.getCurrent().addWindow(window);
					window.addCloseListener(new CloseListener() {
						@Override
						public void windowClose(CloseEvent e) {
							swapPosTable.refreshRowCache();
						}
					});
				});

				ConfirmButton deleteBtn = new ConfirmButton("Delete");
				deleteBtn.addStyleName("erp-txt-blue link");
				btnLayout.addComponent(deleteBtn);
				deleteBtn.addClickListener((e) -> {
					derivativeSwapService.deleteById(response.getId());
					NotificationUtil.success("Delete the Derivative Swap success!");
					refreshData();
				});
				return btnLayout;
			}
		});

		swapPosTable.setVisibleColumns("teamName", "swapType", "swapContract", "strategic", "openDate", "closeDate",
				"openBroker", "closeBroker", "openTradecode", "closeTradecode", "openPrice", "closePrice", "openQty",
				"closeQty", "openCommisson", "closeCommisson", "clearFee", "currentPrice", "size", "marketAmount",
				"profit", "action");
	}
}
