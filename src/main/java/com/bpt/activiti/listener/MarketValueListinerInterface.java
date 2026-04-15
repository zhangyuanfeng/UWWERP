package com.bpt.activiti.listener;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Vector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.entity.MarketCalendar;
import com.bpt.entity.MarketElement;
import com.bpt.entity.MarketFutureElement;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.TSISwap;
import com.bpt.service.MarketCalendarService;
import com.bpt.service.MarketElementService;
import com.bpt.service.MarketFutureElementService;
import com.bpt.service.TSISwapService;
import com.constant.ItemConstants;

@Component
public class MarketValueListinerInterface{

	@Autowired
	public MarketElementService marketElementService;

	@Autowired
	public MarketCalendarService marketCalendarService;
	
	@Autowired
	public TSISwapService tsiSwapService;
	
	@Autowired
	public MarketFutureElementService marketFutureElementService;
	
	private final Logger logger = LoggerFactory.getLogger(MarketValueListinerInterface.class);
  
    public void savefutureValue() { 
    	logger.info("Start Process");
    	SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM");
    	SimpleDateFormat sdfDay=new SimpleDateFormat("yyyy-MM-dd");
    	String month = sdf.format(new Date());
    	String day = sdfDay.format(new Date());
    	PriceIndex platts58Element = new PriceIndex();
    	platts58Element.setId(ItemConstants.Platts_58);
    	PriceIndex platts62Element = new PriceIndex();
    	platts62Element.setId(ItemConstants.Platts_62);
    	PriceIndex platts65Element = new PriceIndex();
    	platts65Element.setId(ItemConstants.Platts_65);
    	PriceIndex mb58Element = new PriceIndex();
    	mb58Element.setId(ItemConstants.MB_58);
    	PriceIndex mb62Element = new PriceIndex();
    	mb62Element.setId(ItemConstants.MB_62);
    	PriceIndex mb65Element = new PriceIndex();
    	mb65Element.setId(ItemConstants.MB_65);
    	PriceIndex ms62Element = new PriceIndex();
    	ms62Element.setId(ItemConstants.MS_62);
    	PriceIndex FOB_NB_DMTUElement = new PriceIndex();
    	FOB_NB_DMTUElement.setId(ItemConstants.FOB_NB_DMTU);
    	PriceIndex FOB_NB_62AUlement = new PriceIndex();
    	FOB_NB_62AUlement.setId(ItemConstants.FOB_NB_62AU);
    	List<MarketElement> curElementList = marketElementService.findCurrnetMonthDataByElement(ItemConstants.Platts_62, month+"-01");
    	List<MarketCalendar> curCalendarList = marketCalendarService.findByMonth(month);
    	MarketElement lastMarketElement = marketElementService.findByElementAndBeforeIndex(ItemConstants.Platts_62, day, 1).get(0);
    	TSISwap tsi = tsiSwapService.findByMonth(month);
    	
		GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
		gcLast.setTime(new Date());
		gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - 30);
		Date startDay = gcLast.getTime();

		
		BigDecimal Platts62Value = marketElementService.findByElementAndPeriod(platts62Element, startDay, new Date()).setScale(4, BigDecimal.ROUND_HALF_UP);
		BigDecimal Platts65ValueDif = marketElementService.findByElementAndPeriod(platts65Element, startDay, new Date()).subtract(Platts62Value).setScale(4, BigDecimal.ROUND_HALF_UP);
		BigDecimal Platts58ValueDif = marketElementService.findByElementAndPeriod(platts58Element, startDay, new Date()).subtract(Platts62Value).setScale(4, BigDecimal.ROUND_HALF_UP);
		BigDecimal MB62ValueDif = marketElementService.findByElementAndPeriod(mb62Element, startDay, new Date()).subtract(Platts62Value).setScale(4, BigDecimal.ROUND_HALF_UP);
		BigDecimal MB65ValueDif = marketElementService.findByElementAndPeriod(mb65Element, startDay, new Date()).subtract(Platts62Value).setScale(4, BigDecimal.ROUND_HALF_UP);
		BigDecimal MB58ValueDif = marketElementService.findByElementAndPeriod(mb58Element, startDay, new Date()).subtract(Platts62Value).setScale(4, BigDecimal.ROUND_HALF_UP);
		BigDecimal MS62ValueDif = marketElementService.findByElementAndPeriod(ms62Element, startDay, new Date()).subtract(Platts62Value).setScale(4, BigDecimal.ROUND_HALF_UP);
		BigDecimal FOB_NB_62AUDif = marketElementService.findByElementAndPeriod(FOB_NB_62AUlement, startDay, new Date()).subtract(Platts62Value).setScale(4, BigDecimal.ROUND_HALF_UP);
		BigDecimal value = marketElementService.findByElementAndBeforeIndex(ItemConstants.NB_AU, sdfDay.format(new Date()),1).get(0).getValue();
		
