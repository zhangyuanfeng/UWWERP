package com.bpt.service;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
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

	// �������Repository�е�ͬ������������ֵ����ȷ��һǧ��Ϊʲô
	private List<ArrivalNotice> findByNotCompletePaymentOrderByCreateDateDesc() {
		List<ArrivalNotice> ids = arrivalNoticeRepository.findAllByOrderByPaymentDueDateDesc();
		return ids;
	}

	public List<NoticeArrivalResponse> findAllResponse() {
		List<Item> itemList = new Vector();
		
		itemList.add(ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getItem());
		itemList.add(ItemEnum.getInstance().PAYMENT_STATUS_CANCEL.getItem());
		
		List<ArrivalNotice> list = arrivalNoticeRepository.findByPaymentIsNullOrderByPaymentDueDateDesc();
		
		System.out.println("Null List:"+list.size());
		
		list.addAll(arrivalNoticeRepository.findByNotCompleteCancelPaymentOrderByPaymentDueDate(itemList));
		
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
			
			if(item.getPayment()!=null&&(item.getPayment().getPaymentStatus().getId()== ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getItem().getId() ||
					item.getPayment().getPaymentStatus().getId()== ItemEnum.getInstance().PAYMENT_STATUS_CANCEL.getItem().getId())){
				continue;
			}

			if (item.getContractId() != null) {
				if (!isFiance && !isRisk) {
					CompanyTeam profitTeam = item.getContractId().getProfitCenter();
					CompanyTeam operateTeam = item.getContractId().getCostCenter();
					if (!teamList.contains(profitTeam) && !teamList.contains(operateTeam)) {
						continue;
					}
				}
				response.setContractRef(item.getContractId().getContractId());
				response.setContractOperatorUserName(item.getContractId().getOperationUserId().getName());
			}

			if (item.getLcId() != null) {
				response.setLcReference(item.getLcId().getLcReference());
				List<LcResourceMapping> lcresourceMappings = lcResourceRepository.findByLetterofcredit(item.getLcId());
				StringJoiner result = new StringJoiner("/");
				StringJoiner vessel = new StringJoiner("/");
				for (LcResourceMapping lcmap : lcresourceMappings) {
					result.add(lcmap.getResource().getResourceRef());
					vessel.add(lcmap.getResource().getShipName());
//					List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
//							.findByContractresourceAndEventId(lcmap.getResource(),
//									ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
//
//					if (contractShipmentEvents.size() > 0) {
//						ContractShipmentEvent contractShipmentEvent = contractShipmentEvents.get(0);
//						if (contractShipmentEvent.getVessel() != null) {
//							vessel.add(contractShipmentEvent.getVessel().getName());
//						}
//					}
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
