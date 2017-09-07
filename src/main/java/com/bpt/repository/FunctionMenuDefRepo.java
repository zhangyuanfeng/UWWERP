package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.FunctionMenuDef;
@Repository
public interface FunctionMenuDefRepo extends CrudRepository<FunctionMenuDef, Integer> {

}