    	marketFutureElementService.deleteAll();
    	
		List<MarketFutureElement> futureElementList = new Vector<>();
		List<MarketElement> lastMonthElementList = new Vector<>();
		Calendar.getInstance();
		gcLast.setTime(new Date());
		gcLast.add(Calendar.MONTH, -1);
		gcLast.set(Calendar.DAY_OF_MONTH, 1);
		Date lastMonthStartDay = gcLast.getTime();
		gcLast.add(Calendar.MONTH, 1);
		gcLast.add(Calendar.DATE, -1);
		Date lastMonthEndDay = gcLast.getTime();
		lastMonthElementList.addAll(marketElementService.findListByElementAndPeriod(platts62Element, lastMonthStartDay, lastMonthEndDay));
		lastMonthElementList.addAll(marketElementService.findListByElementAndPeriod(platts65Element, lastMonthStartDay, lastMonthEndDay));
		lastMonthElementList.addAll(marketElementService.findListByElementAndPeriod(platts58Element, lastMonthStartDay, lastMonthEndDay));
		lastMonthElementList.addAll(marketElementService.findListByElementAndPeriod(mb62Element, lastMonthStartDay, lastMonthEndDay));
		lastMonthElementList.addAll(marketElementService.findListByElementAndPeriod(mb65Element, lastMonthStartDay, lastMonthEndDay));
		lastMonthElementList.addAll(marketElementService.findListByElementAndPeriod(mb58Element, lastMonthStartDay, lastMonthEndDay));
		lastMonthElementList.addAll(marketElementService.findListByElementAndPeriod(FOB_NB_DMTUElement, lastMonthStartDay, lastMonthEndDay));
		lastMonthElementList.addAll(marketElementService.findListByElementAndPeriod(ms62Element, lastMonthStartDay, lastMonthEndDay));
		lastMonthElementList.addAll(marketElementService.findListByElementAndPeriod(FOB_NB_62AUlement, lastMonthStartDay, lastMonthEndDay));
		
		for(MarketElement mktElement:lastMonthElementList){
			MarketFutureElement element = new  MarketFutureElement();
			element.setDate(mktElement.getDate());
			element.setElement(mktElement.getElement());
			element.setValue(mktElement.getValue());
			futureElementList.add(element);
		}
		
    	int totalData = 0;
    	int totalDate = 0;
    	BigDecimal totalValue = new BigDecimal(0);
    	BigDecimal lastValue = lastMarketElement.getValue();
    	
		for(MarketElement curElement:curElementList){
			totalData += 1;
			lastValue = curElement.getValue();
			totalValue = totalValue.add(lastValue);
		}
    	for(MarketCalendar curCalendar : curCalendarList){
    		if(curCalendar.getDateType() == 1){
    			totalDate += 1;
    		}
    	}
    	logger.info("Total Date:"+totalDate);
    	logger.info("Total Data:"+totalData);
    	
		BigDecimal stepValue = new BigDecimal(0);
		BigDecimal tsiValue = tsi.getValue();
		logger.info("Platts Value:"+tsi.getValue().toString());
		BigDecimal avgRestData = tsiValue.multiply(new BigDecimal(totalDate)).subtract(totalValue).divide(new BigDecimal(totalDate-totalData),4, BigDecimal.ROUND_HALF_EVEN);
		logger.info("Avg Value:"+avgRestData.toString());
		logger.info("Last Value:"+lastValue.toString());
		stepValue =  avgRestData.subtract(lastValue).divide(new BigDecimal((totalDate-totalData+1)/2.0),4, BigDecimal.ROUND_HALF_EVEN);
		logger.info("Step Value:"+stepValue.toString());

