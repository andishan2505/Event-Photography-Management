package com.webProject.photo_management.controller;

import com.webProject.photo_management.model.Event;
import com.webProject.photo_management.model.Feedback;
import com.webProject.photo_management.service.EventService;
import com.webProject.photo_management.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

	private final EventService eventService;
	private final FeedbackService feedbackService;

	@Autowired
	public HomeController(EventService eventService, FeedbackService feedbackService) {
		this.eventService = eventService;
		this.feedbackService = feedbackService;
	}

	@GetMapping("/")
	public String index(Model model) {
		List<Event> activeEvents = eventService.getActiveEvents();
		List<Feedback> recentFeedback = feedbackService.getAllFeedback();
		
		// Limit to 6 most recent feedback for homepage display
		if (recentFeedback.size() > 6) {
			recentFeedback = recentFeedback.subList(0, 6);
		}
		
		model.addAttribute("events", activeEvents);
		model.addAttribute("feedbacks", recentFeedback);
		return "index";
	}
}


