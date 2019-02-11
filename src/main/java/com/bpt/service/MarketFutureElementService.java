package com.bpt.service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.MarketElement;
import com.bpt.entity.MarketFutureElement;
import com.bpt.entity.PriceIndex;
import com.bpt.repositorySHARE.MarketElementRepository;
import com.bpt.repositorySHARE.MarketFutureElementRepository;
import com.bpt.repositorySHARE.PriceIndexRepository;
import com.constant.ItemConstants;

@Service
public class MarketFutureElementService {
	@Autowired
	private MarketFutureElementRepository marketFutureElementRepository;
	@Autowired
	private MarketElementRepository marketElementRepository;
	@Autowired
	private MarketElementService marketElementSvc;
	@Autowired
	private PriceIndexRepository priceIndexRepository;
	
	public void save(MarketFutureElement element){
		marketFutureElementRepository.save(element);
	}
	
	public void save(List<MarketFutureElement> elementList){
		marketFutureElementRepository.save(elementList);
	}
	
	public void deleteAll(){
		marketFutureElementRepository.deleteAll();
	}
	
	public BigDecimal findByElementAndPeriod(PriceIndex element,Date Start, Date End){
		BigDecimal value = new BigDecimal("0");
		
		Date lastDate = marketElementRepository.findLastDateByElement(element);
		if(lastDate==null||End==null){
			return value;
		}
		if(lastDate.after(End)){
			value = marketElementSvc.findByElementAndPeriod(element, Start, End);
		}else{
			if(element.getId()==ItemConstants.TSI_62||element.getId()==ItemConstants.TSI_65||element.getId()==ItemConstants.TSI_58
					||element.getId()==ItemConstants.Platts_58||element.getId()==ItemConstants.Platts_62||element.getId()==ItemConstants.Platts_65
					||element.getId()==ItemConstants.MB_58||element.getId()==ItemConstants.MB_62||element.getId()==ItemConstants.MB_65
					||element.getId()==ItemConstants.FOB_NB_DMTU||element.getId()==ItemConstants.MS_62){
				value = marketFutureElementRepository.findByElementAndPeriod(element, Start, End);
			}else{
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");  
				value = marketElementRepository.findByElementAndBeforeIndex(element.getId(), sdf.format(End),1).get(0).getValue();
			}
		}
		return value;
	}
	
	public MarketFutureElement findByDateAndAlement(String date, PriceIndex element){
		MarketElement value = marketElementRepository.findByDateAndAlement(date, element);
		MarketFutureElement futureValue;
		if(value==null){
			futureValue = marketFutureElementRepository.findByDateAndAlement(date, element);
		}else{
			futureValue = new MarketFutureElement();
			futureValue.setDate(value.getDate());
			futureValue.setElement(value.getElement());
			futureValue.setValue(value.getValue());
		}
		return futureValue;
	}
	
	public List<MarketFutureElement> findByElementAndBeforeIndex(Integer element_id,String Day, Integer number){
		PriceIndex priceIndex = priceIndexRepository.findById(element_id);
		List<MarketFutureElement> list = new Vector<>();
		if(priceIndex!=null){
			Date lastDate = marketElementRepository.findLastDateByElement(priceIndex);
		    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");  
		    Date End;
			try {
				End = sdf.parse(Day);
			} catch (ParseException e) {
				return list;
			}  
			if(lastDate.after(End)){
				List<MarketElement> marketList =  marketElementRepository.findByElementAndBeforeIndex(element_id, Day, number);
				for(MarketElement value:marketList){
					MarketFutureElement futureValue = new MarketFutureElement();
					futureValue.setDate(value.getDate());
					futureValue.setElement(value.getElement());
					futureValue.setValue(value.getValue());
					list.add(futureValue);
				}
			}else{
				if(element_id==ItemConstants.TSI_62||element_id==ItemConstants.TSI_65||element_id==ItemConstants.TSI_58
						||element_id==ItemConstants.Platts_58||element_id==ItemConstants.Platts_62||element_id==ItemConstants.Platts_65
						||element_id==ItemConstants.MB_58||element_id==ItemConstants.MB_62||element_id==ItemConstants.MB_65||element_id==ItemConstants.MS_62){
					list = marketFutureElementRepository.findByElementAndBeforeIndex(element_id, Day, number);
				}else{
					List<MarketElement> marketList =  marketElementRepository.findByElementAndBeforeIndex(element_id,Day,1);
					for(MarketElement value:marketList){
						MarketFutureElement futureValue = new MarketFutureElement();
						futureValue.setDate(value.getDate());
						futureValue.setElement(value.getElement());
						futureValue.setValue(value.getValue());
						list.add(futureValue);
					}
				}
			}
		}	
		return list;
	}
	
