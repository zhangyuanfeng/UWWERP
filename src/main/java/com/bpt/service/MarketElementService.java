package com.bpt.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.MarketElement;
import com.bpt.entity.PriceIndex;
import com.bpt.repositorySHARE.MarketElementRepository;
import com.bpt.util.ObjectUtils;
import com.constant.ItemConstants;
import com.constant.SysConst;

@Service
public class MarketElementService {

	@Autowired
	private MarketElementRepository marketElementRepository;
	
	@Autowired
	private PriceIndexService priceIndexService;

	public MarketElement findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return marketElementRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public MarketElement findById(int id) {
		return marketElementRepository.findById(id);
	}

	public MarketElement save(MarketElement marketElement) {
		return marketElementRepository.save(marketElement);
	}

	public List<MarketElement> save(List<MarketElement> marketElementList) {
		if (ObjectUtils.isEmpty(marketElementList))
			return marketElementList;

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		for (MarketElement element : marketElementList) {
			if (element.getDate() == null && element.getElement() == null)
				continue;

			MarketElement tmp = marketElementRepository.findByDateAndAlement(sdf.format(element.getDate()),
					element.getElement());

			if (tmp != null) {
				element.setId(tmp.getId());
			}
		}

		return (List<MarketElement>) marketElementRepository.save(marketElementList);
	}

	public void delete(MarketElement marketElement) {
		marketElementRepository.delete(marketElement);
	}

	public List<MarketElement> findAll() {
		return marketElementRepository.findAll();
	}

	public List<MarketElement> findByElement(PriceIndex element) {
		return marketElementRepository.findByElement(element);
	}

	/**
	 * @param element
	 * @param Start
	 * @param End
	 * @return
	 */
	public BigDecimal findByElementAndPeriod(PriceIndex element, Date Start, Date End) {
		List<BigDecimal> ret = marketElementRepository.findByElementAndPeriod(element, Start, End);
		BigDecimal sum = new BigDecimal("0");
		for (BigDecimal b : ret) {
			sum = sum.add(b);
		}

		if (ret.size() == 0) {
			if(Start.compareTo(End)==0) {
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				
				List<MarketElement> afterElement = marketElementRepository.findByElementAndAfterIndex(element.getId(),sdf.format(Start), 1);
				
				List<MarketElement> beforeElement = marketElementRepository.findByElementAndBeforeIndex(element.getId(),sdf.format(Start), 1);
				
				if(afterElement.size()>0&&beforeElement.size()>0) {
					return beforeElement.get(0).getValue();
				}else {
					return new BigDecimal("0");
				}
			}else {
				return new BigDecimal("0");
			}
		} else {

				return sum.divide(new BigDecimal(ret.size()), SysConst.DEFAULT_SCALE, RoundingMode.HALF_UP);
		}
	}

	public BigDecimal findValueByElementAndUnContinuePeriod(PriceIndex element, Date Start1, Date End1, Date eventDay,
			Date eventNextDay) {
		List<BigDecimal> ret = marketElementRepository.findValueByElementAndUnContinuePeriod(element, Start1, End1,
				eventDay, eventNextDay);
		BigDecimal sum = new BigDecimal("0");
		for (BigDecimal b : ret) {
			sum = sum.add(b);
		}

		if (ret.size() == 0) {
			return new BigDecimal("0");
		} else {
			return sum.divide(new BigDecimal(ret.size()), SysConst.DEFAULT_SCALE, RoundingMode.HALF_EVEN);
		}
	}

	public List<MarketElement> findListByElementAndPeriod(PriceIndex element, Date Start, Date End) {
		return marketElementRepository.findListByElementAndPeriodOrderByDate(element, Start, End);
	}

	public List<MarketElement> findByElementAndBeforeIndex(Integer element_id, String Day, Integer number) {
		return marketElementRepository.findByElementAndBeforeIndex(element_id, Day, number);
	}

	public List<MarketElement> findByElementAndAfterIndex(Integer element_id, String Day, Integer number) {
		return marketElementRepository.findByElementAndAfterIndex(element_id, Day, number);
	}

	public MarketElement findByDateAndAlement(String date, PriceIndex element) {
		return marketElementRepository.findByDateAndAlement(date, element);
	}

	public List<MarketElement> findByDate(Date before, Date now, int eId) {
		return marketElementRepository.findByDate(before, now, eId);
	}

	public List<MarketElement> findCurrnetMonthDataByElement(Integer element_id, String Month) {
		return marketElementRepository.findCurrnetMonthDataByElement(element_id, Month);

	}
	
