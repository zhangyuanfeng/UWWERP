package com.bpt.ui.view.physical.Contract.LC;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.service.LetterofcreditHistoryService;
import com.constant.StringConstants;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.TabSheet.Tab;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class BrowseLCWindow extends Window {

	private LetterofcreditHistoryService lcHistoryService;
	private ApplicationContext context;
	private TabSheet tabSheet;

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

		tabSheet = new TabSheet();
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);
	}

	public void initBrowseData(Letterofcredit lc) {

		LetterofcreditHist current = new LetterofcreditHist();
		current.paste(lc);
		current.setId(lc.getId());

		List<LetterofcreditHist> letterofcreditHists = lcHistoryService.findByLcIdOrderById(lc.getId());

		if (letterofcreditHists.size() == 0) {
			build(current, current, true, StringConstants.CURRENT);
			return;
		} else {
			build(current, current, false, StringConstants.CURRENT);
		}

		LetterofcreditHist original = letterofcreditHists.get(0);
		build(original, original, true, StringConstants.ORIGINAL);

		//
		letterofcreditHists.add(current);
		for (int i = 0; i < letterofcreditHists.size() - 1; i++) {
			LetterofcreditHist before = letterofcreditHists.get(i);
			LetterofcreditHist after = letterofcreditHists.get(i + 1);
			build(before, after, false, before.getAmendNo());
		}

	}

	private void build(LetterofcreditHist before, LetterofcreditHist after, boolean isVisible, String caption) {
		LCCardWraper lcCardWraper = context.getBean(LCCardWraper.class);
		lcCardWraper.initData(before, after, isVisible);
		tabSheet.addTab(lcCardWraper).setCaption(caption);
	}
}
