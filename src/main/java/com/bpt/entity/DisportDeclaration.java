package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;


/**
 * The persistent class for the ladingbill database table.
 * 
 */
@Entity
@Table(name="disport_declaration")
@NamedQuery(name="DisportDeclaration.findAll", query="SELECT l FROM DisportDeclaration l")
public class DisportDeclaration implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Double quantity;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="resource_id")
	private Contractresource resource;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="port_id")
	private Port port;
	
	@Temporal(TemporalType.DATE)
	@Column(name="create_time")
	private Date createTime;
		
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="vessel")
	private Ship vessel;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="disport_agent")
	private Company disportAgent;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="agent_nominator")
	private Company agentNominator;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="create_by")
	private User createBy;
	
	
	public DisportDeclaration() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Double getQuantity() {
		return quantity;
	}

	public void setQuantity(Double quantity) {
		this.quantity = quantity;
	}

	public Contractresource getResource() {
		return resource;
	}

	public void setResource(Contractresource resource) {
		this.resource = resource;
	}

	public Port getPort() {
		return port;
	}

	public void setPort(Port port) {
		this.port = port;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Ship getVessel() {
		return vessel;
	}

	public void setVessel(Ship vessel) {
		this.vessel = vessel;
	}

	public Company getDisportAgent() {
		return disportAgent;
	}

	public void setDisportAgent(Company disportAgent) {
		this.disportAgent = disportAgent;
	}

	public Company getAgentNominator() {
		return agentNominator;
	}

	public void setAgentNominator(Company agentNominator) {
		this.agentNominator = agentNominator;
	}

	public User getCreateBy() {
		return createBy;
	}

	public void setCreateBy(User createBy) {
		this.createBy = createBy;
	}


}