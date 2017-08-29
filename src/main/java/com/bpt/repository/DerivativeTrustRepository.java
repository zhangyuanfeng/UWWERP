package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeTransaction;
import com.bpt.entity.DerivativeTrust;

@Repository
public interface DerivativeTrustRepository extends CrudRepository<DerivativeTrust, Integer> {

	public DerivativeTrust findById(Integer id);

	public DerivativeTrust findByDerivativeAccount(DerivativeAccount account);
	
	public DerivativeTrust findByTrustCode(String trustCode);
	
	public List<DerivativeTrust> findAll();
}
