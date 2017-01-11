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
				, place.getProvince() == null ? "" : place.getProvince()
				, place.getCountry() == null ? "" : place.getCountry());
		
		if (list == null || list.size() == 0) {
			return null;
		}
		
		return list.get(0);
	}

	public List<Place> findAll() {
		return placeRepository.findAll();
	}

	public Place save(Place place) {
		return placeRepository.save(place);
	}

	public void delete(Place place) {
		placeRepository.delete(place);
	}
	
	public List<Place> queryByCondition(String condition) {
		return placeRepository.queryByCondition(condition.toLowerCase());
	}
}
