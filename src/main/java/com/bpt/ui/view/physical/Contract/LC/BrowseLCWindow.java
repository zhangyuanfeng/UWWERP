package com.bpt.ui.view.physical.Contract.LC;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.service.LetterofcreditHistoryService;
import com.constant.StringConstants;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.VerticalLayout;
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

		List<LetterofcreditHist> letterofcreditHists = lcHistoryService.findByLcIdOrderById(lc.getId());
		if (letterofcreditHists.size() == 0) {
			build(current, current, true, false, false, StringConstants.CURRENT);
			return;
		} else {
			build(current, current, false, false, false, StringConstants.CURRENT);
		}

		letterofcreditHists.add(current);
		Collections.reverse(letterofcreditHists);
		for (int i = 0; i < letterofcreditHists.size() - 1; i++) {
			LetterofcreditHist before = letterofcreditHists.get(i + 1);
			LetterofcreditHist after = letterofcreditHists.get(i);
			build(before, after, false, true, true, before.getAmendNo() + "[" + before.getVersion() + "]");
		}

		LetterofcreditHist original = letterofcreditHists.get(letterofcreditHists.size() - 1);
		build(original, original, true, false, false, StringConstants.ORIGINAL);
	}

	private void build(LetterofcreditHist before, LetterofcreditHist after, boolean isVisible, boolean isVisibleStatus,
			boolean isVisibleAmendMemo, String caption) {
		LCCardWraper lcCardWraper = context.getBean(LCCardWraper.class);
		lcCardWraper.initData(before, after, isVisible, isVisibleStatus, isVisibleAmendMemo);
		tabSheet.addTab(lcCardWraper).setCaption(caption);
	}
}
