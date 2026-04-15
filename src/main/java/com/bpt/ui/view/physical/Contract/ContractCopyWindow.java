package com.bpt.ui.view.physical.Contract;

import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.User;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.physical.intention.IntentionView;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.ui.FormLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.ui.DateField;

@Component
@Scope("prototype")
public class ContractCopyWindow extends Window {

	private Label currenctContractRef;
	private DateField dateField;

	private ContractRespond contractRespond;

	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractStatusService contractStatusService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private ResourcePriceQPService resourcePriceQPService;
	@Autowired
	private CommodityService commodityService;
	
	public ContractCopyWindow(ContractRespond contractRespond) {
		this.contractRespond = contractRespond;
	}

	@PostConstruct
	private void init() {
		initUI();
		inidData();
	}

	private void inidData() {
		currenctContractRef.setValue(contractRespond.getContractRef());

		if (contractRespond.getRoleName().equals("Buy")) {
			dateField.setVisible(true);
		}

	}

	private void initUI() {
		center();
		setModal(true);
		setCaption("Contract Copy");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("300px");
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		FormLayout inputLayout = new FormLayout();
		inputLayout.setWidth("100%");
		mainLayout.addComponent(inputLayout);

		currenctContractRef = new Label();
		currenctContractRef.setCaption("Contract Ref");
		inputLayout.addComponent(currenctContractRef);

		dateField = new DateField();
		// 默认不可见
		dateField.setVisible(false);
		dateField.setCaption(StringConstants.Resource_Month);
		dateField.setResolution(Resolution.MONTH);
		// 这里要给上默认值
		dateField.setValue(new Date());
		dateField.setRequired(true);
		dateField.setRequiredError(StringConstants.Resource_Month + " can not be null.");
		inputLayout.addComponent(dateField);

		ConfirmButton submitBtn = new ConfirmButton(StringConstants.SUBMIT, StringConstants.CONFIRM_COPY);
		submitBtn.setWidth("100%");
		submitBtn.setStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submitBtn);
		submitBtn.addClickListener((e) -> {
			// 输入验证
			submitBtn.setEnabled(false);
			if (contractRespond.getRoleName().equals("Buy") && dateField.getValue() == null) {
				NotificationUtil.error(StringConstants.Resource_Month + " can not be null.");
				submitBtn.setEnabled(true);
				return;
			}

			// 复制合同
			copyContract(contractRespond);
			NotificationUtil.success("Cloning success!");
			close();

			// 复制后跳转到意向界面
			UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
			IntentionView view = (IntentionView) UI.getCurrent().getNavigator().getCurrentView();
			ContractStatus contractStatus = contractStatusService
					.findById(ItemConstants.CONTRACT_STATUS_ContractDraft);
			view.searchOfferDraft(contractStatus);
		});

	}

	private void copyContract(ContractRespond contractRespond) {
		Contract contract = contractService.findById(contractRespond.getContractId());

		/* 创建新草稿意向 */
		Contract newContract = new Contract();

		// 合同编号
		Date rsMonth = dateField.getValue();
		newContract.setContractId(contractService.findOfferSequeueWithProfitCenter(contract.getRoleId(), rsMonth,contract.getProfitCenter()));

		newContract.setRoleId(contract.getRoleId());
		newContract.setStatusId(contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractDraft));
		if (contract.getContractTypeId() != null) {
			newContract.setContractTypeId(contract.getContractTypeId());
		}
		newContract.setCostCenter(contract.getCostCenter());
		if (contract.getCounterpartyId() != null) {
			newContract.setCounterpartyId(contract.getCounterpartyId());
		}
		if (contract.getTraderId() != null) {
			newContract.setTraderId(contract.getTraderId());
		}
		if (contract.getOperationUserId() != null) {
			newContract.setOperationUserId(contract.getOperationUserId());
		}
		if (contract.getPaymentTermId() != null) {
			newContract.setPaymentTermId(contract.getPaymentTermId());
		}
		if (contract.getIncorterms() != null) {
			newContract.setIncorterms(contract.getIncorterms());
		}
		if (contract.getShipCounterpartyId() != null) {
			newContract.setShipCounterpartyId(contract.getShipCounterpartyId());
		}
		if (contract.getInvoiceCounterpartyId() != null) {
			newContract.setInvoiceCounterpartyId(contract.getInvoiceCounterpartyId());
		}
		if (contract.getCounterpartyRef() != null) {
			newContract.setCounterpartyRef(contract.getCounterpartyRef());
		}
		if (contract.getBroker() != null) {
			newContract.setBroker(contract.getBroker());
		}
		if (contract.getCurrencyId() != null) {
			newContract.setCurrencyId(contract.getCurrencyId());
		}
		if (contract.getLoadLocation() != null) {
			newContract.setLoadLocation(contract.getLoadLocation());
		}
		if (contract.getUnloadLocation() != null) {
			newContract.setUnloadLocation(contract.getUnloadLocation());
		}
		if (contract.getLoadStartDate() != null) {
			newContract.setLoadStartDate(contract.getLoadStartDate());
		}
		if (contract.getLoadEndDate() != null) {
			newContract.setLoadEndDate(contract.getLoadEndDate());
		}
		if (contract.getLatestUnloadDate() != null) {
			newContract.setLatestUnloadDate(contract.getLatestUnloadDate());
		}

		newContract.setCreateBy(getCurrentUser());
		newContract.setCreateTime(new Date());

		if (contract.getRegardCounterpartyId() != null) {
			newContract.setRegardCounterpartyId(contract.getRegardCounterpartyId());
		}
		if (contract.getPaymentDueDate() != null) {
			newContract.setPaymentDueDate(contract.getPaymentDueDate());
		}
		if (contract.getOfferType() != null) {
			newContract.setOfferType(contract.getOfferType());
		}
		newContract.setOfferDate(new Date());
		newContract.setOfferCounterparty(contract.getOfferCounterparty());
		if (contract.getStrategy() != null) {
			newContract.setStrategy(contract.getStrategy());
		}
		if (contract.getPaymentTermsRemarks() != null) {
			newContract.setPaymentTermsRemarks(contract.getPaymentTermsRemarks());
		}
		if (contract.getCiqDueDate() != null) {
			newContract.setCiqDueDate(contract.getCiqDueDate());
		}
		if (contract.getTurntime() != null) {
			newContract.setTurntime(contract.getTurntime());
		}
		if (contract.getDemurrageRate() != null) {
			newContract.setDemurrageRate(contract.getDemurrageRate());
		}
		if (contract.getAdditionalRemarks() != null) {
			newContract.setAdditionalRemarks(contract.getAdditionalRemarks());
		}
		newContract = contractService.save(newContract);

		// 复制resource
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		if (resourceList.size() > 0) {
			for (Contractresource cr : resourceList) {
				Contractresource contractResource = new Contractresource();
				contractResource.setContract(newContract);
				contractResource.setCommodityId(cr.getCommodityId());
				contractResource
						.setResourceRef(contractresourceService.findResourceRef(newContract, commodityService.findById(cr.getCommodityId())));
				contractResource.setQuantity(cr.getQuantity());
				if (cr.getPriceUint() != null) {
					contractResource.setPriceUint(cr.getPriceUint());
				}
				contractResource.setUint(cr.getUint());
				contractResource.setBalQty(cr.getBalQty());
				contractResource.setTolerancePlus(cr.getTolerancePlus());
				contractResource.setToleranceMinus(cr.getToleranceMinus());
				if (cr.getPriceDetail() != null) {
					contractResource.setPriceDetail(cr.getPriceDetail());
				}
				if (cr.getPriceFormula() != null) {
					contractResource.setPriceFormula(cr.getPriceFormula());
				}
				contractResource.setCurrency(cr.getCurrency());
				if (cr.getProvisionalQPRemarks() != null) {
					contractResource.setProvisionalQPRemarks(cr.getProvisionalQPRemarks());
				}
				if (cr.getFinalQPRemarks() != null) {
					contractResource.setFinalQPRemarks(cr.getFinalQPRemarks());
				}
				if (cr.getMemo() != null) {
					contractResource.setMemo(cr.getMemo());
				}
				if (cr.getLaycanStartDate() != null) {
					contractResource.setLaycanStartDate(cr.getLaycanStartDate());
				}
				if (cr.getLaycanEndDate() != null) {
					contractResource.setLaycanEndDate(cr.getLaycanEndDate());
				}
				if (cr.getLatestShipmentDate() != null) {
					contractResource.setLatestShipmentDate(cr.getLatestShipmentDate());
				}
				if (cr.getLatestArrivalPeriodDate() != null) {
					contractResource.setLatestArrivalPeriodDate(cr.getLatestArrivalPeriodDate());
				}
				if (cr.getLoadPort() != null) {
					contractResource.setLoadPort(cr.getLoadPort());
				}
				if (cr.getDischargingPort() != null) {
					contractResource.setDischargingPort(cr.getDischargingPort());
				}
				if (cr.getIncoterms() != null) {
					contractResource.setIncoterms(cr.getIncoterms());
				}
				if (cr.getLoadDateStart() != null) {
					contractResource.setLoadDateStart(cr.getLoadDateStart());
				}
				if (cr.getLoadDateEnd() != null) {
					contractResource.setLoadDateEnd(cr.getLoadDateEnd());
				}
				if (cr.getUnloadDateEnd() != null) {
					contractResource.setUnloadDateEnd(cr.getUnloadDateEnd());
				}
				if (cr.getIsFloorPrice() != null) {
					contractResource.setIsFloorPrice(cr.getIsFloorPrice());
				}
				if (cr.getFloorPriceDetails() != null) {
					contractResource.setFloorPriceDetails(cr.getFloorPriceDetails());
				}
				if (cr.getSettlement() != null) {
					contractResource.setSettlement(cr.getSettlement());
				}
				if (cr.getFeSettlement() != null) {
					contractResource.setFeSettlement(cr.getFeSettlement());
				}
				if (cr.getChemicalSettlement() != null) {
					contractResource.setChemicalSettlement(cr.getChemicalSettlement());
				}
				if (cr.getTurntime() != null && cr.getTurntime().equals("")) {
					contractResource.setTurntime(cr.getTurntime());
				}
				if (cr.getDemurrageRate() != null) {
					contractResource.setDemurrageRate(cr.getDemurrageRate());
				}
				if (cr.getLatestLcDate() != null) {
					contractResource.setLatestLcDate(cr.getLatestLcDate());
				}
				if (cr.getLatestLcDate() != null) {
					contractResource.setLatestLcDate(cr.getLatestLcDate());
				}
				if (cr.getLatestLcDateDesc() != null) {
					contractResource.setLatestLcDateDesc(cr.getLatestLcDateDesc());
				}
				if (cr.getLatestCiqDate() != null) {
					contractResource.setLatestCiqDate(cr.getLatestCiqDate());
				}
				if (cr.getLatestCiqDateDesc() != null) {
					contractResource.setLatestCiqDateDesc(cr.getLatestCiqDateDesc());
				}
				if (cr.getPreInsurance() != null) {
					contractResource.setPreInsurance(cr.getPreInsurance());
				}

				contractresourceService.save(contractResource);

				// 得到遍历resource的price
				List<ContractResourcePrice> resourcePriceList = contractresourcePriceService
						.findByContractRresource(cr);
				if (resourcePriceList.size() > 0) {
					for (ContractResourcePrice crp : resourcePriceList) {
						ContractResourcePrice contractResourcePrice = new ContractResourcePrice();
						contractResourcePrice.setContractResource(contractResource);
						contractResourcePrice.setPriceType(crp.getPriceType());
						contractResourcePrice.setComponentName(crp.getComponentName());
						contractResourcePrice.setComponentDetail(crp.getComponentDetail());
						contractResourcePrice.setUomType(crp.getUomType());
						contractResourcePrice.setPrecision(crp.getPrecision());

						contractresourcePriceService.save(contractResourcePrice);

						// 得到遍历的price的QP
						List<ResourcePriceQp> resourcePriceQpList = resourcePriceQPService
								.findByContractResourcePrice(crp);
						if (resourcePriceQpList.size() > 0) {
							for (ResourcePriceQp rqp : resourcePriceQpList) {
								ResourcePriceQp resourcePriceQp = new ResourcePriceQp();
								resourcePriceQp.setContractResourcePrice(contractResourcePrice);
								if (rqp.getDayAfter() != null) {
									resourcePriceQp.setDayAfter(rqp.getDayAfter());
								}
								if (rqp.getDayBefore() != null) {
									resourcePriceQp.setDayBefore(rqp.getDayBefore());
								}
								resourcePriceQp.setPriceIndexName(rqp.getPriceIndexName());
								resourcePriceQp.setPeriodTypeId(rqp.getPeriodTypeId());
								resourcePriceQp.setPriceIndexNameId(rqp.getPriceIndexNameId());
								if (rqp.getEndDay() != null) {
									resourcePriceQp.setEndDay(rqp.getEndDay());
								}
								if (rqp.getStartDay() != null) {
									resourcePriceQp.setStartDay(rqp.getStartDay());
								}
								if (rqp.getReferenceEventId() != null) {
									resourcePriceQp.setReferenceEventId(rqp.getReferenceEventId());
								}
								if (rqp.getPrecisionValue() != null) {
									resourcePriceQp.setPrecisionValue(rqp.getPrecisionValue());
								}

								resourcePriceQPService.save(resourcePriceQp);
							}
						}

					}
				}

			}
		}

	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
