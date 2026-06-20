package com.webProject.photo_management.service;

import com.webProject.photo_management.model.Booking;
import com.webProject.photo_management.model.BookingStatus;
import com.webProject.photo_management.model.Event;
import com.webProject.photo_management.model.Role;
import com.webProject.photo_management.model.User;
import com.webProject.photo_management.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

	private final BookingRepository bookingRepository;
	private final UserService userService;
	private final EventService eventService;

	public BookingService(BookingRepository bookingRepository, UserService userService, EventService eventService) {
		this.bookingRepository = bookingRepository;
		this.userService = userService;
		this.eventService = eventService;
	}

	@Transactional
	public Booking createBooking(Long eventId, Long clientId, Long photographerId) {
		Event event = eventService.getEventById(eventId)
			.orElseThrow(() -> new IllegalArgumentException("Event not found"));
		
		User client = userService.findById(clientId)
			.orElseThrow(() -> new IllegalArgumentException("Client not found"));
		
		User photographer = null;
		if (photographerId != null) {
			photographer = userService.findById(photographerId)
				.orElseThrow(() -> new IllegalArgumentException("Photographer not found"));
		}
		
		Booking booking = new Booking(event, client, photographer);
		booking.setStatus(BookingStatus.PENDING);
		booking.setCreatedDate(LocalDateTime.now());
		booking.setUpdatedDate(LocalDateTime.now());
		
		return bookingRepository.save(booking);
	}

	@Transactional
	public Booking updateBookingStatus(Long bookingId, BookingStatus status) {
		Booking booking = bookingRepository.findById(bookingId)
			.orElseThrow(() -> new IllegalArgumentException("Booking not found"));
		
		booking.setStatus(status);
		booking.setUpdatedDate(LocalDateTime.now());
		
		return bookingRepository.save(booking);
	}

	@Transactional
	public Booking assignPhotographer(Long bookingId, Long photographerId) {
		Booking booking = bookingRepository.findById(bookingId)
			.orElseThrow(() -> new IllegalArgumentException("Booking not found"));
		
		User photographer = userService.findById(photographerId)
			.orElseThrow(() -> new IllegalArgumentException("Photographer not found"));
		
		booking.setPhotographer(photographer);
		booking.setUpdatedDate(LocalDateTime.now());
		
		return bookingRepository.save(booking);
	}

	public List<Booking> getBookingsByClient(Long clientId) {
		return bookingRepository.findByClientId(clientId);
	}

	public List<Booking> getBookingsByPhotographer(Long photographerId) {
		return bookingRepository.findByPhotographerId(photographerId);
	}

	public List<Booking> getAllBookings() {
		return bookingRepository.findAll();
	}

	public Optional<Booking> getBookingById(Long id) {
		return bookingRepository.findById(id);
	}

	public List<Booking> getBookingsByStatus(BookingStatus status) {
		return bookingRepository.findByStatus(status);
	}

	public List<User> getPhotographers() {
		return userService.findByRole(Role.PHOTOGRAPHER);
	}
}