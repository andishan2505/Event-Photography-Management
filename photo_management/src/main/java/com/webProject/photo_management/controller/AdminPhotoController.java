package com.webProject.photo_management.controller;

import com.webProject.photo_management.model.Booking;
import com.webProject.photo_management.model.Photo;
import com.webProject.photo_management.model.PhotoAlbum;
import com.webProject.photo_management.model.Role;
import com.webProject.photo_management.model.User;
import com.webProject.photo_management.service.BookingService;
import com.webProject.photo_management.service.DatabaseValidationService;
import com.webProject.photo_management.service.PhotoAlbumService;
import com.webProject.photo_management.service.PhotoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/photos")
public class AdminPhotoController {

	private final PhotoService photoService;
	private final PhotoAlbumService photoAlbumService;
	private final BookingService bookingService;
	private final DatabaseValidationService databaseValidationService;

	public AdminPhotoController(PhotoService photoService, PhotoAlbumService photoAlbumService, BookingService bookingService, DatabaseValidationService databaseValidationService) {
		this.photoService = photoService;
		this.photoAlbumService = photoAlbumService;
		this.bookingService = bookingService;
		this.databaseValidationService = databaseValidationService;
	}

	@GetMapping
	public String managePhotos(HttpSession session, Model model) {
		User user = (User) session.getAttribute("AUTH_USER");
		if (user == null || user.getRole() != Role.ADMIN) {
			return "redirect:/auth/login";
		}

		List<Photo> photos = photoService.getAllPhotos();
		List<PhotoAlbum> albums = photoAlbumService.getAllAlbums();

		model.addAttribute("photos", photos);
		model.addAttribute("albums", albums);
		model.addAttribute("user", user);
		return "admin/photo-management";
	}

	@GetMapping("/add")
	public String addPhotoForm(HttpSession session, Model model) {
		User user = (User) session.getAttribute("AUTH_USER");
		if (user == null || user.getRole() != Role.ADMIN) {
			return "redirect:/auth/login";
		}

		// Validate albums table exists
		if (!databaseValidationService.validateAlbumsTableExists()) {
			model.addAttribute("error", "Albums table not found. Please ensure the database schema is properly initialized.");
			model.addAttribute("user", user);
			return "admin/photo-add";
		}

		List<PhotoAlbum> albums = photoAlbumService.getAllAlbums();
		List<Booking> bookings = bookingService.getAllBookings();
		
		// Check if albums exist
		boolean hasAlbums = databaseValidationService.hasAlbums();
		long albumsCount = databaseValidationService.getAlbumsCount();
		
		model.addAttribute("albums", albums);
		model.addAttribute("bookings", bookings);
		model.addAttribute("hasAlbums", hasAlbums);
		model.addAttribute("albumsCount", albumsCount);
		model.addAttribute("user", user);
		
		if (!hasAlbums) {
			model.addAttribute("warning", "No albums found. You must create an album before uploading photos. Every photo must be assigned to an album.");
		}
		
		return "admin/photo-add";
	}

	@PostMapping("/add")
	public String addPhoto(@RequestParam Long albumId,
			@RequestParam("file") MultipartFile file,
			@RequestParam(required = false) String tags,
			@RequestParam(defaultValue = "false") Boolean watermark,
			HttpSession session,
			Model model) {
		User user = (User) session.getAttribute("AUTH_USER");
		if (user == null || user.getRole() != Role.ADMIN) {
			return "redirect:/auth/login";
		}

		try {
			// Validate album selection is mandatory
			if (albumId == null) {
				model.addAttribute("error", "Album selection is required. Every photo must be assigned to an album.");
				List<PhotoAlbum> albums = photoAlbumService.getAllAlbums();
				List<Booking> bookings = bookingService.getAllBookings();
				model.addAttribute("albums", albums);
				model.addAttribute("bookings", bookings);
				model.addAttribute("user", user);
				return "admin/photo-add";
			}

			// Validate file
			if (file.isEmpty()) {
				model.addAttribute("error", "Please select a file to upload");
				List<PhotoAlbum> albums = photoAlbumService.getAllAlbums();
				List<Booking> bookings = bookingService.getAllBookings();
				model.addAttribute("albums", albums);
				model.addAttribute("bookings", bookings);
				model.addAttribute("user", user);
				return "admin/photo-add";
			}

			if (!photoService.isValidImageFile(file)) {
				model.addAttribute("error", "Please upload a valid image file");
				List<PhotoAlbum> albums = photoAlbumService.getAllAlbums();
				List<Booking> bookings = bookingService.getAllBookings();
				model.addAttribute("albums", albums);
				model.addAttribute("bookings", bookings);
				model.addAttribute("user", user);
				return "admin/photo-add";
			}

			Photo photo = photoService.uploadPhoto(albumId, file, tags, watermark);
			return "redirect:/admin/photos";
		} catch (IOException e) {
			model.addAttribute("error", "Failed to upload file: " + e.getMessage());
			List<PhotoAlbum> albums = photoAlbumService.getAllAlbums();
			List<Booking> bookings = bookingService.getAllBookings();
			model.addAttribute("albums", albums);
			model.addAttribute("bookings", bookings);
			model.addAttribute("user", user);
			return "admin/photo-add";
		} catch (Exception e) {
			model.addAttribute("error", e.getMessage());
			List<PhotoAlbum> albums = photoAlbumService.getAllAlbums();
			List<Booking> bookings = bookingService.getAllBookings();
			model.addAttribute("albums", albums);
			model.addAttribute("bookings", bookings);
			model.addAttribute("user", user);
			return "admin/photo-add";
		}
	}

