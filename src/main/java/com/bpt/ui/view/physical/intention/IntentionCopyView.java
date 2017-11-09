package com.bpt.ui.view.physical.intention;

import java.util.Date;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.view.physical.intention.queryrespond.OfferResponse;
import com.bpt.util.NotificationUtil;
import com.constant.ContractStatusEnum;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class IntentionCopyView extends Window {
	
	private OfferResponse offerRespond;

	private ContractService contractService;
	private ContractresourceService contractresourceService;
	
	private TextField intentionRefField;
	private DateField resourceMonthDateField;
	
	private ConfirmButton submit;
	private Button cancel;
	
	public IntentionCopyView(@Autowired ApplicationContext context) {
		super();
		
		contractService = context.getBean(ContractService.class);
		contractresourceService = context.getBean(ContractresourceService.class);
		
		initUI();
		initEvent();
	}
	
	private void initUI() {
		center();
		setCaption("Edit Market Element Value");
		
		Label intentionRefLabel = new Label(StringConstants.OFFER_REF);
		intentionRefField = new TextField();
		intentionRefField.setEnabled(false);
		
		Label resourceMonthDateLabel = new Label(StringConstants.Resource_Month);
		resourceMonthDateField = new DateField();
		resourceMonthDateField.setResolution(Resolution.MONTH);
		resourceMonthDateField.setRequired(true);
		resourceMonthDateField.setRequiredError(StringConstants.Resource_Month + " can not be null.");
		resourceMonthDateField.setValue(new Date());
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setHeight("170px");
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 2);
		mainLayout.addComponent(gridLayout);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		gridLayout.addComponent(intentionRefLabel, 0, 0);
		gridLayout.addComponent(intentionRefField, 1, 0);
		gridLayout.addComponent(resourceMonthDateLabel, 0, 1);
		gridLayout.addComponent(resourceMonthDateField, 1, 1);
		
		HorizontalLayout operationLayout = new HorizontalLayout();
		mainLayout.addComponent(operationLayout);
		operationLayout.addStyleName("erp-pb-20");
		mainLayout.setComponentAlignment(operationLayout, Alignment.MIDDLE_CENTER);
		
		submit = new ConfirmButton(StringConstants.SUBMIT, StringConstants.CONFIRM_COPY);
		operationLayout.addComponent(submit);
		submit.addStyleName("erp-btn erp-secondary erp-mr-5");
		
		cancel = new Button(StringConstants.CANCEL);
		operationLayout.addComponent(cancel);
		cancel.addStyleName("erp-btn erp-primary");
		
		setContent(mainLayout);
		setModal(true);
	}

	private void initEvent() {
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (resourceMonthDateField.getValue() == null) {
				NotificationUtil.error(StringConstants.Resource_Month + " can not be null.");
				submit.setEnabled(true);
				return;
			}
			
			copyOffer(offerRespond);
			
			commitAfter();
		});
		
		cancel.addClickListener(e -> {
			commitAfter();
		});
	}
	
	private void copyOffer(OfferResponse respondOffer) {
		Contract contract = contractService.findById(respondOffer.getContractId());

		/* 创建新草稿意向 */
		Contract newContract = new Contract();

		// 复制contract
		BeanUtils.copyProperties(contract, newContract, "id");
		
		Date rsMonth = resourceMonthDateField.getValue();
		newContract.setContractId(contractService.findOfferSequeue(contract.getRoleId(), rsMonth));
//		newContract.setContractId(contractService.findContractSequeue(contract.getRoleId()));
		newContract.setStatusId(ContractStatusEnum.getInstance().Offer_Draft.getStatus());
		newContract.setOfferDate(new Date());
		newContract.setOperationUserId(getCurrentUser());
		newContract.setCreateBy(getCurrentUser());
		newContract.setCreateTime(new Date());

		newContract = contractService.save(newContract);

		// 复制resource
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		if (!ObjectUtils.isEmpty(resourceList)) {
			for (Contractresource resource : resourceList) {
				Contractresource contractResource = new Contractresource();

				BeanUtils.copyProperties(resource, contractResource, "id");

				contractResource.setContract(newContract);
				contractResource
						.setResourceRef(contractresourceService.findResourceRef(newContract, resource.getCommodity()));

				contractresourceService.save(contractResource);
			}
		}
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
	public void initData(OfferResponse offerRespond) {
		this.offerRespond = offerRespond;
		
		intentionRefField.setValue(offerRespond.getContractRef());
	}
	
	private void commitAfter() {
		close();
		
		IntentionView view = (IntentionView) UI.getCurrent().getNavigator().getCurrentView();
		
		ContractStatus contractStatus = ContractStatusEnum.getInstance().Offer_Draft.getStatus();
		view.searchOfferDraft(contractStatus);
	}
}