	public List<MarketFutureElement> findByElementAndAfterIndex(Integer element_id,String Day, Integer number){
		PriceIndex priceIndex = priceIndexRepository.findById(element_id);
		List<MarketFutureElement> list = new Vector<>();
		if(priceIndex!=null){
			Date lastDate = marketElementRepository.findLastDateByElement(priceIndex);
		    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");  
		    Date End;
			try {
				End = sdf.parse(Day);
			} catch (ParseException e) {
				return list;
			}  
			Calendar rightNow = Calendar.getInstance();
			rightNow.setTime(End);
			rightNow.add(Calendar.DAY_OF_YEAR,number);//日期加10天
			Date newEnd = rightNow.getTime();
			if(lastDate.after(newEnd)){
				List<MarketElement> marketList =  marketElementRepository.findByElementAndAfterIndex(element_id, Day, number);
				for(MarketElement value:marketList){
					MarketFutureElement futureValue = new MarketFutureElement();
					futureValue.setDate(value.getDate());
					futureValue.setElement(value.getElement());
					futureValue.setValue(value.getValue());
					list.add(futureValue);
				}
			}else{
				if(element_id==ItemConstants.TSI_62||element_id==ItemConstants.TSI_65||element_id==ItemConstants.TSI_58
						||element_id==ItemConstants.Platts_58||element_id==ItemConstants.Platts_62||element_id==ItemConstants.Platts_65
						||element_id==ItemConstants.MB_58||element_id==ItemConstants.MB_62||element_id==ItemConstants.MB_65||element_id==ItemConstants.MS_62){
					list = marketFutureElementRepository.findByElementAndAfterIndex(element_id, Day, number);
				}else{
					List<MarketElement> marketList =  marketElementRepository.findByElementAndBeforeIndex(element_id,Day,1);
					for(MarketElement value:marketList){
						MarketFutureElement futureValue = new MarketFutureElement();
						futureValue.setDate(value.getDate());
						futureValue.setElement(value.getElement());
						futureValue.setValue(value.getValue());
						list.add(futureValue);
					}
				}
			}
		}	
		return list;
	}

	public BigDecimal findByElementAndLEPeriod(PriceIndex element,Date Start, Date End){
		BigDecimal value = new BigDecimal("0");
		
		Date lastDate = marketElementRepository.findLastDateByElement(element);
		if(lastDate.after(End)){
			value = marketElementRepository.findByElementAndLEPeriod(element, Start, End);
		}else{
			if(element.getId()==ItemConstants.TSI_62||element.getId()==ItemConstants.TSI_65||element.getId()==ItemConstants.TSI_58
					||element.getId()==ItemConstants.Platts_58||element.getId()==ItemConstants.Platts_62||element.getId()==ItemConstants.Platts_65
					||element.getId()==ItemConstants.MB_58||element.getId()==ItemConstants.MB_62||element.getId()==ItemConstants.MB_65||element.getId()==ItemConstants.MS_62){
				value = marketFutureElementRepository.findByElementAndLEPeriod(element, Start, End);
			}else{
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");  
				value = marketElementRepository.findByElementAndBeforeIndex(element.getId(), sdf.format(End),1).get(0).getValue();
			}
		}
		return value;
	}
	
	public BigDecimal findByElementAndUnContinuePeriod(PriceIndex element,Date Start1, Date End1,Date eventDay,Date eventNextDay){
		BigDecimal value = new BigDecimal("0");
		
		Date lastDate = marketElementRepository.findLastDateByElement(element);
		if(lastDate.after(End1)){
			value = marketElementRepository.findByElementAndUnContinuePeriod(element, Start1, End1,eventDay,eventNextDay);
		}else{
			if(element.getId()==ItemConstants.TSI_62||element.getId()==ItemConstants.TSI_65||element.getId()==ItemConstants.TSI_58
					||element.getId()==ItemConstants.Platts_58||element.getId()==ItemConstants.Platts_62||element.getId()==ItemConstants.Platts_65
					||element.getId()==ItemConstants.MB_58||element.getId()==ItemConstants.MB_62||element.getId()==ItemConstants.MB_65||element.getId()==ItemConstants.MS_62){
				value = marketFutureElementRepository.findByElementAndUnContinuePeriod(element, Start1, End1,eventDay,eventNextDay);
			}else{
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");  
				value = marketElementRepository.findByElementAndBeforeIndex(element.getId(), sdf.format(End1),1).get(0).getValue();
			}
		}
		return value;
	}
}
