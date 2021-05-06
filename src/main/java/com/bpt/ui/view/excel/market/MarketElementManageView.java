package com.bpt.ui.view.excel.market;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.MarketElement;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.TSISwap;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.repository.UserMemeberRepository;
import com.bpt.service.MarketElementService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.UserMemeberService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.excel.tsiSwap.TsiSwapEditView;
import com.bpt.ui.view.physical.Contract.Payment.AddContractPaymentWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = MarketElementManageView.MARKET_ELEMENT_MANAGE_VIEW)
public class MarketElementManageView extends CustomComponent implements BaseView {

	public final static String MARKET_ELEMENT_MANAGE_VIEW = "marketElementManageView";

	private BeanItemContainer<MarketElementResponse> container;

	private Button searchBtn;
	private ComboBox priceIndexValue;
	private DateField startDateValue;
	private DateField endDateValue;
	private Label elementLabel;
	private Label dateLabel;
	private Label toLabel;
	private Label averageValue;
	private BeanItemContainer<PriceIndex> priceIndexContainer;

	private Button addMarketElement;
	
	private Button addMSMarketElement;

	@Autowired
	private MarketElementService marketElementService;
	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private UserMemeberService userMemberService;

	private ErpPagedFilterTable<IndexedContainer> table;
	private Boolean isEdit = false;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		// 工具条布局
		CssLayout barlayout = buildBarlayout();
		mainLayout.addComponent(barlayout);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		table = buildTable();
		table.setSizeFull();	
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1.0f);
		contentLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		contentLayout.setExpandRatio(table, 1.0f);

		// 平均值
		HorizontalLayout arevageValueLayout = buildArevageValue();
		contentLayout.addComponent(arevageValueLayout);
		contentLayout.setComponentAlignment(arevageValueLayout, Alignment.MIDDLE_RIGHT);

		mainLayout.addComponent(buildActionLayout());

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private CssLayout buildBarlayout() {
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");

		HorizontalLayout layout = new HorizontalLayout();
		barlayout.addComponent(layout);
		barlayout.setStyleName("erp-primary erp-pull-left");

		// 按照price_index表搜索
		elementLabel = new Label("Element:");
		elementLabel.setStyleName("erp-form-label ");
		layout.addComponent(elementLabel);

		Item it = new Item();
		it.setId(ItemConstants.ITEM_Market_Index);
		List<PriceIndex> priceIndexList = priceComponentService.findByComponentType(it);
		priceIndexContainer = new BeanItemContainer<PriceIndex>(PriceIndex.class);
		priceIndexContainer.addAll(priceIndexList);
		priceIndexValue = new ComboBox();
		priceIndexValue.setRequired(true);
		priceIndexValue.addStyleName("erp-form-control");
		priceIndexValue.setImmediate(true);
		priceIndexValue.setContainerDataSource(priceIndexContainer);
		priceIndexValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceIndexValue.setItemCaptionPropertyId("componentCode");
		layout.addComponent(priceIndexValue);

		// 按照起止时间段搜索
		dateLabel = new Label("Date:");
		dateLabel.setStyleName("erp-form-label");
		layout.addComponent(dateLabel);
		Label startDate = new Label("Start Date:");
		startDate.addStyleName("erp-form-label");
		startDateValue = new DateField();
		startDateValue.setRequired(true);
		startDateValue.addStyleName("erp-form-control");
		startDateValue.setDateFormat("yyyy-MM-dd");
		layout.addComponent(startDateValue);

		toLabel = new Label("--");
		toLabel.setStyleName("erp-form-label ");
		layout.addComponent(toLabel);

		Label endDate = new Label("End Date:");
		endDate.addStyleName("erp-form-label");
		endDateValue = new DateField();
		endDateValue.setRequired(true);
		endDateValue.addStyleName("erp-form-control");
		endDateValue.setDateFormat("yyyy-MM-dd");
		layout.addComponent(endDateValue);

		// Search
		searchBtn = new Button("Search");
		searchBtn.setWidth("120px");
		searchBtn.addStyleName("erp-form-control");
		layout.addComponent(searchBtn);

		addMarketElement = new Button("Add Market Element");
		addMarketElement.setIcon(FontAwesome.PLUS);
		addMarketElement.addStyleName("erp-btn erp-primary erp-pull-right");
		barlayout.addComponent(addMarketElement);

		addMSMarketElement = new Button("Add MS Market Element");
		addMSMarketElement.setIcon(FontAwesome.PLUS);
		addMSMarketElement.addStyleName("erp-btn erp-primary erp-pull-right");
		barlayout.addComponent(addMSMarketElement);
		
		return barlayout;
	}

	private HorizontalLayout buildArevageValue() {
		HorizontalLayout mainLayout = new HorizontalLayout();
		Label caption = new Label("Average Value:");
		mainLayout.addComponent(caption);

		averageValue = new Label();
		averageValue.setWidth("100px");
		mainLayout.addComponent(averageValue);

		return mainLayout;
	}

	private void initEvent() {
		searchBtn.addClickListener(e -> {
			if (priceIndexValue.getValue() == null) {
				NotificationUtil.error("Element can not be null");
				return;
			}
			if (startDateValue.getValue() == null) {
				NotificationUtil.error("Date can not be null");
				return;
			}
			if (endDateValue.getValue() == null) {
				NotificationUtil.error("Date can not be null");
				return;
			}

			PriceIndex priceIndex = null;
			if (priceIndexValue.getValue() != null)
				priceIndex = (PriceIndex) priceIndexValue.getValue();
			// 搜索结果列表
			List<MarketElement> marketList = marketElementService.findListByElementAndPeriod(priceIndex,
					startDateValue.getValue(), endDateValue.getValue());
			updatePriceIndex(marketList);
			// 结果元素平均值
			BigDecimal value = null;
			value = marketElementService.findByElementAndPeriod(priceIndex, startDateValue.getValue(),
					endDateValue.getValue());
			updateValue(value);

		});

		addMarketElement.addClickListener(e -> {
			MarketElementEditView editView = new MarketElementEditView(context);
			editView.initData(new MarketElement());
			editView.setWidth("400px");
			UI.getCurrent().addWindow(editView);
		});
		
		addMSMarketElement.addClickListener(e -> {
			MSMarketElementEditView editView = new MSMarketElementEditView(context);
			editView.setWidth("400px");
			UI.getCurrent().addWindow(editView);
		});
	}

	public void updatePriceIndex(List<MarketElement> marketList) {
		container.removeAllItems();
		container.addAll(buildData(marketList));
	}

	private List<MarketElementResponse> buildData(List<MarketElement> marketList) {
		List<MarketElementResponse> marketElementResponses = new ArrayList<>();
		for (MarketElement marketElement : marketList) {
			MarketElementResponse marketElementResponse = new MarketElementResponse();
			marketElementResponse.setId(marketElement.getId());
			marketElementResponse.setDate(marketElement.getDate());
			if (marketElement.getElement() != null)
				marketElementResponse.setElement(marketElement.getElement().getComponentName());
			if (marketElement.getElement() != null)
				marketElementResponse.setPrecision(marketElement.getElement().getPrecision());
			marketElementResponse.setValue(marketElement.getValue());
			marketElementResponses.add(marketElementResponse);
		}
		return marketElementResponses;
	}

	private void updateValue(BigDecimal value) {
		if (value == null) {
			averageValue.setValue("");
		}else {
			if(((PriceIndex) priceIndexValue.getValue()).getPrecision()!=null)
				value = value.setScale(((PriceIndex) priceIndexValue.getValue()).getPrecision(), BigDecimal.ROUND_HALF_UP);
			else
				value = value.setScale(2 , BigDecimal.ROUND_HALF_UP);
			averageValue.setValue(
					NumberUtils.numberToString(value, false, ((PriceIndex) priceIndexValue.getValue()).getPrecision()));
		}
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildTable() {

		table = context.getBean(ErpPagedFilterTable.class, "61qr5404-b55f-11e7-8868-005056be5fdf");

		container = new BeanItemContainer<>(MarketElementResponse.class);
		table.setContainerDataSource(container);
		// 表格样式
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);

		table.setColumnHeader("id", "ID");
		table.setColumnHeader("date", "Date");
		table.setColumnHeader("element", "Element");
		table.setColumnHeader("value", "Value");
		table.setColumnHeader("action", "Action");

		// 只是Approve Team的成员可以修改
		CompanyTeam elementApproveTeam = new CompanyTeam();

		elementApproveTeam.setId(21);
		UserMemeber approveMember = userMemberService.findByUserAndTeam(getCurrentUser(), elementApproveTeam);

		if (approveMember != null) {
			isEdit = true;
		}

		table.addGeneratedColumn("id", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				MarketElementResponse elementData = (MarketElementResponse) itemId;
				if (elementData.getId() != null) {
					return new Label(elementData.getId().toString());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("date", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				MarketElementResponse elementData = (MarketElementResponse) itemId;
				if (elementData.getDate() != null) {
					return new Label(elementData.getDate().toString());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("element", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				MarketElementResponse elementData = (MarketElementResponse) itemId;
				if (elementData.getElement() != null) {
					return new Label(elementData.getElement());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("value", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				MarketElementResponse elementData = (MarketElementResponse) itemId;
				if (elementData.getValue() != null) {
					return new Label(
							NumberUtils.numberToString(elementData.getValue(), false, elementData.getPrecision()));
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				MarketElementResponse elementData = (MarketElementResponse) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();

				Button editButton = new Button(StringConstants.EDIT);
				operationLayout.addComponents(editButton);

				editButton.setStyleName("link erp-txt-blue");

				editButton.setVisible(isEdit);

				editButton.addClickListener(e -> {
					MarketElementEditView editView = new MarketElementEditView(context);
					editView.initData(marketElementService.findById(elementData.getId()));
					editView.setWidth("400px");
					UI.getCurrent().addWindow(editView);
				});

				return operationLayout;
			}
		});

		table.setVisibleColumns("id", "date", "element", "value", "action");

//		container.addAll(buildData(marketElementService.findAll()));

		return table;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		init();
	}

	@Override
	public String getPathName() {
		return "Market data manage";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return MARKET_ELEMENT_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	/**
	 * 导出按钮
	 * 
	 * @return
	 */
	private HorizontalLayout buildActionLayout() {
		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-mb-15");
		ActionLayout.setWidth("100%");

		Button export = new Button(StringConstants.Export);
		ActionLayout.addComponent(export);
		ActionLayout.setComponentAlignment(export, Alignment.MIDDLE_RIGHT);
		export.addStyleName("erp-btn erp-primary erp-mr-5");

		TableExport tableExport = context.getBean(TableExport.class);
		tableExport.initData("Market Element", table);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Market_Element.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Market Element", table);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Market_Element.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

}
