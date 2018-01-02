package com.bpt.service;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.repository.ArrivalNoticeRepository;
import com.bpt.repository.LCResourceRepository;
import com.bpt.repository.UserMemeberRepository;
import com.bpt.ui.view.finance.noticeofarrival.NoticeArrivalResponse;
import com.constant.ItemEnum;
import com.vaadin.server.VaadinSession;

@Service
public class ArrivalNoticeService {

	@Autowired
	private ArrivalNoticeRepository arrivalNoticeRepository;
	@Autowired
	private LCResourceRepository lcResourceRepository;
	@Autowired
	private UserMemeberRepository userMemberRepository;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private JdbcTemplate jdbcTemplate;

	public ArrivalNotice save(ArrivalNotice arrivalNotice) {
		return arrivalNoticeRepository.save(arrivalNotice);

	}

	public ArrivalNotice findById(Integer id) {
		return arrivalNoticeRepository.findById(id);

	}

	public List<ArrivalNotice> findAll() {
		return (List<ArrivalNotice>) arrivalNoticeRepository.findAll();
	}

	// 用于替代Repository中的同名方法，其数值不正确，一千个为什么
	private List<ArrivalNotice> findByNotCompletePaymentOrderByCreateDateDesc() {
		String sql = "select a.id from arrival_notice a LEFT JOIN contract_payment p ON p.id = a.payment_id"
				+ " where (p.id is null or p.payment_status != "
				+ ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getItem().getId().toString()
				+ " ) ORDER BY a.payment_due_date desc";
		List<Integer> ids = jdbcTemplate.queryForList(sql, Integer.class);

		return (List<ArrivalNotice>) arrivalNoticeRepository.findAll(ids);
	}

	public List<NoticeArrivalResponse> findAllResponse() {
		List<ArrivalNotice> list = (List<ArrivalNotice>) arrivalNoticeRepository.findAllByOrderByCreateDateDesc();
		List<NoticeArrivalResponse> responseList = new ArrayList<>();
		List<ArrivalNotice> list = findByNotCompletePaymentOrderByCreateDateDesc();

		List<NoticeArrivalResponse> responseList = new Vector<>();
		User user = getCurrentUser();
		List<CompanyTeam> teamList = userMemberRepository.findTeamByUser(user);
		CompanyTeam financeTeam = new CompanyTeam();

		financeTeam.setId(3);
		UserMemeber financeMember = userMemberRepository.findByUserAndTeam(user, financeTeam);

		Boolean isFiance = false;
		if (financeMember != null) {
			isFiance = true;
		}

		CompanyTeam riskTeam = new CompanyTeam();
		riskTeam.setId(1);
		UserMemeber riskMember = userMemberRepository.findByUserAndTeam(user, riskTeam);
		Boolean isRisk = false;

		if (riskMember != null) {
			isRisk = true;
		}

		for (ArrivalNotice item : list) {
			NoticeArrivalResponse response = new NoticeArrivalResponse();

			if (item.getContractId() != null) {
				if (!isFiance && !isRisk) {
					CompanyTeam profitTeam = item.getContractId().getProfitCenter();
					CompanyTeam operateTeam = item.getContractId().getCostCenter();
					if (!teamList.contains(profitTeam) && !teamList.contains(operateTeam)) {
						continue;
					}
				}
				response.setContractRef(item.getContractId().getContractId());
			}

			if (item.getLcId() != null) {
				response.setLcReference(item.getLcId().getLcReference());
				List<LcResourceMapping> lcresourceMappings = lcResourceRepository.findByLetterofcredit(item.getLcId());
				StringJoiner result = new StringJoiner("/");
				StringJoiner vessel = new StringJoiner("/");
				for (LcResourceMapping lcmap : lcresourceMappings) {
					result.add(lcmap.getResource().getResourceRef());

					List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
							.findByContractresourceAndEventId(lcmap.getResource(),
									ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());

					if (contractShipmentEvents.size() > 0) {
						ContractShipmentEvent contractShipmentEvent = contractShipmentEvents.get(0);
						if (contractShipmentEvent.getVessel() != null) {
							vessel.add(contractShipmentEvent.getVessel().getName());
						}
					}
				}
				response.setResourceRef(result.toString());
				response.setVesselName(vessel.toString());
			}
			if (item.getOperatorId() != null) {
				response.setNoticeOperatorUserName(item.getOperatorId().getUserid());
			}
			if (item.getNotice() != null) {
				response.setNoticeUserName(item.getNotice().getUserid());
			}
			if (item.getPayment() != null) {
				response.setPaymentStatusName(item.getPayment().getPaymentStatus().getName());
			}
			response.setId(item.getId());
			response.setNoticeDate(item.getNoticeDate());
			response.setCreateDate(item.getCreateDate());
			response.setPaymentDueDate(item.getPaymentDueDate());
			responseList.add(response);
		}

		return responseList;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
