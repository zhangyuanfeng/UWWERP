package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.MarketElement;
import com.bpt.entity.MarketElementTmp;
import com.bpt.entity.PriceIndex;
import com.bpt.repository.MarketElementRepository;
import com.bpt.repository.MarketElementTmpRepository;
import com.bpt.util.ObjectUtils;

@Service
public class MarketElementTmpService {

	@Autowired
	private MarketElementTmpRepository marketElementTmpRepository;
	
	@Autowired
	private MarketElementRepository marketElementRepository;

	public MarketElementTmp findById(int id) {
		return marketElementTmpRepository.findById(id);
	}

	public MarketElementTmp save(MarketElementTmp marketElementTmp) {
		return marketElementTmpRepository.save(marketElementTmp);
	}

	public List<MarketElementTmp> save(List<MarketElementTmp> marketElementTmpList) {
		List<MarketElementTmp> tmpList = new ArrayList<MarketElementTmp>();
		
		if (ObjectUtils.isEmpty(marketElementTmpList))
			return tmpList;

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		for (MarketElementTmp element : marketElementTmpList) {
			if (element.getDate() == null && element.getElement() == null)
				continue;

			MarketElementTmp tmp = marketElementTmpRepository.findByDateAndAlement(sdf.format(element.getDate()),
					element.getElement());

			if (tmp != null) {
				element.setId(tmp.getId());
			}
			
			tmpList.add(element);
		}

		return (List<MarketElementTmp>) marketElementTmpRepository.save(tmpList);
	}
	
	public void delete(MarketElementTmp marketElementTmp) {
		marketElementTmpRepository.delete(marketElementTmp);
	}
	
	public void delete(List<MarketElementTmp> marketElementTmpList) {
		marketElementTmpRepository.delete(marketElementTmpList);
	}
	
	public MarketElement approved(MarketElementTmp marketElementTmp) {
		if (marketElementTmp == null || marketElementTmp.getId() == null)
			return null;
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		MarketElement marketElement = 
				marketElementRepository.findByDateAndAlement(sdf.format(marketElementTmp.getDate()), marketElementTmp.getElement());
		
		if (marketElement == null) {
			marketElement = new MarketElement();
			
			marketElement.setDate(marketElementTmp.getDate());
			marketElement.setElement(marketElementTmp.getElement());
			marketElement.setValue(marketElementTmp.getValue());
		} else {
			marketElement.setValue(marketElementTmp.getValue());
		}
		
		marketElementTmpRepository.delete(marketElementTmp);
		
		return marketElementRepository.save(marketElement);
	}

	public List<MarketElement> approved(List<MarketElementTmp> marketElementTmpList) {
		List<MarketElement> list = new ArrayList<MarketElement>();
		
		if (ObjectUtils.isEmpty(marketElementTmpList))
			return list;

//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//
//		List<MarketElementTmp> tmpList = new ArrayList<MarketElementTmp>();
		
		for (MarketElementTmp element : marketElementTmpList) {
			if (element.getId() == null)
				continue;

			MarketElement marketElement = approved(element);
/*					marketElementRepository.findByDateAndAlement(sdf.format(element.getDate()), element.getElement());
			
			if (marketElement == null) {
				marketElement = new MarketElement();
				
				marketElement.setDate(element.getDate());
				marketElement.setElement(element.getElement());
				marketElement.setValue(element.getValue());
			} else {
				marketElement.setValue(element.getValue());
			}
*/			
			list.add(marketElement);
//			tmpList.add(element);
		}
		
		return list;
		
//		marketElementTmpRepository.delete(tmpList);
//		
//		return (List<MarketElement>) marketElementRepository.save(list);
	}
	
	public void Rejected(MarketElementTmp marketElementTmp) {
		delete(marketElementTmp);
	}
	
	public void Rejected(List<MarketElementTmp> marketElementTmpList) {
		if (ObjectUtils.isEmpty(marketElementTmpList))
			return ;
		
		for (MarketElementTmp element : marketElementTmpList) {
			delete(element);
		}
//		delete(marketElementTmpList);
	}

	public List<MarketElementTmp> findAll() {
		return marketElementTmpRepository.findAll();
	}

	public List<MarketElementTmp> findByElement(PriceIndex element) {
		return marketElementTmpRepository.findByElement(element);
	}

	public MarketElementTmp findByDateAndAlement(String date, PriceIndex element) {
		return marketElementTmpRepository.findByDateAndAlement(date, element);
	}
}
