package com.bpt.ui.view.physical.Contract.LC;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.entity.User;
import com.bpt.service.LetterofcreditHistoryService;
import com.bpt.service.LetterofcreditHistoryService;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class BrowseLCWindow extends Window {

	private LetterofcreditHistoryService lcHistoryService;
	private LcInfoCard lcInfoCard;
	private ApplicationContext context;
	private BeanItemContainer<LetterofcreditHist> lcAmendHistContainer;

	public BrowseLCWindow(@Autowired ApplicationContext context) {
		super();
		this.context = context;
		lcHistoryService = context.getBean(LetterofcreditHistoryService.class);
		initUI();
	}

	private void initUI() {
		center();
		setModal(true);
		setCaption(StringConstants.Browse);
		setHeight("600px");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSizeFull();
		setContent(mainLayout);

		TabSheet tabSheet = new TabSheet();
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		lcInfoCard = context.getBean(LcInfoCard.class);
		tabSheet.addTab(lcInfoCard).setCaption("Current LC");

		Table table = buildAmendTable();
		tabSheet.addTab(table).setCaption("Amend LC History");
	}

	private Table buildAmendTable() {
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setSizeFull();

		lcAmendHistContainer = new BeanItemContainer<>(LetterofcreditHist.class);
		table.setContainerDataSource(lcAmendHistContainer);

		table.setColumnHeader("version", StringConstants.VERSION);
		table.setColumnHeader("updateUser", StringConstants.Update_User);
		table.setColumnHeader("updateTime", StringConstants.update_time);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("version", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LetterofcreditHist letterofcreditHist = (LetterofcreditHist) itemId;
				return new Label(letterofcreditHist.getVersion().toString());
			}
		});

		table.addGeneratedColumn("updateUser", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LetterofcreditHist letterofcreditHist = (LetterofcreditHist) itemId;
				User user = letterofcreditHist.getUpdateBy();
				if (user == null)
					return null;
				return new Label(user.getLastname() + user.getFirstname());
			}
		});

		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		table.addGeneratedColumn("updateTime", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LetterofcreditHist letterofcreditHist = (LetterofcreditHist) itemId;
				return new Label(format.format(letterofcreditHist.getUpdateTime()));
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LetterofcreditHist letterofcreditHist = (LetterofcreditHist) itemId;
				Button btn = new Button(StringConstants.Browse);
				btn.addStyleName("link erp-txt-blue");
				btn.addClickListener(e -> {
					BrowseAmendLCWindow browseAmendLC = new BrowseAmendLCWindow(context);
					browseAmendLC.initData(letterofcreditHist);
					UI.getCurrent().addWindow(browseAmendLC);
				});
				return btn;
			}
		});

		table.setVisibleColumns("version", "updateUser", "updateTime", "action");
		return table;
	}

	public void initBrowseData(Letterofcredit lc) {
		lcInfoCard.initData(lc);
		List<LetterofcreditHist> letterofcreditHists = lcHistoryService.findBySourceId(lc.getId());
		lcAmendHistContainer.removeAllItems();
		lcAmendHistContainer.addAll(letterofcreditHists);
	}
}
