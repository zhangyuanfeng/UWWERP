package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Place;
import com.bpt.entity.Port;
import com.bpt.entity.User;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface PlaceRepository extends CrudRepository<Place, Integer> {

	public Place findById(Integer id);

	public List<Place> findAll();

}
