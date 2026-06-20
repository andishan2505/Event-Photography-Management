<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Photo Management - Admin Panel</title>
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        body {
            font-family: 'Georgia', serif;
            background-color: #f5f3f0;
            color: #333;
        }
        
        .container {
            max-width: 1400px;
            margin: 40px auto;
            background: #fff;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.1);
        }
        
        .header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 30px;
            padding-bottom: 20px;
            border-bottom: 2px solid #8b7355;
        }
        
        h1 {
            font-weight: 300;
            color: #8b7355;
            font-size: 28px;
        }
        
        .stats-bar {
            display: flex;
            justify-content: space-between;
            align-items: center;
            background: #f8f9fa;
            padding: 15px;
            border-radius: 8px;
            margin-bottom: 20px;
        }
        
        .stat {
            text-align: center;
        }
        
        .stat-number {
            font-weight: bold;
            color: #8b7355;
            font-size: 20px;
        }
        
        .stat-label {
            color: #666;
            font-size: 12px;
        }
        
        .btn {
            display: inline-block;
            padding: 12px 20px;
            border-radius: 8px;
            text-decoration: none;
            margin-right: 10px;
            cursor: pointer;
            border: none;
            font-size: 14px;
            transition: background 0.3s ease;
        }
        
        .primary {
            background: #8b7355;
            color: #fff;
        }
        
        .primary:hover {
            background: #7a6249;
        }
        
        .secondary {
            background: #6c757d;
            color: #fff;
        }
        
        .secondary:hover {
            background: #5a6268;
        }
        
        .success {
            background: #28a745;
            color: #fff;
        }
        
        .success:hover {
            background: #218838;
        }
        
        .danger {
            background: #dc3545;
            color: #fff;
        }
        
        .danger:hover {
            background: #c82333;
        }
        
        .photos-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
            gap: 20px;
            margin-top: 20px;
        }
        
        .photo-card {
            border: 1px solid #eee;
            border-radius: 10px;
            overflow: hidden;
            transition: box-shadow 0.3s ease;
            background: #fff;
        }
        
        .photo-card:hover {
            box-shadow: 0 5px 15px rgba(0,0,0,0.1);
        }
        
        .photo-image {
            width: 100%;
            height: 200px;
            object-fit: cover;
            background: #f8f9fa;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #666;
            position: relative;
        }
        
        .watermark-overlay {
            position: absolute;
            top: 10px;
            right: 10px;
            background: rgba(139, 115, 85, 0.8);
            color: white;
            padding: 4px 8px;
            border-radius: 4px;
            font-size: 10px;
            font-weight: bold;
        }
        
        .photo-info {
            padding: 15px;
        }
        
        .photo-filename {
            font-weight: bold;
            color: #8b7355;
            margin-bottom: 5px;
            word-break: break-all;
        }
        
        .photo-tags {
            color: #666;
            font-size: 12px;
            margin-bottom: 10px;
        }
        
        .photo-meta {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 10px;
        }
        
        .photo-date {
            color: #666;
            font-size: 12px;
        }
        
        .album-info {
            background: #f8f9fa;
            padding: 8px;
            border-radius: 5px;
            margin-bottom: 10px;
        }
        
        .album-info h4 {
            color: #8b7355;
            margin-bottom: 3px;
            font-size: 12px;
        }
        
        .album-info p {
            color: #666;
            font-size: 11px;
            margin-bottom: 2px;
        }
        
        .photo-actions {
            display: flex;
            gap: 5px;
            flex-wrap: wrap;
        }
        
        .btn-small {
            padding: 6px 10px;
            font-size: 11px;
        }
        
        .empty-state {
            text-align: center;
            padding: 60px 20px;
            color: #666;
        }
        
        .empty-state i {
            font-size: 48px;
            color: #ddd;
            margin-bottom: 20px;
        }
        
        .empty-state h3 {
            color: #8b7355;
            margin-bottom: 10px;
        }
        
        .filter-bar {
            display: flex;
            gap: 15px;
            margin-bottom: 20px;
            align-items: center;
        }
        
        .filter-bar select {
            padding: 8px 12px;
            border: 1px solid #ddd;
            border-radius: 5px;
            background: #fff;
        }
        
        .search-box {
            flex: 1;
            padding: 8px 12px;
            border: 1px solid #ddd;
            border-radius: 5px;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <h1><i class="fas fa-camera"></i> Photo Management</h1>
            <div>
                <a href="<c:url value='/admin/photos/add'/>" class="btn success">
                    <i class="fas fa-plus"></i> Add Photo
                </a>
                <a href="<c:url value='/admin/dashboard'/>" class="btn secondary">
                    <i class="fas fa-arrow-left"></i> Back to Dashboard
                </a>
            </div>
        </div>
        
        <div class="stats-bar">
            <div class="stat">
                <div class="stat-number">${photos.size()}</div>
                <div class="stat-label">Total Photos</div>
            </div>
            <div class="stat">
                <div class="stat-number">
                    <c:set var="watermarkedCount" value="0" />
                    <c:forEach var="photo" items="${photos}">
                        <c:if test="${photo.watermark}">
                            <c:set var="watermarkedCount" value="${watermarkedCount + 1}" />
                        </c:if>
                    </c:forEach>
                    ${watermarkedCount}
                </div>
                <div class="stat-label">Watermarked</div>
            </div>
            <div class="stat">
                <div class="stat-number">${albums.size()}</div>
                <div class="stat-label">Total Albums</div>
            </div>
        </div>
        
        <c:choose>
            <c:when test="${empty photos}">
                <div class="empty-state">
                    <i class="fas fa-camera"></i>
                    <h3>No photos found</h3>
                    <p>No photos have been uploaded yet.</p>
                    <a href="<c:url value='/admin/photos/add'/>" class="btn primary" style="margin-top: 20px;">
                        <i class="fas fa-plus"></i> Add First Photo
                    </a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="photos-grid">
                    <c:forEach var="photo" items="${photos}">
                        <div class="photo-card">
                            <div class="photo-image">
                                <i class="fas fa-image" style="font-size: 48px;"></i>
                                <c:if test="${photo.watermark}">
                                    <div class="watermark-overlay">WATERMARKED</div>
                                </c:if>
                            </div>
                            <div class="photo-info">
                                <div class="photo-filename">${photo.fileName}</div>
                                
                                <div class="album-info">
                                    <h4><i class="fas fa-images"></i> ${photo.album.title}</h4>
                                    <p><strong>Event:</strong> ${photo.album.booking.event.name}</p>
                                    <p><strong>Date:</strong> ${photo.album.booking.event.eventDate}</p>
                                    <p><strong>Client:</strong> ${photo.album.booking.client.name}</p>
                                </div>
                                
                                <c:if test="${not empty photo.tags}">
                                    <div class="photo-tags">
                                        <i class="fas fa-tags"></i> ${photo.tags}
                                    </div>
                                </c:if>
                                
                                <div class="photo-meta">
                                    <span class="photo-date">${photo.uploadedDate}</span>
                                </div>
                                
                                <div class="photo-actions">
                                    <a href="<c:url value='/admin/photos/view/${photo.id}'/>" class="btn primary btn-small">
                                        <i class="fas fa-eye"></i> View
                                    </a>
                                    <a href="<c:url value='/admin/photos/edit/${photo.id}'/>" class="btn secondary btn-small">
                                        <i class="fas fa-edit"></i> Edit
                                    </a>
                                    <form action="<c:url value='/admin/photos/delete/${photo.id}'/>" method="post" style="display:inline">
                                        <button type="submit" class="btn danger btn-small" onclick="return confirm('Delete this photo?');">
                                            <i class="fas fa-trash"></i> Delete
                                        </button>
                                    </form>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
        
        <div style="margin-top: 30px; text-align: center;">
            <a href="<c:url value='/admin/photos/add'/>" class="btn success">
                <i class="fas fa-plus"></i> Add New Photo
            </a>
            <a href="<c:url value='/admin/dashboard'/>" class="btn secondary">
                <i class="fas fa-arrow-left"></i> Back to Dashboard
            </a>
            <a href="<c:url value='/photos'/>" class="btn secondary">
                <i class="fas fa-images"></i> View Public Gallery
            </a>
        </div>
    </div>
</body>
</html>
