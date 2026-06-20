<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Photo - Admin Panel</title>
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
            max-width: 800px;
            margin: 40px auto;
            background: #fff;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.1);
        }
        
        h1 {
            font-weight: 300;
            color: #8b7355;
            margin-bottom: 30px;
            text-align: center;
        }
        
        .photo-preview {
            text-align: center;
            margin-bottom: 30px;
            padding: 20px;
            background: #f8f9fa;
            border-radius: 8px;
        }
        
        .photo-preview i {
            font-size: 64px;
            color: #8b7355;
            margin-bottom: 10px;
        }
        
        .photo-preview h3 {
            color: #8b7355;
            margin-bottom: 5px;
        }
        
        .photo-preview p {
            color: #666;
            font-size: 14px;
        }
        
        .form-group {
            margin-bottom: 20px;
        }
        
        label {
            display: block;
            margin-bottom: 8px;
            color: #666;
            font-weight: 500;
        }
        
        input[type="text"], select, textarea {
            width: 100%;
            padding: 12px;
            border: 1px solid #ddd;
            border-radius: 8px;
            font-size: 16px;
            background: #fff;
        }
        
        input[type="text"]:focus, select:focus, textarea:focus {
            outline: none;
            border-color: #8b7355;
        }
        
        textarea {
            resize: vertical;
            min-height: 80px;
        }
        
        .checkbox-group {
            display: flex;
            align-items: center;
            gap: 10px;
        }
        
        .checkbox-group input[type="checkbox"] {
            width: auto;
            margin: 0;
        }
        
        .btn {
            display: inline-block;
            padding: 12px 25px;
            border-radius: 8px;
            text-decoration: none;
            margin-right: 10px;
            cursor: pointer;
            border: none;
            font-size: 16px;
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
        
        .actions {
            margin-top: 30px;
            text-align: center;
        }
        
        .error {
            color: #dc3545;
            margin-bottom: 20px;
            padding: 10px;
            background: rgba(220, 53, 69, 0.1);
            border-radius: 5px;
            text-align: center;
        }
        
        .photo-info {
            background: #f8f9fa;
            padding: 15px;
            border-radius: 8px;
            margin-bottom: 20px;
        }
        
        .photo-info h3 {
            color: #8b7355;
            margin-bottom: 10px;
        }
        
        .photo-info p {
            color: #666;
            margin-bottom: 5px;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1><i class="fas fa-edit"></i> Edit Photo</h1>
        
        <div class="photo-preview">
            <i class="fas fa-image"></i>
            <h3>${photo.fileName}</h3>
            <p>Current photo in album: ${photo.album.title}</p>
        </div>
        
        <div class="photo-info">
            <h3><i class="fas fa-info-circle"></i> Photo Information</h3>
            <p><strong>Current Album:</strong> ${photo.album.title}</p>
            <p><strong>Event:</strong> ${photo.album.booking.event.name}</p>
            <p><strong>Date:</strong> ${photo.album.booking.event.eventDate}</p>
            <p><strong>Client:</strong> ${photo.album.booking.client.name}</p>
            <p><strong>Uploaded:</strong> ${photo.uploadedDate}</p>
        </div>
        
        <c:if test="${not empty error}">
            <div class="error">${error}</div>
        </c:if>
        
        <form action="<c:url value='/admin/photos/edit/${photo.id}'/>" method="post">
            <div class="form-group">
                <label for="albumId">Move to Album</label>
                <select id="albumId" name="albumId">
                    <option value="${photo.album.id}">Keep in current album: ${photo.album.title}</option>
                    <c:forEach var="album" items="${albums}">
                        <c:if test="${album.id != photo.album.id}">
                            <option value="${album.id}">${album.title} - ${album.booking.event.name}</option>
                        </c:if>
                    </c:forEach>
                </select>
            </div>
            
            <div class="form-group">
                <label for="tags">Tags</label>
                <input type="text" id="tags" name="tags" value="${photo.tags}" placeholder="e.g., ceremony, reception, group photos" />
                <small style="color: #666;">Separate multiple tags with commas</small>
            </div>
            
            <div class="form-group">
                <div class="checkbox-group">
                    <input type="checkbox" id="watermark" name="watermark" value="true" ${photo.watermark ? 'checked' : ''} />
                    <label for="watermark">Add watermark to this photo</label>
                </div>
            </div>
            
            <div class="actions">
                <button type="submit" class="btn primary">
                    <i class="fas fa-save"></i> Update Photo
                </button>
                <a href="<c:url value='/admin/photos'/>" class="btn secondary">
                    <i class="fas fa-times"></i> Cancel
                </a>
            </div>
        </form>
    </div>
</body>
</html>
