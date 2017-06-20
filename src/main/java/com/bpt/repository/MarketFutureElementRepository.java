package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.Contract;
import com.bpt.entity.MarketCalendar;
import com.bpt.entity.MarketFutureElement;

@Repository
public interface MarketFutureElementRepository extends CrudRepository<MarketFutureElement, Integer> {
	
}
