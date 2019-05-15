package com.bpt.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.MarketElement;
import com.bpt.entity.PriceIndex;
import com.bpt.repositorySHARE.MarketElementRepository;
import com.bpt.util.ObjectUtils;
import com.constant.SysConst;

@Service
public class MarketElementService {

	@Autowired
	private MarketElementRepository marketElementRepository;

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
			return new BigDecimal("0");
		} else {
			// sum.setScale(9, RoundingMode.HALF_EVEN);
			// sum.divide(new BigDecimal(ret.size()),RoundingMode.HALF_EVEN);
//			if(element.getPrecision()==null) {
				return sum.divide(new BigDecimal(ret.size()), SysConst.DEFAULT_SCALE, RoundingMode.HALF_UP);
//			}else {
//				return sum.divide(new BigDecimal(ret.size()), element.getPrecision(), RoundingMode.HALF_UP);
//			}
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
}
