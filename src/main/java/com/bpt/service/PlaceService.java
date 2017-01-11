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
	
	public Place findByPlace(Place place) {
		List<Place> list = 
				placeRepository.queryByCriteria(place.getCity() == null ? "" : place.getCity()
				, place.get__province() == null ? "" : place.get__province()
				, place.getCountry() == null ? "" : place.getCountry());
		
		if (list == null || list.size() == 0) {
			return null;
		}
		
		return list.get(0);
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
	
	public List<Place> queryByCondition(String condition) {
		return placeRepository.queryByCondition(condition.toLowerCase());
	}
}
