// Utility functions for handling image URLs

/**
 * Converts a relative image URL to a full URL
 * @param imageUrl - The relative URL from the backend
 * @returns Full URL that can be used in img src
 */
export const getFullImageUrl = (imageUrl: string): string => {
  if (!imageUrl || imageUrl.trim() === '') {
    return getPlaceholderImage();
  }
  
  // Check if it's already a full URL
  if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
    return imageUrl;
  }
  
  // For development, use a placeholder
  // In production, you'd construct the full URL from your backend
  const baseUrl = typeof window !== 'undefined' && window.location.hostname === 'localhost'
    ? 'http://localhost:8080'
    : 'https://your-production-domain.com';
  
  return `${baseUrl}/api/files/${imageUrl}`;
};

/**
 * Gets a placeholder image URL for products without images
 */
export const getPlaceholderImage = (): string => {
  return 'https://via.placeholder.com/400x300?text=No+Image';
};

/**
 * Validates if an image URL is valid
 */
export const isValidImageUrl = (url: string | null | undefined): boolean => {
  if (!url) return false;
  return url.trim() !== '' && url !== 'null' && url !== 'undefined';
};
