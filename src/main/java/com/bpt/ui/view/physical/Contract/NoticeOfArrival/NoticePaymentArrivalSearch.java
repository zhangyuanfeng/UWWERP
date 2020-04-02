package com.bpt.ui.view.physical.Contract.NoticeOfArrival;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.ArrivalNoticeService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.finance.noticeofarrival.NoticeArrivalRequest;
import com.bpt.ui.view.finance.noticeofarrival.NoticeArrivalResponse;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.Table.RowHeaderMode;
import com.vaadin.v7.ui.HorizontalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class NoticePaymentArrivalSearch extends CustomComponent {

	@Autowired
	private ArrivalNoticeService arrivalNoticeService;

	private BeanItemContainer<NoticeArrivalResponse> container;

	private Button addNoa;

	private ErpPagedFilterTable<IndexedContainer> table;

	@Autowired
	public ContractPaymentService contractPaymentService;

	@Autowired
	public ItemService itemService;

	@Autowired
	public ContractEventFileService contractEventFileService;

	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ApplicationContext context;
	
	private NoticeArrivalRequest request = new NoticeArrivalRequest();

	private MainMenu mainMenu;
	
	@PostConstruct
	private void init() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		initUI();
	}
	
	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 表格
		table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);

	}

	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = context.getBean(ErpPagedFilterTable.class, "1aa0eecc-8970-11e7-8868-005056be5fdf");
		table.setSizeFull();
		table.setFilterBarVisible(true);
		table.setFilterDecorator(new PaymentDecorator());

		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("resourceRef","profitCenter","commodityGroup", "lcReference");
		table.setFilterGenerator(erpFilterGenerator);

		container = new BeanItemContainer<>(NoticeArrivalResponse.class);
		table.setContainerDataSource(container);

		// 控制标题

		table.setColumnHeader("resourceRef", StringConstants.CONTRACT_RESOURCE_REF);
		table.setColumnHeader("profitCenter", StringConstants.ProfitCenter);
		table.setColumnHeader("commodityGroup", StringConstants.COMMODITY_GROUP);
		table.setColumnHeader("lcReference", StringConstants.LC_Reference);
		table.setColumnHeader("paymentDueDate", StringConstants.PAYMENT_DUE_DATE);
		table.setColumnHeader("vesselName", StringConstants.VESSEL_NAME);
		table.setColumnHeader("paymentStatusName", StringConstants.PAYMENT_STATUS);
		table.setColumnHeader("contractOperatorUserName", StringConstants.CONTRACT_OPERATOR);
		table.setColumnHeader("noticeUserName", StringConstants.ACK_ED_BY);
		table.setColumnHeader("noticeDate", StringConstants.ACK_ED_DATE);
		table.setColumnHeader("noticeOperatorUserName", StringConstants.UPLOAD_ED_BY);
		table.setColumnHeader("createDate", StringConstants.CREATE_DATE);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeArrivalResponse item = (NoticeArrivalResponse) itemId;
				HorizontalLayout horLayout = new HorizontalLayout();

				if (item.getNoticeUserName() != null) {
					Button viewBtn = new Button("View Payment");
					viewBtn.addStyleName("link erp-txt-blue");
					viewBtn.addClickListener(e -> {
						ArrivalNotice arrivalNotice = arrivalNoticeService.findById(item.getId());
						UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
						ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(arrivalNotice.getContractId());
						view.setSelectedTab(view.getContractPaymentView());
					});
					horLayout.addComponent(viewBtn);
				} else {
					Button noticeBtn = new Button("Notice");
					noticeBtn.addStyleName("link erp-txt-blue");

					noticeBtn.addClickListener(e -> {
						ArrivalNotice arrivalNotice = arrivalNoticeService.findById(item.getId());

						ContractPayment contractPayment = new ContractPayment();
						contractPayment.setPaymentRef(contractPaymentService.findPaymentRef());
						contractPayment.setContractId(arrivalNotice.getContractId().getId());
						contractPayment.setCounterparty(arrivalNotice.getContractId().getCounterpartyId());
						contractPayment.setRequester(getCurrentUser());
						contractPayment.setCreateTime(new Date());
						contractPayment.setCreateBy(getCurrentUser());
						contractPayment.setUpdateTime(new Date());
						contractPayment.setUpdateBy(getCurrentUser());
						contractPayment.setPaymentDueDate(arrivalNotice.getPaymentDueDate());
						contractPayment.setContractId(arrivalNotice.getContractId().getId());

						// payment的状态

						contractPayment.setPaymentStatus(ItemEnum.getInstance().PAYMENT_STATUS_DRAFT.getItem());
						if(arrivalNotice.getLcId()!=null) {
							contractPayment.setPaymentTerm(ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_LC.getItem());						
							contractPayment.setLc(arrivalNotice.getLcId());
						}else {
							contractPayment.setPaymentTerm(ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_DADP.getItem());		
						}

						Item it = itemService.findById(ItemConstants.ITEM_COST_AP);
						contractPayment.setPayRole(it);

						contractPayment = contractPaymentService.save(contractPayment);

						arrivalNotice.setNotice(getCurrentUser());
						arrivalNotice.setNoticeDate(new Date());
						arrivalNotice.setPayment(contractPayment);
						arrivalNoticeService.save(arrivalNotice);

						if (arrivalNotice.getEventId() != null) {
							ContractShipmentEvent event = contractShipmentEventService
									.findById(arrivalNotice.getEventId());

							// 查询并转换附件的类型
							Set<ContractEventFile> list = contractEventFileService.findByContractShipmentEvent(event);
							for (ContractEventFile contractEventFile : list) {
								contractEventFile.setEventLinkId(contractPayment.getId());
								contractEventFile.setEventLinkType("Payment");
								contractEventFileService.save(contractEventFile);
							}
						}

						UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
						ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(arrivalNotice.getContractId());
						view.setSelectedTab(view.getContractPaymentView());
					});
					
					ConfirmButton cancelBtn = new ConfirmButton("Cancel","Do you confirm to cancel this NoticeArrive?");
					cancelBtn.addStyleName("link erp-txt-blue");
					cancelBtn.addClickListener(e->{
						arrivalNoticeService.delete(item.getId());
						updateData();
					});
					
					horLayout.addComponent(noticeBtn);
					horLayout.addComponent(cancelBtn);
				}
				return horLayout;
			}
		});

		table.setVisibleColumns("resourceRef","profitCenter", "commodityGroup","lcReference","vesselName","paymentDueDate", "paymentStatusName",
				"contractOperatorUserName", "noticeUserName", "noticeDate", "noticeOperatorUserName", "createDate",
				"action");

		return table;
	}

	// 更新数据
	public void updateData() {
		container.removeAllItems();
		//request.setCompanyTeamId(mainMenu.getCompanyTeamId());	
		container.addAll(arrivalNoticeService.findAllResponse(request));
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
