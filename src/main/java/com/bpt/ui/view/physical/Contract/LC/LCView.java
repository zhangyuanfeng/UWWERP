package com.bpt.ui.view.physical.Contract.LC;

import java.text.DecimalFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ItemService;
import com.bpt.service.LCService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.LC.lcamend.LCAmendWindow;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = LCView.LC_VIEW)
public class LCView extends CustomComponent implements BaseView, LCRefresh {
	public final static String LC_VIEW = "LCView";

	private ApplicationContext context;

	private LCService lcService;

	private ItemService itemService;

	private Table table;

	private BeanItemContainer<Letterofcredit> container;

	private AddLCWindow addLCWindow;

	private MenuBar status;

	public LCView(@Autowired ApplicationContext context) {
		this.context = context;

		lcService = context.getBean(LCService.class);

		itemService = context.getBean(ItemService.class);

		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		setCompositionRoot(mainLayout);
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 选项
		MenuBar menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);
		// 按钮
		Button newLC = new Button("New L/C");
		barlayout.addComponent(newLC);
		newLC.setIcon(FontAwesome.PLUS);
		newLC.addStyleName("erp-btn erp-primary erp-pull-right");
		newLC.addClickListener(e -> {
			addLCWindow = new AddLCWindow(context, LCView.this);
			// addLCWindow.initNewEvent(contract);
			addLCWindow.setWidth("1200");
			UI.getCurrent().addWindow(addLCWindow);
		});

		// 数据表
		table = new Table();
		mainLayout.addComponent(table);
		// 表格样式
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");

		//
		container = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("lcReference", "L/C Reference");
		table.setColumnHeader("lcShortDesc", "L/C Short Desc.");
		table.setColumnHeader("lcDate", "L/C Date");
		table.setColumnHeader("imported", "Import/Export");
		table.setColumnHeader("status", "Status");
		table.setColumnHeader("issuingBank", "Issuing Bank");
		table.setColumnHeader("lcAmount", "L/C Amount");
		table.setColumnHeader("currency", "L/C Currency");
		table.setColumnHeader("type", "L/C Type");
		table.setColumnHeader("expiryDate", "Expiry Date");
		table.setColumnHeader("action", "Action");

