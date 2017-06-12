package com.bpt.ui.view.physical.Contract.Payment;

import java.text.SimpleDateFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.MessageBox;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractPaymentView extends CustomComponent implements PaymentRefresh {

	//private ApplicationContext context;

	private Contract contract;

	private Table table;

	private ContractPaymentService contractPaymentService;
	private ItemService itemService;

	private BeanItemContainer<ContractPayment> container;

	private ERPPanel panel;

	private AddContractPaymentWindow addContractPaymentWindow;

	public ContractPaymentView(@Autowired ApplicationContext context) {
		//this.context = context;
		contract = new Contract();
		setCaption("Payment");

		contractPaymentService = context.getBean(ContractPaymentService.class);
		itemService=context.getBean(ItemService.class);
		//
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);

		// 自定义容器
		panel = new ERPPanel();
		panel.setHeader(StringConstants.CONTRACT_REFERENCE);
		mainLayout.addComponent(panel);

		// 表格
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		panel.addBodyContent(table);

		// 按钮
		Button addContract = new Button(StringConstants.New_Payment);
		addContract.addStyleName("erp-btn erp-primary");
		addContract.addClickListener(e -> {
			addContractPaymentWindow = new AddContractPaymentWindow(context, this);
			addContractPaymentWindow.initNewEvent(contract);
			addContractPaymentWindow.setContract(contract);
			addContractPaymentWindow.setWidth("1350px");
			UI.getCurrent().addWindow(addContractPaymentWindow);
		});
		panel.addHeaderComponents(addContract);

		//
		container = new BeanItemContainer<ContractPayment>(ContractPayment.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("paymentRef", StringConstants.Payment_Ref);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("payRole", StringConstants.Payment_Role);
		table.setColumnHeader("paymentDueDate", StringConstants.Payment_Due_Date);
		table.setColumnHeader("paymentDate", StringConstants.Payment_Date);
		table.setColumnHeader("createTime", StringConstants.Creat_Date);
        table.setColumnHeader("requester", StringConstants.Requestor);
		table.setColumnHeader("detail", StringConstants.Detail);
		table.setColumnHeader("Action", StringConstants.ACTION);

		table.addGeneratedColumn("counterParty", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getCounterparty().getCompanyName());

			}
		});

		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getPaymentStatus().getName());

			}
		});

		table.addGeneratedColumn("payRole", new ColumnGenerator() { 

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getPayRole()==null? "": elementData.getPayRole().getName());

			}
		});
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("paymentDueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getPaymentDueDate() == null)
					return new Label();
				return new Label(sdf.format(elementData.getPaymentDueDate()));

			}
		});
		
		table.addGeneratedColumn("paymentDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getPaymentDate() == null)
					return new Label();
				return new Label(sdf.format(elementData.getPaymentDate()));

			}
		});
		
		table.addGeneratedColumn("createTime", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getCreateTime() == null)
					return new Label();
				return new Label(sdf.format(elementData.getCreateTime()));

			}
		});

		table.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getCurrency() == null)
					return new Label("");
				return new Label(elementData.getCurrency().getName());

			}
		});
		
		table.addGeneratedColumn("createTime", new ColumnGenerator() {
            @Override
            public Object generateCell(final Table source, final Object itemId, Object columnId) {
                ContractPayment elementData = (ContractPayment) itemId;
                if (elementData.getCreateTime() == null)
                    return new Label();
                return new Label(sdf.format(elementData.getCreateTime()));
            }
        });

		table.addGeneratedColumn("requester", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if(elementData.getRequester()!=null)
					return new Label(elementData.getRequester().getFirstname() + elementData.getRequester().getLastname());
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();

				if (elementData.getPaymentStatus().getId() == ItemConstants.ITEM_PAYMENT_DRAFT
						|| elementData.getPaymentStatus().getId() == ItemConstants.ITEM_PAYMENT_REJECT) {
					Button editButton = new Button("Edit");
					editButton.addClickListener(e -> {
						addContractPaymentWindow = new AddContractPaymentWindow(context, ContractPaymentView.this);
						addContractPaymentWindow.initEditData(elementData);
						addContractPaymentWindow.setContract(contract);
						addContractPaymentWindow.setWidth("1350px"); 
						UI.getCurrent().addWindow(addContractPaymentWindow);
					});
					editButton.setStyleName("link");
					operationLayout.addComponents(editButton);
				}
				Button browseButton = new Button("Browse");
				operationLayout.addComponent(browseButton);
				browseButton.addClickListener(e -> {
					BrowsePaymentWindow browsePaymentWindow = context.getBean(BrowsePaymentWindow.class);
					browsePaymentWindow.initData(elementData);
					browsePaymentWindow.setWidth("1500px");
					UI.getCurrent().addWindow(browsePaymentWindow);
				});
				browseButton.setStyleName("link");
				if (elementData.getPaymentStatus() != null
						&& elementData.getPaymentStatus().getId() == ItemConstants.ITEM_APPROVED
						&& elementData.getPayRole().getId()==ItemConstants.ITEM_PAYMENT_ROLE_CREDIT) {
					Button cancelButton = new Button("Cancel");
					cancelButton.addClickListener(e -> {
						// Cancel消息提示框
						MessageBox box = new MessageBox();
						box.setBtnConfirmIcon();
						box.setInfo("Do You Want to Cancel this Payment?");
						box.setYesBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								// 保存的提示确认框
								box.close();
								if(elementData.getId()==null){
									NotificationUtil
									.error("PaymentId is null.");
									return;
								}
								ContractPayment payment = contractPaymentService.findById(elementData.getId());
								if(payment==null){
									NotificationUtil
									.error("The Payment is null or not find.");
									return;
								}else{
									Item item = itemService.findById(ItemConstants.ITEM_PAYMENT_CANCEL);
									ContractPayment p = contractPaymentService.findById(elementData.getId());
									p.setPaymentStatus(item);
									contractPaymentService.save(p);
									
									refresh();
								}
							}
						});
						box.setNoBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								box.close();
							}
						});
						UI.getCurrent().addWindow(box);
					});
					cancelButton.setStyleName("link erp-txt-blue");
					operationLayout.addComponents(cancelButton);
				}
				return operationLayout;
			}
		});

		table.setVisibleColumns("paymentRef", "counterParty", "amount", "currency", "status", "payRole",
				"paymentDueDate", "paymentDate", "createTime", "requester", "detail", "Action");
		table.setWidth("100%");

	}

	public void initDate(Contract contract) {
		this.contract = contract;
		panel.setHeader("Contract Reference: " + contract.getContractId());
		container.removeAllItems();
		container.addAll(contractPaymentService.findByContract(contract));
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public AddContractPaymentWindow getAddContractPaymentWindow() {
		return addContractPaymentWindow;
	}

	public void setAddContractPaymentWindow(AddContractPaymentWindow addContractPaymentWindow) {
		this.addContractPaymentWindow = addContractPaymentWindow;
	}

	@Override
	public void refresh() {
		initDate(this.contract);
	}
	
	

}
