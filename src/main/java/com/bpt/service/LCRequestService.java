package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contractresource;
import com.bpt.entity.LCRequest;
import com.bpt.repository.LCRequestRepository;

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
	
	public void deleteByResource(Contractresource id) {
		lcRequestRepository.deleteByResource(id);
	}

}
