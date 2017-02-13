package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;

@Repository
public interface CompanyTeamRepository extends CrudRepository<CompanyTeam, Integer>, JpaSpecificationExecutor<CompanyTeam>{

	public List<CompanyTeam> findAll();

	public List<CompanyTeam> findByDepartment(CompanyDepartment department);

	@Query("select t from CompanyTeam t where lower(t.name)= lower(:name)")
    public CompanyTeam findByName(@Param("name") String name);
    
    @Query("select count(t.id) from CompanyTeam t where lower(t.name)= lower(:name)")
    public int countByName(@Param("name") String name);
}
