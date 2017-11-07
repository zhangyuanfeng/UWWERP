package com.bpt.service;

import java.util.List;
import java.util.StringJoiner;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.repository.ActivityControlRepository;
import com.bpt.repository.ArrivalNoticeRepository;
import com.bpt.repository.LCResourceRepository;
import com.bpt.repository.UserMemeberRepository;
import com.bpt.ui.view.finance.noticeofarrival.NoticeArrivalResponse;
import com.vaadin.server.VaadinSession;

@Service
public class ActivityControlService {

	@Autowired
	private ActivityControlRepository activityControlRepository;

	public ActivityControl findById(Integer id) {
		return activityControlRepository.findById(id);

	}
	
	public String findByTeamIdAndProcessName(CompanyTeam teamId,String processName) {
		ActivityControl activityControl = activityControlRepository.findByTeamIdAndProcessName(teamId,processName);
		if(activityControl!=null)
			return activityControl.getFlowName();
		else
			return null;

	}

	public List<ActivityControl> findAll() {
		return (List<ActivityControl>) activityControlRepository.findAll();
	}

}
