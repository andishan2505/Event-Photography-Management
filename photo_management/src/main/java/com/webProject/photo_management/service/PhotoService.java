package com.webProject.photo_management.service;

import com.webProject.photo_management.model.Photo;
import com.webProject.photo_management.model.PhotoAlbum;
import com.webProject.photo_management.repository.PhotoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PhotoService {

	private final PhotoRepository photoRepository;
	private final PhotoAlbumService photoAlbumService;
	
	// File upload directory
	private static final String UPLOAD_DIR = "uploads/photos/";

	public PhotoService(PhotoRepository photoRepository, PhotoAlbumService photoAlbumService) {
		this.photoRepository = photoRepository;
		this.photoAlbumService = photoAlbumService;
	}

	@Transactional
	public Photo uploadPhoto(Long albumId, MultipartFile file, String tags, Boolean watermark) throws IOException {
		// Validate album exists
		PhotoAlbum album = photoAlbumService.getAlbumById(albumId)
			.orElseThrow(() -> new IllegalArgumentException("Album not found. Every photo must be assigned to an album."));
		
		// Validate file
		if (file.isEmpty()) {
			throw new IllegalArgumentException("File is empty");
		}
		
		// Create upload directory if it doesn't exist
		Path uploadPath = Paths.get(UPLOAD_DIR);
		if (!Files.exists(uploadPath)) {
			Files.createDirectories(uploadPath);
		}
		
		// Generate unique filename
		String originalFilename = file.getOriginalFilename();
		String fileExtension = getFileExtension(originalFilename);
		String uniqueFilename = UUID.randomUUID().toString() + "." + fileExtension;
		
		// Save file
		Path filePath = uploadPath.resolve(uniqueFilename);
		Files.copy(file.getInputStream(), filePath);
		
		// Create photo record - album is mandatory
		Photo photo = new Photo(album, UPLOAD_DIR + uniqueFilename, tags, watermark);
		photo.setUploadedDate(LocalDateTime.now());
		
		// Ensure album relationship is set
		if (photo.getAlbum() == null) {
			throw new IllegalArgumentException("Photo must be assigned to an album. Album relationship is required.");
		}
		
		return photoRepository.save(photo);
	}

	public List<Photo> getPhotosByAlbum(Long albumId) {
		return photoRepository.findByAlbumIdOrderByUploadedDateDesc(albumId);
	}

	public List<Photo> getPhotosByClient(Long clientId) {
		return photoRepository.findByClientIdOrderByUploadedDateDesc(clientId);
	}

	public List<Photo> getPhotosByPhotographer(Long photographerId) {
		return photoRepository.findByPhotographerIdOrderByUploadedDateDesc(photographerId);
	}

	public Optional<Photo> getPhotoById(Long id) {
		return photoRepository.findById(id);
	}

	@Transactional
	public Photo updatePhoto(Long id, String tags, Boolean watermark) {
		Photo photo = photoRepository.findById(id)
			.orElseThrow(() -> new IllegalArgumentException("Photo not found"));
		
		photo.setTags(tags);
		photo.setWatermark(watermark);
		
		return photoRepository.save(photo);
	}

	@Transactional
	public Photo updatePhotoAlbum(Long id, Long albumId) {
		Photo photo = photoRepository.findById(id)
			.orElseThrow(() -> new IllegalArgumentException("Photo not found"));
		
		PhotoAlbum album = photoAlbumService.getAlbumById(albumId)
			.orElseThrow(() -> new IllegalArgumentException("Album not found"));
		
		photo.setAlbum(album);
		
		return photoRepository.save(photo);
	}

	@Transactional
	public void deletePhoto(Long id) throws IOException {
		Photo photo = photoRepository.findById(id)
			.orElseThrow(() -> new IllegalArgumentException("Photo not found"));
		
		// Delete physical file
		Path filePath = Paths.get(photo.getFilePath());
		if (Files.exists(filePath)) {
			Files.delete(filePath);
		}
		
		// Delete database record
		photoRepository.delete(photo);
	}

	public List<Photo> searchPhotosByTags(String tag) {
		return photoRepository.findByTagsContaining(tag);
	}

	public List<Photo> getPhotosByWatermark(Boolean watermark) {
		return photoRepository.findByWatermark(watermark);
	}

	public Long getPhotoCountByAlbum(Long albumId) {
		return photoRepository.countByAlbumId(albumId);
	}

	public List<Photo> getAllPhotos() {
		return photoRepository.findAll();
	}

	private String getFileExtension(String filename) {
		if (filename != null && filename.contains(".")) {
			return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
		}
		return "";
	}

	public boolean isValidImageFile(MultipartFile file) {
		String contentType = file.getContentType();
		return contentType != null && contentType.startsWith("image/");
	}
}