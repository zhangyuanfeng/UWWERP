package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;

/**
 * @author zyf
 *
 */
@Repository

public interface DisportDeclarationRepository extends CrudRepository<DisportDeclaration, Integer> {

	public DisportDeclaration findById(Integer id);

	public List<DisportDeclaration> findByResource(Contractresource contractresource);

	public List<DisportDeclaration> findByResourceAndPortName(Contractresource contractresource, String portName);

	public List<DisportDeclaration> findByResourceCounterpartyResource(Contractresource contractresource);
	
	public List<DisportDeclaration> findByResourceCounterpartyResourceAndPortName(Contractresource contractresource,
			String portName);
}
