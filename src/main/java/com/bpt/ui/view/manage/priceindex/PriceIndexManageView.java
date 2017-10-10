package com.bpt.ui.view.manage.priceindex;

import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.PriceIndex;
import com.bpt.service.PriceIndexService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ManageView;
import com.bpt.ui.view.manage.priceindex.create.AddPriceIndexWindow;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PriceIndexManageView.PRICE_INDEX_MANAGE_VIEW)
public class PriceIndexManageView extends CustomComponent implements BaseView {

	public final static String PRICE_INDEX_MANAGE_VIEW = "PriceIndexManageView";

	private BeanItemContainer<PriceIndex> container;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private PriceIndexService priceIndexService;

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 添加
		Button addBCL = new Button(StringConstants.New_Price_Index);
		addBCL.setIcon(FontAwesome.PLUS);
		addBCL.addStyleName("erp-btn erp-primary erp-pull-right");
		addBCL.addClickListener(e -> {
			AddPriceIndexWindow window = context.getBean(AddPriceIndexWindow.class);
			window.setCaption(StringConstants.New_Price_Index);
			UI.getCurrent().addWindow(window);
		});
		barlayout.addComponent(addBCL);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		Table table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1f);
	}

	private Table buildTable() {
		Table table = new Table();

		container = new BeanItemContainer<PriceIndex>(PriceIndex.class);
		table.setContainerDataSource(container);
		table.setStyleName("erp-table erp-table-striped");
		table.setSelectable(true);

		table.setColumnHeader("id", StringConstants.Id);
		table.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
		table.setColumnHeader("componentCode", StringConstants.COMPONENT_CODE);
		table.setColumnHeader("componentDesc", StringConstants.COMPONENT_DESC);
		table.setColumnHeader("componentType", StringConstants.COMPONENT_TYPE);
		table.setColumnHeader("componentFullName", StringConstants.COMPONENT_FULL_NAME);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("componentName", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				PriceIndex index = (PriceIndex) itemId;
				return new Label(index.getComponentName());
			}
		});
		// 公司
		table.addGeneratedColumn("componentCode", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				PriceIndex index = (PriceIndex) itemId;
				return new Label(index.getComponentCode());
			}
		});
		// 银行
		table.addGeneratedColumn("componentDesc", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				PriceIndex index = (PriceIndex) itemId;
				return new Label(index.getComponentDesc());
			}
		});
		// 账户
		table.addGeneratedColumn("componentType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				PriceIndex index = (PriceIndex) itemId;
				if (index.getComponentType()!=null) {
					return new Label(index.getComponentType().getName());
				} else
					return null;
			}
		});
		table.addGeneratedColumn("componentFullName", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				PriceIndex index = (PriceIndex) itemId;
				return new Label(index.getComponentFullName());
			}
		});

		// 操作
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				PriceIndex index = (PriceIndex) itemId;
				HorizontalLayout horLayout = new HorizontalLayout();
				// 预览
				Button BrowseBtn = new Button(StringConstants.Browse);
				horLayout.addComponent(BrowseBtn);
				BrowseBtn.addStyleName("link erp-txt-blue");
				BrowseBtn.addClickListener(e -> {
					BrowsePriceIndexDetailWindow window = context.getBean(BrowsePriceIndexDetailWindow.class);
					window.initBrowseData(index);
					UI.getCurrent().addWindow(window);
				});
				// 编辑
				Button EditBtn = new Button(StringConstants.EDIT);
				horLayout.addComponents(EditBtn);
				EditBtn.addStyleName("link erp-txt-blue");
				EditBtn.addClickListener(e -> {
					AddPriceIndexWindow window = context.getBean(AddPriceIndexWindow.class);
					window.initEditPriceIndex(index);
					window.setCaption(StringConstants.Edit_Price_Index);
					UI.getCurrent().addWindow(window);
				});

				return horLayout;
			}
		});
		table.setVisibleColumns("componentName", "componentCode", "componentDesc", "componentType", "componentFullName","action");
		container.addAll(priceIndexService.findAll());
		return table;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		init();
	}

	@Override
	public String getPathName() {
		return StringConstants.Price_Index;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.TRAIN;
	}

	@Override
	public String getViewName() {
		return PRICE_INDEX_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ManageView.MANAGE_VIEW;
	}

	public void updateData() {
		container.removeAllItems();
		container.addAll(priceIndexService.findAll());
	}
}
