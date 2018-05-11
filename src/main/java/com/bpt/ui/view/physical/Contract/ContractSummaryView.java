package com.bpt.ui.view.physical.Contract;

import java.util.Date;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.util.DateUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ContractSummaryView.CONTRACT_SUMMARY_VIEW)
public class ContractSummaryView extends TabSheet implements BaseView {

	public final static String CONTRACT_SUMMARY_VIEW = "contractSummaryView";
	// 今日买
	private ContractSummaryItemView dayBuyContractSummaryItemView;
	// 今日卖
	private ContractSummaryItemView daySellContractSummaryItemView;
	// 今月买
	private ContractSummaryItemView monthBuyContractSummaryItemView;
	// 今日卖
	private ContractSummaryItemView monthSellContractSummaryItemView;

	@Autowired
	private ApplicationContext context;

	@PostConstruct
	private void init() {
		setSizeFull();
		addStyleName("erp-tabs2");

		Date today = DateUtil.getToday();
		Date firstDayOfCurrentMonth = DateUtil.getFirstDayOfCurrentMonth();
		Date lastDayOfCurrentMonth = DateUtil.getLastDayOfCurrentMonth();

		dayBuyContractSummaryItemView = context.getBean(ContractSummaryItemView.class, StringConstants.DAY_BUY,
				ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem(), today, today);
		daySellContractSummaryItemView = context.getBean(ContractSummaryItemView.class, StringConstants.DAY_SELL,
				ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem(), today, today);
		monthBuyContractSummaryItemView = context.getBean(ContractSummaryItemView.class, StringConstants.MONTH_BUY,
				ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem(), firstDayOfCurrentMonth, lastDayOfCurrentMonth);
		monthSellContractSummaryItemView = context.getBean(ContractSummaryItemView.class, StringConstants.MONTH_SELL,
				ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem(), firstDayOfCurrentMonth, lastDayOfCurrentMonth);

		addTab(dayBuyContractSummaryItemView);
		addTab(daySellContractSummaryItemView);
		addTab(monthBuyContractSummaryItemView);
		addTab(monthSellContractSummaryItemView);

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
			dayBuyContractSummaryItemView.refresh();
		} else if (caption.equalsIgnoreCase(StringConstants.DAY_SELL)) {
			daySellContractSummaryItemView.refresh();
		} else if (caption.equalsIgnoreCase(StringConstants.MONTH_BUY)) {
			monthBuyContractSummaryItemView.refresh();
		} else if (caption.equalsIgnoreCase(StringConstants.MONTH_SELL)) {
			monthSellContractSummaryItemView.refresh();
		}
	}

	@Override
	public String getPathName() {
		return StringConstants.CONTRACT_SUMMARY;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return CONTRACT_SUMMARY_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}
}
