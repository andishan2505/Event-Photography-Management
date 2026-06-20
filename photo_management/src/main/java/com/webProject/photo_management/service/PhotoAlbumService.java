package com.webProject.photo_management.service;

import com.webProject.photo_management.model.Booking;
import com.webProject.photo_management.model.PhotoAlbum;
import com.webProject.photo_management.repository.PhotoAlbumRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PhotoAlbumService {

	private final PhotoAlbumRepository photoAlbumRepository;
	private final BookingService bookingService;

	public PhotoAlbumService(PhotoAlbumRepository photoAlbumRepository, BookingService bookingService) {
		this.photoAlbumRepository = photoAlbumRepository;
		this.bookingService = bookingService;
	}

	@Transactional
	public PhotoAlbum createAlbum(Long bookingId, String title, String description) {
		Booking booking = bookingService.getBookingById(bookingId)
			.orElseThrow(() -> new IllegalArgumentException("Booking not found"));
		
		PhotoAlbum album = new PhotoAlbum(booking, title, description);
		album.setCreatedDate(LocalDateTime.now());
		
		return photoAlbumRepository.save(album);
	}

	@Transactional
	public PhotoAlbum createStandaloneAlbum(String title, String description) {
		try {
			// Create album without booking requirement
			PhotoAlbum album = new PhotoAlbum();
			album.setTitle(title);
			album.setDescription(description);
			album.setCreatedDate(LocalDateTime.now());
			// Set booking to null for standalone albums
			album.setBooking(null);
			
			return photoAlbumRepository.save(album);
		} catch (Exception e) {
			// If database constraint still exists, provide helpful error message
			if (e.getMessage().contains("booking_id") && e.getMessage().contains("cannot be null")) {
				throw new IllegalArgumentException("Database constraint error: The albums table still requires a booking_id. Please run the database migration script to allow standalone albums. See: src/main/resources/db/fix_albums_constraint.sql");
			}
			throw e;
		}
	}

	public List<PhotoAlbum> getAlbumsByBooking(Long bookingId) {
		return photoAlbumRepository.findByBookingIdOrderByCreatedDateDesc(bookingId);
	}

	public List<PhotoAlbum> getAlbumsByClient(Long clientId) {
		return photoAlbumRepository.findByClientIdOrderByCreatedDateDesc(clientId);
	}

	public List<PhotoAlbum> getAlbumsByPhotographer(Long photographerId) {
		return photoAlbumRepository.findByPhotographerIdOrderByCreatedDateDesc(photographerId);
	}

	public Optional<PhotoAlbum> getAlbumById(Long id) {
		return photoAlbumRepository.findById(id);
	}

	@Transactional
	public PhotoAlbum updateAlbum(Long id, String title, String description) {
		PhotoAlbum album = photoAlbumRepository.findById(id)
			.orElseThrow(() -> new IllegalArgumentException("Album not found"));
		
		album.setTitle(title);
		album.setDescription(description);
		
		return photoAlbumRepository.save(album);
	}

	@Transactional
	public void deleteAlbum(Long id) {
		PhotoAlbum album = photoAlbumRepository.findById(id)
			.orElseThrow(() -> new IllegalArgumentException("Album not found"));
		
		photoAlbumRepository.delete(album);
	}

	public Long getAlbumCountByBooking(Long bookingId) {
		return photoAlbumRepository.countByBookingId(bookingId);
	}

	public List<PhotoAlbum> getAllAlbums() {
		return photoAlbumRepository.findAll();
	}
}