		table.addGeneratedColumn("status", new ColumnGenerator() { // or instead
																	// of
																	// "Action"
																	// you can
																	// add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				return new Label(elementData.getStatus() == null ? null : elementData.getStatus().getName());

			}
		});

		table.addGeneratedColumn("lcAmount", new ColumnGenerator() { // or
																		// instead
																		// of
																		// "Action"
																		// you
																		// can
																		// add
																		// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				DecimalFormat format = new DecimalFormat("#.00");
				String sMoney = format.format(elementData.getLcAmount());
				return new Label(sMoney);

			}
		});

		table.addGeneratedColumn("issuingBank", new ColumnGenerator() { // or
																		// instead
																		// of
																		// "Action"
																		// you
																		// can
																		// add
																		// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				if (elementData.getIssueBank() != null) {
					return new Label(elementData.getIssueBank().getCompanyCode());
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("currency", new ColumnGenerator() { // or
																		// instead
																		// of
																		// "Action"
																		// you
																		// can
																		// add
																		// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				if (elementData.getLcCurrency() != null) {
					return new Label(elementData.getLcCurrency().getName());
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("type", new ColumnGenerator() { // or instead
																	// of
																	// "Action"
																	// you can
																	// add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				if (elementData.getLcType() != null) {
					return new Label(elementData.getLcType().getName());
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;

				HorizontalLayout horLayout = new HorizontalLayout();

				Button BrowseBtn = new Button("Browse");
				horLayout.addComponents(BrowseBtn);
				BrowseBtn.addStyleName("link erp-txt-blue");
				BrowseBtn.addClickListener(e -> {
					BrowseLCWindow browseLCWindow = new BrowseLCWindow(context);
					browseLCWindow.initBrowseData(elementData);
					browseLCWindow.setWidth("1200px");
					UI.getCurrent().addWindow(browseLCWindow);
				});
				if (elementData.getStatus().getId() == ItemConstants.ITEM_LC_DRAFT) {
					Button EditBtn = new Button("Edit");
					horLayout.addComponents(EditBtn);
					EditBtn.addStyleName("link erp-txt-blue");
					EditBtn.addClickListener(e -> {
						addLCWindow = new AddLCWindow(context, LCView.this);
						addLCWindow.initEditLCData(elementData, null);
						addLCWindow.setWidth("1200");
						UI.getCurrent().addWindow(addLCWindow);
					});
				}
				if (elementData.getStatus().getId() == ItemConstants.ITEM_Bank_Issued) {
					Button amendBtn = new Button("Amend");
					amendBtn.addStyleName("link erp-txt-blue");
					horLayout.addComponents(amendBtn);
					if (elementData.getStatus() != null) {
						if (elementData.getStatus().getName().startsWith("Issued"))
							amendBtn.setVisible(true);
						else
							amendBtn.setVisible(false);
					} else
						amendBtn.setVisible(false);
					amendBtn.addClickListener(e -> {
						LCAmendWindow window = new LCAmendWindow(context, LCView.this);
						window.initEditLCData(elementData, null);
						UI.getCurrent().addWindow(window);
					});
				}
				if (elementData.getStatus().getId() == ItemConstants.ITEM_LC_Approved) {
					Button EditBtn = new Button("Request Issue");
					horLayout.addComponents(EditBtn);
					EditBtn.addStyleName("link");
					EditBtn.addClickListener(e -> {
						IssueLCWindow issueLCWindow = new IssueLCWindow(context, LCView.this);
						issueLCWindow.initBrowseData(elementData);
						issueLCWindow.setWidth("1200");
						UI.getCurrent().addWindow(issueLCWindow);
					});
				}
				return horLayout;
			}
		});

		table.setVisibleColumns("lcReference", "lcShortDesc", "lcDate", "imported", "status", "issuingBank", "lcAmount",
				"currency", "type", "expiryDate", "action");
		table.setSizeFull();
		mainLayout.setExpandRatio(table, 1.0f);

		initDate();

	}

	private MenuBar buildMenuBar() {

		status = new MenuBar();
		status.addStyleName("erp-menubar");
		ItemGroup itemGroup = new ItemGroup();
		itemGroup.setId(ItemConstants.GROUP_LC_STATUS);
		List<Item> lcStatusList = itemService.findByItemGroup(itemGroup);
		for (Item lcStatus : lcStatusList) {
			status.addItem(lcStatus.getName(), new SearchCommand(lcStatus)).setCheckable(true);
		}
		return status;

	}

	class SearchCommand implements Command {

		private Item lcStatus;

		public SearchCommand(Item lcStatus) {
			this.lcStatus = lcStatus;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			updateData(lcStatus);
		}

	}

	public void updateData(Item lcStatus) {
		// 将被选中的菜单
		MenuItem selectedItem = null;
		List<MenuItem> items = status.getItems();
		// 遍历菜单，设置默认状态，找出要被选择的菜单
		for (MenuItem item : items) {
			if (item.getText().equals(lcStatus.getName())) {
				selectedItem = item;
			}
			item.setChecked(false);
		}

		selectedItem.setChecked(true);
		container.removeAllItems();

		container.addAll(lcService.findByStatus(lcStatus));
	}

	public void initDate() {
		container.removeAllItems();
		container.addAll(lcService.findAll());
	}

	public AddLCWindow getAddLCWindow() {
		return addLCWindow;
	}

	public void setAddLCWindow(AddLCWindow addLCWindow) {
		this.addLCWindow = addLCWindow;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "LC Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return LC_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

	@Override
	public void refresh(Contract contract) {
		initDate();
	}

}