	public void combineIndexGen() {
		List<PriceIndex> indexList = priceIndexService.findByPdfFileName("COMBINE");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		for(PriceIndex index:indexList) {
			List<MarketElement> elements = marketElementRepository.findByElementAndBeforeIndex(index.getId(), sdf.format(new Date()), 1);
			Date date = new Date();
			if(elements.size()>0) {
				date = elements.get(0).getDate();
			}else {
				Calendar cal = new GregorianCalendar();
			    cal.set(Calendar.DAY_OF_YEAR, 1);
				date = cal.getTime();
			}
			while(date.before(new Date())) {
				//从最后一天加一开始
				Calendar   calendar = new GregorianCalendar(); 
				calendar.setTime(date); 
				calendar.add(calendar.DATE,1);  
				date=calendar.getTime();  
				
				//复合指数计算
				if(index.getComponentCode().equalsIgnoreCase("PMAVG")) {
					MarketElement P62 = marketElementRepository.findByDateAndElementID(sdf.format(date), ItemConstants.Platts_62);
					MarketElement MS62 = marketElementRepository.findByDateAndElementID(sdf.format(date), ItemConstants.MS_62);
					if(P62!=null&&P62.getValue()!=null&&MS62!=null&&MS62.getValue()!=null) {
						MarketElement PMAVG = new MarketElement();
						PMAVG.setElement(index);
						PMAVG.setValue(P62.getValue().add(MS62.getValue()).divide(new BigDecimal(2), index.getPrecision(), BigDecimal.ROUND_HALF_UP));
						PMAVG.setDate(P62.getDate());
						marketElementRepository.save(PMAVG);
					}
				}else if(index.getComponentCode().equalsIgnoreCase("AMAVG")) {
					MarketElement A62 = marketElementRepository.findByDateAndElementID(sdf.format(date), ItemConstants.ARGUS_62);
					MarketElement MS62 = marketElementRepository.findByDateAndElementID(sdf.format(date), ItemConstants.MS_62);
					if(A62!=null&&A62.getValue()!=null&&MS62!=null&&MS62.getValue()!=null) {
						MarketElement AMAVG = new MarketElement();
						AMAVG.setElement(index);
						AMAVG.setValue(A62.getValue().add(MS62.getValue()).divide(new BigDecimal(2), index.getPrecision(), BigDecimal.ROUND_HALF_UP));
						AMAVG.setDate(A62.getDate());
						marketElementRepository.save(AMAVG);
					}
				}else if(index.getComponentCode().equalsIgnoreCase("DIFF6562")) {
					MarketElement P62 = marketElementRepository.findByDateAndElementID(sdf.format(date), ItemConstants.Platts_62);
					MarketElement P65 = marketElementRepository.findByDateAndElementID(sdf.format(date), ItemConstants.Platts_65);
					if(P62!=null&&P62.getValue()!=null&&P65!=null&&P65.getValue()!=null) {
						MarketElement DIFF6562 = new MarketElement();
						DIFF6562.setElement(index);
						DIFF6562.setValue(P65.getValue().subtract(P62.getValue()));
						DIFF6562.setDate(P62.getDate());
						marketElementRepository.save(DIFF6562);
					}
				}else if(index.getComponentCode().equalsIgnoreCase("DIFF6562VIU")) {
					MarketElement P62 = marketElementRepository.findByDateAndElementID(sdf.format(date), ItemConstants.Platts_62);
					MarketElement P65 = marketElementRepository.findByDateAndElementID(sdf.format(date), ItemConstants.Platts_65);
					MarketElement VIU = marketElementRepository.findByDateAndElementID(sdf.format(date), ItemConstants.Platts_VIU);
					if(P62!=null&&P62.getValue()!=null&&P65!=null&&P65.getValue()!=null&&VIU!=null&&VIU.getValue()!=null) {
						MarketElement DIFF6562VIU = new MarketElement();
						DIFF6562VIU.setElement(index);
						DIFF6562VIU.setValue(P65.getValue().subtract(P62.getValue()).subtract(VIU.getValue().multiply(new BigDecimal(3))));
						DIFF6562VIU.setDate(P62.getDate());
						marketElementRepository.save(DIFF6562VIU);
					}
				}else if(index.getComponentCode().equalsIgnoreCase("MMAVG")) {
					MarketElement M62 = marketElementRepository.findByDateAndElementID(sdf.format(date), ItemConstants.MB_62);
					MarketElement MS62 = marketElementRepository.findByDateAndElementID(sdf.format(date), ItemConstants.MS_62);
					if(M62!=null&&M62.getValue()!=null&&MS62!=null&&MS62.getValue()!=null) {
						MarketElement MMAVG = new MarketElement();
						MMAVG.setElement(index);
						MMAVG.setValue(M62.getValue().add(MS62.getValue()).divide(new BigDecimal(2), index.getPrecision(), BigDecimal.ROUND_HALF_UP));
						MMAVG.setDate(M62.getDate());
						marketElementRepository.save(MMAVG);
					}
				}
			}
		}
	}
}