    	for(MarketCalendar curCalendar : curCalendarList){
    		if(curCalendar.getDateType() == 1){
    			MarketFutureElement element = new  MarketFutureElement();
    			element.setDate(curCalendar.getDate());
    			element.setElement(platts62Element);
    			
    			String date = sdfDay.format(curCalendar.getDate());
    			
    			MarketElement elementP62M =  marketElementService.findByDateAndAlement(date, platts62Element);
    			
    			if(elementP62M!=null) {
    				element.setValue(elementP62M.getValue());
    			}else {
    				element.setValue(lastValue.add(stepValue).setScale(4, BigDecimal.ROUND_HALF_UP));
    				lastValue = element.getValue();
    			}
    			
    			futureElementList.add(element);
    			
    					
    			MarketFutureElement elementP65 = new  MarketFutureElement();
    			elementP65.setDate(curCalendar.getDate());
    			elementP65.setElement(platts65Element);
    			
    			MarketElement elementP65M =  marketElementService.findByDateAndAlement(date, platts65Element);
    			
    			if(elementP65M!=null) {
    				elementP65.setValue(elementP65M.getValue());
    			}else {
    				elementP65.setValue(element.getValue().add(Platts65ValueDif));
    			}
    			
    			futureElementList.add(elementP65);
    			
    			MarketFutureElement elementP58 = new  MarketFutureElement();
    			elementP58.setDate(curCalendar.getDate());
    			elementP58.setElement(platts58Element);
    			
    			MarketElement elementP58M =  marketElementService.findByDateAndAlement(date, platts58Element);
    			
    			if(elementP58M!=null) {
    				elementP58.setValue(elementP58M.getValue());
    			}else {
    				elementP58.setValue(element.getValue().add(Platts58ValueDif));
    			}
    			
    			futureElementList.add(elementP58);
    			
    			MarketFutureElement elementM62 = new  MarketFutureElement();
    			elementM62.setDate(curCalendar.getDate());
    			elementM62.setElement(mb62Element);
    			MarketElement elementmb62 =  marketElementService.findByDateAndAlement(date, mb62Element);
    			
    			if(elementmb62!=null) {
    				elementM62.setValue(elementmb62.getValue());
    			}else {
    				elementM62.setValue(element.getValue().add(MB62ValueDif));
    			}
    			futureElementList.add(elementM62);
    			
    			MarketFutureElement elementM65 = new  MarketFutureElement();
    			elementM65.setDate(curCalendar.getDate());
    			elementM65.setElement(mb65Element);
    			
    			MarketElement elementmb65 =  marketElementService.findByDateAndAlement(date, mb65Element);
    			
    			if(elementmb65!=null) {
    				elementM65.setValue(elementmb65.getValue());
    			}else {
    				elementM65.setValue(element.getValue().add(MB65ValueDif));
    			}
    			
    			futureElementList.add(elementM65);
    			
    			MarketFutureElement elementM58 = new  MarketFutureElement();
    			elementM58.setDate(curCalendar.getDate());
    			elementM58.setElement(mb58Element);    			
    			
    			MarketElement elementmb58 =  marketElementService.findByDateAndAlement(date, mb58Element);
    			
    			if(elementmb58!=null) {
    				elementM58.setValue(elementmb58.getValue());
    			}else {
    				elementM58.setValue(element.getValue().add(MB58ValueDif));
    			}
    			
    			futureElementList.add(elementM58);
    			
    			MarketFutureElement elementMS62 = new  MarketFutureElement();
    			elementMS62.setDate(curCalendar.getDate());
    			elementMS62.setElement(ms62Element);

    			MarketElement elementms62 =  marketElementService.findByDateAndAlement(date, ms62Element);
    			
    			if(elementms62!=null) {
    				elementMS62.setValue(elementms62.getValue());
    			}else {
    				elementMS62.setValue(element.getValue().add(MS62ValueDif));
    			}
    			
    			futureElementList.add(elementMS62);
    			
    			MarketFutureElement elementFOBNB62AU = new  MarketFutureElement();
    			elementFOBNB62AU.setDate(curCalendar.getDate());
    			elementFOBNB62AU.setElement(FOB_NB_62AUlement);
    			
    			MarketElement elementfobnb62AU =  marketElementService.findByDateAndAlement(date, FOB_NB_62AUlement);
    			
    			if(elementfobnb62AU!=null) {
    				elementFOBNB62AU.setValue(elementfobnb62AU.getValue());
    			}else {
    				elementFOBNB62AU.setValue(element.getValue().add(FOB_NB_62AUDif));
    			}
    			
    			futureElementList.add(elementFOBNB62AU);
    			
    			BigDecimal FOB_NB_DMTU = element.getValue().subtract(value.divide(new BigDecimal(0.9197),4)).divide(new BigDecimal(62),4);
    			MarketFutureElement elementFOB_NB_DMTU = new  MarketFutureElement();
    			elementFOB_NB_DMTU.setDate(curCalendar.getDate());
    			elementFOB_NB_DMTU.setElement(FOB_NB_DMTUElement);
    			elementFOB_NB_DMTU.setValue(FOB_NB_DMTU);
    			futureElementList.add(elementFOB_NB_DMTU);
    		}
    	}
    	
