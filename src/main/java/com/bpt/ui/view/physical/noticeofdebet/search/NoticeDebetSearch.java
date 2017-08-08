package com.bpt.ui.view.physical.noticeofdebet.search;

import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.NoticeDebet;
import com.bpt.service.NoticeDebetSearchService;
import com.bpt.service.NoticeDebetService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.noticeofdebet.AddNoticeDebetWindow;
import com.bpt.ui.view.physical.noticeofdebet.BrowseNoicedebetWindow;
import com.bpt.ui.view.physical.noticeofdebet.NoticeDebetDecorator;
import com.bpt.ui.view.physical.noticeofdebet.NoticeDebetView;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class NoticeDebetSearch extends CustomComponent {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private NoticeDebetSearchService noticeDebetSearchService;

	private NoticeDebetView noticeDebetView;

	@Autowired
	private NoticeDebetService noticeDebetService;

	private Button addDebitNotice;

	private BeanItemContainer<NoticeDebetResponse> container;

	public NoticeDebetSearch(NoticeDebetView noticeDebetView) {
		this.noticeDebetView = noticeDebetView;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {
		addDebitNotice.addClickListener(e -> {
			AddNoticeDebetWindow window = context.getBean(AddNoticeDebetWindow.class);
			UI.getCurrent().addWindow(window);
		});
	}

	public void updateData() {
		List<NoticeDebetResponse> noticeDebetResponses = noticeDebetSearchService.findNoticeDebetBySql();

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
		PagedFilterTable<IndexedContainer> table = buildPagedFilterTable();
		mainLayout.addComponent(table);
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

		return mainLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		PagedFilterTable<IndexedContainer> table = new PagedFilterTable<IndexedContainer>();
		table.setSizeFull();
		table.setFilterBarVisible(true);
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);
		table.setImmediate(true);
		table.setMultiSelect(true);

		table.setRowHeaderMode(RowHeaderMode.INDEX);
		table.setColumnReorderingAllowed(true);
		table.setColumnCollapsingAllowed(true);

		table.setFilterDecorator(new NoticeDebetDecorator());

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("noticeDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				NoticeDebetResponse noticeDebetResponse = (NoticeDebetResponse) itemId;
				if (noticeDebetResponse.getNoticeDate() != null) {
					return new Label(sdf.format(noticeDebetResponse.getNoticeDate()));
				} else {
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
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

				Button deletedBtn = new Button(StringConstants.DELETED);
				deletedBtn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(deletedBtn);
				deletedBtn.addClickListener(e -> {

					MessageBox box = new MessageBox();
					box.setBtnConfirmIcon();
					box.setInfo("Do you want to delete this NoticeDebet?");
					box.setYesBtnEvent(new ClickListener() {
						@Override
						public void buttonClick(ClickEvent event) {
							// 保存的提示确认框
							NoticeDebet noticeDebet = noticeDebetService
									.findById(noticeDebetResponse.getDebetNoticeId());
							noticeDebet.setStatus(ItemEnum.getInstance().NOTICE_DEBET_STATUS_DELETED.getItem());
							noticeDebetService.save(noticeDebet);
							box.close();
							updateData();
						};
					});
					box.setNoBtnEvent(new ClickListener() {
						
						@Override
						public void buttonClick(ClickEvent event) {
							box.close();
						}
					});
					UI.getCurrent().addWindow(box);
				});

				return btnLayout;
			}
		});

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
