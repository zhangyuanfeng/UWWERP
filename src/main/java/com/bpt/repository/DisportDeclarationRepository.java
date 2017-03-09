package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.City;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Province;

/**
 * @author zyf
 *
 */
@Repository

public interface DisportDeclarationRepository extends CrudRepository<DisportDeclaration, Integer> {

	public DisportDeclaration findById(Integer id);
	
	public List<DisportDeclaration> findByResource(Contractresource contractresource);

	public DisportDeclaration findByResourceAndPortName(Contractresource contractresource,String portName);
	
	public DisportDeclaration findByResourceCounterpartyResourceAndPortName(Contractresource contractresource,String portName);
}
