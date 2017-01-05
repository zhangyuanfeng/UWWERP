package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Port;
import com.bpt.entity.Ship;
import com.bpt.repository.ShipRepository;

@Service
public class ShipService {

	@Autowired
	private ShipRepository shipRepository;

	public Port findById(int id) {
		return shipRepository.findById(id);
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
}
