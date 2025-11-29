import api from './api';

export interface UploadResponse {
  fileName: string;
  fileUrl: string;
  message: string;
}

class ImageUploadService {
  async uploadImage(file: File): Promise<UploadResponse> {
    const formData = new FormData();
    formData.append('file', file);

    try {
      console.log('Uploading single image:', file.name);
      const response = await api.post('/api/files/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });
      console.log('Single image upload successful:', response.data);
      return response.data;
    } catch (error) {
      console.error('Error uploading image:', error);
      throw new Error('Failed to upload image');
    }
  }

  async uploadMultipleImages(files: File[]): Promise<UploadResponse[]> {
    console.log('Uploading multiple images:', files.length);
    
    // For now, upload images one by one since backend doesn't support multiple uploads
    const uploadPromises = files.map(file => this.uploadImage(file));
    
    try {
      const results = await Promise.all(uploadPromises);
      console.log('Multiple images upload successful:', results);
      return results;
    } catch (error) {
      console.error('Error uploading multiple images:', error);
      throw new Error('Failed to upload multiple images');
    }
  }

  async deleteImage(fileName: string): Promise<void> {
    try {
      await api.delete(`/api/files/${fileName}`);
    } catch (error) {
      console.error('Error deleting image:', error);
      throw new Error('Failed to delete image');
    }
  }

  // Helper method to validate file types
  validateFileType(file: File): boolean {
    const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp'];
    return allowedTypes.includes(file.type);
  }

  // Helper method to validate file size (10MB limit)
  validateFileSize(file: File): boolean {
    const maxSize = 10 * 1024 * 1024; // 10MB
    return file.size <= maxSize;
  }

  // Helper method to get file preview URL
  getFilePreview(file: File): string {
    return URL.createObjectURL(file);
  }

  // Helper method to revoke object URL to prevent memory leaks
  revokePreview(url: string): void {
    URL.revokeObjectURL(url);
  }
}

export default new ImageUploadService();
