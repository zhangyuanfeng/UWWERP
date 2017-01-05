package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Place;
import com.bpt.repository.PlaceRepository;

@Service
public class PlaceService {

	@Autowired
	private PlaceRepository placeRepository;

	public Place findById(int id) {
		return placeRepository.findById(id);
	}

	public List<Place> findAll() {
		return placeRepository.findAll();
	}

	public Place save(Place contract) {
		return placeRepository.save(contract);
	}

	public void delete(Place contract) {
		placeRepository.delete(contract);
	}
}
