package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import com.bpt.entity.ContractEventFile;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface ContractEventFileRepository extends CrudRepository<ContractEventFile, Integer> {

	public ContractEventFile findById(Integer id);

	// public void deleteByFileLocation(String locationName);

	public ContractEventFile findByFileLocation(String fileLocation);

	public List<ContractEventFile> findByEventLinkTypeAndEventLinkId(String type, Integer id);

}
