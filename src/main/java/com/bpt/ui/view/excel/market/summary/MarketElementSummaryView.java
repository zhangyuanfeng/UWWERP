package com.bpt.ui.view.excel.market.summary;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.Item;
import com.bpt.entity.PriceIndex;
import com.bpt.service.PriceIndexSearch;
import com.bpt.service.PriceIndexService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.Calendar;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;
//import com.vaadin.v7.ui.components.calendar.event.BasicEvent;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.components.calendar.CalendarComponentEvents.DateClickEvent;
import com.vaadin.v7.ui.components.calendar.CalendarComponentEvents.WeekClick;
import com.vaadin.v7.ui.components.calendar.event.BasicEvent;
import com.vaadin.v7.ui.components.calendar.handler.BasicDateClickHandler;
import com.vaadin.v7.ui.components.calendar.handler.BasicWeekClickHandler;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = MarketElementSummaryView.MARKET_ELEMENT__VIEW)
public class MarketElementSummaryView extends CustomComponent implements BaseView {

	public final static String MARKET_ELEMENT__VIEW = "marketElementSummaryView";

	@Autowired
	private PriceIndexService priceIndexService;
	@Autowired
	private PriceIndexSearch priceIndexSearch;

	// 日历
	private Calendar calendar;
	// 指标
	private ComboBox priceIndexValue;
	// 月份
	private DateField monthValue;
	// 查询
	private Button searchBtn;

	private BeanItemContainer<BasicEvent> container;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {
		searchBtn.addClickListener((e) -> {
			if (priceIndexValue.getValue() == null) {
				NotificationUtil.error("Please Select the PriceIndex");
				return;
			}
			PriceIndex priceIndex = (PriceIndex) priceIndexValue.getValue();

			if (monthValue.getValue() == null) {
				NotificationUtil.error("Please Select the Month");
				return;
			}
			Date date = monthValue.getValue();
			initCalendar(date);

			// 根据指标和月份去查询指标的数值
			List<PriceIndexResponse> priceIndexResponses = priceIndexSearch.findPriceIndexAndDate(priceIndex, date);

			container.removeAllItems();
			for (PriceIndexResponse priceIndexResponse : priceIndexResponses) {
				BasicEvent event = new BasicEvent();
				event.setAllDay(true);
				String caption = "";
				switch (priceIndexResponse.getType()) {
				case 0:
					caption = "未设置:";
					event.setStyleName("erp-bg-orange erp-txt-black");
					break;
				case 1:
					caption = "未审批:" + priceIndexResponse.getValue();
					event.setStyleName("erp-bg-blue erp-txt-black");
					break;
				case 2:
					caption = "已审批:" + priceIndexResponse.getValue();
					event.setStyleName("erp-bg-green erp-txt-black");
					break;
				}
				event.setCaption(caption);
				event.setStart(priceIndexResponse.getDate());
				event.setEnd(priceIndexResponse.getDate());
				container.addBean(event);
			}
		});
	}

	private void initCalendar(Date date) {
		if (date == null) {
			date = new Date();
		}
		// 获取java日历用于获取一个月的第一天和最后一天
		java.util.Calendar calendar = java.util.Calendar.getInstance();
		calendar.setTime(date);

		// 获取第一天，可能的值：1
		int firstDay = calendar.getActualMinimum(java.util.Calendar.DATE);
		// 获取最后一天，可能的值：28、30、31
		int lastDay = calendar.getActualMaximum(java.util.Calendar.DATE);

		SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM");
		String str = formater.format(date);
		try {
			SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd");
			// 为Vaadin日历组件设置事件段，当事件端超过7天，会以月份的形式展示，这点又为重要
			this.calendar.setStartDate(parser.parse(str + "-0" + firstDay));
			this.calendar.setEndDate(parser.parse(str + "-" + lastDay));
		} catch (ParseException e1) {
			e1.printStackTrace();
		}
	}

	//
	private HorizontalLayout buildSearch() {
		// 工具条布局
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setSpacing(true);

		// 按照price_index表搜索
		Label elementLabel = new Label("Element:");
		elementLabel.setStyleName("erp-form-label ");
		mainLayout.addComponent(elementLabel);

		Item it = new Item();
		it.setId(ItemConstants.ITEM_Market_Index);
		List<PriceIndex> priceIndexList = priceIndexService.findByComponentType(it);
		BeanItemContainer<PriceIndex> priceIndexContainer = new BeanItemContainer<PriceIndex>(PriceIndex.class);
		priceIndexContainer.addAll(priceIndexList);
		priceIndexValue = new ComboBox();
		priceIndexValue.setRequired(true);
		priceIndexValue.addStyleName("erp-form-control");

		priceIndexValue.setImmediate(true);
		priceIndexValue.setContainerDataSource(priceIndexContainer);
		priceIndexValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceIndexValue.setItemCaptionPropertyId("componentCode");
		mainLayout.addComponent(priceIndexValue);

		// 按照月份搜索
		Label monthLabel = new Label("Month:");
		monthLabel.setStyleName("erp-form-label");
		mainLayout.addComponent(monthLabel);

		monthValue = new DateField();
		monthValue.setValue(new Date());
		monthValue.setResolution(Resolution.MONTH);
		monthValue.setRequired(true);
		monthValue.addStyleName("erp-form-control");
		mainLayout.addComponent(monthValue);

		// Search
		searchBtn = new Button("Search");
		searchBtn.setWidth("120px");
		searchBtn.addStyleName("erp-form-control");
		mainLayout.addComponent(searchBtn);

		return mainLayout;
	}

	private Calendar buildCalendar() {

		calendar = new Calendar();
		calendar.setCaption("Element Calendar");
		calendar.addStyleName("erp-calendar");

		initCalendar(new Date());

		// 使用空实现，屏蔽掉默认的点击周时，展示一周的数据
		calendar.setHandler(new BasicWeekClickHandler() {
			@Override
			public void weekClick(WeekClick event) {

			}
		});
		// 使用空实现，屏蔽掉默认的点击日时，展示一日的数据
		calendar.setHandler(new BasicDateClickHandler() {
			@Override
			public void dateClick(DateClickEvent event) {

			}
		});

		container = new BeanItemContainer<BasicEvent>(BasicEvent.class);
		calendar.setContainerDataSource(container);

		return calendar;
	}

	private void initUI() {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSpacing(true);

		HorizontalLayout searchLayout = buildSearch();
		mainLayout.addComponent(searchLayout);

		Calendar calendar = buildCalendar();

		mainLayout.addComponent(calendar);
		mainLayout.setExpandRatio(calendar, 1.0f);

		setSizeFull();
	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub

	}

	@Override
	public String getPathName() {
		return "Market data Summary ";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return MARKET_ELEMENT__VIEW;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}

}
