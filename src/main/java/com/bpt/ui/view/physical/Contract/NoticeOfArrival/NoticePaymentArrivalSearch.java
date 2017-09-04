package com.bpt.ui.view.physical.Contract.NoticeOfArrival;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.ArrivalNoticeService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ItemService;
import com.bpt.service.MakePaymentSearchService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.finance.noticeofarrival.NoticeArrivalResponse;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Cost.AddCostWindow;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class NoticePaymentArrivalSearch extends CustomComponent {

	@Autowired
	private ArrivalNoticeService arrivalNoticeService;
	
	@Autowired
	public ContractPaymentService contractPaymentService;

	@Autowired
	public ItemService itemService;
	
	@Autowired
	public ContractEventFileService contractEventFileService;
	
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	private BeanItemContainer<NoticeArrivalResponse> container;
	
	private Button addNoa;
	
	private ErpPagedFilterTable<IndexedContainer> table;
	
	@Autowired
	private ApplicationContext context;

	@PostConstruct
	private void init() {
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
		table = new ErpPagedFilterTable<IndexedContainer>();
		table.setSizeFull();
		table.setFilterBarVisible(true);
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);
		table.setImmediate(true);
		table.setMultiSelect(true);

		table.setRowHeaderMode(RowHeaderMode.INDEX);
		table.setColumnReorderingAllowed(true);
		table.setColumnCollapsingAllowed(true);
		table.setFilterDecorator(new PaymentDecorator());

		container = new BeanItemContainer<>(NoticeArrivalResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("lcRef", StringConstants.LC_Reference);
		table.setColumnHeader("resouceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("paymentDueDate", StringConstants.PAYMENT_DUE_DATE);
		table.setColumnHeader("paymentStatus", StringConstants.PAYMENT_STATUS);
		table.setColumnHeader("notice", StringConstants.NOTICEBY);
		table.setColumnHeader("noticeDate", StringConstants.NOTICEDATE);
		table.setColumnHeader("createDate", StringConstants.Creat_Date);
		table.setColumnHeader("operatorId", StringConstants.Requestor);
		table.setColumnHeader("action", StringConstants.ACTION);

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			
		table.addGeneratedColumn("paymentDueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				NoticeArrivalResponse item = (NoticeArrivalResponse) itemId;
				if (item.getPaymentDueDate() != null) {
					return new Label(sdf.format(item.getPaymentDueDate()));
				} else {
					return new Label("");
				}
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				NoticeArrivalResponse item = (NoticeArrivalResponse) itemId;
				HorizontalLayout horLayout = new HorizontalLayout();
				
				if (item.getNotice() != null) {
					Button viewBtn = new Button("View Payment");
					viewBtn.addStyleName("link erp-txt-blue");
					viewBtn.addClickListener(e->{
						ArrivalNotice arrivalNotice = arrivalNoticeService.findById(item.getId());
						UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
						ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(arrivalNotice.getContractId());
						view.setSelectedTab(view.getContractPaymentView());
					});
					horLayout.addComponent(viewBtn);
				} 
				else {
					Button noticeBtn = new Button("Notice");
					noticeBtn.addStyleName("link erp-txt-blue");
					
					noticeBtn.addClickListener(e->{
						ArrivalNotice arrivalNotice = arrivalNoticeService.findById(item.getId());
						
						ContractPayment contractPayment = new ContractPayment();
						contractPayment.setPaymentRef(contractPaymentService.findPaymentRef());
						contractPayment.setContractId(arrivalNotice.getContractId().getId());
						contractPayment.setCounterparty(arrivalNotice.getContractId().getCounterpartyId());
						contractPayment.setRequester(getCurrentUser() );
						contractPayment.setCreateTime(new Date());
						contractPayment.setCreateBy(getCurrentUser());
						contractPayment.setUpdateTime(new Date());
						contractPayment.setUpdateBy(getCurrentUser());
						contractPayment.setPaymentDueDate(arrivalNotice.getPaymentDueDate());
						contractPayment.setContractId(arrivalNotice.getContractId().getId());
						
						// payment的状态
						Item statusItem = itemService.findById(ItemConstants.ITEM_PAYMENT_DRAFT);
						contractPayment.setPaymentStatus(statusItem);
						contractPayment.setLc(arrivalNotice.getLcId());

						Item it = itemService.findById(ItemConstants.ITEM_COST_AP);
						contractPayment.setPayRole(it);

						contractPayment = contractPaymentService.save(contractPayment);
						
						arrivalNotice.setNotice(getCurrentUser());
						arrivalNotice.setNoticeDate(new Date());
						arrivalNotice.setPayment(contractPayment);
						arrivalNoticeService.save(arrivalNotice);
						
						if(arrivalNotice.getEventId()!=null){
							ContractShipmentEvent event = contractShipmentEventService.findById(arrivalNotice.getEventId());
							
							// 查询并转换附件的类型
							Set<ContractEventFile> list = contractEventFileService.findByContractShipmentEvent(event);
							for(ContractEventFile contractEventFile:list){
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
					horLayout.addComponent(noticeBtn);
				}
				return horLayout;
			}
		});

		table.addGeneratedColumn("createDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				NoticeArrivalResponse item = (NoticeArrivalResponse) itemId;
				if (item.getCreateDate() != null) {
					return new Label(sdf.format(item.getCreateDate()));
				} else {
					return new Label("");
				}
			}
		});
		
		table.addGeneratedColumn("noticeDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				NoticeArrivalResponse item = (NoticeArrivalResponse) itemId;
				if (item.getNoticeDate() != null) {
					return new Label(sdf.format(item.getNoticeDate()));
				} else {
					return new Label("");
				}
			}
		});
		
		table.setVisibleColumns("contractRef", "lcRef","resouceRef","paymentDueDate", "paymentStatus", 
				"notice", "noticeDate", "operatorId", "createDate","action");

		return table;
	}

	// 更新数据
	public void updateData() {
		container.removeAllItems();
		container.addAll(arrivalNoticeService.findAllResponse());
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
}
