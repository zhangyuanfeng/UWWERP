package com.bpt.ui.view.home;

import java.text.SimpleDateFormat;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Notice;
import com.bpt.entity.User;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractService;
import com.bpt.service.NoticeService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.LC.LCFinanceRefresh;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class MyNoticeView extends CustomComponent implements BaseView, LCFinanceRefresh {

	private static final String HOME_VIEW = "homeView";

	private BeanItemContainer<Notice> container;
	private ErpPagedFilterTable<IndexedContainer> table;

	private User user;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private NoticeService noticeService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractService contractService;

	@PostConstruct
	private void init() {
		setSizeFull();
		setCaption(StringConstants.My_Notice_Task);

		user = getCurrentUser();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 筛选功能的表格布局
		VerticalLayout table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1f);
	}

	private VerticalLayout buildTable() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);

		ErpPagedFilterTable<IndexedContainer> pagedFilterTable = buildPagedFilterTable();
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		return mainLayout;
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = context.getBean(ErpPagedFilterTable.class, "f1dda356-8969-11e7-8868-005056be5fdf");
		table.setSizeFull();
		table.setFilterBarVisible(true);

		table.setFilterDecorator(new PendingApproveDecorator());

		container = new BeanItemContainer<Notice>(Notice.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("id", StringConstants.NOTICE_ID);
		table.setColumnHeader("noticeTypeName", StringConstants.NOTICE_TYPE_NAME);
		table.setColumnHeader("noticeDataRef", StringConstants.NOTICE_DATA_REF);
		table.setColumnHeader("createTime", StringConstants.Create_Time);

		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		table.addGeneratedColumn("createTime", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Notice notice = (Notice) itemId;
				return dateFormat.format(notice.getCreateTime());
			}
		});

		table.addGeneratedColumn("noticeTypeName", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Notice notice = (Notice) itemId;
				return notice.getNoticeType().getName();
			}
		});

		table.addGeneratedColumn("noticeDataRef", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Notice notice = (Notice) itemId;
				Button btn = new Button(notice.getNoticeDataRef());
				btn.addStyleName("link erp-txt-blue");
				btn.addClickListener(new ClickListener() {
					@Override
					public void buttonClick(ClickEvent event) {
						navigateByNotice(notice);
					}
				});

				return btn;
			}
		});

		table.setVisibleColumns("id", "noticeTypeName", "noticeDataRef", "createTime");
		table.setWidth("100%");

		return table;
	}
	
	private void navigateByNotice(Notice notice) {
		//跳转到合同发票
		if(notice.getNoticeType().getId().equals(1)) {
			Integer contractId = contractInvoiceService.getContractIdByInvoiceId(notice.getNoticeDataId());
			if(contractId!=null) {
				UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
				ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
				view.initData(contractService.findById(contractId));
				view.setSelectedTab(view.getContractInvoiceView());				
			}
		}
	}

	@Override
	public void enter(ViewChangeEvent event) {
		refreshPendingList();
	}

	public void refreshPendingList() {
		container.removeAllItems();
		container.addAll(noticeService.findByTargetUserId(user.getId()));
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	@Override
	public String getPathName() {
		return "Home Page";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.HOME;
	}

	@Override
	public String getViewName() {
		return HOME_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}

	@Override
	public void refresh() {
		refreshPendingList();
	}
}
