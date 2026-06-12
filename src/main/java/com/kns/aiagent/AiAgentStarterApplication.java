package com.kns.aiagent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class AiAgentStarterApplication {

	private static final Logger log = LoggerFactory.getLogger(AiAgentStarterApplication.class);

	private final Environment env;

	public AiAgentStarterApplication(Environment env) {
		this.env = env;
	}

	public static void main(String[] args) {
		SpringApplication.run(AiAgentStarterApplication.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void onReady() {
		String port        = env.getProperty("server.port", "8080");
		String contextPath = env.getProperty("server.servlet.context-path", "");
		log.info("==========================================================");
		log.info("  Application is ready!");
		log.info("  Homepage : http://localhost:{}{}/", port, contextPath);
		log.info("  Chat API : http://localhost:{}{}/api/chat", port, contextPath);
		log.info("==========================================================");
	}

}

