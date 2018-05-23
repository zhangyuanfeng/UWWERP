package com.bpt.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeSwap;
import com.bpt.repository.DerivativeSwapRepository;

@Service
public class DerivativeSwapService {
	
	@Autowired
	private DerivativeSwapRepository derivativeSwapRepository;
	
	public DerivativeSwap findById(Integer id){
		return derivativeSwapRepository.findById(id);
	}
	
	public List<DerivativeSwap> findByTeamId(Integer teamId){
		return derivativeSwapRepository.findByTeamId(teamId);
	}

	public BigDecimal findSumProfitByTeamId(Integer teamId){
		return derivativeSwapRepository.getSumProfitByTeamId(teamId);
	}
	
	public BigDecimal findSumMarketAmountByTeamId(Integer teamId){
		return derivativeSwapRepository.getSumMarketAmountByTeamId(teamId);
	}
	
	public BigDecimal findTotalQtyByTeamId(Integer teamId){
		return derivativeSwapRepository.findTotalQtyByTeamId(teamId);
	}
	
	public DerivativeSwap save(DerivativeSwap entity){
		return derivativeSwapRepository.save(entity);
	}
	
	public void save(List<DerivativeSwap> entities){
		derivativeSwapRepository.save(entities);
	}
}