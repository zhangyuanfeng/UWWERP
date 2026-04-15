package com.bpt.ui.view.physical.intention;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.User;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractEventFileService;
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
import com.vaadin.ui.FormLayout;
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

	private OfferResponse offerResponse;

	private ContractService contractService;
	private ContractresourceService contractresourceService;

	private Label intentionRefLabel;
	private DateField resourceMonthDateField;

	private ConfirmButton submit;

	
	private CommodityService commodityService;
	
	private ContractEventFileService contractEventFileService;
	
	public IntentionCopyView(@Autowired ApplicationContext context, OfferResponse offerResponse) {
		super();
		this.offerResponse = offerResponse;
		contractService = context.getBean(ContractService.class);
		contractresourceService = context.getBean(ContractresourceService.class);
		commodityService = context.getBean(CommodityService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		initUI();
		initEvent();
		initData();
	}

	private void initUI() {
		center();
		setModal(true);
		setCaption("Offer Copy");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("300px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		FormLayout inputLayout = new FormLayout();
		inputLayout.setWidth("100%");
		mainLayout.addComponent(inputLayout);

		intentionRefLabel = new Label();
		intentionRefLabel.setCaption(StringConstants.OFFER_REF);
		inputLayout.addComponent(intentionRefLabel);

		resourceMonthDateField = new DateField();
		resourceMonthDateField.setCaption(StringConstants.Resource_Month);
		resourceMonthDateField.setResolution(Resolution.MONTH);
		resourceMonthDateField.setRequired(true);
		resourceMonthDateField.setRequiredError(StringConstants.Resource_Month + " can not be null.");
		resourceMonthDateField.setValue(new Date());
		resourceMonthDateField.setVisible(false);
		inputLayout.addComponent(resourceMonthDateField);

		submit = new ConfirmButton(StringConstants.SUBMIT, StringConstants.CONFIRM_COPY);
		submit.addStyleName("erp-btn erp-primary");
		submit.setWidth("100%");
		mainLayout.addComponent(submit);

	}

	private void initEvent() {
		submit.addClickListener(e -> {
			submit.setEnabled(false);

			if (offerResponse.getRoleName().equals("Buy") && resourceMonthDateField.getValue() == null) {
				NotificationUtil.error(StringConstants.Resource_Month + " can not be null.");
				submit.setEnabled(true);
				return;
			}

			copyOffer(offerResponse);

			commitAfter();
		});

	}

	private void copyOffer(OfferResponse respondOffer) {

		Contract contract = contractService.findById(respondOffer.getContractId());

		/* 创建新草稿意向 */
		Contract newContract = new Contract();
		Date newDate = new Date();
		User currentUser = getCurrentUser();
		
		// 复制contract
		BeanUtils.copyProperties(contract, newContract, "id");

		Date rsMonth = resourceMonthDateField.getValue();
		newContract.setContractId(contractService.findOfferSequeueWithProfitCenter(contract.getRoleId(), rsMonth, contract.getProfitCenter()));
		// newContract.setContractId(contractService.findContractSequeue(contract.getRoleId()));
		newContract.setStatusId(ContractStatusEnum.getInstance().Offer_Draft.getStatus());
		newContract.setOfferDate(newDate);
		newContract.setOperationUserId(currentUser);
		newContract.setCreateBy(currentUser);
		newContract.setCreateTime(newDate);

		newContract = contractService.save(newContract);

		// 复制resource
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		if (!ObjectUtils.isEmpty(resourceList)) {
			for (Contractresource resource : resourceList) {
				Contractresource contractResource = new Contractresource();

				BeanUtils.copyProperties(resource, contractResource, "id");

				contractResource.setContract(newContract);
				contractResource.setResourceRef(contractresourceService.findResourceRef(newContract,
						commodityService.findById(resource.getCommodityId())));

				contractresourceService.save(contractResource);
			}
		}

		// 复制附件
		List<ContractEventFile> newContractEventFiles = new ArrayList<>();
		
		
		//获取源Offer的所有附件
		List<ContractEventFile> contractEventFiles = contractEventFileService.findByEventLinkTypeAndEventLinkId("Offer",
				contract.getId());
		for (ContractEventFile contractEventFile : contractEventFiles) {
			ContractEventFile file = new ContractEventFile();
			file.setEventLinkType("Offer");
			file.setEventLinkId(newContract.getId());
			file.setFileDescription(contractEventFile.getFileDescription());
			file.setFileLocation(contractEventFile.getFileLocation());
			file.setFileName(contractEventFile.getFileName());
			file.setUploadTime(newDate);
			file.setUpLoadUser(currentUser);
			file.setAttachmentType(contractEventFile.getAttachmentType());
			
			newContractEventFiles.add(file);
		}
		contractEventFileService.save(newContractEventFiles);
	}



	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private void initData() {
		intentionRefLabel.setValue(offerResponse.getContractRef());

		if (offerResponse.getRoleName().equals("Buy")) {
			resourceMonthDateField.setVisible(true);
		}
	}

	private void commitAfter() {
		close();

		IntentionView view = (IntentionView) UI.getCurrent().getNavigator().getCurrentView();

		ContractStatus contractStatus = ContractStatusEnum.getInstance().Offer_Draft.getStatus();
		view.searchOfferDraft(contractStatus);
	}
}
