package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Ship;
import com.bpt.repository.ShipRepository;

@Service
public class ShipService {

	@Autowired
	private ShipRepository shipRepository;

	public Ship findById(int id) {
		return shipRepository.findById(id);
	}
	
	public Ship findByName(String name) {
		if (name == null || name.isEmpty()) {
			return null;
		}
		
		return shipRepository.findByName(name);
	}

	public List<Ship> findAll() {
		return shipRepository.findAll();
	}

	public Ship save(Ship contract) {
		return shipRepository.save(contract);
	}

	public void delete(Ship contract) {
		shipRepository.delete(contract);
	}
	
	public List<Object[]> queryByCondition(String condition) {
		return shipRepository.queryByCondition(condition.toLowerCase());
	}
	
	/**
	 * 
	 * @return
	 */
	public List<Object[]> findList() {
		return shipRepository.findList();
	}
}
