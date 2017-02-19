package com.bpt.ui.view.activiti.image;

import java.io.InputStream;

import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.Image;

@Component
@Scope("prototype")
public class ProcessDefinitionImage {

	@Autowired
	private RepositoryService repositoryService;

	private String key;

	public ProcessDefinitionImage(String key) {
		this.key = key;
	}

	public Image getImage() {
		ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(key)
				.latestVersion().singleResult();

		String diagramResourceName = processDefinition.getDiagramResourceName();
		InputStream inputStream = repositoryService.getResourceAsStream(processDefinition.getDeploymentId(),
				diagramResourceName);

		@SuppressWarnings("serial")
		Image image = new Image("", new StreamResource(new StreamSource() {

			@Override
			public InputStream getStream() {
				return inputStream;
			}
		}, processDefinition.getName()));

		return image;
	}

}
