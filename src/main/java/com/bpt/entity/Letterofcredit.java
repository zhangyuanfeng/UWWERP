package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;
import java.util.List;


/**
 * The persistent class for the letterofcredit database table.
 * 
 */
@Entity
@NamedQuery(name="Letterofcredit.findAll", query="SELECT l FROM Letterofcredit l")
public class Letterofcredit implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	@Column(name="counterparty_id")
	private int counterpartyId;

	@Temporal(TemporalType.DATE)
	@Column(name="effective_date")
	private Date effectiveDate;

	@Temporal(TemporalType.DATE)
	@Column(name="expiry_date")
	private Date expiryDate;

	@Column(name="issue_bank_id")
	private int issueBankId;

	@Column(name="lc_amount")
	private double lcAmount;

	@Column(name="lc_currency_id")
	private int lcCurrencyId;

	@Temporal(TemporalType.DATE)
	@Column(name="lc_date")
	private Date lcDate;

	@Column(name="lc_display_id")
	private String lcDisplayId;

	@Column(name="lc_short_desc")
	private String lcShortDesc;

	@Column(name="lc_type_id")
	private int lcTypeId;

	@Column(name="status_id")
	private int statusId;

	//bi-directional many-to-one association to LcResourceMapping
	@OneToMany(mappedBy="letterofcredit")
	private List<LcResourceMapping> lcResourceMappings;

	public Letterofcredit() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getCounterpartyId() {
		return this.counterpartyId;
	}

	public void setCounterpartyId(int counterpartyId) {
		this.counterpartyId = counterpartyId;
	}

	public Date getEffectiveDate() {
		return this.effectiveDate;
	}

	public void setEffectiveDate(Date effectiveDate) {
		this.effectiveDate = effectiveDate;
	}

	public Date getExpiryDate() {
		return this.expiryDate;
	}

	public void setExpiryDate(Date expiryDate) {
		this.expiryDate = expiryDate;
	}

	public int getIssueBankId() {
		return this.issueBankId;
	}

	public void setIssueBankId(int issueBankId) {
		this.issueBankId = issueBankId;
	}

	public double getLcAmount() {
		return this.lcAmount;
	}

	public void setLcAmount(double lcAmount) {
		this.lcAmount = lcAmount;
	}

	public int getLcCurrencyId() {
		return this.lcCurrencyId;
	}

	public void setLcCurrencyId(int lcCurrencyId) {
		this.lcCurrencyId = lcCurrencyId;
	}

	public Date getLcDate() {
		return this.lcDate;
	}

	public void setLcDate(Date lcDate) {
		this.lcDate = lcDate;
	}

	public String getLcDisplayId() {
		return this.lcDisplayId;
	}

	public void setLcDisplayId(String lcDisplayId) {
		this.lcDisplayId = lcDisplayId;
	}

	public String getLcShortDesc() {
		return this.lcShortDesc;
	}

	public void setLcShortDesc(String lcShortDesc) {
		this.lcShortDesc = lcShortDesc;
	}

	public int getLcTypeId() {
		return this.lcTypeId;
	}

	public void setLcTypeId(int lcTypeId) {
		this.lcTypeId = lcTypeId;
	}

	public int getStatusId() {
		return this.statusId;
	}

	public void setStatusId(int statusId) {
		this.statusId = statusId;
	}

	public List<LcResourceMapping> getLcResourceMappings() {
		return this.lcResourceMappings;
	}

	public void setLcResourceMappings(List<LcResourceMapping> lcResourceMappings) {
		this.lcResourceMappings = lcResourceMappings;
	}

	public LcResourceMapping addLcResourceMapping(LcResourceMapping lcResourceMapping) {
		getLcResourceMappings().add(lcResourceMapping);
		lcResourceMapping.setLetterofcredit(this);

		return lcResourceMapping;
	}

	public LcResourceMapping removeLcResourceMapping(LcResourceMapping lcResourceMapping) {
		getLcResourceMappings().remove(lcResourceMapping);
		lcResourceMapping.setLetterofcredit(null);

		return lcResourceMapping;
	}

}