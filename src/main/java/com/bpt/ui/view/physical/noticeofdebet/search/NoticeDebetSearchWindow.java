package com.bpt.ui.view.physical.noticeofdebet.search;

import java.util.List;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.service.CompanyService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.view.physical.noticeofdebet.NoticeDebetView;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class NoticeDebetSearchWindow extends Window {

	private TextField noticeDebetRefValue;
	private TextField resourceRefValue;
	private ComboBox noticeDebetTypeBox;
	private ErpComboBox counterPartyBox;
	private DateField startNoticeDateValue;
	private DateField endNoticeDateValue;
	private BeanItemContainer<Item> typeContainer;
	private BeanItemContainer<Company> companyContainer;
	private Button ensurebtn;

	private NoticeDebetRequest noticeDebetRequest;

	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemService itemService;

	@PostConstruct
	public void init() {
		initUI();
		initEvent();
	}

	public void initUI() {
		setCaption(StringConstants.Search);
		setWidth("750px");
		center();
		setModal(true);

		Panel panel = new Panel();
		setContent(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		GridLayout grid = buildGrid();
		mainLayout.addComponent(grid);

		ensurebtn = new Button(StringConstants.SUBMIT);
		ensurebtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(ensurebtn);
		mainLayout.setComponentAlignment(ensurebtn, Alignment.MIDDLE_CENTER);
	}

	public void initEvent() {
		ensurebtn.addClickListener(e -> {
			if (!StringUtils.isEmpty(noticeDebetRefValue.getValue())) {
				noticeDebetRequest.setDebetNoticeRef(noticeDebetRefValue.getValue());
			} else
				noticeDebetRequest.setDebetNoticeRef(null);
			
			if (!StringUtils.isEmpty(resourceRefValue.getValue())) {
				noticeDebetRequest.setContractResourceRef(resourceRefValue.getValue());
			} else
				noticeDebetRequest.setContractResourceRef(null);
			
			if (noticeDebetTypeBox.getValue() != null) {
				Item item = (Item) noticeDebetTypeBox.getValue();
				noticeDebetRequest.setNoticeTypeId(item.getId());
			} else
				noticeDebetRequest.setNoticeTypeId(null);
			
			if (counterPartyBox.getValue() != null) {
				Company company = (Company) counterPartyBox.getValue();
				noticeDebetRequest.setCounterPartyId(company.getId());
			} else
				noticeDebetRequest.setCounterPartyId(null);

			if (startNoticeDateValue.getValue() != null) {
				noticeDebetRequest.setStartNoticeDate(startNoticeDateValue.getValue());
			} else
				noticeDebetRequest.setStartNoticeDate(null);

			if (endNoticeDateValue.getValue() != null) {
				noticeDebetRequest.setEndNoticeDate(endNoticeDateValue.getValue());
			} else
				noticeDebetRequest.setEndNoticeDate(null);

			sureAfter();
		});
	}

	public void sureAfter() {
		close();
		NoticeDebetView view = (NoticeDebetView) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}

	public GridLayout buildGrid() {
		GridLayout grid = new GridLayout(4, 3);
		grid.setWidth("100%");
		grid.addStyleName("erp-form");
		grid.setSpacing(true);

		// 报盘号
		Label noticeDebetRefLabel = new Label(StringConstants.NOTICE_DEBET_REF);
		noticeDebetRefLabel.addStyleName("erp-form-label");
		grid.addComponent(noticeDebetRefLabel, 0, 0);
		noticeDebetRefValue = new TextField();
		noticeDebetRefValue.addStyleName("erp-form-control");
		grid.addComponent(noticeDebetRefValue, 1, 0);

		// 资源号
		Label resourceRefLabel = new Label(StringConstants.CONTRACT_RESOURCE_REF);
		resourceRefLabel.addStyleName("erp-form-label");
		grid.addComponent(resourceRefLabel, 2, 0);
		resourceRefValue = new TextField();
		resourceRefValue.addStyleName("erp-form-control");
		grid.addComponent(resourceRefValue, 3, 0);

		// 业务员
		Label noticeTypeLabel = new Label(StringConstants.NOTICE_TYPE);
		noticeTypeLabel.addStyleName("erp-form-label");
		grid.addComponent(noticeTypeLabel, 0, 1);
		noticeDebetTypeBox = new ComboBox();
		List<Item> typeList = itemService.findByGroup(ItemConstants.GROUP_DN_TYPE);
		typeContainer = new BeanItemContainer<Item>(Item.class);
		typeContainer.addAll(typeList);
		noticeDebetTypeBox.setContainerDataSource(typeContainer);
		noticeDebetTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		noticeDebetTypeBox.setItemCaptionPropertyId("name");
		noticeDebetTypeBox.addStyleName("erp-form-control");
		grid.addComponent(noticeDebetTypeBox, 1, 1);

		// 报盘客户
		Label counterPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel.addStyleName("erp-form-label");
		grid.addComponent(counterPartyLabel, 2, 1);
		counterPartyBox = new ErpComboBox();
		List<Company> companyList = companyService.findActiveAll();
		companyContainer = new BeanItemContainer<Company>(Company.class);
		companyContainer.addAll(companyList);
		counterPartyBox.setContainerDataSource(companyContainer);
		counterPartyBox.addStyleName("erp-form-control");
		grid.addComponent(counterPartyBox, 3, 1);

		HorizontalLayout dateLayout = new HorizontalLayout();
		dateLayout.setSpacing(true);
		Label offerDateLabel = new Label(StringConstants.NOTICE_DATE);
		offerDateLabel.addStyleName("erp-form-label");
		grid.addComponent(offerDateLabel, 0, 2);
		startNoticeDateValue = new DateField();
		startNoticeDateValue.addStyleName("erp-form-control");
		dateLayout.addComponent(startNoticeDateValue);
		Label toLabel = new Label(" to ");
		toLabel.addStyleName("erp-form-label");
		dateLayout.addComponent(toLabel);
		endNoticeDateValue = new DateField();
		endNoticeDateValue.addStyleName("erp-form-control");
		dateLayout.addComponent(endNoticeDateValue);
		grid.addComponent(dateLayout, 1, 2, 3, 2);

		return grid;
	}

	public void initData(NoticeDebetRequest noticeDebetRequest) {
		this.noticeDebetRequest = noticeDebetRequest;
		if (noticeDebetRequest.getDebetNoticeRef() != null) {
			noticeDebetRefValue.setValue(noticeDebetRequest.getDebetNoticeRef());
		}

		if (noticeDebetRequest.getContractResourceRef() != null) {
			resourceRefValue.setValue(noticeDebetRequest.getContractResourceRef());
		}
		if (noticeDebetRequest.getNoticeTypeId() != null) {
			Item item = itemService.findById(noticeDebetRequest.getNoticeTypeId());
			noticeDebetTypeBox.setValue(item);
		}

		if (noticeDebetRequest.getCounterPartyId() != null) {
			Company company = companyService.findById(noticeDebetRequest.getCounterPartyId());
			counterPartyBox.setValue(company);
		}

		if (noticeDebetRequest.getStartNoticeDate() != null) {
			startNoticeDateValue.setValue(noticeDebetRequest.getStartNoticeDate());
		}
		if (noticeDebetRequest.getEndNoticeDate() != null) {
			endNoticeDateValue.setValue(noticeDebetRequest.getEndNoticeDate());
		}
	}

}
