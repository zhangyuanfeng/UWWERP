package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.Item;


@Repository
public interface ArrivalNoticeRepository extends CrudRepository<ArrivalNotice, Integer>{

	public ArrivalNotice findById(Integer id);
	
	public List<ArrivalNotice> findAllByOrderByCreateDateDesc();
	
	public List<ArrivalNotice> findAllByOrderByPaymentDueDateDesc();
	
	@Query("select t from ArrivalNotice t where ( t.payment is null OR t.payment.paymentStatus != ?1 ) Order By createDate Desc")
	public List<ArrivalNotice> findByNotCompletePaymentOrderByCreateDateDesc(Item paymentStatus);
	
	@Query("select t from ArrivalNotice t where ( t.payment is null OR t.payment.paymentStatus != ?1 ) Order By paymentDueDate Desc")
	public List<ArrivalNotice> findByNotCompletePaymentOrderByPaymentDueDate(Item paymentStatus);
	
}
