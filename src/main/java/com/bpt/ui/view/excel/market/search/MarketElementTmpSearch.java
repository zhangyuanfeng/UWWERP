package com.bpt.ui.view.excel.market.search;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import com.bpt.entity.MarketElementTmp;
import com.bpt.entity.User;
import com.bpt.service.MarketElementTmpSearchService;
import com.bpt.service.MarketElementTmpService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.component.MessageBox;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.Container;
import com.vaadin.v7.data.Item;
import com.vaadin.v7.data.Property.ReadOnlyException;
import com.constant.StringConstants;
import com.vaadin.v7.data.Property.ValueChangeEvent;
import com.vaadin.v7.data.Property.ValueChangeListener;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class MarketElementTmpSearch extends CustomComponent {

	@Autowired
	private MarketElementTmpSearchService marketElementTmpSearchService;
	@Autowired
	private MarketElementTmpService marketElementTmpService;

	@Autowired
	private ApplicationContext context;

	private MarketElementTmpRequest marketElementTmpRequest = new MarketElementTmpRequest();

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;

	private BeanItemContainer<MarketElementTmpResponse> container;

	private CheckBox selectAll;

	public MarketElementTmpRequest getMarketElementTmpRequest() {
		return marketElementTmpRequest;
	}

	public void updateData() {

		selectAll.setValue(false);
		container.removeAllItems();
		container.addAll(
				marketElementTmpSearchService.findMarketElementTmpBySql(marketElementTmpRequest, getCurrentUser()));

	}

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		setCompositionRoot(mainLayout);

		// 选项
		CssLayout operationBar = buildOperationBar();
		mainLayout.addComponent(operationBar);

		// 表格
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
	}

	private CssLayout buildOperationBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		selectAll = new CheckBox();
		mainLayout.addComponent(selectAll);
		selectAll.setCaption("Select All");
		selectAll.addValueChangeListener(new ValueChangeListener() {
			@Override
			public void valueChange(ValueChangeEvent event) {
				Boolean value = selectAll.getValue();
				List<MarketElementTmpResponse> marketElementTmpResponses = container.getItemIds();
				for (MarketElementTmpResponse marketElementTmpResponse : marketElementTmpResponses) {
					marketElementTmpResponse.setIsSeleted(value);
				}
				pagedFilterTable.refreshRowCache();
			}
		});

		ConfirmButton AgreeBtn = new ConfirmButton("Batch Agree", StringConstants.CONFIRM_AGREE);
		mainLayout.addComponent(AgreeBtn);
		AgreeBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		AgreeBtn.addClickListener(e -> {

			handle(true);

		});

		ConfirmButton RejectBtn = new ConfirmButton("Batch Reject", StringConstants.CONFIRM_REJECT);
		mainLayout.addComponent(RejectBtn);
		RejectBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		RejectBtn.addClickListener(e -> {

			handle(false);

		});

		return mainLayout;
	}

	private void handle(boolean isApproved) {
		List<MarketElementTmpResponse> marketElementTmpResponses = container.getItemIds();
		List<MarketElementTmpResponse> results = new ArrayList<>();
		for (MarketElementTmpResponse marketElementTmpResponse : marketElementTmpResponses) {
			if (marketElementTmpResponse.getIsSeleted() == true) {
				MarketElementTmp marketElementTmp = marketElementTmpService
						.findById(marketElementTmpResponse.getElementId());
				if (isApproved) {
					marketElementTmpService.approved(marketElementTmp);
				} else {
					marketElementTmpService.Rejected(marketElementTmp);
				}
				results.add(marketElementTmpResponse);

			}
		}

		if (results.size() == 0) {
			NotificationUtil.show("Please selete a record!");
			return;
		}
		for (MarketElementTmpResponse marketElementTmpResponse : results) {
			container.removeItem(marketElementTmpResponse);
		}
	}

	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"fc6dd640-896a-11e7-8868-005056be5fdf");

		filterTable.setPageLength(10);
		filterTable.setWidth("100%");
		filterTable.setFilterBarVisible(true);
		filterTable.setFilterDecorator(new MarketElementTmpDecorator());

		filterTable.setColumnHeader("isSeleted", StringConstants.IS_SELETED);
		filterTable.setColumnHeader("elementDate", StringConstants.ELEMENT_DATE);
		filterTable.setColumnHeader("componentCode", StringConstants.ELEMENT_CODE);
		filterTable.setColumnHeader("componentName", StringConstants.ELEMENT_NAME);
		filterTable.setColumnHeader("elementValue", StringConstants.ELEMENT_VALUE);
		filterTable.setColumnHeader("action", StringConstants.ACTION);

		filterTable.addGeneratedColumn("isSeleted", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				MarketElementTmpResponse marketElementTmpResponse = (MarketElementTmpResponse) itemId;
				CheckBox checkBox = new CheckBox();
				checkBox.setValue(marketElementTmpResponse.getIsSeleted());
				checkBox.addValueChangeListener((e) -> {
					marketElementTmpResponse.setIsSeleted(checkBox.getValue());
					filterTable.refreshRowCache();
				});

				return checkBox;
			}
		});

		filterTable.addGeneratedColumn("elementValue", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				MarketElementTmpResponse marketElementTmpResponse = (MarketElementTmpResponse) itemId;
				return FormatUtil.formatBigDecimalForNumber(marketElementTmpResponse.getElementValue());
			}
		});

		filterTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				MarketElementTmpResponse marketElementTmpResponse = (MarketElementTmpResponse) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();

				ConfirmButton AgreeBtn = new ConfirmButton("Agree");
				operationLayout.addComponent(AgreeBtn);
				AgreeBtn.addStyleName("link erp-txt-blue");
				AgreeBtn.addClickListener(e -> {

					MarketElementTmp marketElementTmp = marketElementTmpService
							.findById(marketElementTmpResponse.getElementId());
					if (marketElementTmp != null) {
						marketElementTmpService.approved(marketElementTmp);
					}

					container.removeItem(marketElementTmpResponse);

				});

				ConfirmButton RejectBtn = new ConfirmButton("Reject");
				operationLayout.addComponent(RejectBtn);
				RejectBtn.addStyleName("link erp-txt-blue");
				RejectBtn.addClickListener(e -> {

					MarketElementTmp marketElementTmp = marketElementTmpService
							.findById(marketElementTmpResponse.getElementId());
					if (marketElementTmp != null) {
						marketElementTmpService.Rejected(marketElementTmp);
					}

					container.removeItem(marketElementTmpResponse);

				});
				return operationLayout;
			}
		});

		// 查询数据，并显示

		container = new BeanItemContainer<>(MarketElementTmpResponse.class);
		filterTable.setContainerDataSource(container);

		filterTable.setVisibleColumns("isSeleted", "elementDate", "componentCode", "componentName", "elementValue",
				"action");
		filterTable.setFilterFieldVisible("Select", false);
		filterTable.setFilterFieldVisible("Action", false);

		return filterTable;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