	@GetMapping("/edit/{id}")
	public String editPhotoForm(@PathVariable Long id, HttpSession session, Model model) {
		User user = (User) session.getAttribute("AUTH_USER");
		if (user == null || user.getRole() != Role.ADMIN) {
			return "redirect:/auth/login";
		}

		Photo photo = photoService.getPhotoById(id)
			.orElseThrow(() -> new IllegalArgumentException("Photo not found"));

		List<PhotoAlbum> albums = photoAlbumService.getAllAlbums();
		model.addAttribute("photo", photo);
		model.addAttribute("albums", albums);
		model.addAttribute("user", user);
		return "admin/photo-edit";
	}

	@PostMapping("/edit/{id}")
	public String updatePhoto(@PathVariable Long id,
			@RequestParam Long albumId,
			@RequestParam(required = false) String tags,
			@RequestParam(defaultValue = "false") Boolean watermark,
			HttpSession session,
			Model model) {
		User user = (User) session.getAttribute("AUTH_USER");
		if (user == null || user.getRole() != Role.ADMIN) {
			return "redirect:/auth/login";
		}

		try {
			Photo photo = photoService.getPhotoById(id)
				.orElseThrow(() -> new IllegalArgumentException("Photo not found"));

			// Update photo metadata
			photoService.updatePhoto(id, tags, watermark);

			// If album changed, update the album relationship
			if (!photo.getAlbum().getId().equals(albumId)) {
				photoService.updatePhotoAlbum(id, albumId);
			}

			return "redirect:/admin/photos";
		} catch (Exception e) {
			model.addAttribute("error", e.getMessage());
			Photo photo = photoService.getPhotoById(id).orElse(null);
			List<PhotoAlbum> albums = photoAlbumService.getAllAlbums();
			model.addAttribute("photo", photo);
			model.addAttribute("albums", albums);
			model.addAttribute("user", user);
			return "admin/photo-edit";
		}
	}

	@PostMapping("/delete/{id}")
	public String deletePhoto(@PathVariable Long id, HttpSession session) {
		User user = (User) session.getAttribute("AUTH_USER");
		if (user == null || user.getRole() != Role.ADMIN) {
			return "redirect:/auth/login";
		}

		try {
			photoService.deletePhoto(id);
			return "redirect:/admin/photos";
		} catch (Exception e) {
			return "redirect:/admin/photos";
		}
	}

	@GetMapping("/view/{id}")
	public String viewPhoto(@PathVariable Long id, HttpSession session, Model model) {
		User user = (User) session.getAttribute("AUTH_USER");
		if (user == null || user.getRole() != Role.ADMIN) {
			return "redirect:/auth/login";
		}

		Photo photo = photoService.getPhotoById(id)
			.orElseThrow(() -> new IllegalArgumentException("Photo not found"));

		model.addAttribute("photo", photo);
		model.addAttribute("user", user);
		return "admin/photo-details";
	}

	@PostMapping("/albums/create")
	@ResponseBody
	public Map<String, Object> createAlbum(@RequestParam String title,
			@RequestParam(required = false) String description,
			HttpSession session) {
		Map<String, Object> response = new HashMap<>();
		
		User user = (User) session.getAttribute("AUTH_USER");
		if (user == null || user.getRole() != Role.ADMIN) {
			response.put("success", false);
			response.put("message", "Unauthorized access");
			return response;
		}

		try {
			// Create album without booking requirement
			PhotoAlbum album = photoAlbumService.createStandaloneAlbum(title, description);
			
			response.put("success", true);
			response.put("albumId", album.getId());
			response.put("eventName", "General Album");
			response.put("eventDate", "N/A");
			return response;
		} catch (Exception e) {
			response.put("success", false);
			response.put("message", e.getMessage());
			return response;
		}
	}
}
