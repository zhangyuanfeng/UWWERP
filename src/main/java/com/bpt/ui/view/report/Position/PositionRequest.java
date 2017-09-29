package com.bpt.ui.view.report.Position;

import java.util.Date;
import java.util.List;
import java.util.Set;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;

public class PositionRequest {

	private Set<Item> commodityGroup;
	private Set<CompanyTeam> profitCenter;
	private Set<Commodity> commodity;
	private Set<Company> counterpartyBuyer;
	private Set<Company> counterpartySeller;
	private Date qpMonthStart;
	private Date qpMonthEnd;


	public Set<Item> getCommodityGroup() {
		return commodityGroup;
	}

	public void setCommodityGroup(Set<Item> commodityGroup) {
		this.commodityGroup = commodityGroup;
	}

	public Set<CompanyTeam> getProfitCenter() {
		return profitCenter;
	}

	public void setProfitCenter(Set<CompanyTeam> profitCenter) {
		this.profitCenter = profitCenter;
	}

	public Set<Commodity> getCommodity() {
		return commodity;
	}

	public void setCommodity(Set<Commodity> commodity) {
		this.commodity = commodity;
	}

	public Set<Company> getCounterpartyBuyer() {
		return counterpartyBuyer;
	}

	public void setCounterpartyBuyer(Set<Company> counterpartyBuyer) {
		this.counterpartyBuyer = counterpartyBuyer;
	}

	public Set<Company> getCounterpartySeller() {
		return counterpartySeller;
	}

	public void setCounterpartySeller(Set<Company> counterpartySeller) {
		this.counterpartySeller = counterpartySeller;
	}

	public Date getQpMonthStart() {
		return qpMonthStart;
	}

	public void setQpMonthStart(Date qpMonthStart) {
		this.qpMonthStart = qpMonthStart;
	}

	public Date getQpMonthEnd() {
		return qpMonthEnd;
	}

	public void setQpMonthEnd(Date qpMonthEnd) {
		this.qpMonthEnd = qpMonthEnd;
	}

}
