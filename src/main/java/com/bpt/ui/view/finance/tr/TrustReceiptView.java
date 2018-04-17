package com.bpt.ui.view.finance.tr;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.finance.tr.search.TrustReceiptSearch;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.event.FieldEvents.TextChangeEvent;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = TrustReceiptView.TRUST_RECEIPT_VIEW)
public class TrustReceiptView extends CustomComponent implements BaseView {
	public final static String TRUST_RECEIPT_VIEW = "trustReceiptView";

	@Autowired
	private ApplicationContext context;

	private TrustReceiptSearch activeTRSearch;
	private TrustReceiptSearch partialTRSearch;
	private TrustReceiptSearch settledTRSearch;
	private TabSheet tabSheet;

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 选项卡
		tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		// active
		Item activeTR = ItemEnum.getInstance().TR_STATUS_ACTIVE.getItem();
		activeTRSearch = context.getBean(TrustReceiptSearch.class, activeTR, TrustReceiptView.this);
		tabSheet.addTab(activeTRSearch, ItemEnum.getInstance().TR_STATUS_ACTIVE.getName());

		//partial settled
		Item partialTR = ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem();
		partialTRSearch = context.getBean(TrustReceiptSearch.class, partialTR, TrustReceiptView.this);
		tabSheet.addTab(partialTRSearch, ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getName());

		
		// settled
		Item settledTR = ItemEnum.getInstance().TR_STATUS_SETTLED.getItem();
		settledTRSearch = context.getBean(TrustReceiptSearch.class, settledTR, TrustReceiptView.this);
		tabSheet.addTab(settledTRSearch, ItemEnum.getInstance().TR_STATUS_SETTLED.getName());

		tabSheet.addSelectedTabChangeListener((e) -> {
			TrustReceiptSearch trustReceiptSearch = (TrustReceiptSearch) tabSheet.getSelectedTab();
			trustReceiptSearch.updateData();
		});

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	@Override
	public void enter(ViewChangeEvent event) {
		TrustReceiptSearch trustReceiptSearch = (TrustReceiptSearch) tabSheet.getSelectedTab();
		trustReceiptSearch.updateData();
	}

	@Override
	public String getPathName() {
		return "Trust Receipt";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return TRUST_RECEIPT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return FinanceView.FINANCE_VIEW;
	}
}
