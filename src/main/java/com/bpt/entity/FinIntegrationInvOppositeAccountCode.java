package com.bpt.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity(name = "fin_integration_inv_opposite_account_code")
public class FinIntegrationInvOppositeAccountCode {

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Column(name="id")
	private Integer id;
	private String accountCode;
	private String description;
	private String incoterm;
	private String costType;
	private String buySell;
	private String brand;
	private String settlementCounterPartyCountry;
	private String supplierCounterParty;
	private String brandCountry;
	
	public FinIntegrationInvOppositeAccountCode(){
		
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getAccountCode() {
		return accountCode;
	}

	public void setAccountCode(String accountCode) {
		this.accountCode = accountCode;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getIncoterm() {
		return incoterm;
	}

	public void setIncoterm(String incoterm) {
		this.incoterm = incoterm;
	}

	public String getCostType() {
		return costType;
	}

	public void setCostType(String costType) {
		this.costType = costType;
	}

	public String getBuySell() {
		return buySell;
	}

	public void setBuySell(String buySell) {
		this.buySell = buySell;
	}

	public String getBrand() {
		return brand;
	}

	public void setBrand(String brand) {
		this.brand = brand;
	}

	public String getSettlementCounterPartyCountry() {
		return settlementCounterPartyCountry;
	}

	public void setSettlementCounterPartyCountry(String settlementCounterPartyCountry) {
		this.settlementCounterPartyCountry = settlementCounterPartyCountry;
	}

	public String getSupplierCounterParty() {
		return supplierCounterParty;
	}

	public void setSupplierCounterParty(String supplierCounterParty) {
		this.supplierCounterParty = supplierCounterParty;
	}

	public String getBrandCountry() {
		return brandCountry;
	}

	public void setBrandCountry(String brandCountry) {
		this.brandCountry = brandCountry;
	}
	
}
