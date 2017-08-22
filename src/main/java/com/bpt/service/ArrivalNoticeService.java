package com.bpt.service;

import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ArrivalNotice;
import com.bpt.repository.ArrivalNoticeRepository;
import com.bpt.ui.view.finance.noticeofarrival.NoticeArrivalResponse;
import com.vaadin.ui.Label;

@Service
public class ArrivalNoticeService {

	@Autowired
	private ArrivalNoticeRepository  arrivalNoticeRepository;
	
	public ArrivalNotice save(ArrivalNotice arrivalNotice){
		return arrivalNoticeRepository.save(arrivalNotice);
		
	}
	
	public ArrivalNotice findById(Integer id){
		return arrivalNoticeRepository.findById(id);
		
	}
	
	public List<ArrivalNotice> findAll(){
		return (List<ArrivalNotice>) arrivalNoticeRepository.findAll();
	}
	
	public List<NoticeArrivalResponse> findAllResponse(){
		List<ArrivalNotice> list = (List<ArrivalNotice>) arrivalNoticeRepository.findAllByOrderByCreateDateDesc();
		List<NoticeArrivalResponse> responseList = new Vector();
		for(ArrivalNotice item :list){
			NoticeArrivalResponse response = new NoticeArrivalResponse();
			if(item.getContractId()!=null)
				response.setContractRef(item.getContractId().getContractId());
			if(item.getLcId()!=null)
				response.setLcRef(item.getLcId().getLcReference());
			if (item.getOperatorId() != null) {
				response.setOperatorId(item.getOperatorId().getUserid());
			} 
			if (item.getNotice() != null) {
				response.setNotice(item.getNotice().getUserid());
			} 
			if(item.getPayment()!=null){
				response.setPaymentStatus(item.getPayment().getPaymentStatus().getName());
			}
			response.setNoticeDate(item.getNoticeDate());
			response.setCreateDate(item.getCreateDate());
			response.setPaymentDueDate(item.getPaymentDueDate());
			responseList.add(response);
		}
		
		return responseList;
	}
	
}
