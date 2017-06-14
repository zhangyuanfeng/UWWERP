package com.bpt.ui.view.physical.Contract.LC.template;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.ui.view.physical.Contract.LC.LcInfoCard;
import com.constant.StringConstants;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class BrowseAmendLC extends Window {

	private ApplicationContext context;
	private LcInfoCard lcInfoCard;

	public BrowseAmendLC(@Autowired ApplicationContext context) {
		super();

		this.context = context;
		initUI();
	}

	private void initUI() {
		center();
		setModal(true);
		setCaption(StringConstants.Browse);
		setHeight("600px");

		Panel panel = new Panel();
		panel.setSizeFull();
		setContent(panel);

		lcInfoCard = context.getBean(LcInfoCard.class);
		panel.setContent(lcInfoCard);
	}

	public void initData(LetterofcreditHist letterofcreditHist) {

		Letterofcredit lc = buildLetterofcredit(letterofcreditHist);
		lcInfoCard.initData(lc);
	}

	private Letterofcredit buildLetterofcredit(LetterofcreditHist letterofcreditHist) {
		Letterofcredit lc = new Letterofcredit();
		lc.setCounterparty(letterofcreditHist.getCounterparty());		
		lc.setEffectiveDate(letterofcreditHist.getEffectiveDate());
		lc.setExpiryDate(letterofcreditHist.getExpiryDate());
		lc.setRequestDate(letterofcreditHist.getRequestDate());
		lc.setIssueBank(letterofcreditHist.getIssueBank());
		lc.setLcAmount(letterofcreditHist.getLcAmount());
		lc.setLcCurrency(letterofcreditHist.getLcCurrency());
		lc.setLcDate(letterofcreditHist.getLcDate());
		lc.setLcReference(letterofcreditHist.getLcReference());
		lc.setLcShortDesc(letterofcreditHist.getLcShortDesc());
		lc.setLcType(letterofcreditHist.getLcType());
		lc.setStatus(letterofcreditHist.getStatus());
		lc.setLegalEntity(letterofcreditHist.getLegalEntity());
		lc.setTag(letterofcreditHist.getTag());
		lc.setDocCredit(letterofcreditHist.getDocCredit());
		lc.setSightUsance(letterofcreditHist.getSightUsance());
		lc.setBackToBack(letterofcreditHist.getBackToBack());
		lc.setRedClause(letterofcreditHist.getRedClause());
		lc.setImported(letterofcreditHist.getImported());
		lc.setFormOfCredit(letterofcreditHist.getFormOfCredit());
		lc.setApplicant(letterofcreditHist.getApplicant());
		lc.setApplicationRule(letterofcreditHist.getApplicationRule());
		lc.setReImbursement(letterofcreditHist.getReImbursement());
		lc.setDayType(letterofcreditHist.getDayType());
		lc.setHolidayType(letterofcreditHist.getHolidayType());
		lc.setRevolvingLC(letterofcreditHist.getRevolvingLC());
		lc.setExternalRef(letterofcreditHist.getExternalRef());;
		lc.setConfirmingBank(letterofcreditHist.getConfirmingBank());
		lc.setAdvisingBank(letterofcreditHist.getAdvisingBank());
		lc.setReimbursingBank(letterofcreditHist.getReimbursingBank());
		lc.setNegotiatingBank(letterofcreditHist.getNegotiatingBank());
		lc.setAvailableBy(letterofcreditHist.getAvailableBy());
		lc.setPaymentAssured(letterofcreditHist.getPaymentAssured());
		lc.setUsanceDays(letterofcreditHist.getUsanceDays());
		lc.setRedClauseAmount(letterofcreditHist.getRedClauseAmount());
		lc.setPositiveTolerance(letterofcreditHist.getPositiveTolerance());
		lc.setNegativeTolerance(letterofcreditHist.getNegativeTolerance());
		lc.setDocPresentationDays(letterofcreditHist.getDocPresentationDays());
		lc.setPresentation(letterofcreditHist.getPresentation());
		lc.setPresentationBasis(letterofcreditHist.getPresentationBasis());
		lc.setPartialShipmentAllowed(letterofcreditHist.getPartialShipmentAllowed());
		lc.setTranshipmentAllowed(letterofcreditHist.getTranshipmentAllowed());
		lc.setChargesAccount(letterofcreditHist.getChargesAccount());
		lc.setCreateBy(letterofcreditHist.getCreateBy());
		lc.setCreateTime(letterofcreditHist.getCreateTime());
		lc.setUpdateBy(letterofcreditHist.getUpdateBy());
		lc.setUpdateTime(letterofcreditHist.getUpdateTime());
		lc.setLcAmountCalculation(letterofcreditHist.getLcAmountCalculation());
		lc.setAnnualInterestRate(letterofcreditHist.getAnnualInterestRate());
		lc.setPlaceOfExpiry(letterofcreditHist.getPlaceOfExpiry());
		lc.setLatestOpenDate(letterofcreditHist.getLatestOpenDate());
		lc.setLatestShipmentDate(letterofcreditHist.getLatestShipmentDate());
		lc.setExpiryDateDesc(letterofcreditHist.getExpiryDateDesc());
		lc.setDueDate(letterofcreditHist.getDueDate());
		lc.setDocReciveDate(letterofcreditHist.getDocReciveDate());
		lc.setActualLCExpiryDate(letterofcreditHist.getActualLCExpiryDate());
		lc.setAvailableByBank(letterofcreditHist.getAvailableByBank());;
		lc.setEditTimes(letterofcreditHist.getEditTimes());
			
		return lc;
	}

}
