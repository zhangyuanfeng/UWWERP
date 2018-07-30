package com.bpt.ui.view.physical.noticeofdebet.search;

import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.NoticeDebet;
import com.bpt.entity.User;
import com.bpt.service.NoticeDebetSearchService;
import com.bpt.service.NoticeDebetService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.physical.intention.queryrespond.SearchOfferWindow;
import com.bpt.ui.view.physical.noticeofdebet.AddNoticeDebetWindow;
import com.bpt.ui.view.physical.noticeofdebet.BrowseNoicedebetWindow;
import com.bpt.ui.view.physical.noticeofdebet.NoticeDebetDecorator;
import com.bpt.ui.view.physical.noticeofdebet.NoticeDebetView;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class NoticeDebetSearch extends CustomComponent {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private NoticeDebetSearchService noticeDebetSearchService;

	@Autowired
	private NoticeDebetService noticeDebetService;

	private Button searchBtn;
	private Button addDebitNotice;

	private BeanItemContainer<NoticeDebetResponse> container;
	
	private NoticeDebetRequest noticeDebetRequest = new NoticeDebetRequest();
	private MainMenu mainMenu;
	
	public NoticeDebetSearch(NoticeDebetView noticeDebetView) {
	}

	@PostConstruct
	private void init() {
		noticeDebetRequest.setCurrentUserId(getCurrentUser().getId());
		mainMenu = (MainMenu) UI.getCurrent().getData();
		initUI();
		initEvent();
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private void initEvent() {
		addDebitNotice.addClickListener(e -> {
			AddNoticeDebetWindow window = context.getBean(AddNoticeDebetWindow.class);
			UI.getCurrent().addWindow(window);
		});
		
		searchBtn.addClickListener(e -> {
			NoticeDebetSearchWindow window = context.getBean(NoticeDebetSearchWindow.class);
			window.initData(noticeDebetRequest);
			UI.getCurrent().addWindow(window);
		});
	}

	public void updateData() {
		noticeDebetRequest.setCompanyTeamId(mainMenu.getCompanyTeamId());
		List<NoticeDebetResponse> noticeDebetResponses = noticeDebetSearchService.findNoticeDebetBySql(noticeDebetRequest);

		container.removeAllItems();
		container.addAll(noticeDebetResponses);
	}

	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);

		// 表格
		ErpPagedFilterTable<IndexedContainer> table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		addDebitNotice = new Button(StringConstants.Add_Debet_Notice);
		addDebitNotice.setIcon(FontAwesome.PLUS);
		addDebitNotice.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(addDebitNotice);
		
		searchBtn = new Button(StringConstants.Set_Condition);
		searchBtn.setIcon(FontAwesome.SEARCH);
		searchBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(searchBtn);

		return mainLayout;
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> table = context.getBean(ErpPagedFilterTable.class,
				"546c099b-8976-11e7-8868-005056be5fdf");
		table.setSizeFull();
		table.setFilterBarVisible(true);

		table.setFilterDecorator(new NoticeDebetDecorator());

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebetResponse noticeDebetResponse = (NoticeDebetResponse) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button browseBtn = new Button(StringConstants.Browse);
				browseBtn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(browseBtn);
				browseBtn.addClickListener(e -> {
					BrowseNoicedebetWindow window = context.getBean(BrowseNoicedebetWindow.class);
					NoticeDebet noticeDebet = noticeDebetService.findById(noticeDebetResponse.getDebetNoticeId());
					window.initData(noticeDebet);
					UI.getCurrent().addWindow(window);
				});

				ConfirmButton deletedBtn = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				deletedBtn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(deletedBtn);
				deletedBtn.addClickListener(e -> {

					// 保存的提示确认框
					NoticeDebet noticeDebet = noticeDebetService.findById(noticeDebetResponse.getDebetNoticeId());
					noticeDebet.setStatus(ItemEnum.getInstance().NOTICE_DEBET_STATUS_DELETED.getItem());
					noticeDebetService.save(noticeDebet);
					updateData();

				});

				return btnLayout;
			}
		});

		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("debetNoticeRef");
		table.setFilterGenerator(erpFilterGenerator);

		container = new BeanItemContainer<>(NoticeDebetResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("debetNoticeRef", StringConstants.Debet_Notice_Ref);
		table.setColumnHeader("noticeType", StringConstants.Notice_Type);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("creatBy", StringConstants.Creat_By);
		table.setColumnHeader("noticeDate", StringConstants.NOTICE_DATE);
		table.setColumnHeader("action", StringConstants.ACTION);

		// 控制排序和字段
		table.setVisibleColumns("debetNoticeRef", "noticeType", "counterParty", "amount", "creatBy", "noticeDate",
				"action");

		return table;
	}

}
