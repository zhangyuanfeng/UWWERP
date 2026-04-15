package com.bpt.activiti.listener;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractAmend;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractStatus;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractAmendService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.constant.ItemConstants;
import com.constant.ItemEnum;

/**
 * amend合同审批通过的类
 * @author zhangxiuzhi
 *
 */
@SuppressWarnings("serial")
@Component
public class AmendApproveListener implements ExecutionListener {

	@Autowired
	private ContractAmendService contractAmendService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ApplicationConfiguration appConfig ;
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired
	private ContractPaymentService contractPaymentService;
	
	@Override
	public void notify(DelegateExecution execution) throws Exception {
	
		String contractId = (String)execution.getVariable("eventId");
		
		if (contractId!=null){
			Contract contract = contractService.findById(new Integer(contractId));
			ContractAmend contractAmend  = contractAmendService.findLatestAmend(new Integer(contractId));
			if(contractAmend!=null && contract!=null){
				contract.setStatusId(contractAmend.getStatusId());
				contract.setUpdateTime(new Date());
				contractService.save(contract);
			}
			
			if(contract.getCounterpartyId().getId().intValue() != contractAmend.getCounterpartyId().getId().intValue()){
				List<Company> companyList = new ArrayList<>();
				for(String c:appConfig.getEquivalentIntLe()){
					if(contract.getCounterpartyId().getId().intValue() == companyService.findByCodeAndCompanyType(c,ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem()).getId().intValue()){
						List<ContractInvoice> invoiceList = contractInvoiceService.findByContract(contract);
						for(ContractInvoice invoice:invoiceList){
							if(invoice.getInvoiceStatusId().getId().intValue()==ItemEnum.getInstance().INV_STATUS_Cancel.getId()){
								continue;
							}
							if(invoice.getInvoiceStatusId().getId().intValue()==ItemEnum.getInstance().INV_STATUS_DRAFT.getId()||
									invoice.getInvoiceStatusId().getId().intValue()==ItemEnum.getInstance().INV_STATUS_Pending.getId()||
											invoice.getInvoiceStatusId().getId().intValue()==ItemEnum.getInstance().INV_STATUS_Reject.getId()){
								if(invoice.getCounterpartyId().getId().intValue() == contractAmend.getCounterpartyId().getId().intValue()){
									invoice.setCounterpartyId(contract.getCounterpartyId());
									contractInvoiceService.save(invoice);
								}
								continue;
							}
							if(invoice.getInvoiceStatusId().getId().intValue()==ItemEnum.getInstance().INV_STATUS_Completed.getId()||
									invoice.getInvoiceStatusId().getId().intValue()==ItemEnum.getInstance().INV_STATUS_Approved.getId()||
											invoice.getInvoiceStatusId().getId().intValue()==ItemEnum.getInstance().INV_STATUS_Confirmed.getId()){
								if(invoice.getCounterpartyId().getId().intValue() == contractAmend.getCounterpartyId().getId().intValue()){
									List<ContractPaymentDetail> contractPaymentDetailList = contractPaymentDetailService
											.findByContractInvoice(invoice);
									// 定义set集合用来存放payment是cancel状态的ContractPaymentDetail
									Set<ContractPaymentDetail> conList = new HashSet<>();
									for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetailList) {
										// 如果该付款的状态不是Cancel
										ContractPayment payment = contractPaymentService.findById(contractPaymentDetail.getPaymentId());
										if (payment != null && payment.getPaymentStatus().getId() != ItemConstants.ITEM_PAYMENT_CANCEL) {
											conList.add(contractPaymentDetail);
										}
									}
									if(conList.size() == 0){
										//如果没有关联Payment。就声称一个新的发票，取消原发票
										ContractInvoice newInvoice = new ContractInvoice();
										BeanUtils.copyProperties(invoice, newInvoice);
										newInvoice.setCounterpartyId(contract.getCounterpartyId());
										contractInvoiceService.save(newInvoice);
										
										invoice.setInvoiceStatusId(ItemEnum.getInstance().INV_STATUS_Cancel.getItem());
										invoice.setUpdateTime(new Date());
										contractInvoiceService.save(invoice);
									}
								}
							}
						}
					}		
				}	
			}
			
		}
	}



}
