package com.bpt.ui.view.physical.intention;

import java.util.Date;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.ContractSummaryItemView;
import com.bpt.util.DateUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.TabSheet.SelectedTabChangeEvent;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = OfferSummaryView.OFFER_SUMMARY_VIEW)
public class OfferSummaryView extends TabSheet implements BaseView {

	public final static String OFFER_SUMMARY_VIEW = "offerSummaryView";

	// 今日买
	private OfferSummaryItemView dayBuyOfferSummaryItemView;
	// 今日卖
	private OfferSummaryItemView daySellOfferSummaryItemView;
	// 今月买
	private OfferSummaryItemView monthBuyOfferSummaryItemView;
	// 今日卖
	private OfferSummaryItemView monthSellOfferSummaryItemView;

	@Autowired
	private ApplicationContext context;

	@PostConstruct
	private void init() {
		setSizeFull();
		addStyleName("erp-tabs2");

		Date today = DateUtil.getToday();
		Date firstDayOfCurrentMonth = DateUtil.getFirstDayOfCurrentMonth();
		Date lastDayOfCurrentMonth = DateUtil.getLastDayOfCurrentMonth();

		dayBuyOfferSummaryItemView = context.getBean(OfferSummaryItemView.class, StringConstants.DAY_BUY,
				ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem(), today, today);
		daySellOfferSummaryItemView = context.getBean(OfferSummaryItemView.class, StringConstants.DAY_SELL,
				ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem(), today, today);
		monthBuyOfferSummaryItemView = context.getBean(OfferSummaryItemView.class, StringConstants.MONTH_BUY,
				ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem(), firstDayOfCurrentMonth, lastDayOfCurrentMonth);
		monthSellOfferSummaryItemView = context.getBean(OfferSummaryItemView.class, StringConstants.MONTH_SELL,
				ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem(), firstDayOfCurrentMonth, lastDayOfCurrentMonth);

		addTab(dayBuyOfferSummaryItemView);
		addTab(daySellOfferSummaryItemView);
		addTab(monthBuyOfferSummaryItemView);
		addTab(monthSellOfferSummaryItemView);

		addSelectedTabChangeListener(new TabSheet.SelectedTabChangeListener() {
			public void selectedTabChange(SelectedTabChangeEvent event) {
				TabSheet tabsheet = event.getTabSheet();
				String caption = tabsheet.getSelectedTab().getCaption();
				refresh(caption);
			}
		});

		refresh(getSelectedTab().getCaption());
	}

	private void refresh(String caption) {
		if (caption.equalsIgnoreCase(StringConstants.DAY_BUY)) {
			dayBuyOfferSummaryItemView.refresh();
		} else if (caption.equalsIgnoreCase(StringConstants.DAY_SELL)) {
			daySellOfferSummaryItemView.refresh();
		} else if (caption.equalsIgnoreCase(StringConstants.MONTH_BUY)) {
			monthBuyOfferSummaryItemView.refresh();
		} else if (caption.equalsIgnoreCase(StringConstants.MONTH_SELL)) {
			monthSellOfferSummaryItemView.refresh();
		}
	}

	@Override
	public String getPathName() {
		return StringConstants.OFFER_SUMMARY;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return OFFER_SUMMARY_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}
}