    	for(int i=1;i<=18;i++){
    		gcLast.setTime(new Date());
			gcLast.add(Calendar.MONTH, i);
			startDay = gcLast.getTime();
	    	String futureMonth = sdf.format(startDay);
			List<MarketCalendar> futureCalendarList = marketCalendarService.findByMonth(futureMonth);
			TSISwap futureTSI = tsiSwapService.findByMonth(futureMonth);
			if(futureTSI==null){
				continue;
			}
			int monthDate = 0;
	    	for(MarketCalendar futureCalendar : futureCalendarList){
	    		if(futureCalendar.getDateType() == 1){
	    			monthDate += 1;
	    		}
	    	}
	    	
			BigDecimal stepMonthValue = new BigDecimal(0);
			BigDecimal tsiMonthValue = futureTSI.getValue();
			stepMonthValue =  tsiMonthValue.subtract(lastValue).divide(new BigDecimal((monthDate+1)/2.0),4, BigDecimal.ROUND_HALF_EVEN);
	    	for(MarketCalendar futureCalendar : futureCalendarList){
	    		if(futureCalendar.getDateType() == 1){
	    			MarketFutureElement element = new  MarketFutureElement();
	    			element.setDate(futureCalendar.getDate());
	    			element.setElement(platts62Element);
	    			element.setValue(lastValue.add(stepMonthValue).setScale(4, BigDecimal.ROUND_HALF_UP));
	    			lastValue = element.getValue();
	    			futureElementList.add(element);
	    			
	    			MarketFutureElement elementP65 = new  MarketFutureElement();
	    			elementP65.setDate(futureCalendar.getDate());
	    			elementP65.setElement(platts65Element);
	    			elementP65.setValue(element.getValue().add(Platts65ValueDif));
	    			futureElementList.add(elementP65);
	    			
	    			MarketFutureElement elementP58 = new  MarketFutureElement();
	    			elementP58.setDate(futureCalendar.getDate());
	    			elementP58.setElement(platts58Element);
	    			elementP58.setValue(element.getValue().add(Platts58ValueDif));
	    			futureElementList.add(elementP58);
	    			
	    			MarketFutureElement elementM62 = new  MarketFutureElement();
	    			elementM62.setDate(futureCalendar.getDate());
	    			elementM62.setElement(mb62Element);
	    			elementM62.setValue(element.getValue().add(MB62ValueDif));
	    			futureElementList.add(elementM62);
	    			
	    			MarketFutureElement elementM65 = new  MarketFutureElement();
	    			elementM65.setDate(futureCalendar.getDate());
	    			elementM65.setElement(mb65Element);
	    			elementM65.setValue(element.getValue().add(MB65ValueDif));
	    			futureElementList.add(elementM65);
	    			
	    			MarketFutureElement elementM58 = new  MarketFutureElement();
	    			elementM58.setDate(futureCalendar.getDate());
	    			elementM58.setElement(mb58Element);
	    			elementM58.setValue(element.getValue().add(MB58ValueDif));
	    			futureElementList.add(elementM58);
	    			
	    			MarketFutureElement elementMS62 = new  MarketFutureElement();
	    			elementMS62.setDate(futureCalendar.getDate());
	    			elementMS62.setElement(ms62Element);
	    			elementMS62.setValue(element.getValue().add(MS62ValueDif));
	    			futureElementList.add(elementMS62);
	    			
	    			
	    			MarketFutureElement elementFOBNB62AU = new  MarketFutureElement();
	    			elementFOBNB62AU.setDate(futureCalendar.getDate());
	    			elementFOBNB62AU.setElement(FOB_NB_62AUlement);
	    			elementFOBNB62AU.setValue(element.getValue().add(FOB_NB_62AUDif));
	    			futureElementList.add(elementFOBNB62AU);
	    			
	    			BigDecimal FOB_NB_DMTU = element.getValue().subtract(value.divide(new BigDecimal(0.9197),4)).divide(new BigDecimal(62),4);
	    			MarketFutureElement elementFOB_NB_DMTU = new  MarketFutureElement();
	    			elementFOB_NB_DMTU.setDate(futureCalendar.getDate());
	    			elementFOB_NB_DMTU.setElement(FOB_NB_DMTUElement);
	    			elementFOB_NB_DMTU.setValue(FOB_NB_DMTU);
	    			futureElementList.add(elementFOB_NB_DMTU);
	    		}
	    	}
    	}
    	marketFutureElementService.save(futureElementList);
    }

}