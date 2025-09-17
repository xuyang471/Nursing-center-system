import axios from "axios";

export const sendMessage = (data) => {
  return axios.post("/messages/send", data);
};

export const getUnreadMessages = (userId) => {
  return axios.get(`/messages/unread/${userId}`);
};

export const markAsRead = (messageId) => {
  return axios.put(`/messages/read/${messageId}`);
};
