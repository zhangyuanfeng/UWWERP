package com.bpt.service;

import java.util.List;
import java.util.StringJoiner;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contractresource;
import com.bpt.entity.LCRequest;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.repository.ActivityControlRepository;
import com.bpt.repository.ArrivalNoticeRepository;
import com.bpt.repository.LCRequestRepository;
import com.bpt.repository.LCResourceRepository;
import com.bpt.repository.UserMemeberRepository;
import com.bpt.ui.view.finance.noticeofarrival.NoticeArrivalResponse;
import com.vaadin.server.VaadinSession;

@Service
public class LCRequestService {

	@Autowired
	private LCRequestRepository lcRequestRepository;

	public LCRequest findById(Integer id) {
		return lcRequestRepository.findById(id);
	}
	
	public LCRequest findByResource(Contractresource id) {
		return lcRequestRepository.findByResource(id);
	}
	
	public LCRequest save(LCRequest entity){
		return lcRequestRepository.save(entity);
	}
	
	public List<LCRequest> findAllByOrderByRequestDateDesc(){
		return lcRequestRepository.findAllByOrderByRequestDateDesc();
	}

}
