package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface LetterofcreditRepository extends CrudRepository<Letterofcredit, Integer> {

	public Letterofcredit findById(Integer id);
	
	public String findLcReferenceById(Integer id);

	public List<Letterofcredit> findAll();
	public List<Letterofcredit> findByImported(String imported);

	public List<Letterofcredit> findByStatus(Item status);
	
	public Letterofcredit findByLcReference(String lcReference);
	
	@Query(value = "select * from letterofcredit where status_id in  (121,122,254,378,540) and actual_lc_expiry_date > DATE_ADD(NOW(), INTERVAL -30 DAY) and imported = 'Import' and issue_bank_id = ?1", nativeQuery = true)
	public List<Letterofcredit> findActiveLCByIssueBank(Integer bankid);
	
	@Query(value = "select * from letterofcredit where status_id in  (121,122,254,378,540) and actual_lc_expiry_date > DATE_ADD(NOW(), INTERVAL -30 DAY) and imported = 'Import' and issue_bank_id = ?1 and lc_type_id = ?2 ", nativeQuery = true)
	public List<Letterofcredit> findActiveLCByIssueBankAndLCType(Integer bankid,Integer lcTypeid);
	
	@Query(value = "select * from letterofcredit where status_id in  (121,122,254,378,540) and actual_lc_expiry_date > DATE_ADD(NOW(), INTERVAL -30 DAY) and imported = 'Import' and issue_bank_id = ?1 order by lc_type_id", nativeQuery = true)
	public List<Letterofcredit> findActiveLCByIssueBankOrderByLCType(Integer bankid);
	
	public List<Letterofcredit> findByStatusAndIssueBank(Item status,Company bank);
	
}
