package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.PriceTemplate;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface PriceTemplateRepository extends CrudRepository<PriceTemplate, Integer> {

	public PriceTemplate findById(Integer id);

	public List<PriceTemplate> findAll();

}
