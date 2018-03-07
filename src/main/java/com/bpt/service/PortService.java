package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Place;
import com.bpt.entity.Port;
import com.bpt.repository.PortRepository;

@Service
public class PortService {

	@Autowired
	private PortRepository portRepository;

	public Port findById(int id) {
		return portRepository.findById(id);
	}
	
	public Port findByName(String name) {
		if (name == null || name.isEmpty()) {
			return null;
		}
		
		return portRepository.findByName(name);
	}

	public List<Port> findAll() {
		return portRepository.findAll();
	}

	public Port save(Port contract) {
		return portRepository.save(contract);
	}

	public void delete(Port contract) {
		portRepository.delete(contract);
	}
	
	public List<Port> queryByCondition(String condition) {
		return portRepository.queryByCondition(condition.toLowerCase());
	}
	
	public int countByName(Place place) {
		return portRepository.countByPlace(place);
	}
	
	public List<Port> findChinesePort(){
		Place place = new Place();
		place.setId(10);
		return portRepository.findByPlace(place);
	}
}
