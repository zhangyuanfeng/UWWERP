package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Place;
import com.bpt.entity.Port;
import com.bpt.repository.CompanyRepository;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ItemRepository;
import com.bpt.repository.PlaceRepository;
import com.bpt.repository.PortRepository;

@Service
public class PlaceService {

	@Autowired
	private PlaceRepository placeRepository;


	public Place findById(int id) {
		return placeRepository.findById(id);
	}

	public List<Place> findAll(){
		return placeRepository.findAll();
	}
	
	public Place save(Place contract) {
		return placeRepository.save(contract);
	}
	
	public void delete(Place contract) {
		placeRepository.delete(contract);
	}
}
