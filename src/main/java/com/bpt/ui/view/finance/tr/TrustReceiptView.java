package com.bpt.ui.view.finance.tr;
 
 
import javax.annotation.PostConstruct;
 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
 
import com.bpt.entity.Item;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.finance.tr.search.TrustReceiptSearch;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.event.FieldEvents.TextChangeEvent;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.VerticalLayout;
 
@SuppressWarnings("serial")
@UIScope
@SpringView(name = TrustReceiptView.TRUST_RECEIPT_VIEW)
public class TrustReceiptView extends CustomComponent implements BaseView {
	public final static String TRUST_RECEIPT_VIEW = "trustReceiptView";
<<<<<<< .mine
		
	@Autowired
=======
        
    @Autowired
>>>>>>> .theirs
	private ApplicationContext context;
	
<<<<<<< .mine
	private TrustReceiptSearch activeTRSearch;
	private TrustReceiptSearch settledTRSearch;
	
	@PostConstruct
	private void init() {
		initUI();
		initData();
	}

	//查询数据
	private void initData() {
		activeTRSearch.updateData();
		settledTRSearch.updateData();
	}


	private void initUI() {
		setSizeFull();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 选项卡
		TabSheet tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		// active 
		Item activeTR = new Item();
		activeTR.setId(ItemConstants.ITEM_TR_STATUS_ACTIVE);
		activeTRSearch = context.getBean(TrustReceiptSearch.class, activeTR,TrustReceiptView.this);
		tabSheet.addTab(activeTRSearch, StringConstants.Active);
		
		// settled
		Item settledTR = new Item();
		settledTR.setId(ItemConstants.ITEM_TR_STATUS_SETTLED);
		settledTRSearch = context.getBean(TrustReceiptSearch.class, settledTR,TrustReceiptView.this);
		tabSheet.addTab(settledTRSearch, StringConstants.Settled);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	
	@Override
	public void enter(ViewChangeEvent event) {
		initData();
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
=======
    private TrustReceiptSearch activeTRSearch;
    private TrustReceiptSearch settledTRSearch;
    
    @PostConstruct
    private void init() {
        initUI();
        initData();
    }
 
    //查询数据
    private void initData() {
        activeTRSearch.updateData();
        settledTRSearch.updateData();
    }
 
    private void initUI() {
        setSizeFull();
        
        // 主布局
        VerticalLayout mainLayout = new VerticalLayout();
        mainLayout.setSizeFull();
        mainLayout.setSpacing(true);
 
        // 选项卡
        TabSheet tabSheet = new TabSheet();
        tabSheet.addStyleName("erp-tabs2");
        tabSheet.setSizeFull();
        mainLayout.addComponent(tabSheet);
 
        // active 
        Item activeTR = new Item();
        activeTR.setId(ItemConstants.ITEM_TR_STATUS_ACTIVE);
        activeTRSearch = context.getBean(TrustReceiptSearch.class, activeTR,TrustReceiptView.this);
        tabSheet.addTab(activeTRSearch, StringConstants.Active);
        
        // settled
        Item settledTR = new Item();
        settledTR.setId(ItemConstants.ITEM_TR_STATUS_SETTLED);
        settledTRSearch = context.getBean(TrustReceiptSearch.class, settledTR,TrustReceiptView.this);
        tabSheet.addTab(settledTRSearch, StringConstants.Settled);
 
        setSizeFull();
        setCompositionRoot(mainLayout);
    }
 
    
    @Override
    public void enter(ViewChangeEvent event) {
        initData();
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

>>>>>>> .theirs
}
