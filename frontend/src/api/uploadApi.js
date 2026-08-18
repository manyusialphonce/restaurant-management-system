import axiosClient from './axiosClient';

/** Uploads an image file and returns { url } - store that URL as a MenuItem's imageUrl. */
export const uploadImage = (file) => {
  const formData = new FormData();
  formData.append('file', file);
  return axiosClient.post('/uploads', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
};
